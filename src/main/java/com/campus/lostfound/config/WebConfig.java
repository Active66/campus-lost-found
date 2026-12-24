package com.campus.lostfound.config;

import com.campus.lostfound.security.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.Locale;

/**
 * 国际化核心配置：
 * 1. MessageSource —— 读取 i18n/messages_{zh_CN|en_US}.properties；
 * 2. LocaleResolver —— 使用 Cookie 保存当前语言，中英切换后刷新仍保持；
 * 3. LocaleChangeInterceptor —— 拦截 ?lang=zh_CN / ?lang=en_US 实现一键切换。
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    /** MessageSource：UTF-8 编码，支持热重载，便于开发期验证文案 */
    @Bean
    public ReloadableResourceBundleMessageSource messageSource() {
        ReloadableResourceBundleMessageSource source = new ReloadableResourceBundleMessageSource();
        source.setBasename("classpath:i18n/messages");
        source.setDefaultEncoding("UTF-8");
        source.setUseCodeAsDefaultMessage(true);
        source.setCacheSeconds(0);
        return source;
    }

    /** CookieLocaleResolver：默认中文，Cookie 保存 30 天 */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver("lang_pref");
        resolver.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);
        resolver.setCookieMaxAge(30 * 24 * 60 * 60);
        resolver.setCookiePath("/");
        return resolver;
    }

    /** LocaleChangeInterceptor：识别请求参数 lang */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang");
        return interceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());

        // 登录保护：发布/编辑/删除、个人中心、管理后台。
        // "/items" 的 GET（列表）由拦截器放行，POST（发布）则要求登录。
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/items", "/items/new", "/items/*/edit", "/items/*/delete",
                        "/admin/**", "/me");
    }
}
