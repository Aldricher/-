package com.bf.service.dp_service.impl;

import com.bf.service.dp_service.IAiService;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.springframework.http.MediaType;

/**
 * 用户端 AI 服务实现
 */
@Service
public class AiServiceImpl implements IAiService {
    @Resource
    private InMemoryChatMemory chatMemory;
    @Resource
    private ChatClient userChatClient;

    @Override
    public SseEmitter chat(String message, String sessionId) {
        //创建一个 SSE 发射器，超时时间设置为 3 分钟。如果 3 分钟内没有完成响应，连接将自动断开
        SseEmitter emitter = new SseEmitter(180_000L);
        //使用 ChatClient + MessageChatMemoryAdvisor 实现多轮对话，流式写入 emitter
        userChatClient.prompt()
                .user(message)//输入用户说的话
                //MessageChatMemoryAdvisor：自动把历史消息带入每次请求
                //  - chatMemory：存储历史的容器（按 sessionId 分区）
                //  - sessionId：哪个用户的会话（比如用 userId 或 UUID）
                //  - 10：最多携带最近 10 条历史消息，避免 token 超限
                .advisors( new MessageChatMemoryAdvisor(chatMemory,sessionId,10))
                .stream().content()//流式输出
                .doOnNext(chunk -> {          // chunk = 每次流出的一小段文字，比如 "你好" 或 "，"
                    try {
                        emitter.send(chunk);  // 把这段文字立刻推给前端（SSE推送）
                    } catch (Exception e) {
                        emitter.completeWithError(e);  // 推送失败就关闭连接并报错
                    }
                })
                .doOnComplete(emitter::complete)// 生成结束，关闭连接
                .doOnError(emitter::completeWithError)
                .subscribe();// 异步执行，不阻塞线程
        return emitter;
    }

    @Override
    public SseEmitter generateBlogContent(String title, String shopName, String keywords) {
        SseEmitter emitter = new SseEmitter(180_000L);
        //构建 Prompt，调用 ChatClient 流式生成食评内容
         String prompt = String.format("请为店铺【%s】写一篇关于【%s】的食评，关键词：%s 要求句子优美，可以吸引顾客观看", shopName, title, keywords);
        userChatClient.prompt()
                .user(prompt)
                .stream()
                .content()
                .doOnNext(chunk-> {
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
