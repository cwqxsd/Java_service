package com.fooddelivery.controller;

import com.fooddelivery.model.User;
import com.fooddelivery.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    // ========== 登录页面 ==========

    @GetMapping("/login")
    public String loginPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return "redirect:/food";
        }
        return "login";
    }

    // ========== 处理登录 ==========

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        User user = authService.login(username, password);
        if (user != null) {
            session.setAttribute("user", user);
            redirectAttributes.addFlashAttribute("msg", "登录成功！欢迎回来，" + username);
            return "redirect:/food";
        } else {
            redirectAttributes.addFlashAttribute("error", "用户名或密码错误！");
            return "redirect:/login";
        }
    }

    // ========== 注册页面 ==========

    @GetMapping("/register")
    public String registerPage(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return "redirect:/food";
        }
        return "register";
    }

    // ========== 处理注册 ==========

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String confirmPassword,
                           @RequestParam String phone,
                           @RequestParam String address,
                           RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "两次密码输入不一致！");
            return "redirect:/register";
        }

        boolean success = authService.register(username, password, phone, address);
        if (success) {
            redirectAttributes.addFlashAttribute("msg", "注册成功！请登录");
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("error", "用户名已存在或密码太短（至少6位）！");
            return "redirect:/register";
        }
    }

    // ========== 退出登录 ==========

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("msg", "您已退出登录");
        return "redirect:/login";
    }
}