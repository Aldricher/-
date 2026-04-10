package com.bf.service.dp_service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bf.context.UserHolder;
import com.bf.dto.dp_dto.UserDTO;
import com.bf.entity.dp_entity.Follow;
import com.bf.entity.dp_entity.User;
import com.bf.mapper.dp_mapper.FollowMapper;
import com.bf.result.Dp_Result;
import com.bf.service.dp_service.IFollowService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.service.dp_service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static com.bf.constant.RedisConstants.FOLLOW_KEY;


@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements IFollowService {


    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IUserService userService;


    /**
     * 关注或取消关注
     *
     * @param followUserId
     * @param isFollow
     * @return
     */
    @Transactional
    @Override
    public Dp_Result follow(Long followUserId, Boolean isFollow) {
        Long userId = UserHolder.getUser().getId();
        if(userId==null) {
            return Dp_Result.fail("请先登录");
        }
        if(userId.equals(followUserId)) {
            return Dp_Result.ok("不能关注自己");
        }

        if(isFollow){//如果要关注 保存信息
            Follow follow = new Follow();
            follow.setUserId(userId);
            follow.setFollowUserId(followUserId);
            boolean isSave = this.save(follow);
            if(isSave) {
                stringRedisTemplate.opsForSet().add(FOLLOW_KEY+userId, followUserId.toString());
            }
        }
        else {//取消关注 删除信息
            boolean remove = this.remove(new LambdaQueryWrapper<Follow>()
                    .eq(Follow::getUserId, userId)
                    .eq(Follow::getFollowUserId, followUserId)
            );
            if(remove)
            {
                stringRedisTemplate.opsForSet().remove(FOLLOW_KEY+userId, followUserId.toString());
            }
        }
        return Dp_Result.ok();
    }

    /**
     * 判断是否关注
     *
     * @param followUserId
     * @return
     */
    @Override
    public Dp_Result isFollow(Long followUserId) {
        Long userId = UserHolder.getUser().getId();
        if(userId==null) {
            return Dp_Result.fail("有错，返回的token为空");
        }
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(FOLLOW_KEY + userId, followUserId.toString());
        if(Boolean.TRUE.equals(isMember))
        {
            return Dp_Result.ok(true);
        }
        long count = this.count(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getUserId, userId)
                .eq(Follow::getFollowUserId, followUserId)
        );
        return Dp_Result.ok(count>0);
    }

    /**
     * 共同关注
     *
     * @param id
     * @return
     */
    @Override
    public Dp_Result followCommons(Long id) {
        //获取当前用户
        Long userId = UserHolder.getUser().getId();
        //找到交集
        Set<String> intersect = stringRedisTemplate.opsForSet().intersect(FOLLOW_KEY + userId, FOLLOW_KEY + id);
        if (intersect == null || intersect.isEmpty())
        {
            return Dp_Result.ok(Collections.emptyList());
        }
        //解析id
        List<Long> ids = intersect.stream().map(Long::valueOf).toList();

        List<User> users = userService.listByIds(ids);
        List<UserDTO> usersDTOS = users.stream().map(user -> BeanUtil.copyProperties(user, UserDTO.class)).toList();
        return Dp_Result.ok(usersDTOS);
    }
}
