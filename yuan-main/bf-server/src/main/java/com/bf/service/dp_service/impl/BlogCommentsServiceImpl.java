package com.bf.service.dp_service.impl;

import com.bf.entity.dp_entity.BlogComments;
import com.bf.mapper.dp_mapper.BlogCommentsMapper;
import com.bf.service.dp_service.IBlogCommentsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class BlogCommentsServiceImpl extends ServiceImpl<BlogCommentsMapper, BlogComments> implements IBlogCommentsService {

}
