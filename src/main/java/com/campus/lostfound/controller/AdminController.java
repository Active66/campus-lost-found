package com.campus.lostfound.controller;

import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.service.AppUserService;
import com.campus.lostfound.service.LostFoundItemService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 管理员后台：用户角色与全站信息管理 */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AppUserService userService;
    private final LostFoundItemService itemService;
    private final AuthContext authContext;
    private final MessageSource messageSource;

    @GetMapping
    public String dashboard(Model model) {
        List<AppUser> users = userService.listAll();
        model.addAttribute("stats", Map.of(
                "users", users.size(),
                "items", itemService.count()));
        model.addAttribute("users", users);
        model.addAttribute("activeNav", "admin");
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.listAll());
        model.addAttribute("activeNav", "admin");
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String toggleRole(@PathVariable Long id, HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        AppUser current = authContext.currentUser(request);
        if (current.getId().equals(id)) {
            flash(redirectAttributes, "flash.cannotDemoteSelf");
            return "redirect:/admin/users";
        }
        userService.toggleRole(id);
        flash(redirectAttributes, "flash.role.updated");
        return "redirect:/admin/users";
    }

    @GetMapping("/items")
    public String items(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<LostFoundItem> result = itemService.search(null, null, null,
                PageRequest.of(Math.max(page, 0), 50, Sort.by("foundDate").descending()));
        model.addAttribute("page", result);
        model.addAttribute("activeNav", "admin");
        return "admin/items";
    }

    @PostMapping("/items/{id}/delete")
    public String deleteItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        itemService.delete(id);
        flash(redirectAttributes, "flash.deleted");
        return "redirect:/admin/items";
    }

    private void flash(RedirectAttributes attributes, String key) {
        attributes.addFlashAttribute("flashMessage", message(key));
    }

    private String message(String key) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, null, locale);
    }
}
