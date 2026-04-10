package com.bf.controller.admin;

import com.bf.service.admin_service.IAdminAiService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;

@RestController
@RequestMapping("/admin/ai")
public class AdminAiController {

    @Resource
    private IAdminAiService adminAiService;

    /**
     * 生成菜品描述文案（SSE）
     * 请求体：{ "dishName": "...", "categoryName": "...", "price": "..." }
     */
    @PostMapping(value = "/dish/desc")
    public SseEmitter generateDishDesc(@RequestBody Map<String, String> body) {
        return adminAiService.generateDishDesc(
                body.get("dishName"),
                body.get("categoryName"),
                body.get("price")
        );
    }

    /**
     * 销售数据 AI 分析（SSE）
     */
    @GetMapping(value = "/sales/analysis")
    public SseEmitter salesAnalysis() {
        return adminAiService.salesAnalysis();
    }

    /**
     * 商家智能问答（SSE）
     * 请求体：{ "message": "...", "sessionId": "..." }
     */
    @PostMapping(value = "/chat", produces = "text/event-stream;charset=UTF-8")
    public SseEmitter chat(@RequestBody Map<String, String> body) {
        return adminAiService.chat(body.get("message"), body.get("sessionId"));
    }
}
