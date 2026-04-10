package com.bf.config;


import com.bf.service.takeout_service.ReportService;
import com.bf.vo.OrderReportVO;
import com.bf.vo.SalesTop10ReportVO;
import com.bf.vo.TurnoverReportVO;
import com.bf.vo.UserReportVO;
import jakarta.annotation.Resource;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class AiTools {

    @Resource
    private ReportService reportService;


    @Tool(description = "查询近N天的营业额数据，返回每日营业额列表")
    public TurnoverReportVO getTurnover(@ToolParam( description = "查询天数，默认30") int days)
    {
        LocalDate end=LocalDate.now();
        return reportService.getTurnover(end.minusDays(days),end);
    }
    @Tool(description = "查询近N天的订单数据，包含订单总数和完成率")
    public OrderReportVO getOrderStatistics(@ToolParam(description = "查询天数，默认30") int days) {
        LocalDate end = LocalDate.now();
        return reportService.getOrderStatistics(end.minusDays(days), end);
    }

    @Tool(description = "查询近N天的用户数据，包含新增用户和总用户数")
    public UserReportVO getUserStatistics(@ToolParam(description = "查询天数，默认30") int days) {
        LocalDate end = LocalDate.now();
        return reportService.getUserStatistics(end.minusDays(days), end);
    }

    @Tool(description = "查询近N天销售额最高的菜品Top10")
    public SalesTop10ReportVO getSalesTop10(@ToolParam(description = "查询天数，默认30") int days) {
        LocalDate end = LocalDate.now();
        return reportService.getSalesTop10(end.minusDays(days), end);
    }

}
