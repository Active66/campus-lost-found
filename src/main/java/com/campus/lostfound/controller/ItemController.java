package com.campus.lostfound.controller;

import com.campus.lostfound.dto.ItemForm;
import com.campus.lostfound.entity.AppUser;
import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import com.campus.lostfound.entity.LostFoundItem;
import com.campus.lostfound.security.AuthContext;
import com.campus.lostfound.service.LostFoundItemService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;
import java.util.Map;

/**
 * 失物招领信息控制器：列表 / 新增 / 编辑 / 删除 / 详情 / 条件检索 / 分页。
 */
@Controller
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {

    private final LostFoundItemService service;
    private final MessageSource messageSource;
    private final AuthContext authContext;

    /** 每个方法都注入枚举选项与当前语言，供下拉框和页头使用 */
    @ModelAttribute
    public void commonAttributes(Model model) {
        model.addAttribute("categories", ItemCategory.values());
        model.addAttribute("statuses", ItemStatus.values());
        model.addAttribute("lang", LocaleContextHolder.getLocale().toLanguageTag());
        model.addAttribute("activeNav", "list");
    }

    /**
     * 列表页：Pageable 分页 + 关键字/类别/状态动态筛选。
     */
    @GetMapping
    public String list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ItemCategory category,
            @RequestParam(required = false) ItemStatus status,
            Model model) {

        int safePage = Math.max(page, 0);
        int safeSize = size <= 0 ? 10 : Math.min(size, 50);
        Sort sort = Sort.by("foundDate").descending().and(Sort.by("id").descending());
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);

        Page<LostFoundItem> result = service.search(keyword, category, status, pageable);

        // 概览卡：全库各状态数量（不受当前筛选条件影响），单条 GROUP BY 聚合一次取回
        Map<ItemStatus, Long> counts = service.countByStatus();
        model.addAttribute("stats", Map.of(
                "total", counts.values().stream().mapToLong(Long::longValue).sum(),
                "lost", counts.getOrDefault(ItemStatus.LOST, 0L),
                "found", counts.getOrDefault(ItemStatus.FOUND, 0L),
                "claimed", counts.getOrDefault(ItemStatus.CLAIMED, 0L)
        ));

        model.addAttribute("page", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("category", category);
        model.addAttribute("status", status);
        model.addAttribute("size", safeSize);
        return "items/list";
    }

    /** 新增表单 */
    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("itemForm", new ItemForm());
        model.addAttribute("editing", false);
        model.addAttribute("formAction", "/items");
        return "items/form";
    }

    /** 新增提交 */
    @PostMapping
    public String create(@Valid @ModelAttribute ItemForm itemForm,
                         BindingResult bindingResult,
                         Model model,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        model.addAttribute("itemForm", itemForm);
        model.addAttribute("editing", false);
        model.addAttribute("formAction", "/items");
        if (bindingResult.hasErrors()) {
            return "items/form";
        }
        service.create(itemForm, authContext.currentUser(request));
        flash(redirectAttributes, "flash.created");
        return "redirect:/items";
    }

    /** 详情 */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model, HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        LostFoundItem item = service.findById(id).orElse(null);
        if (item == null) {
            flash(redirectAttributes, "flash.notfound");
            return "redirect:/items";
        }
        AppUser viewer = authContext.currentUser(request);
        boolean owner = viewer != null && item.getPostedBy() != null
                && item.getPostedBy().getId().equals(viewer.getId());
        model.addAttribute("item", item);
        model.addAttribute("isOwner", owner);
        model.addAttribute("canManage", owner || authContext.isAdmin(request));
        return "items/detail";
    }

    /** 编辑表单（数据回显） */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, HttpServletRequest request,
                           RedirectAttributes redirectAttributes) {
        LostFoundItem item = service.findById(id).orElse(null);
        if (item == null) {
            flash(redirectAttributes, "flash.notfound");
            return "redirect:/items";
        }
        if (!canManage(item, request)) {
            flash(redirectAttributes, "flash.notOwner");
            return "redirect:/items";
        }
        model.addAttribute("itemForm", service.toForm(item));
        model.addAttribute("editing", true);
        model.addAttribute("formAction", "/items/" + id + "/edit");
        return "items/form";
    }

    /** 编辑提交 */
    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute ItemForm itemForm,
                         BindingResult bindingResult,
                         Model model,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        model.addAttribute("itemForm", itemForm);
        model.addAttribute("editing", true);
        model.addAttribute("formAction", "/items/" + id + "/edit");
        if (bindingResult.hasErrors()) {
            return "items/form";
        }
        LostFoundItem existing = service.findById(id).orElse(null);
        if (existing == null) {
            flash(redirectAttributes, "flash.notfound");
            return "redirect:/items";
        }
        if (!canManage(existing, request)) {
            flash(redirectAttributes, "flash.notOwner");
            return "redirect:/items";
        }
        try {
            service.update(id, itemForm);
        } catch (IllegalArgumentException e) {
            flash(redirectAttributes, "flash.notfound");
            return "redirect:/items";
        }
        flash(redirectAttributes, "flash.updated");
        return "redirect:/items";
    }

    /** 删除（POST，前端二次确认） */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        LostFoundItem item = service.findById(id).orElse(null);
        if (item == null) {
            flash(redirectAttributes, "flash.notfound");
            return "redirect:/items";
        }
        if (!canManage(item, request)) {
            flash(redirectAttributes, "flash.notOwner");
            return "redirect:/items";
        }
        service.delete(id);
        flash(redirectAttributes, "flash.deleted");
        return "redirect:/items";
    }

    /** 只有发布者本人或管理员可以编辑/删除 */
    private boolean canManage(LostFoundItem item, HttpServletRequest request) {
        AppUser viewer = authContext.currentUser(request);
        if (viewer == null) {
            return false;
        }
        if (viewer.isAdmin()) {
            return true;
        }
        return item.getPostedBy() != null && item.getPostedBy().getId().equals(viewer.getId());
    }

    /** RedirectAttributes 版本：Flash 消息在重定向后仍可显示 */
    private void flash(RedirectAttributes attributes, String key) {
        attributes.addFlashAttribute("flashMessage", message(key));
    }

    private String message(String key) {
        Locale locale = LocaleContextHolder.getLocale();
        return messageSource.getMessage(key, null, locale);
    }
}
