package com.musical.controller;

import com.musical.entity.FeaturedMusical;
import com.musical.entity.Musical;
import com.musical.service.FeaturedMusicalService;
import com.musical.service.MusicalService;
import com.musical.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/featured")
public class FeaturedController {

    @Autowired
    private FeaturedMusicalService featuredMusicalService;
    @Autowired
    private MusicalService musicalService;
    @Autowired
    private NotificationService notificationService;

    /** 首页强推管理页面 */
    @GetMapping
    public String list(Model model, HttpSession session) {
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role)) return "redirect:/login";

        model.addAttribute("featuredList", featuredMusicalService.listAll());
        model.addAttribute("allMusicals", musicalService.listAll());
        model.addAttribute("unreadCount", notificationService.getUnreadCount(
                (Integer) session.getAttribute("userId")));
        return "admin-featured";
    }

    /** 添加/更新置顶推荐 */
    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer featuredId,
                       @RequestParam(required = false) Integer musicalId,
                       @RequestParam(defaultValue = "0") Integer priority,
                       @RequestParam(defaultValue = "") String reason,
                       @RequestParam(defaultValue = "") String 强推类型,
                       @RequestParam(defaultValue = "0") Integer 是否置顶,
                       @RequestParam(defaultValue = "") String 目标性别,
                       @RequestParam(defaultValue = "") String 目标年龄段,
                       RedirectAttributes ra) {
        FeaturedMusical fm = new FeaturedMusical();
        if (featuredId != null) fm.setFeaturedId(featuredId);
        fm.setMusicalId(musicalId);
        fm.set优先级(priority);
        fm.set推荐原因(reason);
        fm.set强推类型(强推类型.isEmpty() ? null : 强推类型);
        fm.set是否置顶(是否置顶);
        fm.set目标性别(目标性别);
        fm.set目标年龄段(目标年龄段);

        featuredMusicalService.save(fm);
        ra.addFlashAttribute("msg", "保存成功");
        return "redirect:/admin/featured";
    }

    /** 删除置顶 */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        featuredMusicalService.delete(id);
        ra.addFlashAttribute("msg", "已删除");
        return "redirect:/admin/featured";
    }

    /** 切换启/停状态 */
    @GetMapping("/toggle/{id}")
    public String toggle(@PathVariable Integer id, RedirectAttributes ra) {
        featuredMusicalService.toggleStatus(id);
        ra.addFlashAttribute("msg", "状态已切换");
        return "redirect:/admin/featured";
    }
}
