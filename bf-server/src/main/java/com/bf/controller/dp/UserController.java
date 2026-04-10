package com.bf.controller.dp;


import cn.hutool.core.bean.BeanUtil;
import com.bf.context.UserHolder;
import com.bf.dto.dp_dto.LoginFormDTO;
import com.bf.dto.dp_dto.UserDTO;
import com.bf.entity.dp_entity.User;
import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.UserInfo;
import com.bf.service.dp_service.IUserInfoService;
import com.bf.service.dp_service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpSession;


@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private IUserService userService;

    @Resource
    private IUserInfoService userInfoService;

    /**
     * 发送手机验证码
     */
    @PostMapping("code")
    public Dp_Result sendCode(@RequestParam("phone") String phone, HttpSession session) {
        return userService.sendCode(phone,session);
    }

    /**
     * 登录功能
     * @param loginForm 登录参数，包含手机号、验证码；或者手机号、密码
     */
    @PostMapping("/login")
    public Dp_Result login(@RequestBody LoginFormDTO loginForm, HttpSession session){
        return userService.login(loginForm,session);
    }

    /**
     * 登出功能
     * @return 无
     */
    @PostMapping("/logout")
    public Dp_Result logout(){
        // TODO 实现登出功能
        return userService.logout();
    }

    @GetMapping("/me")
    public Dp_Result me(){
        // 获取当前登录的用户并返回
        return Dp_Result.ok(UserHolder.getUser());
    }

    @GetMapping("/info/{id}")
    public Dp_Result info(@PathVariable("id") Long userId){
        // 查询详情
        UserInfo info = userInfoService.getById(userId);
        if (info == null) {
            // 没有详情，应该是第一次查看详情
            return Dp_Result.ok();
        }
        info.setCreateTime(null);
        info.setUpdateTime(null);
        // 返回
        return Dp_Result.ok(info);
    }
    /**
     * 查询用户
     * @param id 用户id
     * @return 用户
     */
    @GetMapping("/{id}")
    public Dp_Result queryUserById(@PathVariable("id") Long id) {
        User user=userService.getById(id);
        if(user==null)
        {
            return Dp_Result.fail("用户不存在");
        }
        log.info("查询用户：{}",user.getId());
        UserDTO userDTO= BeanUtil.copyProperties(user,UserDTO.class);
        return Dp_Result.ok(userDTO);
    }
}
