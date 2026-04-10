package com.bf.service.admin_service.impl;

import com.bf.config.AiTools;
import com.bf.service.admin_service.IAdminAiService;
import com.bf.service.takeout_service.ReportService;
import com.bf.vo.OrderReportVO;
import com.bf.vo.TurnoverReportVO;
import com.bf.vo.UserReportVO;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.time.LocalDate;

/**
 * 管理端 AI 服务实现
 * 注入 ChatClient 并实现具体逻辑
 * 示例：
 *   @Resource
 *   private ChatClient chatClient;
 *   @Resource
 *   private ReportService reportService; // 用于获取销售数据
 */
@Service
public class AdminAiServiceImpl implements IAdminAiService {

    @Resource
    private ChatClient adminChatClient;
    @Resource
    private InMemoryChatMemory chatMemory;
    @Resource
    private AiTools aiTools;
    @Resource
    private ReportService reportService;

    @Override
    public SseEmitter generateDishDesc(String dishName, String categoryName, String price) {
        SseEmitter emitter = new SseEmitter(180_000L);
        //构建 Prompt，调用 ChatClient 流式生成菜品文案
        String prompt = String.format("请为菜品【%s】（分类：%s，价格：%s元）写一段吸引人的描述", dishName, categoryName, price);
        adminChatClient.prompt()
                .user(prompt)
                .stream()
                .content()
                .doOnNext(chunk->{
                    try {
                        emitter.send(chunk);
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                })
                .doOnComplete(emitter::complete)// 生成结束，关闭连接
                .doOnError(emitter::completeWithError)
                .subscribe();// 异步执行，不阻塞线程
        return emitter;
    }

    @Override
    public SseEmitter salesAnalysis() {
        SseEmitter emitter = new SseEmitter(180_000L);
        //1. 调用 ReportService 查询近30天销售数据
        //       2. 将数据拼入 Prompt 上下文
        //       3. 调用 ChatClient 流式输出分析建议
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(30);
        TurnoverReportVO turnover = reportService.getTurnover(start, end);
        OrderReportVO order = reportService.getOrderStatistics(start, end);
        UserReportVO user = reportService.getUserStatistics(start, end);

        // 第二步：拼 Prompt
        String prompt = String.format(
                "以下是餐厅近30天的经营数据，请给出专业的销售分析和经营建议：\n" +
                        "营业额数据：%s\n" +
                        "订单数据：%s\n" +
                        "用户数据：%s",
                turnover, order, user
        );
        adminChatClient.prompt()
                .user(prompt)
                .stream()
                .content()
                .doOnNext(chunk->{
                    try {
                        emitter.send(chunk);
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                })
                .doOnComplete(emitter::complete)// 生成结束，关闭连接
                .doOnError(emitter::completeWithError)
                .subscribe();
        return emitter;
    }

    @Override
    public SseEmitter chat(String message, String sessionId) {
        SseEmitter emitter = new SseEmitter(180_000L);
        // 使用 ChatClient + MessageChatMemoryAdvisor 实现多轮对话
        adminChatClient.prompt()
                .user(message)
                .tools(aiTools)
                .advisors(new MessageChatMemoryAdvisor(chatMemory,sessionId,10))
                .stream().content()
                .doOnNext(chunk->{
                    try {
                        emitter.send(chunk);
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                })
                .doOnComplete(emitter::complete)// 生成结束，关闭连接
                .doOnError(emitter::completeWithError)
                .subscribe();// 异步执行，不阻塞线程
        return emitter;
    }
}
