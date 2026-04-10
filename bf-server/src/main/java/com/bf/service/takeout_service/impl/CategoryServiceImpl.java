package com.bf.service.takeout_service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.bf.constant.MessageConstant;
import com.bf.constant.StatusConstant;
import com.bf.context.BaseContext;
import com.bf.dto.CategoryDTO;
import com.bf.dto.CategoryPageQueryDTO;
import com.bf.entity.Category;
import com.bf.exception.DeletionNotAllowedException;
import com.bf.mapper.takeout_mapper.CategoryMapper;
import com.bf.mapper.takeout_mapper.DishMapper;
import com.bf.mapper.takeout_mapper.SetmealMapper;
import com.bf.result.PageResult;
import com.bf.service.takeout_service.CategoryService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {
    @Resource
    private CategoryMapper CategoryMapper;
    @Resource
    private DishMapper dishMapper;
    @Resource
    private SetmealMapper setmealMapper;


    /**
     * 新增分类
     * @param categorydto
     */
    @Override
    public void save(CategoryDTO categorydto) {
        Category category = Category.builder()
                .type(categorydto.getType())
                .name(categorydto.getName())
                .sort(categorydto.getSort())
                .status(StatusConstant.ENABLE)
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .createUser(BaseContext.getCurrentId())
                .updateUser(BaseContext.getCurrentId())
                .build();
        CategoryMapper.insert(category);
    }

    /**
     * 分类分页查询
     * @param page
     * @return
     */
    @Override
    public PageResult pageQuery(CategoryPageQueryDTO page) {
        PageHelper.startPage(page.getPage(), page.getPageSize());
        Page<Category> pageResult = CategoryMapper.pageQuery(page);
        return new PageResult(pageResult.getTotal(), pageResult.getResult());
    }

    /**
     * 删除分类
     * @param id
     */
    @Override
    public void delete(Long id) {
        //查询当前分类是否关联了菜品，如果关联了就抛出业务异常
        Integer count = dishMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }

        //查询当前分类是否关联了套餐，如果关联了就抛出业务异常
        count = setmealMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }
        //删除分类数据
        CategoryMapper.delete(id);
    }

    /**
     * 修改分类
     * @param categoryDTO
     */
    @Override
    public void update(CategoryDTO categoryDTO) {
        Category category = Category.builder()
                .id(categoryDTO.getId())
                .type(categoryDTO.getType())
                .name(categoryDTO.getName())
                .sort(categoryDTO.getSort())
                .status(StatusConstant.ENABLE)
                .build();
        CategoryMapper.update(category);
    }

    /**
     * 启用禁用分类
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Category category = Category.builder()
                .id(id)
                .status(status)
                .updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())
                .build();
        CategoryMapper.update(category);
    }

    /**
     * 查询分类
     * @param type
     * @return
     */
    @Override
    public List<Category> list(Integer type) {
        List<Category> list = CategoryMapper.list(type);
        return list;
    }

}
