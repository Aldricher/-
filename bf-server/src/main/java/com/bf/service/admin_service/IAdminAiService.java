package com.bf.service.admin_service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 管理端 AI 服务接口
 * 具体 ChatClient 调用逻辑请在 AdminAiServiceImpl 中实现
 */
public interface IAdminAiService {

    /**
     * 生成菜品描述文案
     * @param dishName     菜品名称
     * @param categoryName 分类名称
     * @param price        价格
     * @return SSE 流
     */
    SseEmitter generateDishDesc(String dishName, String categoryName, String price);

    /**
     * 销售数据分析建议
     * 后端自动查询近30天订单数据作为上下文
     * @return SSE 流
     */
    SseEmitter salesAnalysis();

    /**
     * 商家智能问答
     * @param message   用户消息
     * @param sessionId 会话ID
     * @return SSE 流
     */
    SseEmitter chat(String message, String sessionId);
}
