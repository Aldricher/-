package com.bf.service.takeout_service;

import com.bf.dto.CategoryDTO;
import com.bf.dto.CategoryPageQueryDTO;
import com.bf.entity.Category;
import com.bf.result.PageResult;

import java.util.List;

public interface CategoryService {
    /**
     * 新增分类
     * @param categorydto
     */
    void save(CategoryDTO categorydto);

    /**
     * 分类分页查询
     * @param page
     * @return
     */
    PageResult pageQuery(CategoryPageQueryDTO page);

    /**
     * 删除分类
     * @param id
     */
    void delete(Long id);

    /**
     * 修改分类
     * @param categoryDTO
     */
    void update(CategoryDTO categoryDTO);

    /**
     * 启用禁用分类
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);

    /**
     * 查询分类
     * @param type
     * @return
     */
    List<Category> list(Integer type);
}
