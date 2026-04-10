package com.bf.service.dp_service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bf.dto.dp_dto.LoginFormDTO;
import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.User;
import jakarta.servlet.http.HttpSession;


public interface IUserService extends IService<User> {

    Dp_Result sendCode(String phone, HttpSession session);

    Dp_Result login(LoginFormDTO loginForm, HttpSession session);

    Dp_Result logout();

}
