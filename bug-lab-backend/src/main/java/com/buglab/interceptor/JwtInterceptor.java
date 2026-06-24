package com.buglab.interceptor;

import io.jsonwebtoken.JwtException;
import com.buglab.utils.JwtUtils;
import com.buglab.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // OPTIONS 请求直接放行
        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            writeResponse(response, 401, "未登录或Token已过期");
            return false;
        }

        token = token.substring(7);
        try {
            jwtUtils.verifyToken(token);
            // 将用户信息存入 request
            Long userId = jwtUtils.getUserIdFromToken(token);
            String username = jwtUtils.getUsernameFromToken(token);
            request.setAttribute("userId", userId);
            request.setAttribute("username", username);
            return true;
        } catch (JwtException e) {
            writeResponse(response, 401, "Token无效或已过期");
            return false;
        }
    }

    private void writeResponse(HttpServletResponse response, int status, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(status);
        ObjectMapper mapper = new ObjectMapper();
        String json = mapper.writeValueAsString(Result.error(status, message));
        response.getWriter().write(json);
    }
}
