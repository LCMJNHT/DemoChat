# ChatBot 真实服务器连接与部署说明

## 1. 本地调试

启动后端：

```bash
./gradlew :backend:bootRun
```

默认使用 H2 内存数据库，接口地址：

```text
http://127.0.0.1:8080/api/v1
```

Android 模拟器访问电脑本机服务时使用：

```text
http://10.0.2.2:8080/api/v1/
```

项目已经把这个地址配置为默认 `CHATBOT_BASE_URL`。

## 2. 账号和聊天接口

注册：

```bash
curl -X POST http://127.0.0.1:8080/api/v1/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"demo@example.com","username":"demo","password":"123456"}'
```

登录：

```bash
curl -X POST http://127.0.0.1:8080/api/v1/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"account":"demo","password":"123456"}'
```

拿到 `token` 后，请求会话接口：

```bash
curl http://127.0.0.1:8080/api/v1/conversations \
  -H "Authorization: Bearer <token>"
```

## 3. 远端服务器部署

推荐申请一台 Ubuntu LTS 云服务器，开放安全组端口：

- `22`: SSH
- `80`: HTTP，用于证书申请和跳转
- `443`: HTTPS

服务器安装 Docker 和 Docker Compose 后：

```bash
cd deploy
cp .env.example .env
```

编辑 `.env`：

```text
POSTGRES_PASSWORD=强密码
JWT_SECRET=长随机字符串
LLM_API_KEY=你的大模型 API Key
LLM_MODEL=gpt-4.1-mini
```

编辑 `deploy/nginx/chatbot.conf`，把 `api.your-domain.com` 改成真实域名。

启动服务：

```bash
docker compose up -d --build
```

## 4. Android 连接远端

构建时指定后端地址：

```bash
./gradlew :app:assembleDebug -PCHATBOT_BASE_URL=https://api.your-domain.com/api/v1/
```

注意：

- `CHATBOT_BASE_URL` 必须以 `/` 结尾。
- 正式环境只把大模型 Key 放在后端 `.env`。
- Android 本地 Key 只允许 debug 临时调试，不要提交到 Git。
