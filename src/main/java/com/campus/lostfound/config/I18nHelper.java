package com.campus.lostfound.config;

import com.campus.lostfound.entity.ItemCategory;
import com.campus.lostfound.entity.ItemStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 供 Thymeleaf 通过 ${@i18n.xxx(...)} 调用的国际化辅助 Bean。
 *
 * <p>静态文案在页面中使用 #{...}；枚举名称与日期格式属于"动态文案"，
 * 由本类根据 LocaleContextHolder 中当前语言到 MessageSource 取对应资源，
 * 因此切换语言只改变显示，不会修改表单字段值。
 */
@Component("i18n")
@RequiredArgsConstructor
public class I18nHelper {

    private final MessageSource messageSource;

    /** 按 key 取当前语言的文案 */
    public String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    public String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }

    /** 类别显示名，如 category.ELECTRONICS */
    public String category(ItemCategory category) {
        if (category == null) {
            return "";
        }
        return msg("category." + category.name());
    }

    /** 状态显示名，如 status.LOST */
    public String status(ItemStatus status) {
        if (status == null) {
            return "";
        }
        return msg("status." + status.name());
    }

    /**
     * 日期格式随语言切换：
     * 中文 yyyy年MM月dd日，英文 MMM d, yyyy（格式模板写在资源文件中）。
     * 数据源始终是 ISO 的 LocalDate，格式化只用于展示。
     */
    public String formatDate(LocalDate date) {
        if (date == null) {
            return "";
        }
        Locale locale = LocaleContextHolder.getLocale();
        String pattern = messageSource.getMessage("date.pattern", null, locale);
        return DateTimeFormatter.ofPattern(pattern, locale).format(date);
    }

    /** 消息时间：中文 yyyy-MM-dd HH:mm，英文 MMM d, yyyy HH:mm */
    public String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        Locale locale = LocaleContextHolder.getLocale();
        String pattern = messageSource.getMessage("datetime.pattern", null, locale);
        return DateTimeFormatter.ofPattern(pattern, locale).format(dateTime);
    }

    /** 当前语言标记，用于页头显示 */
    public String currentLanguage() {
        return msg("lang.current");
    }
}
