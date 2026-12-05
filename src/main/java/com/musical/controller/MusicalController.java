package com.musical.controller;

import com.musical.entity.*;
import com.musical.mapper.PerformanceMapper;
import com.musical.mapper.TheaterMapper;
import com.musical.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Controller
public class MusicalController {

    @Autowired
    private MusicalService musicalService;
    @Autowired
    private PerformanceService performanceService;
    @Autowired
    private FavoriteService favoriteService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private WatchedService watchedService;
    @Autowired
    private CorrectionService correctionService;
    @Autowired
    private TheaterMapper theaterMapper;
    @Autowired
    private PerformanceMapper performanceMapper;

    @GetMapping("/musicals")
    public String search(@RequestParam(required = false) String keyword,
                         @RequestParam(required = false) String type,
                         @RequestParam(required = false, defaultValue = "musical") String mode,
                         HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        }

        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedType", type);
        model.addAttribute("searchMode", mode);
        model.addAttribute("types", musicalService.getAllTypes());

        switch (mode) {
            case "theater" -> searchTheaters(keyword, model);
            case "city"    -> searchCities(keyword, model, userId);
            default        -> searchMusicals(keyword, type, model, userId);
        }

        return "musical-list";
    }

    /** ── 剧目搜索（原有逻辑） ─────────────────────────── */
    private void searchMusicals(String keyword, String type, Model model, Integer userId) {
        List<Musical> musicals = musicalService.search(keyword, type);
        model.addAttribute("musicals", musicals);

        if (userId != null) {
            Map<Integer, Boolean> watchedMap = new HashMap<>();
            for (Musical m : musicals) {
                Watched w = watchedService.getByUserAndMusical(userId, m.getMusicalId());
                watchedMap.put(m.getMusicalId(), w != null && w.get是否已看() == 1);
            }
            model.addAttribute("watchedMap", watchedMap);
        }
    }

    /** ── 剧场搜索 ─────────────────────────────────────── */
    private void searchTheaters(String keyword, Model model) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Theater> theaters = theaterMapper.searchByName(keyword.trim());
            model.addAttribute("theaters", theaters);

            // 为每个剧场加载近期演出
            Map<Integer, List<Performance>> theaterPerformances = new LinkedHashMap<>();
            for (Theater t : theaters) {
                List<Performance> perfs = performanceMapper.findRecentByTheater(t.getTheaterId());
                theaterPerformances.put(t.getTheaterId(), perfs);
            }
            model.addAttribute("theaterPerformances", theaterPerformances);
        }
    }

    /** ── 城市搜索 ─────────────────────────────────────── */
    private void searchCities(String keyword, Model model, Integer userId) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            String city = keyword.trim();
            List<Theater> theaters = theaterMapper.findByCity(city);
            List<Musical> musicals = performanceMapper.findDistinctMusicalsByCity(city);
            model.addAttribute("cityTheaters", theaters);
            model.addAttribute("cityMusicals", musicals);

            if (userId != null) {
                Map<Integer, Boolean> watchedMap = new HashMap<>();
                for (Musical m : musicals) {
                    Watched w = watchedService.getByUserAndMusical(userId, m.getMusicalId());
                    watchedMap.put(m.getMusicalId(), w != null && w.get是否已看() == 1);
                }
                model.addAttribute("watchedMap", watchedMap);
            }
        }
    }

    @GetMapping("/type/{name}")
    public String byType(@PathVariable String name, HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        }

        List<Musical> musicals = musicalService.search(null, name);
        model.addAttribute("musicals", musicals);
        model.addAttribute("typeName", name);

        if (userId != null) {
            java.util.Map<Integer, Boolean> watchedMap = new java.util.HashMap<>();
            for (Musical m : musicals) {
                Watched w = watchedService.getByUserAndMusical(userId, m.getMusicalId());
                watchedMap.put(m.getMusicalId(), w != null && w.get是否已看() == 1);
            }
            model.addAttribute("watchedMap", watchedMap);
        }
        return "type-musicals";
    }

    @GetMapping("/musical/{id}")
    public String detail(@PathVariable Integer id, HttpSession session, Model model) {
        Musical musical = musicalService.getById(id);
        if (musical == null) return "redirect:/musicals";

        List<Performance> performances = performanceService.getUpcomingByMusicalId(id);
        List<Comment> comments = commentService.getCommentsByMusicalId(id);

        model.addAttribute("musical", musical);
        model.addAttribute("performances", performances);
        model.addAttribute("comments", comments);
        model.addAttribute("allTypes", musicalService.getAllTypes());

        Integer userId = (Integer) session.getAttribute("userId");
        if (userId != null) {
            Favorite fav = favoriteService.getUserFavoriteForMusical(userId, id);
            model.addAttribute("favorite", fav);
            model.addAttribute("isFavorited", fav != null);
            Watched watched = watchedService.getByUserAndMusical(userId, id);
            model.addAttribute("watched", watched);
            model.addAttribute("isWatched", watched != null && watched.get是否已看() == 1);
            model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        }

        return "musical-detail";
    }

    @PostMapping("/favorite/toggle")
    public String toggleFavorite(@RequestParam Integer musicalId, HttpSession session,
                                  RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        boolean result = favoriteService.toggleFavorite(userId, musicalId);
        ra.addFlashAttribute("msg", result ? "操作成功" : "操作失败");
        return "redirect:/musical/" + musicalId;
    }

    @PostMapping("/favorite/rate")
    public String rate(@RequestParam Integer musicalId, @RequestParam BigDecimal rating,
                        HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        favoriteService.rateMusical(userId, musicalId, rating);
        ra.addFlashAttribute("msg", "评分成功");
        return "redirect:/musical/" + musicalId;
    }

    @PostMapping("/comment/add")
    public String addComment(@RequestParam Integer musicalId, @RequestParam String 内容,
                              HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setMusicalId(musicalId);
        comment.set内容(内容);
        commentService.addComment(comment);
        ra.addFlashAttribute("msg", "评论发表成功");
        return "redirect:/musical/" + musicalId;
    }

    @PostMapping("/watched/toggle")
    public String toggleWatched(@RequestParam Integer musicalId, HttpSession session,
                                 RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";
        watchedService.toggleWatched(userId, musicalId);
        ra.addFlashAttribute("msg", "已更新观看状态");
        return "redirect:/musical/" + musicalId;
    }

    @PostMapping("/watched/thought")
    public String saveThought(@RequestParam Integer musicalId, @RequestParam String 感想,
                               HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";
        watchedService.saveThought(userId, musicalId, 感想);
        ra.addFlashAttribute("msg", "感想已保存");
        return "redirect:/musical/" + musicalId;
    }

    @PostMapping("/correction/submit")
    public String submitCorrection(@RequestParam Integer musicalId,
                                   @RequestParam String 修改类型,
                                   @RequestParam String 原始内容,
                                   @RequestParam String 修改后内容,
                                   HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        Correction c = new Correction();
        c.setUserId(userId);
        c.setMusicalId(musicalId);
        c.set修改类型(修改类型);
        c.set原始内容(原始内容);
        c.set修改后内容(修改后内容);
        c.set创建时间(LocalDateTime.now());
        correctionService.submit(c);
        ra.addFlashAttribute("msg", "修改建议已提交，管理员审核后将更新内容。");
        return "redirect:/musical/" + musicalId;
    }
}
