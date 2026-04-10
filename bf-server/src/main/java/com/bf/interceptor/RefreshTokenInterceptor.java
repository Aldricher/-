package com.bf.interceptor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.bf.constant.RedisConstants;
import com.bf.dto.dp_dto.UserDTO;
import com.bf.context.UserHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static com.bf.constant.RedisConstants.LOGIN_USER_KEY;

public class RefreshTokenInterceptor implements HandlerInterceptor {

    //前置拦截器 拦截一切路径 刷新token时间  后面会有后置拦截器 询问是否有用户

    private StringRedisTemplate stringRedisTemplate;//不允许使用注解注入 因为类上没有实体类注解 没在spring容器中
    //用构造函数接收

    public RefreshTokenInterceptor(StringRedisTemplate stringRedisTemplate)
    {
        this.stringRedisTemplate=stringRedisTemplate;
    }

    //前置拦截器
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1、获取token，并判断token是否存在
        String token = request.getHeader("authorization");
        // 2 如果不存在 就拦截
        if(StrUtil.isBlank(token))
        {
            return true;
        }
        //验证用户是否存在 先注入redis
        String key = RedisConstants.LOGIN_USER_KEY + token;
        Map<Object, Object> userMap = stringRedisTemplate.opsForHash().entries(key);//这里自动判断是否为null
        if(userMap.isEmpty())
        {
            return true;
        }
        UserDTO userDTO = BeanUtil.fillBeanWithMap(userMap, new UserDTO(), false);
        UserHolder.saveUser(userDTO);
        stringRedisTemplate.expire(key, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);
        return true;

//        //1 检验是否登录
//        HttpSession session = request.getSession();
//        User user = (User) session.getAttribute(SystemConstants.USER_NICK_NAME_PREFIX);
//        if(Objects.isNull(user)){
//            //如果未登录，返回错误信息
//            response.setStatus(401);
//            return false;
//        }
//        //2 登录成功，放行
//        //把信息保存到ThreadLocal中
//        UserDTO userDTO = new UserDTO();
//        userDTO.setId(user.getId());
//        userDTO.setNickName(user.getNickName());
//        UserHolder.saveUser(userDTO);
//        return true;
    }
    //后置拦截器
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        //删除ThreadLocal中的信息
        UserHolder.removeUser();
    }

}
