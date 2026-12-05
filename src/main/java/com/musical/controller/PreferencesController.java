package com.musical.controller;

import com.musical.entity.User;
import com.musical.mapper.MusicalMapper;
import com.musical.service.NotificationService;
import com.musical.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class PreferencesController {

    @Autowired
    private MusicalMapper musicalMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private NotificationService notificationService;

    @GetMapping("/preferences")
    public String preferencesPage(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<String> allTypes = musicalMapper.findAllTypes();
        // Clean types: some might be compound like "悬疑/推理", split and deduplicate
        java.util.Set<String> cleanTypes = new java.util.LinkedHashSet<>();
        for (String t : allTypes) {
            if (t.contains("/")) {
                for (String part : t.split("/")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) cleanTypes.add(trimmed);
                }
            } else {
                cleanTypes.add(t.trim());
            }
        }

        model.addAttribute("types", cleanTypes);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        return "preferences";
    }

    @PostMapping("/preferences")
    public String savePreferences(@RequestParam(required = false) List<String> types,
                                   HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        String preference = (types != null && !types.isEmpty())
                ? String.join(",", types)
                : "";

        User user = userService.getById(userId);
        user.set偏好(preference);
        userService.updateProfile(user);

        ra.addFlashAttribute("msg", "偏好已保存，开始探索吧！");
        return "redirect:/";
    }

    @GetMapping("/preferences/skip")
    public String skipPreferences(HttpSession session) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        // Set empty preference to avoid re-prompting
        User user = userService.getById(userId);
        if (user.get偏好() == null || user.get偏好().trim().isEmpty()) {
            user.set偏好("");  // empty string = skipped, won't re-prompt
            userService.updateProfile(user);
        }
        return "redirect:/";
    }
}
