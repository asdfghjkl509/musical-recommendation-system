package com.musical.controller;

import com.musical.entity.*;
import com.musical.mapper.*;
import com.musical.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private static final int TARGET_COUNT = 6;

    @Autowired
    private MusicalService musicalService;
    @Autowired
    private FavoriteService favoriteService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private MusicalMapper musicalMapper;
    @Autowired
    private PerformanceMapper performanceMapper;
    @Autowired
    private TheaterMapper theaterMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private CommentMapper commentMapper;
    @Autowired
    private FeaturedMusicalService featuredMusicalService;

    @GetMapping("/")
    public String index(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        List<Musical> recommended;

        if (userId != null) {
            recommended = getRecommendations(userId);
            model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        } else {
            recommended = getPopularMusicals();
        }

        model.addAttribute("recommended", recommended);

        // ── 置顶强推剧目 ──────────────────────────────────────
        List<FeaturedMusical> allFeatured = featuredMusicalService.listActive();
        User currentUser = userId != null ? userService.getById(userId) : null;
        List<FeaturedMusical> pinned = new ArrayList<>();       // 置顶必推
        List<FeaturedMusical> userMatched = new ArrayList<>();  // 命中用户画像
        List<FeaturedMusical> adminPicks = new ArrayList<>();   // 管理员手动（不限用户）

        for (FeaturedMusical fm : allFeatured) {
            // Expand type-based featured into concrete musicals
            if (fm.getMusicalId() != null) {
                // Specific musical featured
                if (isMatchedToUser(fm, currentUser)) {
                    addToCategory(fm, pinned, userMatched, adminPicks, true);
                } else {
                    addToCategory(fm, pinned, userMatched, adminPicks, false);
                }
            }
            if (fm.get强推类型() != null && !fm.get强推类型().trim().isEmpty()) {
                // Type-based: expand to all musicals of that type
                List<Musical> typeMusicals = musicalService.search(null, fm.get强推类型());
                for (Musical m : typeMusicals) {
                    FeaturedMusical expanded = new FeaturedMusical();
                    expanded.setMusicalId(m.getMusicalId());
                    expanded.set音乐剧(m.get音乐剧());
                    expanded.set类型(m.get类型());
                    expanded.set简介(m.get简介());
                    expanded.set优先级(fm.get优先级());
                    expanded.set推荐原因(fm.get推荐原因());
                    expanded.set是否置顶(fm.get是否置顶());
                    expanded.set目标性别(fm.get目标性别());
                    expanded.set目标年龄段(fm.get目标年龄段());
                    if (isMatchedToUser(fm, currentUser)) {
                        addToCategory(expanded, pinned, userMatched, adminPicks, true);
                    } else {
                        addToCategory(expanded, pinned, userMatched, adminPicks, false);
                    }
                }
            }
        }

        // Sort each category by priority DESC (highest first)
        Comparator<FeaturedMusical> byPriority = Comparator.comparing(
                FeaturedMusical::get优先级, Comparator.nullsLast(Comparator.reverseOrder()));
        pinned.sort(byPriority);
        userMatched.sort(byPriority);
        adminPicks.sort(byPriority);

        // Build final list: pinned first → then 60% userMatched + 40% adminPicks
        List<FeaturedMusical> finalFeatured = new ArrayList<>(pinned);
        int remain = 12 - finalFeatured.size();
        if (remain > 0) {
            int userCount = Math.min(userMatched.size(), (int) Math.ceil(remain * 0.6));
            int adminCount = Math.min(adminPicks.size(), remain - userCount);
            // If one side doesn't have enough, fill from the other
            if (userCount < Math.ceil(remain * 0.6) && adminPicks.size() > adminCount) {
                adminCount = Math.min(adminPicks.size(), remain - userCount);
            }
            if (adminCount < (remain - userCount) && userMatched.size() > userCount) {
                userCount = Math.min(userMatched.size(), remain - adminCount);
            }
            finalFeatured.addAll(userMatched.subList(0, userCount));
            finalFeatured.addAll(adminPicks.subList(0, adminCount));
        }
        model.addAttribute("featuredMusicals", finalFeatured.stream().limit(12).collect(Collectors.toList()));

        // ── 当下热剧（全站热门收藏TOP 6） ───────────────────────
        model.addAttribute("hotMusicals", getHotMusicals());

        // ── 个性化强推提示 ──────────────────────────────────────
        if (userId != null) {
            User user = userService.getById(userId);
            model.addAttribute("personalTip", buildPersonalTip(user));
        }

        // ── 数据分析 ──────────────────────────────────────────
        loadStats(model);

        return "index";
    }

    /** Load real-time statistics for the homepage dashboard */
    private void loadStats(Model model) {
        // ── 八大核心指标 ──────────────────────────────────
        model.addAttribute("statMusicals", musicalMapper.selectCount(null));
        model.addAttribute("statPerformances", performanceMapper.selectCount(null));
        model.addAttribute("statTheaters", theaterMapper.selectCount(null));
        model.addAttribute("statCities", theaterMapper.countDistinctCities());
        model.addAttribute("statUsers", userMapper.selectCount(null));
        model.addAttribute("statFavorites", favoriteMapper.selectCount(null));
        model.addAttribute("statUpcomingWeek", performanceMapper.countUpcomingWeek());
        model.addAttribute("statAvgRating", favoriteMapper.avgRating());

        // 演出场次最多的 10 部音乐剧
        model.addAttribute("topMusicals", performanceMapper.topMusicalsByPerformance(10));

        // 评分最高的 8 部音乐剧
        model.addAttribute("topRated", favoriteMapper.findTopRated(8));

        // 演出数量最多的 6 个城市
        model.addAttribute("topCities", performanceMapper.topCitiesByPerformance(6));

        // 最新评论动态
        model.addAttribute("recentComments", commentMapper.findRecentComments(6));

        // ── 图表数据 ──────────────────────────────────────
        // 月度演出趋势
        model.addAttribute("monthlyTrend", performanceMapper.countByMonth());

        // 用户性别分布
        List<Map<String, Object>> genderData = userMapper.countByGender();
        model.addAttribute("genderLabelsJson", toJsonArray(genderData.stream().map(m -> {
            String g = (String) m.get("name");
            return "男".equals(g) ? "男性" : "女".equals(g) ? "女性" : "未知";
        }).collect(Collectors.toList())));
        model.addAttribute("genderDataJson", toJsonArray(genderData.stream().map(m -> m.get("cnt")).collect(Collectors.toList())));

        // 类型分布（拆分复合类型如"悬疑/推理"）
        Map<String, Integer> typeCount = new LinkedHashMap<>();
        for (Map<String, Object> row : performanceMapper.countByType()) {
            String raw = (String) row.get("type");
            int cnt = ((Number) row.get("cnt")).intValue();
            if (raw != null) {
                for (String part : raw.split("[/,]")) {
                    String t = part.trim();
                    if (!t.isEmpty()) {
                        typeCount.merge(t, cnt, Integer::sum);
                    }
                }
            }
        }
        // 按数量排序取前 12
        List<Map.Entry<String, Integer>> sortedTypes = typeCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(12)
                .collect(Collectors.toList());
        model.addAttribute("chartTypes", sortedTypes);

        // 构建 JSON 字符串供 Chart.js 使用
        model.addAttribute("typeLabelsJson", toJsonArray(sortedTypes.stream().map(Map.Entry::getKey).collect(Collectors.toList())));
        model.addAttribute("typeDataJson", toJsonArray(sortedTypes.stream().map(Map.Entry::getValue).collect(Collectors.toList())));

        List<Map<String, Object>> monthly = performanceMapper.countByMonth();
        if (monthly.size() > 12) monthly = monthly.subList(monthly.size() - 12, monthly.size());
        model.addAttribute("monthLabelsJson", toJsonArray(monthly.stream().map(m -> m.get("month")).collect(Collectors.toList())));
        model.addAttribute("monthDataJson", toJsonArray(monthly.stream().map(m -> m.get("cnt")).collect(Collectors.toList())));

        List<Map<String, Object>> cities = performanceMapper.topCitiesByPerformance(6);
        model.addAttribute("cityLabelsJson", toJsonArray(cities.stream().map(m -> m.get("name")).collect(Collectors.toList())));
        model.addAttribute("cityDataJson", toJsonArray(cities.stream().map(m -> m.get("cnt")).collect(Collectors.toList())));
    }

    /** 简单 JSON 数组序列化 */
    private String toJsonArray(List<?> list) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Object item : list) {
            if (!first) sb.append(",");
            if (item instanceof String) {
                sb.append("\"").append(escapeJson((String) item)).append("\"");
            } else {
                sb.append(item);
            }
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }

    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // ═══════════════════════════════════════════════════════════════
    //  城市演出详情页 — 近三周该城市的全部演出
    // ═══════════════════════════════════════════════════════════════

    @GetMapping("/city/{name}")
    public String cityPerformances(@PathVariable String name,
                                   HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        }

        // 计算最近三周的日期范围
        LocalDate today = LocalDate.now();
        LocalDate threeWeeksAgo = today.minusWeeks(3);
        String startDate = threeWeeksAgo.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 00:00:00";
        String endDate = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + " 23:59:59";

        List<Performance> performances = performanceMapper.findPerformancesByCity(name, startDate, endDate);

        model.addAttribute("cityName", name);
        model.addAttribute("performances", performances);
        model.addAttribute("dateRange",
                threeWeeksAgo.format(DateTimeFormatter.ofPattern("yyyy.MM.dd")) + " — " +
                today.format(DateTimeFormatter.ofPattern("yyyy.MM.dd")));

        return "city-performances";
    }

    // ═══════════════════════════════════════════════════════════════
    //  Recommendation pipeline — guarantees TARGET_COUNT results
    //  Phases run in order, each adding to the pool until we hit 6.
    // ═══════════════════════════════════════════════════════════════

    private List<Musical> getRecommendations(Integer userId) {
        User user = userService.getById(userId);
        Set<Integer> favIds = getUserFavoritedMusicalIds(userId);
        Set<Musical> pool = new LinkedHashSet<>();

        // ── Phase 1: Item-based CF from the user's own ratings ──
        List<Map<String, Object>> typeRatings = favoriteService.getUserRatingByType(userId);
        if (typeRatings != null && !typeRatings.isEmpty()) {
            addFromCfByRatings(pool, userId, typeRatings, favIds);
        }

        // ── Phase 2: CF from user's stated type preferences ──
        if (pool.size() < TARGET_COUNT && user.get偏好() != null && !user.get偏好().trim().isEmpty()) {
            addFromPreferences(pool, userId, user.get偏好(), favIds);
        }

        // ── Phase 3: Match by type WITHOUT requiring ratings ──
        if (pool.size() < TARGET_COUNT && user.get偏好() != null && !user.get偏好().trim().isEmpty()) {
            addByTypeMatch(pool, user.get偏好(), favIds);
        }

        // ── Phase 4: Top-rated globally (popular) ──
        if (pool.size() < TARGET_COUNT) {
            addPopular(pool, favIds);
        }

        // ── Phase 5: Random fill ──
        if (pool.size() < TARGET_COUNT) {
            addRandom(pool, favIds);
        }

        return new ArrayList<>(pool).stream().limit(TARGET_COUNT).collect(Collectors.toList());
    }

    // ── Phase 1 ─────────────────────────────────────────────────

    private void addFromCfByRatings(Set<Musical> pool, Integer userId,
                                     List<Map<String, Object>> typeRatings, Set<Integer> favIds) {
        Set<String> topTypes = typeRatings.stream()
                .sorted((a, b) -> Double.compare(
                        ((Number) b.get("avg_score")).doubleValue(),
                        ((Number) a.get("avg_score")).doubleValue()))
                .limit(3)   // up to 3 top types
                .map(m -> (String) m.get("类型"))
                .collect(Collectors.toSet());

        for (String type : topTypes) {
            if (pool.size() >= TARGET_COUNT) return;
            List<Musical> items = musicalMapper.recommendByType(type, userId, TARGET_COUNT);
            for (Musical m : items) {
                if (!favIds.contains(m.getMusicalId()) && m.getMusicalId() != null) {
                    pool.add(m);
                    if (pool.size() >= TARGET_COUNT) return;
                }
            }
        }
    }

    // ── Phase 2 ─────────────────────────────────────────────────

    private void addFromPreferences(Set<Musical> pool, Integer userId,
                                     String preference, Set<Integer> favIds) {
        for (String type : splitPrefs(preference)) {
            if (pool.size() >= TARGET_COUNT) return;
            List<Musical> items = musicalMapper.recommendByTypeRelaxed(type, userId, TARGET_COUNT);
            for (Musical m : items) {
                if (!favIds.contains(m.getMusicalId()) && m.getMusicalId() != null) {
                    pool.add(m);
                    if (pool.size() >= TARGET_COUNT) return;
                }
            }
        }
    }

    // ── Phase 3 ─────────────────────────────────────────────────

    /** Match by type name only — no rating data required, just find musicals of that type */
    private void addByTypeMatch(Set<Musical> pool, String preference, Set<Integer> favIds) {
        List<Musical> all = musicalService.listAll();
        Collections.shuffle(all);
        for (Musical m : all) {
            if (pool.size() >= TARGET_COUNT) return;
            if (favIds.contains(m.getMusicalId()) || m.getMusicalId() == null) continue;
            if (m.get类型() == null) continue;
            for (String pref : splitPrefs(preference)) {
                if (m.get类型().contains(pref)) {
                    pool.add(m);
                    break;
                }
            }
        }
    }

    // ── Phase 4 ─────────────────────────────────────────────────

    private void addPopular(Set<Musical> pool, Set<Integer> favIds) {
        List<Favorite> popular = favoriteService.findPopularMusicals(20);
        for (Favorite f : popular) {
            if (pool.size() >= TARGET_COUNT) return;
            if (f.getMusicalId() != null && !favIds.contains(f.getMusicalId())) {
                Musical m = musicalService.getById(f.getMusicalId());
                if (m != null) pool.add(m);
            }
        }
    }

    // ── Phase 5 ─────────────────────────────────────────────────

    private void addRandom(Set<Musical> pool, Set<Integer> favIds) {
        List<Musical> all = musicalService.listAll();
        Collections.shuffle(all);
        for (Musical m : all) {
            if (pool.size() >= TARGET_COUNT) return;
            if (!favIds.contains(m.getMusicalId()) && m.getMusicalId() != null) {
                pool.add(m);
            }
        }
    }

    // ── Helpers ──────────────────────────────────────────────────

    private Set<String> splitPrefs(String preference) {
        Set<String> set = new LinkedHashSet<>();
        for (String p : preference.split("[,，]")) {
            String t = p.trim();
            if (!t.isEmpty()) set.add(t);
        }
        return set;
    }

    // ── Hot musicals (based on favorite count) ───────────────────
    private List<Musical> getHotMusicals() {
        List<Favorite> popular = favoriteService.findPopularMusicals(20);
        Set<Musical> result = new LinkedHashSet<>();
        for (Favorite f : popular) {
            if (f.getMusicalId() != null) {
                Musical m = musicalService.getById(f.getMusicalId());
                if (m != null) result.add(m);
                if (result.size() >= 6) break;
            }
        }
        if (result.size() < 6) {
            List<Musical> all = musicalService.listAll();
            Collections.shuffle(all);
            for (Musical m : all) {
                if (result.size() >= 6) break;
                result.add(m);
            }
        }
        return new ArrayList<>(result);
    }

    // ── Personalized tip based on user profile ──────────────────
    private String buildPersonalTip(User user) {
        StringBuilder tip = new StringBuilder();
        String gender = user.get性别();
        Integer age = user.get年龄();

        if ("女".equals(gender)) {
            tip.append("平台精选女性向、女性主义题材剧目为你优先展示");
        } else if ("男".equals(gender)) {
            tip.append("平台精选悬疑推理、历史战争题材剧目为你优先展示");
        }

        if (age != null) {
            if (age <= 25) {
                if (tip.length() > 0) tip.append("；");
                tip.append("青春校园、国风摇滚等年轻化剧目推荐中");
            } else if (age <= 35) {
                if (tip.length() > 0) tip.append("；");
                tip.append("都市情感、职场成长剧目为你挑选");
            } else if (age <= 50) {
                if (tip.length() > 0) tip.append("；");
                tip.append("经典话剧、年代剧目、家庭温情题材不容错过");
            } else {
                if (tip.length() > 0) tip.append("；");
                tip.append("经典传承、历史厚重类剧目特别推荐");
            }
        }

        if (tip.length() == 0) {
            tip.append("根据你的观剧偏好，为你精选以下剧目");
        }
        return tip.toString();
    }

    // ── Check if a featured entry matches the current user profile ──
    private boolean isMatchedToUser(FeaturedMusical fm, User user) {
        if (user == null) return false;
        String targetGender = fm.get目标性别();
        String targetAge = fm.get目标年龄段();

        boolean genderMatch = targetGender == null || targetGender.isEmpty()
                || targetGender.equals(user.get性别());
        boolean ageMatch = targetAge == null || targetAge.isEmpty()
                || (user.get年龄() != null && targetAge.equals(ageGroup(user.get年龄())));

        return genderMatch && ageMatch;
    }

    private String ageGroup(int age) {
        if (age < 18) return "18岁以下";
        if (age <= 25) return "18-25岁";
        if (age <= 35) return "26-35岁";
        if (age <= 45) return "36-45岁";
        if (age <= 60) return "46-60岁";
        return "60岁以上";
    }

    // ── Route featured item to correct category ──
    private void addToCategory(FeaturedMusical fm, List<FeaturedMusical> pinned,
                                List<FeaturedMusical> userMatched, List<FeaturedMusical> adminPicks,
                                boolean userMatch) {
        if (fm.get是否置顶() != null && fm.get是否置顶() == 1) {
            pinned.add(fm);
        } else if (userMatch) {
            userMatched.add(fm);
        } else {
            adminPicks.add(fm);
        }
    }

    private Set<Integer> getUserFavoritedMusicalIds(Integer userId) {
        return favoriteService.getUserFavorites(userId).stream()
                .map(Favorite::getMusicalId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    private List<Musical> getPopularMusicals() {
        List<Favorite> popular = favoriteService.findPopularMusicals(20);
        Set<Musical> result = new LinkedHashSet<>();
        for (Favorite f : popular) {
            if (f.getMusicalId() != null) {
                Musical m = musicalService.getById(f.getMusicalId());
                if (m != null) result.add(m);
                if (result.size() >= TARGET_COUNT) break;
            }
        }
        if (result.size() < TARGET_COUNT) {
            List<Musical> all = musicalService.listAll();
            Collections.shuffle(all);
            for (Musical m : all) {
                if (result.size() >= TARGET_COUNT) break;
                result.add(m);
            }
        }
        return new ArrayList<>(result).stream().limit(TARGET_COUNT).collect(Collectors.toList());
    }
}
