package com.campus.lostfound.config;

import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.security.AuthContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** 所有页面都能拿到当前登录用户，供顶栏与操作权限判断使用 */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAdvice {

    private final AuthContext authContext;

    @ModelAttribute
    public void exposeCurrentUser(Model model, HttpServletRequest request) {
        AppUser user = authContext.currentUser(request);
        model.addAttribute("currentUser", user);
        model.addAttribute("isAdmin", user != null && user.isAdmin());
        model.addAttribute("lang", LocaleContextHolder.getLocale().toLanguageTag());
    }
}
