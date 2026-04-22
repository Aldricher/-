package com.bf.interceptor;

import com.bf.context.UserHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        if (isDocRequest(uri)) {
            return true;
        }

        if (UserHolder.getUser() == null) {
            response.setStatus(401);
            return false;
        }
        return true;
    }

    private boolean isDocRequest(String uri) {
        return "/doc.html".equals(uri)
                || "/swagger-ui.html".equals(uri)
                || "/v2/api-docs".equals(uri)
                || "/v2/api-docs-ext".equals(uri)
                || "/v3/api-docs".equals(uri)
                || "/swagger-resources".equals(uri)
                || "/v3/api-docs/swagger-config".equals(uri)
                || "/favicon.ico".equals(uri)
                || "/error".equals(uri)
                || uri.startsWith("/webjars/")
                || uri.startsWith("/swagger-resources/")
                || uri.startsWith("/swagger-ui/")
                || uri.startsWith("/v2/api-docs/")
                || uri.startsWith("/v2/api-docs-ext/")
                || uri.startsWith("/v3/api-docs/");
    }
}
