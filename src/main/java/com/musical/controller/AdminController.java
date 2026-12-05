package com.musical.controller;

import com.musical.entity.*;
import com.musical.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private MusicalService musicalService;
    @Autowired
    private PerformanceService performanceService;
    @Autowired
    private TheaterService theaterService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private CorrectionService correctionService;
    @Autowired
    private CrawlerService crawlerService;

    // ========== Musicals CRUD ==========

    @GetMapping("/musicals")
    public String listMusicals(Model model) {
        model.addAttribute("musicals", musicalService.listAll());
        return "admin-musicals";
    }

    @GetMapping("/musicals/add")
    public String addMusicalForm(Model model) {
        model.addAttribute("musical", new Musical());
        return "admin-musical-form";
    }

    @GetMapping("/musicals/edit/{id}")
    public String editMusicalForm(@PathVariable Integer id, Model model) {
        Musical musical = musicalService.getById(id);
        if (musical == null) return "redirect:/admin/musicals";
        model.addAttribute("musical", musical);
        return "admin-musical-form";
    }

    @PostMapping("/musicals/save")
    public String saveMusical(@ModelAttribute Musical musical, RedirectAttributes ra) {
        musicalService.save(musical);
        ra.addFlashAttribute("msg", "保存成功");
        return "redirect:/admin/musicals";
    }

    @GetMapping("/musicals/delete/{id}")
    public String deleteMusical(@PathVariable Integer id, RedirectAttributes ra) {
        musicalService.delete(id);
        ra.addFlashAttribute("msg", "删除成功");
        return "redirect:/admin/musicals";
    }

    // ========== Performances Management ==========

    @GetMapping("/performances")
    public String listPerformances(Model model) {
        List<Performance> performances = performanceService.listAll();
        for (Performance p : performances) {
            Musical m = musicalService.getById(p.getMusicalId());
            Theater t = theaterService.getById(p.getTheaterId());
            if (m != null) p.set音乐剧名(m.get音乐剧());
            if (t != null) { p.set剧场(t.get剧场()); p.set城市(t.get城市()); }
        }
        model.addAttribute("performances", performances);
        return "admin-performances";
    }

    @GetMapping("/performances/add")
    public String addPerformanceForm(Model model) {
        model.addAttribute("performance", new Performance());
        model.addAttribute("musicals", musicalService.listAll());
        model.addAttribute("theaters", theaterService.listAll());
        return "admin-performance-form";
    }

    @GetMapping("/performances/edit/{id}")
    public String editPerformanceForm(@PathVariable Integer id, Model model) {
        Performance performance = performanceService.getById(id);
        if (performance == null) return "redirect:/admin/performances";
        model.addAttribute("performance", performance);
        model.addAttribute("musicals", musicalService.listAll());
        model.addAttribute("theaters", theaterService.listAll());
        return "admin-performance-form";
    }

    @PostMapping("/performances/save")
    public String savePerformance(@RequestParam(required = false) Integer performanceId,
                                   @RequestParam String timeStr,
                                   @RequestParam String 卡司信息,
                                   @RequestParam Integer theaterId,
                                   @RequestParam Integer musicalId,
                                   RedirectAttributes ra) {
        Performance p = new Performance();
        if (performanceId != null) p.setPerformanceId(performanceId);
        p.set时间(LocalDateTime.parse(timeStr, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        p.set卡司信息(卡司信息);
        p.setTheaterId(theaterId);
        p.setMusicalId(musicalId);

        boolean isNew = (performanceId == null);
        performanceService.save(p);
        if (isNew) notificationService.createPerformanceNotification(p);

        ra.addFlashAttribute("msg", "保存成功");
        return "redirect:/admin/performances";
    }

    @GetMapping("/performances/delete/{id}")
    public String deletePerformance(@PathVariable Integer id, RedirectAttributes ra) {
        performanceService.delete(id);
        ra.addFlashAttribute("msg", "删除成功");
        return "redirect:/admin/performances";
    }

    // ========== 演出同步 ==========

    @GetMapping("/sync")
    public String syncTrigger(RedirectAttributes ra) {
        // Start from the latest date in DB, or 14 days ago if DB is empty
        LocalDateTime latest = performanceService.getLatestDate();
        LocalDate start = (latest != null) ? latest.toLocalDate() : LocalDate.now().minusDays(14);
        LocalDate end = LocalDate.now();
        if (!start.isBefore(end)) start = end.minusDays(1);

        crawlerService.crawlDateRange(start, end);
        ra.addFlashAttribute("msg", "同步完成，共 " + crawlerService.pendingCount() + " 条待审核");
        return "redirect:/admin/sync/review";
    }

    @GetMapping("/sync/review")
    public String syncReview(Model model) {
        List<Map<String, Object>> shows = crawlerService.getPendingShows();
        List<Musical> allMusicals = musicalService.listAll();

        // Auto-match each show against existing musicals
        for (Map<String, Object> row : shows) {
            String name = (String) row.get("musicalName");
            Integer matchedId = null;
            String matchedName = null;
            if (name != null) {
                String nameTrimmed = name.trim();
                for (Musical m : allMusicals) {
                    String dbName = m.get音乐剧() != null ? m.get音乐剧().trim() : "";
                    if (dbName.equals(nameTrimmed)
                            || dbName.contains(nameTrimmed)
                            || nameTrimmed.contains(dbName)
                            || dbName.replaceAll("\\s+", "").equals(nameTrimmed.replaceAll("\\s+", ""))) {
                        matchedId = m.getMusicalId();
                        matchedName = m.get音乐剧();
                        break;
                    }
                }
            }
            row.put("matchedId", matchedId);
            row.put("matchedName", matchedName);
            row.put("isNew", matchedId == null);
        }

        model.addAttribute("shows", shows);
        model.addAttribute("allMusicals", allMusicals);
        return "admin-sync-review";
    }

    @PostMapping("/sync/approve")
    public String syncApprove(@RequestParam(required = false) List<Integer> approveIdx,
                               HttpServletRequest request, RedirectAttributes ra) {
        List<Map<String, Object>> all = crawlerService.getPendingShows();
        int inserted = 0, newMusicals = 0;

        if (approveIdx == null || approveIdx.isEmpty()) {
            ra.addFlashAttribute("error", "未选择任何条目");
            return "redirect:/admin/sync/review";
        }

        for (Integer idx : approveIdx) {
            if (idx < 0 || idx >= all.size()) continue;
            Map<String, Object> row = all.get(idx);

            String musicalName = (String) row.get("musicalName");
            Integer musicalId = (Integer) row.get("matchedId");

            // New musical: create with admin-provided description
            if (musicalId == null) {
                try {
                    Musical m = new Musical();
                    m.set音乐剧(musicalName);
                    String desc = request.getParameter("newDesc[" + idx + "]");
                    String type = request.getParameter("newType[" + idx + "]");
                    m.set类型(type != null ? type : "");
                    m.set简介(desc != null ? desc : "");
                    musicalService.save(m);
                    musicalId = m.getMusicalId();
                    newMusicals++;
                } catch (Exception e) {
                    // Duplicate musical name — try to find it
                    for (Musical existing : musicalService.listAll()) {
                        if (existing.get音乐剧().equals(musicalName)) {
                            musicalId = existing.getMusicalId();
                            break;
                        }
                    }
                    if (musicalId == null) continue;
                }
            }

            if (musicalId == null) continue;

            // Resolve theater
            String theatreName = (String) row.get("theatreName");
            String city = (String) row.get("city");
            Theater theater = theaterService.findOrCreate(theatreName, city);

            // Parse time
            String date = (String) row.get("date");
            String time = (String) row.get("time");
            LocalDateTime dt = LocalDateTime.parse(date + "T" + (time != null && !time.isEmpty() ? time : "19:30") + ":00");

            Performance p = new Performance();
            p.set时间(dt);
            p.set卡司信息((String) row.get("castStr"));
            p.setTheaterId(theater.getTheaterId());
            p.setMusicalId(musicalId);
            try {
                performanceService.save(p);
                try { notificationService.createPerformanceNotification(p); } catch (Exception ignored) {}
                inserted++;
            } catch (Exception e) {
                // Duplicate or constraint violation — skip silently
            }
        }

        crawlerService.clearPending();
        ra.addFlashAttribute("msg", String.format("已导入 %d 条演出，新增 %d 部音乐剧", inserted, newMusicals));
        return "redirect:/admin/performances";
    }

    @GetMapping("/sync/clear")
    public String syncClear(RedirectAttributes ra) {
        crawlerService.clearPending();
        ra.addFlashAttribute("msg", "已清空待审核列表");
        return "redirect:/admin/performances";
    }

    // ═════════════════════════════════════════════════════
    //  修改建议审核
    // ═════════════════════════════════════════════════════

    @GetMapping("/corrections")
    public String corrections(Model model) {
        model.addAttribute("corrections", correctionService.findAllWithDetails());
        return "admin-corrections";
    }

    @PostMapping("/corrections/approve")
    public String approveCorrection(@RequestParam Integer id, RedirectAttributes ra) {
        Correction c = correctionService.getById(id);
        if (c == null) {
            ra.addFlashAttribute("msg", "记录不存在");
            return "redirect:/admin/corrections";
        }

        Musical musical = musicalService.getById(c.getMusicalId());
        if (musical == null) {
            ra.addFlashAttribute("msg", "关联音乐剧不存在");
            return "redirect:/admin/corrections";
        }

        // 根据修改类型更新音乐剧字段
        switch (c.get修改类型()) {
            case "简介":
                musical.set简介(c.get修改后内容());
                break;
            case "类型":
                musical.set类型(c.get修改后内容());
                break;
            case "演出信息":
                // 演出信息修改暂不自动应用，需人工处理
                break;
        }
        musicalService.save(musical);

        c.set状态("已通过");
        correctionService.update(c);

        // 通知用户
        com.musical.entity.Notification notif = new com.musical.entity.Notification();
        notif.setUserId(c.getUserId());
        notif.setMusicalId(c.getMusicalId());
        notif.set内容("您对《" + musical.get音乐剧() + "》的" + c.get修改类型() + "修改建议已通过审核。");
        notif.set是否已读(0);
        notificationService.send(notif);

        ra.addFlashAttribute("msg", "已通过并更新内容");
        return "redirect:/admin/corrections";
    }

    @PostMapping("/corrections/reject")
    public String rejectCorrection(@RequestParam Integer id,
                                   @RequestParam String 管理员备注,
                                   RedirectAttributes ra) {
        Correction c = correctionService.getById(id);
        if (c == null) {
            ra.addFlashAttribute("msg", "记录不存在");
            return "redirect:/admin/corrections";
        }

        c.set状态("已驳回");
        c.set管理员备注(管理员备注);
        correctionService.update(c);

        Musical musical = musicalService.getById(c.getMusicalId());

        // 通知用户被驳回
        com.musical.entity.Notification notif = new com.musical.entity.Notification();
        notif.setUserId(c.getUserId());
        notif.setMusicalId(c.getMusicalId());
        notif.set内容("您对《" + (musical != null ? musical.get音乐剧() : "") + "》的" +
                     c.get修改类型() + "修改建议已被驳回。原因：" + 管理员备注);
        notif.set是否已读(0);
        notificationService.send(notif);

        ra.addFlashAttribute("msg", "已驳回修改建议");
        return "redirect:/admin/corrections";
    }
}
