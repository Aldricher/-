package com.bf.service.dp_service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * 用户端 AI 服务接口
 * 具体 ChatClient 调用逻辑请在 AiServiceImpl 中实现
 */
public interface IAiService {

    /**
     * 多轮对话
     * @param message   用户消息
     * @param sessionId 会话ID（用于隔离不同用户的对话历史）
     * @return SSE 流
     */
    SseEmitter chat(String message, String sessionId);

    /**
     * 生成食评内容
     * @param title     标题
     * @param shopName  店铺名称
     * @param keywords  关键词（逗号分隔）
     * @return SSE 流
     */
    SseEmitter generateBlogContent(String title, String shopName, String keywords);
}
