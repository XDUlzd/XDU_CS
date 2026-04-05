// JwtAuthenticationFilter.java (位于 com.bus_safety_management.security 包)
package com.bus_safety_management.security;

import com.bus_safety_management.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * JWT 认证过滤器：在每次请求前执行，用于验证 Token 并设置安全上下文
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. 从请求头中获取 Token
        final String authHeader = request.getHeader("Authorization");
        String jwt = null;
        String userId = null;
        String role = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7); // "Bearer " 后面的字符串就是 Token
            try {
                // 2. 验证 Token 有效性，并提取用户信息
                if (jwtUtils.validateToken(jwt)) {
                    userId = jwtUtils.getUserIdFromToken(jwt);
                    role = jwtUtils.getRoleFromToken(jwt);
                }
            } catch (Exception e) {
                // Token 解析失败（如过期）
                System.err.println("JWT Token invalid: " + e.getMessage());
            }
        }

        // 3. 如果成功获取到用户ID且安全上下文中尚无认证信息
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // 4. 构建 Spring Security 所需的 UserDetails 对象
            // 这里我们只需要角色信息，Spring Security 要求角色必须以 "ROLE_" 开头
            Set<SimpleGrantedAuthority> authorities = new HashSet<>();
            // 注意：我们将 ROLE_ 放入，与 @PreAuthorize("hasRole('ADMIN')") 匹配
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.toUpperCase()));

            // UserDetails 是 Spring Security 表示用户身份信息的标准接口
            UserDetails userDetails = new User(userId, "", authorities);

            // 5. 创建认证对象并放入安全上下文 (Security Context)
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());

            // 记录认证请求的详细信息（如IP地址、Session ID等）
            authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // 关键步骤：将认证对象设置到安全上下文中，表示该用户已认证
            SecurityContextHolder.getContext().setAuthentication(authToken);

            // 【非常关键】：将用户ID和角色放入请求属性中，供 Controller 和 Service 层安全获取
            request.setAttribute("currentUserId", userId);
            request.setAttribute("currentUserRole", role);
        }

        // 6. 继续执行过滤器链中的下一个过滤器
        filterChain.doFilter(request, response);
    }

    // 内部类：简化权限管理
    // Spring Security 要求权限对象必须实现 GrantedAuthority 接口
    public static class SimpleGrantedAuthority implements org.springframework.security.core.GrantedAuthority {
        private final String role;

        public SimpleGrantedAuthority(String role) {
            this.role = role;
        }

        @Override
        public String getAuthority() {
            return role;
        }
    }
}