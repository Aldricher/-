package com.bf.controller.dp;


import com.bf.result.Dp_Result;
import com.bf.service.dp_service.IFollowService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/follow")
public class FollowController {
    @Resource
    private IFollowService followService;

    /**
     * 关注用户
     * @param followUserId 关注用户的id
     * @param isFollow 是否已关注
     * @return
     */
    @PutMapping("/{id}/{isFollow}")
    public Dp_Result follow(@PathVariable("id") Long followUserId,@PathVariable Boolean isFollow) {
        return followService.follow(followUserId, isFollow);
    }
    /**
     * 是否关注用户
     * @param followUserId 关注用户的id
     * @return
     */
    @GetMapping("/or/not/{id}")
    public Dp_Result isFollow(@PathVariable("id") Long followUserId)
    {
        return followService.isFollow(followUserId);
    }
    /**
     * 共同关注用户
     * @param id 关注用户的id
     * @return
     */
    @GetMapping("/common/{id}")
    public Dp_Result followCommons(@PathVariable("id") Long id)
    {
        return followService.followCommons(id);
    }
}
