package com.bf.controller.dp;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bf.constant.SystemConstants;
import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.Blog;
import com.bf.service.dp_service.IBlogService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;

import java.util.List;


@RestController
@RequestMapping("/blog")
public class BlogController {

    @Resource
    private IBlogService blogService;

    /**
     * 发布探店博文
     * @param blog 探店博文
     * @return 博文id
     */
    @PostMapping
    public Dp_Result saveBlog(@RequestBody Blog blog) {
        return blogService.saveBlog(blog);
    }

    /**
     * 点赞博文
     * @param id 博文id
     * @return 无
     */
    @PutMapping("/like/{id}")
    public Dp_Result likeBlog(@PathVariable("id") Long id) {
        return blogService.updateBlog(id);
    }

    /**
     * 查询我的探店博文
     * @param current 页码
     * @return 博文列表
     */
    @GetMapping("/of/me")
    public Dp_Result queryMyBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        return blogService.pageQueryBlog(current);
    }

    /**
     * 查询热门博文
     * @param current 页码
     * @return 博文列表
     */
    @GetMapping("/hot")
    public Dp_Result queryHotBlog(@RequestParam(value = "current", defaultValue = "1") Integer current) {
        return blogService.queryLikeBlog(current);
    }
    /**
     * 查询博文详情
     * @param id 博文id
     * @return 博文详情
     */
    @GetMapping("/{id}")
    public Dp_Result queryBlogDetail(@PathVariable("id") Long id) {

        return blogService.queryBlogDetail(id);
    }
    /**
     * 查询所有点赞博客的用户
     */
    @GetMapping("/likes/{id}")
    public Dp_Result queryBlogLikes(@PathVariable("id") Long id) {
        return blogService.queryBlogLikes(id);
    }

    /**
     * 查询用户博客
     * @param current 页码
     * @param id 用户id
     * @return 博文列表
     */
    @GetMapping("/of/user")
    public Dp_Result queryBlogByUser(@RequestParam( value="current",defaultValue = "1")  Integer current,
                                     @RequestParam("id") Long id){
        // 分页查询
        Page<Blog> page =blogService.query()
                .eq("user_id",id)
                .page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        List<Blog> records = page.getRecords();
        return Dp_Result.ok(records);
    }
    @GetMapping("/of/follow")
    public Dp_Result queryBlogOfFollow(@RequestParam("lastId") Long max,
                                      @RequestParam(value = "offset",defaultValue = "0") Integer offset){
        return blogService.queryBlogOfFollow(max,offset);
    }

}
