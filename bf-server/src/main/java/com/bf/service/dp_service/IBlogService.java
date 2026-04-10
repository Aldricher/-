package com.bf.service.dp_service;

import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.Blog;
import com.baomidou.mybatisplus.extension.service.IService;


public interface IBlogService extends IService<Blog> {

    Dp_Result saveBlog(Blog blog);

    Dp_Result updateBlog(Long id);

    Dp_Result pageQueryBlog(Integer current);

    Dp_Result queryLikeBlog(Integer current);

    Dp_Result queryBlogDetail(Long id);

    Dp_Result queryBlogLikes(Long id);

    Dp_Result queryBlogOfFollow(Long max, Integer offset);
}
