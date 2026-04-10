package com.bf.service.takeout_service;

import com.bf.dto.UserLoginDTO;
import com.bf.entity.User;

public interface UserService {
    /**
     * 登录
     * @param userLoginDTO
     * @return
     */
    User wxLogin(UserLoginDTO userLoginDTO);
}
