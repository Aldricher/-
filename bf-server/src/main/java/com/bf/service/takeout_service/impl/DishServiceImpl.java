package com.bf.service.takeout_service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.bf.constant.MessageConstant;
import com.bf.constant.StatusConstant;
import com.bf.dto.DishDTO;
import com.bf.dto.DishPageQueryDTO;
import com.bf.entity.Dish;
import com.bf.entity.DishFlavor;
import com.bf.exception.DeletionNotAllowedException;
import com.bf.mapper.takeout_mapper.DishFlavorMapper;
import com.bf.mapper.takeout_mapper.DishMapper;
import com.bf.mapper.takeout_mapper.SetmealDishMapper;
import com.bf.result.PageResult;
import com.bf.service.takeout_service.DishService;
import com.bf.vo.DishVO;
import org.springframework.beans.BeanUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class DishServiceImpl extends ServiceImpl<DishMapper, Dish> implements DishService {

    @Resource
    private DishMapper dishMapper;
    @Resource
    private DishFlavorMapper dishFlavorMapper;
    @Resource
    private SetmealDishMapper setmealDishMapper;
    /*
     新增菜品
     */
    @Transactional
    @Override
    public void saveWithFlavor(DishDTO dishDTO) {
        Dish dish=new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.insert(dish);
        Long id=dish.getId();//获取id
        List<DishFlavor> flavorList=dishDTO.getFlavors();
        if(flavorList!=null && flavorList.size()>0)
        {
            flavorList.forEach( dishFlavor -> dishFlavor.setDishId(id) );
        }
        dishFlavorMapper.insertBatch(flavorList);

    }

    /*
    菜品分页查询
     */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);//后绪步骤实现
        return new PageResult(page.getTotal(), page.getResult());
    }

    /*
    删除菜品
     */
    @Transactional
    @Override
    public void delete(List<Long> ids) {
        //判断当前菜品是否能够删除---是否存在起售中的菜品？？
        for(long id:ids)
        {
            Dish dish =dishMapper.getByid(id);
            if(dish.getStatus().equals(StatusConstant.ENABLE))
            {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }
        //判断当前菜品是否能够删除---是否被套餐关联了？？
        List<Long> setmealIds = setmealDishMapper.getSetmealIdsByDishIds(ids);
        if (setmealIds != null && setmealIds.size() > 0) {
            //当前菜品被套餐关联了，不能删除
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //删除菜品表中的菜品数据
        for (Long id : ids) {
            dishMapper.deleteById(id);//后绪步骤实现
            //删除菜品关联的口味数据
            dishFlavorMapper.deleteByDishId(id);//后绪步骤实现
        }

    }

    /*
    修改菜品的数据回显
     */
    @Transactional
    @Override
    public DishVO getByIdWithFlavor(Long id) {
        //查询菜品
        Dish dish= dishMapper.getByid(id);
        //查询菜品相关的口味
        List<DishFlavor> dishFlavors = dishFlavorMapper.getByDishId(id);
        DishVO dishVO= new DishVO();
        BeanUtils.copyProperties(dish,dishVO);
        dishVO.setFlavors(dishFlavors);
        return dishVO;
    }

    /*
    修改菜品
     */
    @Transactional
    @Override
    public void update(DishDTO dishDTO) {
        Dish dish=new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.update(dish);
        //删除原来的口味数据
        dishFlavorMapper.deleteByDishId(dishDTO.getId());
        //得到口味数据 重新插入
        List<DishFlavor> dishFlavors=dishDTO.getFlavors();
        if(dishFlavors!=null && dishFlavors.size()>0)
        {
            dishFlavors.forEach(dishFlavor ->dishFlavor.setDishId(dishDTO.getId()));
        }
        dishFlavorMapper.insertBatch(dishFlavors);
    }

    /*
    根据分类id查询菜品
     */
    @Override
    public List<Dish> list(Long categoryId) {
        Dish dish=Dish.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return dishMapper.list(dish);
    }
    /**
     * 条件查询菜品和口味
     * @param dish
     * @return
     */
    @Transactional
    public List<DishVO> listWithFlavor(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);

        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d : dishList) {
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            //根据菜品id查询对应的口味
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }

        return dishVOList;
    }

    /*
    菜品起售停售
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();
        dishMapper.update(dish);
    }
}
