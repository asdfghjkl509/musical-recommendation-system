package com.musical.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class CrawlerService {

    private static final String API = "https://y.saoju.net/yyj/api/search_day/?date=";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    // In-memory cache for crawled data awaiting admin review
    private final List<Map<String, Object>> pendingShows = new CopyOnWriteArrayList<>();

    public List<Map<String, Object>> getPendingShows() {
        return new ArrayList<>(pendingShows);
    }

    public void clearPending() {
        pendingShows.clear();
    }

    public int pendingCount() {
        return pendingShows.size();
    }

    /**
     * Crawl shows for a date range. Returns parsed show list.
     * Cast format conversion:
     *   API: [{"role":"角色名","artist":"演员名"}, ...]
     *   DB:  "角色名:演员名 角色名:演员名 ..."
     */
    public List<Map<String, Object>> crawlDateRange(LocalDate start, LocalDate end) {
        List<Map<String, Object>> allShows = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate current = start;
        while (!current.isAfter(end)) {
            String dateStr = current.format(fmt);
            List<Map<String, Object>> dayShows = crawlOneDay(dateStr);
            allShows.addAll(dayShows);
            current = current.plusDays(1);
        }
        pendingShows.addAll(allShows);
        return allShows;
    }

    private List<Map<String, Object>> crawlOneDay(String date) {
        List<Map<String, Object>> result = new ArrayList<>();
        try {
            String json = restTemplate.getForObject(API + date, String.class);
            if (json == null) return result;

            JsonNode root = objectMapper.readTree(json);
            JsonNode showList = root.get("show_list");
            if (showList == null || !showList.isArray()) return result;

            for (JsonNode show : showList) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("date", date);
                row.put("city", show.has("city") ? show.get("city").asText() : "");
                row.put("musicalName", show.has("musical") ? show.get("musical").asText() : "");
                row.put("theatreName", show.has("theatre") ? show.get("theatre").asText() : "");
                row.put("time", show.has("time") ? show.get("time").asText() : "");

                // Convert cast format
                JsonNode cast = show.get("cast");
                List<String> castParts = new ArrayList<>();
                if (cast != null && cast.isArray()) {
                    for (JsonNode c : cast) {
                        String role = c.has("role") ? c.get("role").asText() : "";
                        String artist = c.has("artist") ? c.get("artist").asText() : "";
                        if (!role.isEmpty() || !artist.isEmpty()) {
                            castParts.add(role + ":" + artist);
                        }
                    }
                }
                row.put("castStr", String.join(" ", castParts));
                row.put("approved", false);  // admin must approve
                result.add(row);
            }
        } catch (Exception e) {
            System.err.println("Crawl failed for " + date + ": " + e.getMessage());
        }
        return result;
    }
}
