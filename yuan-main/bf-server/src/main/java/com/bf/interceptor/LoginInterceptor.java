package com.bf.interceptor;

import com.bf.context.UserHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.web.servlet.HandlerInterceptor;


public class LoginInterceptor implements HandlerInterceptor {
    //后置拦截实现拦截用户

    //前置拦截器
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if(UserHolder.getUser() ==null)
        {
            //如果未登录，返回错误信息
            response.setStatus(401);
            return false;
        }
        return true;
    }

}
