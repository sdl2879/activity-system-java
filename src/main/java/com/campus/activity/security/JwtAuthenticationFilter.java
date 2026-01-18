package com.campus.activity.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT 认证过滤器
 * 继承 OncePerRequestFilter 确保每个请求只执行一次过滤
 * 作用：拦截请求，解析 Token，若合法则设置 Spring Security 上下文，实现自动登录
 */
@Component
@RequiredArgsConstructor // Lombok 注解，自动生成包含 final 字段的构造函数
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // 注入 JWT 工具类，用于验证和解析 Token
    private final JwtTokenProvider jwtTokenProvider;

    // 注入 UserDetailsService，用于根据用户名加载用户详细信息（权限等）
    private final UserDetailsService userDetailsService;

    /**
     * 核心过滤逻辑
     * @param request 当前 HTTP 请求
     * @param response 当前 HTTP 响应
     * @param filterChain 过滤器链，用于将请求传递给下一个过滤器或目标资源
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. 从请求头中获取 Token
        String token = getTokenFromRequest(request);

        // 2. 验证 Token 是否存在且有效
        if (token != null && jwtTokenProvider.validateToken(token)) {
            // 3. 从 Token 中解析出用户名
            String username = jwtTokenProvider.getUsernameFromToken(token);

            // 4. 根据用户名加载用户详情（包含密码、权限列表等）
            // 注意：此时并不验证密码，因为 Token 已通过签名验证
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            // 5. 构建 Spring Security 的认证对象
            // 参数：主体(用户详情), 凭证(设为 null 表示已认证), 权限列表
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            // 6. 设置请求的详细信息（如远程 IP 地址、Session ID 等）
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            // 7. 将认证对象存入 SecurityContext
            // 此后，在当前请求的任何地方调用 SecurityContextHolder.getContext().getAuthentication() 都能获取到当前登录用户
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        // 8. 放行请求，继续执行过滤器链中的下一个过滤器或进入 Controller
        filterChain.doFilter(request, response);
    }

    /**
     * 从 HTTP 请求头中提取 JWT Token
     * 期望格式：Authorization: Bearer <token>
     * @param request HTTP 请求
     * @return 纯净的 Token 字符串，若不存在或格式错误则返回 null
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        // 检查头部是否存在且以 "Bearer " 开头
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            // 截取 "Bearer " 之后的部分（索引 7 开始）
            return bearerToken.substring(7);
        }
        return null;
    }
}