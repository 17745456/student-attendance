package com.example.attendance.controller;

import com.example.attendance.entity.User;
import com.example.attendance.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/user/list")
    public String userList(@RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) String role,
                           @RequestParam(defaultValue = "createTime") String sortField,
                           @RequestParam(defaultValue = "desc") String sortDirection,
                           Model model) {

        Sort sort = sortDirection.equalsIgnoreCase("asc")
                ? Sort.by(sortField).ascending()
                : Sort.by(sortField).descending();
        Pageable pageable = PageRequest.of(page - 1, size, sort);

        Integer status = null; // Admin list shows all users by default
        Page<User> userPage = userService.search(keyword, role, status, pageable);

        model.addAttribute("users", userPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", userPage.getTotalPages());
        model.addAttribute("totalElements", userPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        model.addAttribute("sortField", sortField);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("title", "用户管理");
        return "admin/user-list";
    }

    @GetMapping("/user/add")
    public String userAddPage(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("title", "添加用户");
        return "admin/user-form";
    }

    @GetMapping("/user/edit/{id}")
    public String userEditPage(@PathVariable Long id, Model model) {
        User user = userService.findById(id);
        if (user == null) {
            return "redirect:/admin/user/list";
        }
        model.addAttribute("user", user);
        model.addAttribute("title", "编辑用户");
        return "admin/user-form";
    }

    @PostMapping("/user/save")
    public String userSave(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        if (user.getId() != null) {
            userService.update(user);
            redirectAttributes.addFlashAttribute("successMsg", "用户更新成功");
        } else {
            userService.create(user);
            redirectAttributes.addFlashAttribute("successMsg", "用户创建成功");
        }
        return "redirect:/admin/user/list";
    }

    @GetMapping("/user/delete/{id}")
    public String userDelete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteById(id);
        redirectAttributes.addFlashAttribute("successMsg", "用户删除成功");
        return "redirect:/admin/user/list";
    }
}
