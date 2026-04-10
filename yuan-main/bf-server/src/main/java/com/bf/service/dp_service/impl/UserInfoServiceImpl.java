package com.bf.service.dp_service.impl;

import com.bf.entity.dp_entity.UserInfo;
import com.bf.mapper.dp_mapper.UserInfoMapper;
import com.bf.service.dp_service.IUserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;


@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {

}
