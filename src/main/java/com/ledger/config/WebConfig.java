package com.ledger.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 前端打包进后端后，Vue Router 使用 history 模式。
 * 这里把前端各页面路由转发到 index.html，避免直接访问/刷新子路径出现 404。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        String[] spaRoutes = {
            "/", "/login", "/register", "/dashboard", "/accounts", "/vouchers",
            "/bills", "/categories", "/analysis", "/budgets", "/profile",
            // 管理员端 history 路由
            "/admin", "/admin/login", "/admin/overview", "/admin/users",
            "/admin/vouchers", "/admin/accounts", "/admin/logs"
        };
        for (String route : spaRoutes) {
            registry.addViewController(route).setViewName("forward:/index.html");
        }
    }
}
