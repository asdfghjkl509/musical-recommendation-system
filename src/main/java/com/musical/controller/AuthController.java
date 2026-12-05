package com.musical.controller;

import com.musical.entity.User;
import com.musical.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String 用户名, @RequestParam String 密码,
                        HttpSession session, Model model, RedirectAttributes ra) {
        User user = userService.login(用户名, 密码);
        if (user == null) {
            model.addAttribute("error", "用户名或密码错误");
            return "login";
        }
        // Check if user is locked
        if (user.get是否锁定() != null && user.get是否锁定() == 1) {
            model.addAttribute("error", "该账号已被锁定，请联系管理员");
            return "login";
        }
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("用户名", user.get用户名());
        session.setAttribute("role", user.get角色() != null ? user.get角色() : "user");

        // Check if user has preferences set; if not, guide to preference selection
        // Admin users skip this step
        boolean isAdmin = "admin".equals(user.get角色());
        if (!isAdmin && (user.get偏好() == null || user.get偏好().trim().isEmpty())) {
            return "redirect:/preferences";
        }
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String 用户名, @RequestParam String 密码,
                           @RequestParam String 邮箱, Model model) {
        if (userService.findByUsername(用户名) != null) {
            model.addAttribute("error", "用户名已存在");
            return "register";
        }
        if (userService.findByEmail(邮箱) != null) {
            model.addAttribute("error", "邮箱已被注册");
            return "register";
        }
        User user = new User();
        user.set用户名(用户名);
        user.set密码(密码);
        user.set邮箱(邮箱);
        user.set性别("未知");
        userService.register(user);
        model.addAttribute("msg", "注册成功，请登录");
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    @GetMapping("/change-password")
    public String changePasswordPage() {
        return "change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(@RequestParam String oldPassword,
                                  @RequestParam String newPassword,
                                  HttpSession session, Model model) {
        Integer userId = (Integer) session.getAttribute("userId");
        if (userService.changePassword(userId, oldPassword, newPassword)) {
            model.addAttribute("msg", "密码修改成功");
        } else {
            model.addAttribute("error", "旧密码错误");
        }
        return "change-password";
    }
}
