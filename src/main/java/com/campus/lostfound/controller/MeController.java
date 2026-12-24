package com.campus.lostfound.controller;

import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.service.LostFoundItemService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Comparator;
import java.util.List;

/** 个人中心：我的信息与发布统计 */
@Controller
@RequiredArgsConstructor
public class MeController {

    private final AuthContext authContext;
    private final LostFoundItemService itemService;

    @GetMapping("/me")
    public String me(HttpServletRequest request, Model model) {
        AppUser user = authContext.currentUser(request);
        List<LostFoundItem> myItems = itemService.findAll().stream()
                .filter(item -> item.getPostedBy() != null
                        && item.getPostedBy().getId().equals(user.getId()))
                .sorted(Comparator.comparing(LostFoundItem::getFoundDate).reversed())
                .toList();

        model.addAttribute("myItems", myItems);
        model.addAttribute("activeNav", "me");
        return "me";
    }
}
