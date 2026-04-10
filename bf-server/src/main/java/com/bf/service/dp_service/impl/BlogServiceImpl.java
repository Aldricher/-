package com.bf.service.dp_service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bf.constant.SystemConstants;
import com.bf.context.UserHolder;
import com.bf.dto.dp_dto.ScrollResult;
import com.bf.entity.dp_entity.Follow;
import com.bf.result.Dp_Result;
import com.bf.dto.dp_dto.UserDTO;
import com.bf.entity.dp_entity.Blog;
import com.bf.entity.dp_entity.User;
import com.bf.mapper.dp_mapper.BlogMapper;
import com.bf.service.dp_service.IBlogService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.service.dp_service.IFollowService;
import com.bf.service.dp_service.IUserService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static com.bf.constant.RedisConstants.BLOG_LIKED_KEY;
import static com.bf.constant.RedisConstants.FEED_KEY;


@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements IBlogService {

    @Resource
    private IUserService userService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private IFollowService followService;

    @Resource
    private IBlogService blogService;

    /**
     * 保存博客
     * @param blog 保存博客
     * @return 博客id
     */
    @Override
    public Dp_Result saveBlog(Blog blog) {
        // 获取登录用户
        UserDTO user = UserHolder.getUser();

        blog.setUserId(user.getId());
        if(blog.getTitle() == null || blog.getTitle().isEmpty()){
            blog.setTitle(" ");
        }
        if(blog.getContent() == null || blog.getContent().isEmpty()){
            blog.setContent(" ");
        }
        if(blog.getImages() == null || blog.getImages().isEmpty()){
            blog.setImages(" ");
        }
        if(blog.getShopId() == null ){
            blog.setShopId(-1L);
        }
        // 保存探店博文
        boolean isSaveSuccess = save(blog);
        if(!isSaveSuccess)
        {
            return Dp_Result.fail("保存失败");
        }
        Long followerId = UserHolder.getUser().getId();
        //查询笔记作者所有粉丝
        List<Follow> followList = followService.list(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowUserId, followerId));
        //推送给所有粉丝
        for (Follow follow : followList) {
            Long id=follow.getUserId();
            String key=FEED_KEY+id;
            stringRedisTemplate.opsForZSet().add(key, blog.getId().toString(), System.currentTimeMillis());
        }
        // 返回id
        return Dp_Result.ok(blog.getId());
    }

    /**
     * 点赞博文
     * @param id 博客id
     * @return 无
     */
    @Transactional
    @Override
    public Dp_Result updateBlog(Long id) {
        //获取userid
        Long userId = UserHolder.getUser().getId();
        String key=BLOG_LIKED_KEY+id;
        //判断是否点赞过
        Double isLiked = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        if(isLiked!=null)
        {
            //点赞过，取消点赞 -1
            boolean suc = update(new LambdaUpdateWrapper<Blog>()
                    .eq(Blog::getId,id)
                    .setSql("liked=liked-1")
            );
            //从redis中 的set 移除
            if (suc){
                stringRedisTemplate.opsForZSet().remove(key, userId.toString());
            }
        }
        else {
            //没点赞过，点赞 +1
            //添加到redis中 的set 中
            boolean suc = update(new LambdaUpdateWrapper<Blog>()
                    .eq(Blog::getId,id)
                    .setSql("liked=liked+1")
            );
            if (suc){
                stringRedisTemplate.opsForZSet().add(key, userId.toString(), System.currentTimeMillis());
            }
        }
        return Dp_Result.ok();
    }

    /**
     * 分页查询我的博客
     * @param current 页码
     * @return 博客列表
     */
    @Override
    public Dp_Result pageQueryBlog(Integer current) {
        // 获取登录用户
        UserDTO user = UserHolder.getUser();
        // 根据用户查询
        Page<Blog> page =query()
                .eq("user_id", user.getId()).page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        // 获取当前页数据
        List<Blog> records = page.getRecords();
        return Dp_Result.ok(records);
    }

    /**
     * 分页查询热门博客
     * @param current 页码
     * @return 博客列表
     */
    @Override
    public Dp_Result queryLikeBlog(Integer current) {
        // 根据用户查询
        Page<Blog> page = query()
                .orderByDesc("liked")
                .page(new Page<>(current, SystemConstants.MAX_PAGE_SIZE));
        // 获取当前页数据
        List<Blog> records = page.getRecords();
        // 查询用户
        records.forEach(blog -> {
            this.queryUserByBlog(blog);
            this.isBlogLiked(blog);
        });
        return Dp_Result.ok(records);
    }

    /**
     * 根据id查询博客
     * @param id 博客id
     * @return 博客详情
     */
    @Override
    public Dp_Result queryBlogDetail(Long id) {
        // 查询博文
        Blog blog = getById(id);
        if(blog == null){
            return Dp_Result.fail("博文不存在");
        }
        // 查询用户
        queryUserByBlog(blog);
        isBlogLiked(blog);
        return Dp_Result.ok(blog);
    }

    /**
     * 查询博客点赞数
     * @param id 博客id
     * @return 点赞数
     */
    @Transactional
    @Override
    public Dp_Result queryBlogLikes(Long id) {
        String key=BLOG_LIKED_KEY+id;
        // 查询top5
        Set<String> top5 = stringRedisTemplate.opsForZSet().range(key, 0, 4);
        if(top5==null||top5.isEmpty())
        {
            return Dp_Result.ok(Collections.emptyList());
        }
        //解析其中的用户id
        List<Long> ids = top5.stream().map(Long::valueOf).toList();
        String idsStr = StrUtil.join(",", ids);
        //因为查到的用户不是根据时间戳进行排序的 所以需要根据id进行排序 用 field实现 这是根据传入的顺序进行查询
        List<UserDTO> UserDTO = userService.query().in("id", ids).last("order by field(id," + idsStr + ")").list()
                .stream()
                .map(user -> BeanUtil.copyProperties(user, UserDTO.class))
                .toList();
        return Dp_Result.ok(UserDTO);
    }

    //收信箱 查询关注的用户发的blog
    @Transactional
    @Override
    public Dp_Result queryBlogOfFollow(Long max, Integer offset) {//做收件箱
        //1 获取当前用户
        Long userId = UserHolder.getUser().getId();
        String key = FEED_KEY + userId;
        //2 根据当前用户拿到key 进行查询 得到ids
        Set<ZSetOperations.TypedTuple<String>> typedTuples = stringRedisTemplate.opsForZSet()
                .reverseRangeByScoreWithScores(key, 0, max, offset, 3);
        if(typedTuples==null||typedTuples.isEmpty())
        {
            return Dp_Result.ok();
        }
        //解析数据 得到blogId
        // 遍历 得到ids集合 和minTime offset
        List<Long> ids=new ArrayList<>();
        long minTime= 0L;
        int os=1;
        for(ZSetOperations.TypedTuple<String> tuple : typedTuples)
        {
            ids.add(Long.valueOf(Objects.requireNonNull(tuple.getValue())));
            long time = Objects.requireNonNull(tuple.getScore()).longValue();
            if(minTime==time) {
                os++;
            }
            else {
                minTime=time;
                os=1;
            }
        }
        String idsStr = StrUtil.join(",", ids);
        List<Blog> idList = blogService.query().in("id", ids).last("order by field(id," + idsStr + ")").list();
        idList.forEach(blog -> {
            //查询blog有关用户
            this.queryUserByBlog(blog);
            //查询blog是否被点赞
            this.isBlogLiked(blog);
        });
        // 封装返回
        ScrollResult scrollResult = new ScrollResult();
        scrollResult.setList(idList);
        scrollResult.setOffset(os);
        scrollResult.setMinTime(minTime);
        return null;
    }

    private void isBlogLiked(Blog blog) {
        //获取userid
        Long userId = UserHolder.getUser().getId();
        String key=BLOG_LIKED_KEY+blog.getId();
        //判断是否点赞过
        Double isLiked = stringRedisTemplate.opsForZSet().score(key, userId.toString());
        blog.setIsLike(Objects.nonNull(isLiked));
    }

    private void queryUserByBlog(Blog blog) {
        Long userId = blog.getUserId();
        User user = userService.getById(userId);
        if (user != null) {
            blog.setName(user.getNickName());
            blog.setIcon(user.getIcon());
        } else {
            // 用户不存在时设置默认值
            blog.setName("未知用户");
            blog.setIcon("");
        }
    }
}
