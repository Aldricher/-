package com.bf.mapper.takeout_mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bf.annotation.AutoFill;
import com.bf.entity.DishFlavor;
import com.bf.enumeration.OperationType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper extends BaseMapper<DishFlavor> {

    /**
     * 批量插入口味数据
     * @param flavorList
     */
    @AutoFill(value = OperationType.INSERT)
    void insertBatch(List<DishFlavor> flavorList);

    /**
     * 根据菜品id查询对应的口味数据
     * @param id
     **/
    void deleteByDishId(Long id);

    /**
     * 根据菜品id查询对应的口味数据
     * @param id
     * @return
     */
    @Select("select * from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> getByDishId(Long id);
}
