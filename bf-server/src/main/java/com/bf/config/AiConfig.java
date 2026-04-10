package com.bf.config;


import com.bf.advisor.RateLimitAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    /**
     * 用户端对话记忆（按 sessionId 隔离）
     * InMemoryChatMemory 是线程安全的，内部用 Map 存储每个 session 的历史消息
     */
    @Bean
    public InMemoryChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }

    /**
     * 用户端 ChatClient
     * defaultAdvisors：
     *   - SimpleLoggerAdvisor：打印完整 Prompt 和响应，方便调试（生产环境可移除）
     */
    @Bean
    public ChatClient userChatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("你是「乐享」美食点评平台的 AI 助手小乐。\n" +
                                "你了解平台上的店铺、菜品、用户食评信息。\n" +
                                "回答要简洁友好，优先基于平台数据回答，无数据时才给出通用建议。")
                .defaultAdvisors(
                          new SimpleLoggerAdvisor()
                        , new RateLimitAdvisor(5, 1000)
                )
                .build();
    }

    /**
     * 管理端 ChatClient
     * defaultAdvisors：
     *   - SimpleLoggerAdvisor：打印完整 Prompt 和响应，方便调试（生产环境可移除）
     */
    @Bean
    public ChatClient adminChatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem("你是餐饮商家智能经营助手。\n" +
                                "你可以查询营业额、订单数据、菜品销量等信息来辅助商家做经营决策。\n" +
                                "回答要专业、数据导向，给出具体可操作的建议。")
                .defaultAdvisors(
                          new SimpleLoggerAdvisor()
                        , new RateLimitAdvisor(5, 1000)
                )
                .build();
    }
}
