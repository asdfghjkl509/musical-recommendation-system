package com.musical.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.musical.entity.*;
import com.musical.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.*;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    @Autowired
    private UserService userService;
    @Autowired
    private FavoriteService favoriteService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private WatchedService watchedService;
    @Autowired
    private NotificationService notificationService;
    @Autowired
    private DeepSeekService deepSeekService;

    /** 用户列表页（分页） */
    @GetMapping
    public String listUsers(@RequestParam(required = false) String keyword,
                            @RequestParam(required = false, defaultValue = "1") Integer page,
                            HttpSession session, Model model) {
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role)) return "redirect:/login";

        List<User> allUsers;
        if (keyword != null && !keyword.trim().isEmpty()) {
            allUsers = userService.searchUsers(keyword.trim());
        } else {
            allUsers = userService.listAll();
        }

        // Simple pagination
        int pageSize = 15;
        int total = allUsers.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) total / pageSize));
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;
        int start = (page - 1) * pageSize;
        int end = Math.min(start + pageSize, total);
        List<User> pageUsers = allUsers.subList(start, end);

        model.addAttribute("users", pageUsers);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalUsers", total);
        model.addAttribute("keyword", keyword);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(
                (Integer) session.getAttribute("userId")));
        return "admin-users";
    }

    /** 获取单用户详情 */
    @GetMapping("/detail/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> userDetail(@PathVariable Integer id,
                                                           HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role)) {
            result.put("success", false);
            return ResponseEntity.ok(result);
        }

        User user = userService.getById(id);
        if (user == null) {
            result.put("success", false);
            return ResponseEntity.ok(result);
        }

        List<Favorite> favorites = favoriteService.getUserFavorites(id);
        List<Comment> comments = commentService.getUserComments(id);
        List<Watched> watched = watchedService.getUserWatched(id);

        result.put("success", true);
        result.put("user", user);
        result.put("favorites", favorites);
        result.put("comments", comments);
        result.put("watched", watched);
        return ResponseEntity.ok(result);
    }

    /** 删除违规评论 */
    @PostMapping("/delete-comment/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteComment(@PathVariable Integer id,
                                                              HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role)) {
            result.put("success", false);
            result.put("error", "无权限");
            return ResponseEntity.ok(result);
        }

        boolean ok = commentService.adminDeleteComment(id);
        result.put("success", ok);
        return ResponseEntity.ok(result);
    }

    /** 锁定/解锁用户 */
    @PostMapping("/toggle-lock/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleLock(@PathVariable Integer id,
                                                           HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        String role = (String) session.getAttribute("role");
        if (!"admin".equals(role)) {
            result.put("success", false);
            result.put("error", "无权限");
            return ResponseEntity.ok(result);
        }

        User user = userService.getById(id);
        if (user == null) {
            result.put("success", false);
            return ResponseEntity.ok(result);
        }

        boolean lock = (user.get是否锁定() == null || user.get是否锁定() == 0);
        userService.lockUser(id, lock);
        result.put("success", true);
        result.put("locked", lock);
        return ResponseEntity.ok(result);
    }
}
