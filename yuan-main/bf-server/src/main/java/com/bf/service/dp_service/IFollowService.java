package com.bf.service.dp_service;

import com.bf.entity.dp_entity.Follow;
import com.baomidou.mybatisplus.extension.service.IService;
import com.bf.result.Dp_Result;


public interface IFollowService extends IService<Follow> {

    Dp_Result follow(Long followUserId, Boolean isFollow);

    Dp_Result isFollow(Long followUserId);

    Dp_Result followCommons(Long id);
}
