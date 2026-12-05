package com.musical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musical.entity.*;
import com.musical.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class UserController {

    @Autowired
    private FavoriteService favoriteService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private UserService userService;
    @Autowired
    private WatchedService watchedService;

    // ========== Favorites ==========

    @GetMapping("/favorites")
    public String favorites(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Favorite> favorites = favoriteService.getUserFavorites(userId);
        model.addAttribute("favorites", favorites);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        return "favorites";
    }

    @PostMapping("/favorite/update-rating")
    public String updateRating(@RequestParam Integer favoriteId, @RequestParam BigDecimal rating,
                                RedirectAttributes ra) {
        favoriteService.updateRating(favoriteId, rating);
        ra.addFlashAttribute("msg", "评分已更新");
        return "redirect:/favorites";
    }

    @GetMapping("/favorite/remove/{id}")
    public String removeFavorite(@PathVariable Integer id, RedirectAttributes ra) {
        favoriteService.removeFavorite(id);
        ra.addFlashAttribute("msg", "已取消收藏");
        return "redirect:/favorites";
    }

    // ========== My Reviews ==========

    @GetMapping("/my-reviews")
    public String myReviews(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Comment> comments = commentService.getUserComments(userId);
        model.addAttribute("comments", comments);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        return "my-reviews";
    }

    @GetMapping("/comment/delete/{id}")
    public String deleteComment(@PathVariable Integer id, HttpSession session,
                                 RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        commentService.deleteComment(id, userId);
        ra.addFlashAttribute("msg", "评论已删除");
        return "redirect:/my-reviews";
    }

    // ========== Watched ==========

    @GetMapping("/watched")
    public String watchedList(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Watched> watched = watchedService.getUserWatched(userId);
        model.addAttribute("watchedList", watched);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        return "watched";
    }

    // ========== Profile ==========

    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        User user = userService.getById(userId);
        model.addAttribute("user", user);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        return "profile";
    }

    @PostMapping("/profile")
    public String updateProfile(@RequestParam String 邮箱, @RequestParam String 性别,
                                 @RequestParam Integer 年龄, @RequestParam String 偏好,
                                 HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        User user = userService.getById(userId);
        user.set邮箱(邮箱);
        user.set性别(性别);
        user.set年龄(年龄);
        user.set偏好(偏好);
        userService.updateProfile(user);
        ra.addFlashAttribute("msg", "资料更新成功");
        return "redirect:/profile";
    }

    // ========== Notifications ==========

    @GetMapping("/notifications")
    public String notifications(HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        List<Notification> notifications = notificationService.getUserNotifications(userId);
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(userId));
        return "notifications";
    }

    @GetMapping("/notification/read/{id}")
    public String markRead(@PathVariable Integer id) {
        notificationService.markAsRead(id);
        return "redirect:/notifications";
    }

    @PostMapping("/notification/read-all")
    public String markAllRead(HttpSession session, RedirectAttributes ra) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) return "redirect:/login";

        notificationService.markAllAsRead(userId);
        ra.addFlashAttribute("msg", "全部已读");
        return "redirect:/notifications";
    }
}
