package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())  // 禁用CSRF保护，因为我们使用JWT
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))  // 启用CORS
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/api/auth/**").permitAll()  // 允许所有用户访问认证端点
                .requestMatchers("/api/public/**").permitAll()  // 允许所有用户访问公共端点
                .requestMatchers("/", "/index.html", "/favicon.ico", "/assets/**", "/*.js", "/*.css").permitAll()  // 允许所有用户访问静态资源
                .requestMatchers("/login", "/products/**", "/orders/**", "/employees/**", "/analytics/**", "/settings/**", "/profile/**", "/inventory/**", "/new-orders/**", "/new-employees/**", "/reports/**", "/inventory-query/**", "/customers/**", "/suppliers/**", "/new-settings/**").permitAll()  // 允许所有用户访问前端路由
                .anyRequest().authenticated()  // 其他所有请求都需要认证
            )
            .httpBasic(httpBasic -> httpBasic.disable())  // 禁用基本HTTP认证
            .formLogin(formLogin -> formLogin.disable());  // 禁用表单登录

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Collections.singletonList("*"));  // 允许所有源
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));  // 允许的方法
        configuration.setAllowedHeaders(Arrays.asList("*"));  // 允许所有头部
        configuration.setAllowCredentials(true);  // 允许凭据
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}