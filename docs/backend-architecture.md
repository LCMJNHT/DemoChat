# ChatBot 后端项目架构文档

## 1. 后端定位

当前后端位于 `backend/`，是一个独立的 Spring Boot 服务，负责给 Android App 提供真实联网能力。

整体链路：

```text
Android App
  -> Retrofit / OkHttp
  -> Spring Boot Backend
  -> PostgreSQL / H2
  -> OpenAI-compatible LLM API
```

后端主要职责：

- 管理用户账号注册、登录和 JWT 鉴权。
- 管理聊天会话和聊天消息。
- 保存聊天记录到数据库。
- 代理调用大模型 API，避免 Android App 暴露生产 API Key。
- 提供 Docker 部署入口，便于部署到云服务器。

## 2. 技术栈

| 类型 | 技术 |
| --- | --- |
| Web 框架 | Spring Boot |
| HTTP API | Spring Web MVC |
| 安全认证 | Spring Security + 自定义 JWT |
| 数据访问 | Spring Data JPA |
| 数据库迁移 | Flyway |
| 本地数据库 | H2 内存数据库 |
| 生产数据库 | PostgreSQL |
| 大模型请求 | Spring WebClient |
| 部署 | Docker / Docker Compose / Nginx |
| JDK | Java 21 |

## 3. 目录结构

```text
backend/
  build.gradle.kts
  Dockerfile
  src/main/java/com/example/chatbotbackend/
    ChatbotBackendApplication.java
    auth/
    chat/
    common/
    config/
    llm/
  src/main/resources/
    application.yml
    db/migration/
      V1__initial_schema.sql
```

包职责：

| 包 | 作用 |
| --- | --- |
| `auth` | 账号、登录、注册、用户实体、JWT token 生成 |
| `chat` | 会话、消息、聊天业务流程、聊天 API |
| `common` | 通用注解、异常处理、健康检查 |
| `config` | Spring Security、JWT 过滤器、MVC 参数解析配置 |
| `llm` | 大模型客户端抽象和 OpenAI-compatible 实现 |

## 4. 根目录文件

### `backend/build.gradle.kts`

后端 Gradle 构建脚本。

主要作用：

- 应用 `java`、`spring-boot`、`spring-dependency-management` 插件。
- 指定 Java 21 toolchain。
- 引入 Spring Web、Security、JPA、Validation、WebFlux、Flyway、H2、PostgreSQL 等依赖。
- 配置测试任务使用 JUnit Platform。

管理建议：

- 新增 Spring 依赖时，优先在 `gradle/libs.versions.toml` 统一声明版本或依赖别名。
- 后端专用依赖只放在 `backend/build.gradle.kts`，不要放到 Android `app` 模块。

### `backend/Dockerfile`

后端 Docker 镜像构建文件。

主要作用：

- 第一阶段使用 Gradle + JDK 21 编译 `:backend:bootJar`。
- 第二阶段使用轻量 JRE 运行 jar。
- 对外暴露 `8080` 端口。

管理建议：

- 生产环境不要把 `.env`、API Key、数据库密码写进 Dockerfile。
- 镜像只负责打包程序，运行时配置通过环境变量注入。

## 5. 应用入口

### `ChatbotBackendApplication.java`

Spring Boot 启动入口。

作用：

- 标记 `@SpringBootApplication`。
- 调用 `SpringApplication.run(...)` 启动后端服务。

一般不需要频繁修改。新增业务代码时，放到对应业务包即可。

## 6. `auth` 账号模块

### `UserAccount.java`

用户数据库实体，对应 `users` 表。

字段：

| 字段 | 作用 |
| --- | --- |
| `id` | 用户唯一 ID，UUID |
| `email` | 邮箱，唯一 |
| `username` | 用户名，唯一 |
| `passwordHash` | BCrypt 后的密码摘要 |
| `createdAt` | 创建时间 |
| `updatedAt` | 更新时间 |

注意：

- 这里永远不保存明文密码。
- 登录校验使用 `passwordHash` 和 `PasswordEncoder.matches(...)`。

### `UserAccountRepository.java`

用户表的数据访问接口，继承 `JpaRepository`。

当前方法：

| 方法 | 作用 |
| --- | --- |
| `findByEmailOrUsername(...)` | 登录时允许用户用邮箱或用户名登录 |
| `existsByEmailOrUsername(...)` | 注册前检查账号是否已存在 |

### `AuthDtos.java`

账号模块的请求和响应 DTO 集合。

包含：

| DTO | 作用 |
| --- | --- |
| `RegisterRequest` | 注册请求体 |
| `LoginRequest` | 登录请求体 |
| `UserResponse` | 返回给客户端的用户信息 |
| `AuthResponse` | 登录/注册成功后返回 token 和用户信息 |

设计目的：

- 避免直接把 JPA Entity 暴露给 Android。
- 控制接口返回字段，防止泄漏 `passwordHash`。

### `TokenService.java`

JWT-like token 生成和校验服务。

作用：

- 根据用户 ID 生成 token。
- 校验 token 签名和过期时间。
- 从 token 中解析当前用户 ID。

配置项：

| 配置 | 默认值 | 作用 |
| --- | --- | --- |
| `app.jwt.secret` | `dev-secret-change-me` | token 签名密钥 |
| `app.jwt.ttl-seconds` | `604800` | token 有效期，默认 7 天 |

生产注意：

- 必须通过 `JWT_SECRET` 环境变量设置强随机字符串。
- 不要使用默认值上线。

### `AuthService.java`

账号业务服务。

主要流程：

- 注册：检查账号是否存在 -> BCrypt 加密密码 -> 保存用户 -> 返回 token。
- 登录：按邮箱或用户名查用户 -> 校验密码 -> 返回 token。
- 当前用户：按 token 解析出的 userId 查询用户信息。

这是账号模块的业务核心，Controller 不直接操作数据库。

### `AuthController.java`

账号 API 控制器，路径前缀：

```text
/api/v1/auth
```

当前接口：

| 方法 | 路径 | 是否需要登录 | 作用 |
| --- | --- | --- | --- |
| `POST` | `/register` | 否 | 注册账号 |
| `POST` | `/login` | 否 | 登录账号 |
| `GET` | `/me` | 是 | 获取当前登录用户 |

## 7. `chat` 聊天模块

### `ConversationEntity.java`

会话数据库实体，对应 `conversations` 表。

字段：

| 字段 | 作用 |
| --- | --- |
| `id` | 会话 ID |
| `userId` | 会话所属用户 |
| `title` | 会话标题 |
| `lastMessage` | 最后一条消息摘要 |
| `pinned` | 是否置顶 |
| `createdAt` | 创建时间 |
| `updatedAt` | 更新时间 |
| `deletedAt` | 软删除时间 |

重要方法：

| 方法 | 作用 |
| --- | --- |
| `markDeleted()` | 软删除会话 |
| `rename(...)` | 修改会话标题 |
| `updateAfterAssistantReply(...)` | 发送消息后更新标题、摘要、更新时间 |

### `MessageEntity.java`

消息数据库实体，对应 `messages` 表。

字段：

| 字段 | 作用 |
| --- | --- |
| `id` | 消息 ID |
| `conversationId` | 所属会话 ID |
| `role` | 消息角色，用户或助手 |
| `content` | 消息内容 |
| `status` | 消息状态 |
| `createdAt` | 创建时间 |

### `ChatRole.java`

消息角色枚举。

当前值：

| 值 | 作用 |
| --- | --- |
| `USER` | 用户消息 |
| `ASSISTANT` | 助手消息 |

发送给 Android 时会转换为已有模型使用的字符串：

```text
User
Assistant
```

### `MessageStatus.java`

消息状态枚举。

当前值：

| 值 | 作用 |
| --- | --- |
| `SENDING` | 发送中，预留 |
| `SENT` | 已发送 |
| `FAILED` | 发送失败 |

发送给 Android 时会转换为：

```text
Sending
Sent
Failed
```

### `ConversationRepository.java`

会话表数据访问接口。

当前方法：

| 方法 | 作用 |
| --- | --- |
| `findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(...)` | 查询当前用户未删除的会话列表 |
| `findByIdAndUserIdAndDeletedAtIsNull(...)` | 查询当前用户拥有的指定会话 |

关键点：

- 所有会话查询都带 `userId`。
- 这样可以避免用户访问别人的聊天记录。

### `MessageRepository.java`

消息表数据访问接口。

当前方法：

| 方法 | 作用 |
| --- | --- |
| `findByConversationIdOrderByCreatedAtAsc(...)` | 查询某个会话的完整消息历史 |

### `ChatDtos.java`

聊天模块 DTO 集合。

包含：

| DTO | 作用 |
| --- | --- |
| `ConversationResponse` | 返回给 Android 的会话对象 |
| `MessageResponse` | 返回给 Android 的消息对象 |
| `SendMessageRequest` | 发送消息请求体 |
| `UpdateConversationRequest` | 更新会话标题请求体 |

这些字段和 Android 端 `Conversation`、`ChatMessage` 模型保持语义一致。

### `ChatService.java`

聊天业务核心服务。

当前能力：

- 查询会话列表。
- 创建新会话。
- 获取会话详情。
- 发送消息并调用大模型。
- 重命名会话。
- 软删除会话。

发送消息流程：

```text
1. 校验 conversationId 是否属于当前 userId
2. 保存用户消息 USER / SENT
3. 查询当前会话历史消息
4. 转换为 LlmMessage
5. 调用 LlmClient
6. 保存助手消息 ASSISTANT / SENT 或 FAILED
7. 更新会话标题、lastMessage、updatedAt
8. 返回完整会话详情
```

关键安全点：

- `getOwnedConversation(...)` 会同时校验 `conversationId` 和 `userId`。
- Controller 不直接信任客户端传入的 userId，用户 ID 来自 token。

### `ConversationController.java`

聊天 API 控制器，路径前缀：

```text
/api/v1/conversations
```

当前接口：

| 方法 | 路径 | 作用 |
| --- | --- | --- |
| `GET` | `/` | 获取当前用户会话列表 |
| `POST` | `/` | 创建新会话 |
| `GET` | `/{conversationId}` | 获取会话详情 |
| `POST` | `/{conversationId}/messages` | 发送消息并获取助手回复 |
| `PATCH` | `/{conversationId}` | 修改会话标题 |
| `DELETE` | `/{conversationId}` | 软删除会话 |

所有接口都需要登录。

## 8. `llm` 大模型模块

### `LlmMessage.java`

大模型消息 DTO。

字段：

| 字段 | 作用 |
| --- | --- |
| `role` | 大模型接口角色，如 `user`、`assistant` |
| `content` | 消息正文 |

### `LlmClient.java`

大模型客户端抽象接口。

当前方法：

```java
String chat(List<LlmMessage> messages);
```

设计目的：

- `ChatService` 只依赖接口，不绑定具体模型厂商。
- 后续可新增其他实现，例如 `DeepSeekLlmClient`、`QwenLlmClient`、`MockLlmClient`。

### `OpenAiCompatibleLlmClient.java`

OpenAI-compatible 大模型实现。

作用：

- 从配置读取 `llm.base-url`、`llm.api-key`、`llm.model`。
- 使用 `WebClient` 请求 `/chat/completions`。
- 解析 `choices[0].message.content` 作为助手回复。
- 如果没有配置 API Key，返回本地 fallback 文案，方便调试。

配置项：

| 环境变量 | application.yml 配置 | 作用 |
| --- | --- | --- |
| `LLM_BASE_URL` | `llm.base-url` | 大模型服务地址 |
| `LLM_API_KEY` | `llm.api-key` | 大模型 API Key |
| `LLM_MODEL` | `llm.model` | 模型名称 |

生产注意：

- `LLM_API_KEY` 只能配置在后端服务器。
- 不要把生产 Key 写进 Android App 或 Git 仓库。

## 9. `config` 配置模块

### `SecurityConfig.java`

Spring Security 配置。

当前规则：

- 关闭 CSRF，因为后端使用无状态 token API。
- Session 策略为 `STATELESS`。
- 允许匿名访问：
  - `/api/v1/auth/login`
  - `/api/v1/auth/register`
  - `/health`
- 其他接口必须登录。
- 把 `JwtAuthenticationFilter` 加到 Spring Security 过滤链中。
- 提供 `BCryptPasswordEncoder`。

### `JwtAuthenticationFilter.java`

JWT 请求过滤器。

作用：

- 读取请求头：

```text
Authorization: Bearer <token>
```

- 调用 `TokenService.verify(...)` 校验 token。
- 校验成功后，把用户 ID 放入 Spring Security 上下文。

后续 Controller 可通过 `@CurrentUser UUID userId` 获取当前用户。

### `WebConfig.java`

Spring MVC 配置。

作用：

- 注册 `CurrentUserArgumentResolver`。
- 让 Controller 方法可以直接写：

```java
public ConversationResponse create(@CurrentUser UUID userId)
```

## 10. `common` 通用模块

### `CurrentUser.java`

自定义参数注解。

作用：

- 标记 Controller 参数需要注入当前登录用户 ID。

### `CurrentUserArgumentResolver.java`

`@CurrentUser` 的参数解析器。

作用：

- 从 Spring Security 上下文读取当前登录用户。
- 转换成 `UUID` 注入到 Controller 参数。

### `ApiExceptionHandler.java`

统一异常处理器。

当前处理：

| 异常 | HTTP 状态 | 返回 |
| --- | --- | --- |
| `IllegalArgumentException` | 400 | `{"message":"..."}` |
| `MethodArgumentNotValidException` | 400 | `{"message":"Invalid request"}` |
| `IllegalStateException` | 503 | `{"message":"..."}` |

作用：

- 避免异常堆栈直接暴露给客户端。
- 让 Android 端可以统一读取 `message`。

### `HealthController.java`

健康检查接口。

路径：

```text
GET /health
```

返回：

```json
{"status":"ok"}
```

用途：

- 本地调试确认后端启动成功。
- 云服务器、Nginx、负载均衡可用它做健康检查。

## 11. 配置文件

### `application.yml`

后端运行配置。

主要配置：

| 配置 | 默认值 | 说明 |
| --- | --- | --- |
| `server.port` | `8080` | 后端监听端口 |
| `spring.datasource.url` | H2 内存库 | 数据库地址 |
| `spring.jpa.hibernate.ddl-auto` | `validate` | 只校验表结构，不自动改表 |
| `spring.flyway.enabled` | `true` | 启用 Flyway 迁移 |
| `app.jwt.secret` | `dev-secret-change-me` | JWT 签名密钥 |
| `app.jwt.ttl-seconds` | `604800` | token 有效期 |
| `llm.base-url` | `https://api.openai.com/v1` | 大模型 API 地址 |
| `llm.api-key` | 空 | 大模型 Key |
| `llm.model` | `gpt-4.1-mini` | 默认模型 |

环境变量映射：

```text
SERVER_PORT
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
JWT_SECRET
JWT_TTL_SECONDS
LLM_BASE_URL
LLM_API_KEY
LLM_MODEL
```

## 12. 数据库迁移

### `V1__initial_schema.sql`

初始化数据库结构。

创建表：

| 表 | 作用 |
| --- | --- |
| `users` | 用户账号 |
| `conversations` | 聊天会话 |
| `messages` | 聊天消息 |
| `llm_request_logs` | 大模型请求日志预留表 |

创建索引：

| 索引 | 作用 |
| --- | --- |
| `idx_conversations_user_updated` | 按用户查询会话列表并按更新时间排序 |
| `idx_messages_conversation_created` | 查询会话消息并按创建时间排序 |

管理规则：

- 不要直接修改已经上线执行过的 `V1__initial_schema.sql`。
- 后续数据库变更新增 `V2__xxx.sql`、`V3__xxx.sql`。
- Entity 字段变化必须同步新增迁移脚本。

## 13. 主要业务调用链

### 登录调用链

```text
AuthController.login
  -> AuthService.login
  -> UserAccountRepository.findByEmailOrUsername
  -> PasswordEncoder.matches
  -> TokenService.createToken
  -> AuthResponse
```

### 发送消息调用链

```text
ConversationController.sendMessage
  -> @CurrentUser 注入 userId
  -> ChatService.sendMessage
  -> ConversationRepository 校验会话归属
  -> MessageRepository 保存用户消息
  -> MessageRepository 查询历史消息
  -> LlmClient.chat
  -> MessageRepository 保存助手消息
  -> ConversationEntity.updateAfterAssistantReply
  -> ConversationResponse
```

### 鉴权调用链

```text
HTTP Request
  -> JwtAuthenticationFilter
  -> TokenService.verify
  -> SecurityContextHolder 保存 userId
  -> CurrentUserArgumentResolver
  -> Controller 获取 @CurrentUser UUID userId
```

## 14. 维护和扩展建议

### 新增一个后端接口

推荐顺序：

1. 在对应模块新增 Request/Response DTO。
2. 在 Service 中实现业务逻辑。
3. 在 Repository 中新增必要查询。
4. 在 Controller 中暴露 API。
5. 如果涉及数据库字段，新增 Flyway migration。
6. 补充文档和测试。

### 更换大模型供应商

推荐做法：

1. 保留 `LlmClient` 接口。
2. 新增一个实现类，例如 `DeepSeekLlmClient`。
3. 用配置或 Spring Profile 控制启用哪个实现。
4. 不要让 `ChatService` 直接依赖某个厂商的 HTTP 格式。

### 增加流式回复

推荐新增接口：

```text
POST /api/v1/conversations/{conversationId}/messages/stream
```

可以使用 SSE：

```text
text/event-stream
```

注意：

- 数据库存储仍应保存最终完整助手消息。
- Android 端需要新增流式读取逻辑。

### 增加消息重试

推荐做法：

- 在 `messages` 表中继续使用 `status` 字段。
- 失败消息标记为 `FAILED`。
- 新增重试接口，例如：

```text
POST /api/v1/conversations/{conversationId}/messages/{messageId}/retry
```

## 15. 本地运行和验证

编译：

```bash
./gradlew :backend:compileJava
```

启动：

```bash
./gradlew :backend:bootRun
```

健康检查：

```bash
curl http://127.0.0.1:8080/health
```

注册账号：

```bash
curl -X POST http://127.0.0.1:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"demo@example.com","username":"demo","password":"123456"}'
```

登录后拿到 token，再请求会话接口：

```bash
curl http://127.0.0.1:8080/api/v1/conversations \
  -H "Authorization: Bearer <token>"
```

## 16. 管理注意事项

- 生产环境必须设置 `JWT_SECRET`，不要使用默认值。
- 生产环境必须设置 `LLM_API_KEY`，否则只会返回 fallback 文案。
- 不要提交 `deploy/.env`。
- 不要把数据库密码、大模型 Key、JWT Secret 写进代码。
- 所有用户数据查询都必须带当前 `userId` 做隔离。
- 数据库结构变更通过 Flyway migration 管理。
- Android 正式环境只配置后端地址，不配置生产大模型 Key。
