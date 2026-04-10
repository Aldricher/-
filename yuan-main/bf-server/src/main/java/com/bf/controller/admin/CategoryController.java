package com.bf.controller.admin;

import com.bf.dto.CategoryDTO;
import com.bf.dto.CategoryPageQueryDTO;
import com.bf.entity.Category;
import com.bf.result.PageResult;
import com.bf.result.Result;
import com.bf.service.takeout_service.CategoryService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 分类管理
 */
@Slf4j
@RestController
@RequestMapping("/admin/category")
public class CategoryController {
    @Resource
    private CategoryService categoryService;
    /**
     * 新增分类
     * @param categorydto
     * @return
     */
    @PostMapping

    public Result save(@RequestBody CategoryDTO  categorydto) {
        log.info("新增分类：{}", categorydto);
        categoryService.save(categorydto);
        return Result.success();
    }
    /**
     * 分类分页查询
     * @param categoryPageQueryDTO
     * @return
     */
    @GetMapping("/page")
    public Result<PageResult> page(CategoryPageQueryDTO categoryPageQueryDTO) {
        log.info("分页查询：{}", categoryPageQueryDTO);
        PageResult pageResult = categoryService.pageQuery(categoryPageQueryDTO);
        return Result.success(pageResult);
    }
    /**
     * 删除分类
     * @param id
     * @return
     */
    @DeleteMapping
    public Result delete(Long id) {
        log.info("删除分类：{}", id);
        categoryService.delete(id);
        return Result.success();
    }
    /**
     * 修改分类
     * @param categoryDTO
     * @return
     */
    @PutMapping
    public Result update(@RequestBody CategoryDTO categoryDTO) {
        log.info("修改分类：{}", categoryDTO);
        categoryService.update(categoryDTO);
        return Result.success();
    }
    /**
     * 启用禁用分类
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    public Result startOrStop(@PathVariable Integer status, Long id) {
        log.info("启用禁用分类：{}", status, id);
        categoryService.startOrStop(status, id);
        return Result.success();
    }
    /**
     * 根据类型进行查询
     * @return
     */
    @GetMapping("/list")
    public Result<List> list(Integer type) {
        List<Category> list = categoryService.list(type);
        return Result.success(list);
    }
}