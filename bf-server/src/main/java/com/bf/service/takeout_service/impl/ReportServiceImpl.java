package com.bf.service.takeout_service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.dto.GoodsSalesDTO;
import com.bf.entity.Orders;
import com.bf.mapper.takeout_mapper.OrderMapper;
import com.bf.mapper.takeout_mapper.TakeUserMapper;
import com.bf.service.takeout_service.ReportService;
import com.bf.vo.OrderReportVO;
import com.bf.vo.SalesTop10ReportVO;
import com.bf.vo.TurnoverReportVO;
import com.bf.vo.UserReportVO;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl extends ServiceImpl<OrderMapper, Orders> implements ReportService {

    @Resource
    private OrderMapper orderMapper;
    @Resource
    private TakeUserMapper takeUserMapper;

    /**
     * 营业额统计
     * @param begin
     * @param end
     */
    @Override
    @Cacheable(value = "report:turnover",key="#begin + '-' + #end")
    public TurnoverReportVO getTurnover(LocalDate begin, LocalDate end) {
        //先得到区间所有时间
        List<LocalDate> dateList = getDateList(begin, end);
        //查询order表 找已经完成的订单 得到营业额
        List<Double> turnoverList = new ArrayList<>();
        for(LocalDate date: dateList)
        {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map<Object, Object> map=new HashMap<>();
            map.put("beginTime",beginTime);
            map.put("endTime",endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
            turnoverList.add(turnover);
        }
        //返回
        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .turnoverList(StringUtils.join(turnoverList,","))
                .build();
    }

    /**
     * 用户统计
     * @param begin
     * @param end
     */
    @Override
    @Cacheable(value = "report:statistics",key="#begin + '-' + #end")
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        //先得到区间所有时间
        List<LocalDate> dateList = getDateList(begin, end);
        List<Integer> totalUserList = new ArrayList<>();//用户总量
        List<Integer> newUserList = new ArrayList<>();//新增用户
        for(LocalDate date: dateList)
        {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            //查询 user 表 得到累计用户量 (截止到当天的总用户)
            Integer totalUser = takeUserMapper.getUserCount(null, endTime);
            totalUserList.add(totalUser != null ? totalUser : 0);
            //查询 user 表 得到新增用户量 (当天新增)
            Integer newUser = takeUserMapper.getUserCount(beginTime, endTime);
            newUserList.add(newUser != null ? newUser : 0);
        }
        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .totalUserList(StringUtils.join(totalUserList,","))
                .newUserList(StringUtils.join(newUserList,","))
                .build();
    }

    /**
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    @Cacheable(value = "report:orderStatistics",key="#begin + '-' + #end")
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        //先得到区间所有时间
        List<LocalDate> dateList = getDateList(begin, end);
        List<Integer> orderCountList = new ArrayList<>();//每日订单数
        Integer totalOrderCount=0;//订单总数
        List<Integer> validOrderCountList = new ArrayList<>();//每日有效订单数
        Integer validOrderCount=0;//有效订单数
        for(LocalDate date: dateList)
        {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map<Object, Object> map=new HashMap<>();
            map.put("beginTime",beginTime);
            map.put("endTime",endTime);
            //查询 order 表 得到每日订单数
            Integer orderCount = orderMapper.countByMap(map);
            orderCountList.add(orderCount != null ? orderCount : 0);
            totalOrderCount+=orderCount != null ? orderCount : 0;
            //查询 order 表 得到每日有效订单数 (状态为已完成的订单)
            map.put("status", Orders.COMPLETED);
            Integer validOrderCountByMap = orderMapper.countByMap(map);
            validOrderCountList.add(validOrderCountByMap != null ? validOrderCountByMap : 0);
            validOrderCount+=validOrderCountByMap != null ? validOrderCountByMap : 0;
        }
        //得到订单完成率
        Double orderCompletionRate=0.0;
        if(totalOrderCount!=0)
        {
            orderCompletionRate=validOrderCount*1.0/totalOrderCount;
        }
        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList,","))
                .orderCountList(StringUtils.join(orderCountList,","))
                .validOrderCountList(StringUtils.join(validOrderCountList,","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    /**
     * 查询指定时间区间内的销量排名top10
     * @param begin
     * @param end
     * @return
     * */
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end){
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);
        List<GoodsSalesDTO> goodsSalesDTOList = orderMapper.getSalesTop10(beginTime, endTime);

        String nameList = StringUtils.join(goodsSalesDTOList.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList()),",");
        String numberList = StringUtils.join(goodsSalesDTOList.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList()),",");

        return SalesTop10ReportVO.builder()
                .nameList(nameList)
                .numberList(numberList)
                .build();
    }

    /**
     * 得到时间区间内的所有日期
     */
    public List<LocalDate> getDateList(LocalDate begin, LocalDate end) {
        //先得到区间所有时间
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!end.equals(begin))
        {
            begin=begin.plusDays(1);
            dateList.add(begin);
        }
        return dateList;
    }
}
