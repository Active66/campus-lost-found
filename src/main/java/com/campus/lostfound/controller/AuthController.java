package com.campus.lostfound.controller;

import com.campus.lostfound.dto.LoginForm;
import com.campus.lostfound.dto.RegisterForm;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.service.AppUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;
import java.util.Optional;

/** 登录 / 注册 / 退出 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AppUserService userService;
    private final AuthContext authContext;
    private final MessageSource messageSource;

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String next,
                            Model model, HttpServletRequest request) {
        if (authContext.currentUser(request) != null) {
            return "redirect:/items";
        }
        model.addAttribute("loginForm", LoginForm.builder().next(next).build());
        model.addAttribute("activeNav", "login");
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute LoginForm form,
                        BindingResult bindingResult,
                        Model model,
                        HttpServletRequest request,
                        RedirectAttributes redirectAttributes) {
        model.addAttribute("activeNav", "login");
        if (bindingResult.hasErrors()) {
            return "auth/login";
        }
        Optional<AppUser> found = userService.findByUsername(form.getUsername().trim());
        if (found.isEmpty() || !userService.checkPassword(found.get(), form.getPassword())) {
            model.addAttribute("loginError", message("auth.error.badCredentials"));
            return "auth/login";
        }
        authContext.login(request, found.get());
        flash(redirectAttributes, "flash.loginSuccess", found.get().getDisplayNameOrUsername());
        return "redirect:" + safeNext(form.getNext());
    }

    @GetMapping("/register")
    public String registerForm(Model model, HttpServletRequest request) {
        if (authContext.currentUser(request) != null) {
            return "redirect:/items";
        }
        model.addAttribute("registerForm", new RegisterForm());
        model.addAttribute("activeNav", "register");
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterForm form,
                           BindingResult bindingResult,
                           Model model,
                           HttpServletRequest request,
                           RedirectAttributes redirectAttributes) {
        model.addAttribute("activeNav", "register");
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            AppUser user = userService.register(form.getUsername(), form.getPassword(), form.getDisplayName());
            authContext.login(request, user);
            flash(redirectAttributes, "flash.registered", user.getDisplayNameOrUsername());
            return "redirect:/items";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registerError", message("auth.error.usernameTaken"));
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, RedirectAttributes redirectAttributes) {
        authContext.logout(request);
        flash(redirectAttributes, "flash.loggedOut");
        return "redirect:/items";
    }

    /** 防止 open redirect：只接受站内绝对路径 */
    private String safeNext(String next) {
        if (next != null && next.startsWith("/") && !next.startsWith("//") && !next.contains("\\")) {
            return next;
        }
        return "/items";
    }

    private void flash(RedirectAttributes attributes, String key, Object... args) {
        attributes.addFlashAttribute("flashMessage", message(key, args));
    }

    private String message(String key, Object... args) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, args, locale);
    }
}
