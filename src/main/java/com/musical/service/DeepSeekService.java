package com.musical.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.TimeUnit;

/**
 * DeepSeek AI 统一 API 封装服务
 * 全局复用，统一异常捕获（密钥失效、接口超时、返回空数据、限流）
 */
@Service
public class DeepSeekService {

    private static final Logger log = LoggerFactory.getLogger(DeepSeekService.class);

    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String MODEL = "deepseek-chat";
    private static final int MAX_RETRIES = 2;
    private static final int TIMEOUT_MS = 60_000;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private final String apiKey;

    public DeepSeekService(@Value("${deepseek.api-key:}") String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 调用 DeepSeek 通用对话接口
     *
     * @param systemPrompt 系统提示词（定义角色和行为）
     * @param userMessage  用户输入内容
     * @return DeepSeek 响应文本；失败时返回 null
     */
    public String chat(String systemPrompt, String userMessage) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("请设置 DEEPSEEK_API_KEY 后再使用 AI 功能");
        }

        String fullPrompt = userMessage;
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            fullPrompt = systemPrompt + "\n\n用户输入：\n" + userMessage;
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", MODEL);
        body.put("max_tokens", 1024);
        body.put("temperature", 0.7);

        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", fullPrompt);
        messages.add(userMsg);
        body.set("messages", messages);

        Exception lastException = null;
        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            try {
                if (attempt > 0) {
                    log.warn("DeepSeek API 重试第 {} 次", attempt);
                    TimeUnit.SECONDS.sleep(2);
                }

                HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);
                ResponseEntity<String> response = restTemplate.postForEntity(API_URL, request, String.class);

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    JsonNode root = objectMapper.readTree(response.getBody());
                    JsonNode choices = root.path("choices");
                    if (choices.isArray() && choices.size() > 0) {
                        String content = choices.get(0).path("message").path("content").asText();
                        if (content != null && !content.isBlank()) {
                            log.info("DeepSeek API 调用成功，响应长度: {} 字符", content.length());
                            return content.trim();
                        }
                    }
                    log.warn("DeepSeek 返回数据为空或格式异常");
                } else if (response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    log.warn("DeepSeek API 限流 (429)，等待后重试");
                    TimeUnit.SECONDS.sleep(3);
                    continue;
                } else if (response.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                    log.error("DeepSeek API 密钥失效 (401)");
                    return null; // 密钥问题不重试
                }

            } catch (RestClientException e) {
                lastException = e;
                log.warn("DeepSeek API 网络异常 (尝试 {}/{}): {}", attempt + 1, MAX_RETRIES + 1, e.getMessage());
                if (attempt < MAX_RETRIES) {
                    try { TimeUnit.SECONDS.sleep(2); } catch (InterruptedException ignored) {}
                }
            } catch (Exception e) {
                lastException = e;
                log.error("DeepSeek API 调用异常: {}", e.getMessage());
                if (attempt >= MAX_RETRIES) break;
            }
        }

        log.error("DeepSeek API 最终调用失败，已重试 {} 次。最后异常: {}",
                MAX_RETRIES, lastException != null ? lastException.getMessage() : "unknown");
        return null;
    }

    /**
     * 使用 system + user 双角色消息调用
     */
    public String chatWithSystem(String systemPrompt, String userMessage) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("请设置 DEEPSEEK_API_KEY 后再使用 AI 功能");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", MODEL);
        body.put("max_tokens", 1024);
        body.put("temperature", 0.7);

        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode sysMsg = objectMapper.createObjectNode();
        sysMsg.put("role", "system");
        sysMsg.put("content", systemPrompt);
        messages.add(sysMsg);

        ObjectNode userMsg = objectMapper.createObjectNode();
        userMsg.put("role", "user");
        userMsg.put("content", userMessage);
        messages.add(userMsg);

        body.set("messages", messages);

        for (int attempt = 0; attempt <= MAX_RETRIES; attempt++) {
            try {
                if (attempt > 0) {
                    TimeUnit.SECONDS.sleep(2);
                }

                HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);
                ResponseEntity<String> response = restTemplate.postForEntity(API_URL, request, String.class);

                if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                    JsonNode root = objectMapper.readTree(response.getBody());
                    JsonNode choices = root.path("choices");
                    if (choices.isArray() && choices.size() > 0) {
                        String content = choices.get(0).path("message").path("content").asText();
                        if (content != null && !content.isBlank()) {
                            return content.trim();
                        }
                    }
                } else if (response.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                    TimeUnit.SECONDS.sleep(3);
                    continue;
                } else if (response.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                    return null;
                }
            } catch (Exception e) {
                log.warn("DeepSeek API 调用异常 (尝试 {}/{}): {}", attempt + 1, MAX_RETRIES + 1, e.getMessage());
                if (attempt >= MAX_RETRIES) return null;
            }
        }
        return null;
    }
}
