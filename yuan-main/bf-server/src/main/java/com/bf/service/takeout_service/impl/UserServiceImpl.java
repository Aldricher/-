package com.bf.service.takeout_service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.constant.MessageConstant;
import com.bf.dto.UserLoginDTO;
import com.bf.entity.User;
import com.bf.mapper.takeout_mapper.TakeUserMapper;
import com.bf.properties.WeChatProperties;
import com.bf.service.takeout_service.UserService;
import com.bf.utils.HttpClientUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import com.bf.exception.LoginFailedException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service("takeoutUserServiceImpl")
public class UserServiceImpl extends ServiceImpl<TakeUserMapper, User> implements UserService {
    //微信服务接口地址
    public static final String WX_LOGIN = "https://api.weixin.qq.com/sns/jscode2session";
    @Resource
    private WeChatProperties weChatProperties;
    @Resource
    private TakeUserMapper takeUserMapper;

    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {
        //调用微信接口服务 获取用户openid
        String openid = getOpenid(userLoginDTO.getCode());
        //判断用户openid是否为空 空则登陆失败
        if(openid == null)
        {
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }
        //判断当前用户是否为新用户
        User user = takeUserMapper.getByOpenid(openid);
        //如果是新用户自动完成注册
        if(user == null)
        {
            user = User.builder()
                    .openid(openid)
                    .createTime(LocalDateTime.now())
                    .build();
            takeUserMapper.insert(user);
        }
        //返回用户信息
        return user;
    }

    private String getOpenid(String code) {
        // 调用微信接口服务 获取用户openid
        Map<String, String> map = new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("js_code",code);
        map.put("grant_type","authorization_code");
        String  json= HttpClientUtil.doGet(WX_LOGIN, map);
        JSONObject jsonObject = JSONObject.parseObject(json);
        String openid = jsonObject.getString("openid");
        return openid;
    }
}
