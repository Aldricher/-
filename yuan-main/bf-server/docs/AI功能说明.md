# Spring AI 功能集成说明

## 概述

本次在 blog-food-platform 项目中集成了 Spring AI 骨架，分两个方向：

1. **hmdp 用户端**：右下角悬浮 AI 助手（多轮对话）+ 博客编辑页 AI 写食评
2. **sky-admin 商家后台**：新增「AI 助手」菜单，包含菜品文案生成、销售分析、智能问答三个功能

---

## 配置方式

在启动服务前，需配置以下环境变量（或直接修改 `application.yml`）：

| 环境变量 | 说明 | 示例值 |
|----------|------|--------|
| `AI_API_KEY` | AI 服务商的 API Key | `sk-xxxxxxxx` |
| `AI_BASE_URL` | 兼容 OpenAI 协议的 base-url | `https://api.deepseek.com` |
| `AI_MODEL` | 使用的模型名称 | `deepseek-chat` |

**常见服务商配置参考：**

```yaml
# DeepSeek
#base-url: https://api.deepseek.com
#model: deepseek-chat

# 通义千问
#base-url: https://dashscope.aliyuncs.com/compatible-mode
#model: qwen-plus

# 智谱 GLM
base-url: https://open.bigmodel.cn/api/paas/v4
model: glm-4
```

---

## 新增文件清单

### 后端（骨架，含 TODO 注释）

| 文件路径 | 说明 |
|----------|------|
| `bf-server/src/main/java/com/bf/advisor/RateLimitAdvisor.java` | 高并发限流 Advisor —— LongAdder 分段计数 + 滑动窗口限流 + 定时清理 |
| `bf-server/src/main/java/com/bf/service/dp_service/IAiService.java` | 用户端 AI 服务接口 |
| `bf-server/src/main/java/com/bf/service/dp_service/impl/AiServiceImpl.java` | 用户端 AI 服务实现（含 TODO）|
| `bf-server/src/main/java/com/bf/controller/dp/AiController.java` | 用户端 AI 接口（`/ai/chat`、`/ai/blog/generate`）|
| `bf-server/src/main/java/com/bf/service/admin_service/IAdminAiService.java` | 管理端 AI 服务接口 |
| `bf-server/src/main/java/com/bf/service/admin_service/impl/AdminAiServiceImpl.java` | 管理端 AI 服务实现（含 TODO）|
| `bf-server/src/main/java/com/bf/controller/admin/AdminAiController.java` | 管理端 AI 接口（`/admin/ai/dish/desc`、`/admin/ai/sales/analysis`、`/admin/ai/chat`）|

### 前端（完整实现）

| 文件路径 | 说明 |
|----------|------|
| `front/src/utils/stream.js` | SSE 流式请求工具函数 |
| `front/src/hmdp/components/AiAssistant.vue` | hmdp 悬浮 AI 助手组件 |
| `front/src/sky-admin/views/ai/index.vue` | 管理后台 AI 助手页面 |

### 修改的文件

| 文件路径 | 改动说明 |
|----------|----------|
| `bf-server/pom.xml` | 添加 `spring-ai-openai-spring-boot-starter` 依赖 |
| `bf-server/src/main/resources/application.yml` | 添加 Spring AI 配置块 |
| `front/src/hmdp/App.vue` | 挂载 `<AiAssistant />` 全局组件 |
| `front/src/hmdp/views/blog/BlogEdit.vue` | 内容框下方添加「AI 帮我写」按钮 |
| `front/src/sky-admin/router/index.ts` | 注册 `/ai` 路由 |

---

## RateLimitAdvisor 核心实现解析

### 功能概述

`RateLimitAdvisor` 是一个基于**滑动窗口算法**的高并发限流器，实现了 Spring AI 的 `StreamAroundAdvisor` 接口，在 AI 请求流式响应前进行拦截和频率控制。

### 技术亮点

#### 1. **LongAdder 替代 AtomicLong**
```java
private final LongAdder counter = new LongAdder();
```
- **原理**：LongAdder 内部采用分段累加（Striped64），每个线程优先更新自己的 cell
- **优势**：高并发写多读少场景下，减少 CAS 竞争，提升吞吐
- **对比**：AtomicLong 单点 CAS 竞争激烈，性能下降明显

#### 2. **滑动时间窗口限流**
```java
// 窗口过期则重置，double-check 防止多线程重复重置
if (now - windowStart > windowMillis) {
    synchronized (this) {
        if (now - windowStart > windowMillis) {
            counter.reset();
            windowStart = now;
        }
    }
}
```
- **volatile 保证可见性**：`windowStart` 使用 volatile 修饰，对所有线程立即可见
- **double-check 机制**：synchronized 只在第一次检查过期后使用，粒度极小
- **超限回退**：超过阈值后 `counter.decrement()`，避免计数永远涨

#### 3. **ConcurrentHashMap 原子操作**
```java
Bucket bucket = buckets.computeIfAbsent(sessionId, k -> new Bucket());
```
- `computeIfAbsent` 是原子操作，高并发下不会重复创建 Bucket
- 每个 sessionId 对应独立的计数桶，实现细粒度限流

#### 4. **定时清理防泄漏**
```java
private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
    Thread t = new Thread(r, "rate-limit-cleaner");
    t.setDaemon(true);
    return t;
});
cleaner.scheduleAtFixedRate(this::cleanExpired, windowMillis, windowMillis, TimeUnit.MILLISECONDS);

// 清理超过 2 个窗口周期未活动的 Bucket
private void cleanExpired() {
    buckets.entrySet().removeIf(e -> now - e.getValue().windowStart > windowMillis * 2);
}
```
- 守护线程定时清理过期 Bucket，防止内存泄漏
- 清理策略：移除超过 2 个窗口周期未活跃的 session

#### 5. **最高优先级执行**
```java
@Override
public int getOrder() {
    return Integer.MIN_VALUE;  // 最先执行
}
```
- 在记忆/RAG Advisor 之前拦截，避免无效请求消耗资源

### 核心流程

```
请求到达 → aroundStream()
    ↓
获取 sessionId → computeIfAbsent 获取/创建 Bucket
    ↓
bucket.checkAndIncrement()
    ↓
检查窗口是否过期 → 是 → synchronized 重置计数器
    ↓
counter.increment() + sum()
    ↓
count > maxRequests？→ 是 → decrement() 并抛出异常
    ↓
否 → chain.nextAroundStream(request) 放行
```

### 使用示例

```java
@Bean
public RateLimitAdvisor rateLimitAdvisor() {
    // 每 60 秒最多 10 次请求
    return new RateLimitAdvisor(10, 60000);
}
```

### 设计模式

- **滑动窗口算法**：平滑突发流量，避免固定窗口的边界突变问题
- **分段锁思想**：LongAdder 内部分段，降低锁竞争
- **懒加载 + 惰性删除**：Bucket 按需创建，定时清理过期数据
- **双重检查锁**：窗口重置时的 double-check 优化

---

## 后端 TODO 位置说明

### 用户端：AiServiceImpl.java

- `chat()` 方法：注入 `ChatClient`，使用 `MessageChatMemoryAdvisor` 实现多轮对话，流式写入 `SseEmitter`
- `generateBlogContent()` 方法：根据 title/shopName/keywords 构建 Prompt，流式生成食评内容

### 管理端：AdminAiServiceImpl.java

- `generateDishDesc()` 方法：根据菜品信息构建 Prompt，生成描述文案
- `salesAnalysis()` 方法：注入 `ReportService`，查询近30天数据后拼入 Prompt，AI 输出经营建议
- `chat()` 方法：多轮对话，可注入菜单/营业状态作为 System Prompt 上下文

**ChatClient 注入示例：**
```java
@Resource
private ChatClient chatClient;

// 流式输出写入 SseEmitter 示例
public SseEmitter chat(String message, String sessionId) {
    SseEmitter emitter = new SseEmitter(180_000L);
    chatClient.prompt()
        .user(message)
        .stream()
        .content()
        .doOnNext(chunk -> {
            try { emitter.send(SseEmitter.event().data(chunk)); }
            catch (Exception e) { emitter.completeWithError(e); }
        })
        .doOnComplete(emitter::complete)
        .doOnError(emitter::completeWithError)
        .subscribe();
    return emitter;
}
```

---

## 前端 SSE 工具函数用法

文件：`front/src/utils/stream.js`

```js
import { streamFetch } from '@/utils/stream'

// POST 请求示例
const cancel = streamFetch(
  '/api/ai/chat',
  { message: '你好', sessionId: 'xxx' },
  (chunk) => { result.value += chunk },   // 每块内容回调
  () => { loading.value = false },         // 完成回调
  (err) => { console.error(err) },         // 错误回调
  { Authorization: token }                 // 额外请求头
)

// 中止请求
cancel()

// GET 请求示例
streamFetch('/api/admin/ai/sales/analysis', null, onChunk, onDone, onError, { token }, 'GET')
```

---

## 接口鉴权说明

| 接口前缀 | 拦截器 | 请求头字段 |
|----------|--------|------------|
| `/ai/**` | `LoginInterceptor`（dp 点评登录态）| `Authorization` |
| `/admin/ai/**` | `JwtTokenAdminInterceptor`（管理端 JWT）| `token` |




 ---
你的项目现状

这是一个外卖 + 点评双业务平台，Spring AI 已经有了基础实现：

┌────────────────────┬─────────────────────────────────────────────────────────────┐
│        模块        │                         已实现功能                          │
├────────────────────┼─────────────────────────────────────────────────────────────┤
│ AiConfig           │ 双 ChatClient Bean（用户端/管理端），System Prompt 角色定位 │
├────────────────────┼─────────────────────────────────────────────────────────────┤
│ AiTools            │ Function Calling — 4个业务工具（营业额/订单/用户/Top10）    │
├────────────────────┼─────────────────────────────────────────────────────────────┤
│ AiServiceImpl      │ 多轮对话 + 食评生成（SSE流式）                              │
├────────────────────┼─────────────────────────────────────────────────────────────┤
│ AdminAiServiceImpl │ 菜品文案生成 + 销售分析 + 带工具的智能问答                  │
└────────────────────┴─────────────────────────────────────────────────────────────┘

  ---
系统学习路线（结合你的项目）

第一阶段：Spring AI 核心概念（你已完成60%）

第1课 — ChatClient 基础 & System Prompt        ✅ AiConfig.java
第2课 — SSE 流式输出原理                        ✅ AiServiceImpl.java
第3课 — 多轮对话 & MessageChatMemoryAdvisor     ✅ chat() 方法
第4课 — Function Calling / @Tool               ✅ AiTools.java
第5课 — Advisor 机制（RAG、日志、限流）          已实现
第6课 — Structured Output（结构化输出）           不用实现

第二阶段：Spring AI 进阶（项目扩展）

第7课  — RAG（检索增强生成）：菜品知识库问答
第8课  — VectorStore：菜品/食评向量化存储
第9课  — Multimodal：菜品图片识别分析
第10课 — MCP（Model Context Protocol）集成

第三阶段：LangChain4j 对比学习

第11课 — LangChain4j 核心概念 vs Spring AI 对比
第12课 — AiServices（接口式编程）
第13课 — Memory & Chain
第14课 — LangChain4j RAG Pipeline
第15课 — 两者选型建议

  ---
我的教学方式

每节课我会：
1. 讲原理 — 这个概念是什么，解决什么问题
2. 看你的代码 — 你项目里哪里用到了，分析优缺点
3. 动手扩展 — 在你项目里加一个新功能来巩固




# Phase 2: Spring AI 进阶实现计划
2
3 ## Context
4
5 第二阶段包含 4 个进阶课题。第一阶段已完成基础的多轮对话 + SSE 流式 + Function Calling。现在开始逐课扩展。
6
7 ### 现有代码基础
8 - `AiConfig.java` — 两个 ChatClient Bean（用户端/管理端），各有 System Prompt 和 Advisor
9 - `AiTools.java` — 4 个 @Tool 函数（营业额/订单/用户/Top10），仅管理端使用
10 - `AiServiceImpl.java` — 用户端多轮对话 + 食评生成
11 - `AdminAiServiceImpl.java` — 管理端菜品文案生成 + 销售分析 + 带工具问答
12 - `pom.xml` — Spring AI 1.0.0-M6，使用 `spring-ai-openai-spring-boot-starter`
13
14 ---
15
16 ## 第7课 — RAG（检索增强生成）
17
18 ### 方案
19 在管理端 chat 中添加菜品知识查询工具，让用户端 AI 也能查询菜品库、店铺信息。同时给用户端 `AiServiceImpl` 添加 `@Tool` 支持。
20
21 ### 新增文件
22 1. `com.bf.config.UserAiTools.java` — 用户端工具类（按名称搜菜品、按名称搜店铺）
23
24 ### 修改文件
25 1. `com.bf.config.AiConfig.java` — 给 `userChatClient` 添加 `.tools(this.userAiTools)` 支持
26 2. `com.bf.service.dp_service.impl.AiServiceImpl.java` — `chat()` 方法中添加 `.tools(userAiTools)`
27
28 ---
29
30 ## 第8课 — VectorStore
31
32 ### 方案
33 使用 Spring AI 内置的 `SimpleVectorStore`（基于内存的向量存储，无需额外依赖）。将菜品描述数据灌入向量库，实现语义搜索。
34
35 ###新增文件
36 1. `com.bf.config.VectorStoreConfig.java` — 配置 SimpleVectorStore Bean 并启动时灌入菜品/食评数据
37 2. `com.bf.advisor.VectorStoreRAGAdvisor.java` — 自定义 RAG Advisor，自动检索向量库拼入上下文
38
39 ### 修改文件
40 1. `com.bf.config.AiConfig.java` — 注入 VectorStore RAG Advisor
41 2. `pom.xml` — 添加 Spring AI VectorStore 依赖（如使用 `spring-ai-client-chat`）
42
43 ---
44
45 ## 第9课 — Multimodal（多模态图片识别）
46
47 ### 方案
48 添加一个接口，上传菜品图片 URL 或 base64，AI 识别菜品类型、食材、卖相评价。
49
50 ### 新增文件
51 1. `com.bf.controller.dp.MultimodalController.java` — 图片识别接口
52 2. `com.bf.service.dp_service.IMultimodalService.java` — 多模态服务接口
53 3. `com.bf.service.dp_service.impl.MultimodalServiceImpl.java` — 使用支持 vision 的模型识别图片
54
55 ### 修改文件
56 1. `pom.xml` — 确认当前模型支持 vision（或切换到支持视觉的模型）
57
58 ---
59
60 ## 第10课 — MCP（Model Context Protocol）
61
62 ### 方案
63 使用 `spring-ai-mcp-client-spring-boot-starter` 连接外部 MCP 服务。
64
65 ### 新增文件
66 1. `pom.xml` — 添加 MCP 客户端依赖
67 2. `com.bf.config.McpConfig.java` — MCP 配置（外部服务地址）
68
69 ---
70
71 ## 验证方式
72 - 启动 bf-server，确认无报错
73 - 使用 curl/Postman 测试各接口 SSE 输出正常
74 - 检查向量库是否正常灌入数据（日志输出）
