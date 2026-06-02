package com.example.attendance.controller;

import com.example.attendance.entity.User;
import com.example.attendance.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMsg", "用户名或密码错误");
        }
        if (logout != null) {
            model.addAttribute("successMsg", "已成功退出");
        }
        model.addAttribute("title", "考勤管理系统 - 登录");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("title", "考勤管理系统 - 注册");
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute User user,
                           BindingResult result,
                           @RequestParam String confirmPassword,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "register";
        }

        // 阻止注册管理员账号
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            redirectAttributes.addFlashAttribute("errorMsg", "管理员账号不开放注册");
            return "redirect:/register";
        }

        // 校验角色合法性
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("STUDENT");
        }
        if (!"STUDENT".equals(user.getRole()) && !"TEACHER".equals(user.getRole())) {
            redirectAttributes.addFlashAttribute("errorMsg", "无效的注册身份");
            return "redirect:/register";
        }

        if (!user.getPassword().equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMsg", "两次密码输入不一致");
            return "redirect:/register";
        }
        if (userService.existsByUsername(user.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMsg", "用户名已存在");
            return "redirect:/register";
        }
        user.setStatus(1);
        userService.create(user);
        redirectAttributes.addFlashAttribute("successMsg", "注册成功，请登录");
        return "redirect:/login";
    }
}
