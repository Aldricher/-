package com.bf.controller.dp;

import com.bf.service.dp_service.IAiService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class AiController {

    @Resource
    private IAiService aiService;

    /**
     * 多轮对话（SSE）
     * 请求体：{ "message": "...", "sessionId": "..." }
     */
    @PostMapping(value = "/chat")
    public SseEmitter chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        String sessionId = body.get("sessionId");
        return aiService.chat(message, sessionId);
    }

    /**
     * 生成食评内容（SSE）
     * 请求体：{ "title": "...", "shopName": "...", "keywords": "..." }
     */
    @PostMapping(value = "/blog/generate")
    public SseEmitter generateBlogContent(@RequestBody Map<String, String> body) {
        String title = body.get("title");
        String shopName = body.get("shopName");
        String keywords = body.get("keywords");
        return aiService.generateBlogContent(title, shopName, keywords);
    }
}
