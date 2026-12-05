package com.musical.controller;

import com.musical.entity.*;
import com.musical.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI 功能统一控制器
 * - 首页 AI 精准推荐
 * - 管理员 AI 生成剧目简介
 * - 管理员 AI 用户群体分析
 * - 收藏页相似用户剧目推荐
 */
@Controller
@RequestMapping("/ai")
public class AiController {

    @Autowired
    private DeepSeekService deepSeekService;
    @Autowired
    private UserService userService;
    @Autowired
    private FavoriteService favoriteService;
    @Autowired
    private WatchedService watchedService;
    @Autowired
    private MusicalService musicalService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private FeaturedMusicalService featuredMusicalService;

    // ═══════════════════════════════════════════════════════════════
    //  1. 首页 AI 精准推荐
    // ═══════════════════════════════════════════════════════════════

    private static final String RECOMMEND_PROMPT =
            "你是专业剧目推荐顾问，仅基于下方用户信息，从现有剧目库筛选匹配剧目，输出清晰结构化内容：\n" +
            "1. 用户历史行为：{用户收藏剧目、浏览记录、历史喜好标签}\n" +
            "2. 用户本次新增偏好：{用户输入文本}\n" +
            "要求：\n" +
            "1. 只推荐数据库内存在的剧目，不要虚构剧目；\n" +
            "2. 输出3-5个剧目，每条包含：剧目名称+1句适配用户喜好的推荐理由；\n" +
            "3. 语言简洁口语化，不超过200字整体；\n" +
            "4. 不要多余解释、问候、无关内容，直接输出推荐列表；\n" +
            "5. 禁止使用 **、###、*、# 等 Markdown 格式符号，纯文本输出。";

    @PostMapping("/recommend")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> aiRecommend(@RequestParam String preference,
                                                            HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            result.put("success", false);
            result.put("error", "请先登录");
            return ResponseEntity.ok(result);
        }

        try {
            User user = userService.getById(userId);
            // 1. 收集用户历史行为
            List<Favorite> favorites = favoriteService.getUserFavorites(userId);
            List<Watched> watched = watchedService.getUserWatched(userId);

            StringBuilder historyInfo = new StringBuilder();
            historyInfo.append("用户历史收藏剧目：");
            if (favorites != null && !favorites.isEmpty()) {
                historyInfo.append(favorites.stream()
                        .map(f -> f.get音乐剧() + "(" + (f.get类型() != null ? f.get类型() : "未知") + ")")
                        .limit(10)
                        .collect(Collectors.joining("、")));
            } else {
                historyInfo.append("暂无");
            }

            historyInfo.append("\n用户已看剧目：");
            if (watched != null && !watched.isEmpty()) {
                historyInfo.append(watched.stream()
                        .map(w -> w.get音乐剧() + "(" + (w.get类型() != null ? w.get类型() : "未知") + ")")
                        .limit(10)
                        .collect(Collectors.joining("、")));
            } else {
                historyInfo.append("暂无");
            }

            historyInfo.append("\n用户历史喜好标签：");
            historyInfo.append(user.get偏好() != null && !user.get偏好().isEmpty() ? user.get偏好() : "暂无");

            // 2. 拼接所有库内剧目供 AI 参考
            List<Musical> allMusicals = musicalService.listAll();
            StringBuilder dbInfo = new StringBuilder("以下为数据库内全部剧目（仅限这些，不得虚构）：\n");
            for (Musical m : allMusicals) {
                dbInfo.append("- ").append(m.get音乐剧())
                        .append(" [类型：").append(m.get类型() != null ? m.get类型() : "未知")
                        .append("] [简介：").append(m.get简介() != null && m.get简介().length() > 60
                                ? m.get简介().substring(0, 60) + "…" : m.get简介())
                        .append("]\n");
            }

            String userMessage = historyInfo + "\n\n" + dbInfo + "\n\n用户本次新增偏好：" + preference;
            String aiResponse = deepSeekService.chatWithSystem(RECOMMEND_PROMPT, userMessage);

            if (aiResponse == null) {
                result.put("success", false);
                result.put("error", "AI 服务暂时不可用，请稍后再试");
                return ResponseEntity.ok(result);
            }

            result.put("success", true);
            result.put("content", cleanMarkdown(aiResponse));
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "系统异常：" + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  2. 管理员 AI 一键生成剧目简介
    // ═══════════════════════════════════════════════════════════════

    private static final String DESCRIPTION_PROMPT =
            "你是专业戏剧文案编辑，根据以下剧目基础信息生成一段适合官网展示的官方简介：\n" +
            "剧目名称：{name}\n" +
            "题材分类：{type}\n" +
            "核心剧情：{content}\n" +
            "目标受众：{audience}\n" +
            "要求：\n" +
            "1. 字数控制150-250字，行文流畅有氛围感；\n" +
            "2. 客观完整讲清故事主线，不剧透关键结局；\n" +
            "3. 文案文艺温和，适配话剧/舞台剧展示，无网络低俗用语；\n" +
            "4. 仅输出简介正文，不要标题、注释、多余话术；\n" +
            "5. 禁止使用 **、###、*、# 等 Markdown 格式符号，纯文本输出。";

    @PostMapping("/generate-description")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> generateDescription(
            @RequestParam String name,
            @RequestParam String type,
            @RequestParam String content,
            @RequestParam String audience,
            HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role)) {
            result.put("success", false);
            result.put("error", "无权限");
            return ResponseEntity.ok(result);
        }

        try {
            String userMessage = String.format(
                    "剧目名称：%s\n题材分类：%s\n核心剧情：%s\n目标受众：%s",
                    name, type, content, audience
            );
            String aiResponse = deepSeekService.chatWithSystem(DESCRIPTION_PROMPT, userMessage);

            if (aiResponse == null) {
                result.put("success", false);
                result.put("error", "AI 服务暂时不可用，请稍后再试");
                return ResponseEntity.ok(result);
            }

            result.put("success", true);
            result.put("description", cleanMarkdown(aiResponse));
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "系统异常：" + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  3. 管理员 AI 用户群体数据分析
    // ═══════════════════════════════════════════════════════════════

    private static final String ANALYTICS_PROMPT =
            "你是数据分析师，基于下面剧目平台全站用户数据，生成清晰易懂的运营分析报告，给平台管理员参考：\n" +
            "用户统计数据：\n" +
            "1. 性别分布：{男性数量、女性数量、占比}\n" +
            "2. 年龄分布：{各年龄段人数占比}\n" +
            "3. 用户热门喜好标签统计：{各题材喜好人数}\n" +
            "4. 用户收藏TOP剧目类型：{分类+人数}\n" +
            "要求：\n" +
            "1. 分模块输出：性别分析、年龄分层、偏好趋势、运营建议；\n" +
            "2. 结合数据给出运营策略，例如女性用户占比过高则建议优先主推女性主义题材剧目；\n" +
            "3. 语言简洁直白，适合后台查看，300字以内，条理清晰，分点展示；\n" +
            "4. 禁止使用 **、###、*、# 等 Markdown 格式符号，用中文序号（一、1.）替代。";

    @GetMapping("/user-analytics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> userAnalytics(HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role)) {
            result.put("success", false);
            result.put("error", "无权限");
            return ResponseEntity.ok(result);
        }

        try {
            // 收集全站用户数据
            List<User> allUsers = userService.listAll();
            int maleCount = 0, femaleCount = 0, unknownGender = 0;
            Map<String, Integer> ageGroups = new LinkedHashMap<>();
            Map<String, Integer> prefStats = new HashMap<>();
            Map<String, Integer> favTypeStats = new HashMap<>();

            for (User u : allUsers) {
                // 性别统计
                if ("男".equals(u.get性别())) maleCount++;
                else if ("女".equals(u.get性别())) femaleCount++;
                else unknownGender++;

                // 年龄分段
                if (u.get年龄() != null) {
                    String ageGroup = getAgeGroup(u.get年龄());
                    ageGroups.merge(ageGroup, 1, Integer::sum);
                }

                // 喜好标签
                if (u.get偏好() != null && !u.get偏好().isEmpty()) {
                    for (String p : u.get偏好().split("[,，]")) {
                        String t = p.trim();
                        if (!t.isEmpty()) prefStats.merge(t, 1, Integer::sum);
                    }
                }
            }

            // 收藏类型统计
            List<Musical> allMusicals = musicalService.listAll();
            List<Favorite> allFavorites = favoriteService.listAll();
            Set<Integer> favMusicalIds = allFavorites.stream()
                    .map(Favorite::getMusicalId).collect(Collectors.toSet());
            for (Musical m : allMusicals) {
                if (favMusicalIds.contains(m.getMusicalId()) && m.get类型() != null) {
                    for (String t : m.get类型().split("[/,]")) {
                        String tt = t.trim();
                        if (!tt.isEmpty()) favTypeStats.merge(tt, 1, Integer::sum);
                    }
                }
            }

            // 排序取TOP
            List<Map.Entry<String, Integer>> topPrefs = prefStats.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(10).collect(Collectors.toList());
            List<Map.Entry<String, Integer>> topFavTypes = favTypeStats.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .limit(10).collect(Collectors.toList());

            int total = maleCount + femaleCount + unknownGender;
            StringBuilder dataInfo = new StringBuilder();
            dataInfo.append("总用户数：").append(total).append("\n");
            dataInfo.append("1. 性别分布：男性").append(maleCount).append("人(")
                    .append(total > 0 ? Math.round(maleCount * 100.0 / total) : 0)
                    .append("%)，女性").append(femaleCount).append("人(")
                    .append(total > 0 ? Math.round(femaleCount * 100.0 / total) : 0)
                    .append("%)\n");
            dataInfo.append("2. 年龄分布：");
            ageGroups.forEach((k, v) -> dataInfo.append(k).append(":").append(v).append("人 "));
            dataInfo.append("\n3. 用户热门喜好标签：");
            topPrefs.forEach(e -> dataInfo.append(e.getKey()).append(":").append(e.getValue()).append("人 "));
            dataInfo.append("\n4. 收藏TOP剧目类型：");
            topFavTypes.forEach(e -> dataInfo.append(e.getKey()).append(":").append(e.getValue()).append("部 "));

            String aiResponse = deepSeekService.chatWithSystem(ANALYTICS_PROMPT, dataInfo.toString());

            if (aiResponse == null) {
                result.put("success", false);
                result.put("error", "AI 服务暂时不可用，请稍后再试");
                return ResponseEntity.ok(result);
            }

            result.put("success", true);
            result.put("content", cleanMarkdown(aiResponse));
            result.put("stats", Map.of(
                    "total", total, "male", maleCount, "female", femaleCount,
                    "femalePercent", total > 0 ? Math.round(femaleCount * 100.0 / total) : 0
            ));
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "系统异常：" + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  4. 收藏页「相似喜好用户」AI 推荐
    // ═══════════════════════════════════════════════════════════════

    private static final String SIMILAR_USERS_PROMPT =
            "根据当前登录用户完整喜好数据，筛选平台内喜好高度相似用户共同收藏的剧目，输出推荐列表：\n" +
            "当前用户信息：\n" +
            "1. 收藏剧目：{收藏列表}\n" +
            "2. 自主填写喜好：{用户偏好标签}\n" +
            "3. 浏览历史剧目类型：{题材}\n" +
            "相似用户池：{其他用户收藏、喜好数据}\n" +
            "要求：\n" +
            "1. 筛选3部相似度最高的剧目，不重复当前用户已收藏剧目；\n" +
            "2. 每条附带简短匹配理由，说明和用户哪类喜好契合；\n" +
            "3. 输出简短清晰，无多余闲聊；\n" +
            "4. 绝对不要提及任何其他用户的用户名或个人信息，用「有相似喜好的观众」替代即可；\n" +
            "5. 禁止使用 **、###、*、# 等 Markdown 格式符号，纯文本输出。";

    @GetMapping("/similar-recommend")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> similarRecommend(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            result.put("success", false);
            result.put("error", "请先登录");
            return ResponseEntity.ok(result);
        }

        try {
            User user = userService.getById(userId);
            // 当前用户收藏
            List<Favorite> myFavs = favoriteService.getUserFavorites(userId);
            // 当前用户已看
            List<Watched> myWatched = watchedService.getUserWatched(userId);

            StringBuilder myInfo = new StringBuilder();
            myInfo.append("收藏剧目：");
            if (myFavs != null && !myFavs.isEmpty()) {
                myInfo.append(myFavs.stream().map(f -> f.get音乐剧() + "(" + f.get类型() + ")")
                        .collect(Collectors.joining("、")));
            } else {
                myInfo.append("暂无");
            }
            myInfo.append("\n自主填写喜好：");
            myInfo.append(user.get偏好() != null ? user.get偏好() : "暂无");
            myInfo.append("\n浏览历史类型：");
            if (myWatched != null && !myWatched.isEmpty()) {
                myInfo.append(myWatched.stream()
                        .map(w -> w.get类型() != null ? w.get类型() : "未知")
                        .distinct().collect(Collectors.joining("、")));
            } else {
                myInfo.append("暂无");
            }

            // 收集其他用户收藏数据（有限样本，匿名化）
            List<User> allUsers = userService.listAll();
            StringBuilder similarPool = new StringBuilder("其他用户收藏数据汇总（匿名，排除当前用户）：\n");
            int count = 0;
            for (User other : allUsers) {
                if (other.getUserId().equals(userId)) continue;
                if (count >= 20) break;
                List<Favorite> otherFavs = favoriteService.getUserFavorites(other.getUserId());
                if (otherFavs != null && !otherFavs.isEmpty()) {
                    similarPool.append("- 用户").append(count + 1).append("号")  // 匿名编号
                            .append(" 收藏：").append(otherFavs.stream()
                                    .map(f -> f.get音乐剧() + "(" + (f.get类型() != null ? f.get类型() : "") + ")")
                                    .limit(5)
                                    .collect(Collectors.joining("、")))
                            .append("；偏好：").append(other.get偏好() != null ? other.get偏好() : "无")
                            .append("\n");
                    count++;
                }
            }

            String aiResponse = deepSeekService.chatWithSystem(SIMILAR_USERS_PROMPT,
                    myInfo + "\n\n" + similarPool);

            if (aiResponse == null) {
                result.put("success", false);
                result.put("error", "AI 服务暂时不可用，请稍后再试");
                return ResponseEntity.ok(result);
            }

            result.put("success", true);
            result.put("content", cleanMarkdown(aiResponse));
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            result.put("success", false);
            result.put("error", "系统异常：" + e.getMessage());
            return ResponseEntity.ok(result);
        }
    }

    // ═══════════════════════════════════════════════════════════════
    //  Helpers
    // ═══════════════════════════════════════════════════════════════

    /** Strip Markdown formatting symbols from AI response */
    private String cleanMarkdown(String text) {
        if (text == null) return null;
        return text
                .replaceAll("\\*\\*", "")      // bold
                .replaceAll("###+\\s*", "")     // headings
                .replaceAll("(?m)^[*\\-]\\s", "· ")  // bullet list markers → middle dot
                .replaceAll("(?m)^\\d+\\.\\s", "$0")  // keep numbered lists
                .replaceAll("\\*", "")           // remaining asterisks
                .replaceAll("(?m)^#{1,2}\\s*", "")   // # / ## headings
                .trim();
    }

    private String getAgeGroup(int age) {
        if (age < 18) return "18岁以下";
        if (age <= 25) return "18-25岁";
        if (age <= 35) return "26-35岁";
        if (age <= 45) return "36-45岁";
        if (age <= 60) return "46-60岁";
        return "60岁以上";
    }
}
