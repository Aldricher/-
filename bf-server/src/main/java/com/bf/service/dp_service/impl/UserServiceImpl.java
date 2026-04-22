package com.bf.service.dp_service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.dto.dp_dto.LoginFormDTO;
import com.bf.result.Dp_Result;
import com.bf.dto.dp_dto.UserDTO;
import com.bf.entity.dp_entity.User;
import com.bf.mapper.dp_mapper.DpUserMapper;
import com.bf.service.dp_service.IUserService;
import com.bf.constant.RedisConstants;
import com.bf.utils.regex.RegexUtils;
import com.bf.constant.SystemConstants;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service("dpUserServiceImpl")
public class UserServiceImpl extends ServiceImpl<DpUserMapper, User> implements IUserService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 发送验证码
     * @param phone 手机号
     * @param session session对象
     * @return 验证码结果
     */
    @Override
    public Dp_Result sendCode(String phone, HttpSession session) {
        //1 检验手机号合法
        if(RegexUtils.isPhoneInvalid(phone)){
            //如果手机号不合法，返回错误信息
            return Dp_Result.fail("手机号格式错误");
        }
        //2 生成验证码
        String code= RandomUtil.randomNumbers(6);
//        //3 保存验证码和手机号到session 防止用户发送验证码和登陆的手机号不一致
//        session.setAttribute(SystemConstants.VERIFY_CODE,code);
//        session.setAttribute(SystemConstants.VERIFY_PHONE,phone);
        //3 保存验证码和手机号到redis 防止用户发送验证码和登陆的手机号不一致 设置过期时间为1分钟
        stringRedisTemplate.opsForValue().set(RedisConstants.LOGIN_CODE_KEY + phone, code,
                RedisConstants.LOGIN_CODE_TTL, TimeUnit.MINUTES);
        log.info("验证码为：{}",code);
        // 便于前端本地联调：直接返回验证码
        return Dp_Result.ok(code);
    }

    /**
     *
     * @param loginForm 登录表单
     * @param session session对象
     * @return 登录结果
     */
    @Override
    public Dp_Result login(LoginFormDTO loginForm, HttpSession session) {
        String phone=loginForm.getPhone();
        String code=loginForm.getCode();
        //1 检验手机号合法
        if(RegexUtils.isPhoneInvalid(phone)){
            //如果手机号不合法，返回错误信息
            return Dp_Result.fail("手机号格式错误");
        }
        // 检验验证码和手机号是否一致
        String verifyCode=stringRedisTemplate.opsForValue().get(RedisConstants.LOGIN_CODE_KEY + phone);
        if(verifyCode==null)
        {
            return Dp_Result.fail("手机号错误，请与发送验证码的手机号一致");
        }
        if(!verifyCode.equals(code)){
            //如果验证码不一致，返回错误信息
            return Dp_Result.fail("验证码错误");
        }
        //判断手机号登录是否存在
        User user=query().eq(SystemConstants.VERIFY_PHONE,phone).one();
        if(Objects.isNull(user)){
            //如果不存在就注册新用户
            user =createUserWithPhone(phone);
        }
//        //存在就保存在session中
//        session.setAttribute(SystemConstants.USER_NICK_NAME_PREFIX,user);
        //保存在redis中
        //4、保存用户信息到Redis中，便于后面逻辑的判断（比如登录判断、随时取用户信息，减少对数据库的查询）
        UserDTO userDTO= BeanUtil.copyProperties(user,UserDTO.class);//
        Map<String, Object> userMap = BeanUtil.beanToMap(userDTO, new HashMap<>(),
                CopyOptions.create().setIgnoreNullValue(true).
                        setFieldValueEditor((fieldName, fieldValue) -> fieldValue.toString()));//
        String token = UUID.randomUUID().toString(true);
        String tokenKey = RedisConstants.LOGIN_USER_KEY + token;
        stringRedisTemplate.opsForHash().putAll(tokenKey, userMap);
        stringRedisTemplate.expire(tokenKey, RedisConstants.LOGIN_USER_TTL, TimeUnit.MINUTES);//存在时间
        return Dp_Result.ok(token);
    }

    @Override
    public Dp_Result logout() {
        log.info("登出功能实现？");
        return Dp_Result.ok();
    }

    private User createUserWithPhone(String phone) {
        //创建新用户
        User user=new User();
        //设置用户信息
        user.setPhone(phone);
        user.setNickName(SystemConstants.USER_NICK_NAME_PREFIX + RandomUtil.randomString(10));
        save(user);
        return user;
    }
}
