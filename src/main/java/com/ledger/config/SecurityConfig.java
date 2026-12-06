package com.ledger.config;

import com.ledger.common.Result;
import com.ledger.util.JwtUtil;
import com.ledger.util.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Bean
    public PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(request -> {
                var c = new org.springframework.web.cors.CorsConfiguration();
                c.addAllowedOriginPattern("*");
                c.addAllowedMethod("*");
                c.addAllowedHeader("*");
                c.setAllowCredentials(true);
                return c;
            }))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/auth/**", "/api/captcha/**", "/error").permitAll()
                    // 管理员登录接口单独放行，其余 /api/admin/** 仍需 JWT
                    .requestMatchers("/api/admin/auth/login").permitAll()
                    .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                    .requestMatchers("/", "/index.html", "/login", "/register", "/dashboard",
                            "/accounts", "/vouchers", "/bills", "/categories", "/analysis", "/budgets",
                            "/assets/**", "/favicon.ico", "/*.js", "/*.css", "/*.png", "/*.svg").permitAll()
                    .requestMatchers("/api/**").authenticated()
                    .anyRequest().permitAll())
            .exceptionHandling(e -> e
                    .authenticationEntryPoint((req, res, ex) -> write(res, 401, "未登录或登录已过期"))
                    .accessDeniedHandler((req, res, ex) -> write(res, 403, "无访问权限")))
            .addFilterBefore(new JwtFilter(), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private void write(HttpServletResponse res, int code, String msg) throws IOException {
        res.setStatus(200);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, msg)));
    }

    private class JwtFilter extends OncePerRequestFilter {
        @Override protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
                throws ServletException, IOException {
            String header = req.getHeader("Authorization");
            try {
                if (header != null && header.startsWith("Bearer ")) {
                    String token = header.substring(7);
                    Long userId = jwtUtil.getUserId(token);
                    UserContext.set(userId);
                    // 关键：告诉 Spring Security 该请求已认证，否则 .authenticated() 会拦截
                    var auth = new UsernamePasswordAuthenticationToken(String.valueOf(userId), token, java.util.List.of());
                    org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(auth);
                }
                chain.doFilter(req, res);
            } finally {
                UserContext.clear();
                SecurityContextHolder.clearContext();
            }
        }
    }
}
