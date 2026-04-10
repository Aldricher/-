package com.bf.mapper.takeout_mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.pagehelper.Page;
import com.bf.dto.GoodsSalesDTO;
import com.bf.dto.OrdersPageQueryDTO;
import com.bf.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Orders> {
    /**
     * 插入订单数据
     * @param orders
     */
    int insert(Orders orders);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 订单分页查询
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> papageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /*
    查询订单详情
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 各个状态的订单数量统计
     * @param toBeConfirmed
     * @return
     */
    @Select("select count(id) from orders where status=#{toBeConfirmed}")
    Integer countStatus(Integer toBeConfirmed);


    /*
    查询超时订单
     */
    @Select("select * from orders where status = #{pendingPayment} and order_time<#{time}")
    List<Orders> getByStatusAndOrderTime(Integer pendingPayment, LocalDateTime time);

    /**
     * 根据时间区间查询营业额
     * @param map
     * @return
     */
    Double sumByMap(Map map);

    /**
     * 根据时间区间查询订单数量
     * @param map
     * @return
     */

    Integer countByMap(Map map);

    /**
     * 查询指定时间区间内的销量排名top10
     * @param beginTime
     * @param endTime
     * @return
     */
    List<GoodsSalesDTO> getSalesTop10(LocalDateTime beginTime, LocalDateTime endTime);
}
