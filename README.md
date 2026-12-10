# 💬 Wild IM Backend

> 一款基于 Spring Boot 3 纯手工打磨的轻量级即时通讯（IM）系统后端。

本项目是我个人开发的 Wild IM 聊天系统后端（配套前端：[wild-im-frontend](https://github.com/h-129/wild-im-frontend)
）。在实现核心通讯与业务逻辑的同时，本项目高度注重代码的规范性与架构的整洁度，结合 WebSocket 长连接与策略模式，力求做到结构清晰、易于扩展、开箱即用。

## ✨ 项目亮点

- **⚡️ 现代化技术栈**：基于 Spring Boot 3.2.5 与 Java 17 构建，整合 MyBatis-Plus 3.5.17、MySQL 8.0 与 Redis，兼顾开发效率与运行性能。
- **🔌 完整的 WebSocket 通信机制**：基于一次性票据（Ticket）完成 WebSocket 鉴权握手，内置会话管理、心跳保活（Ping）与“正在输入”状态实时同步。
- **🧩 策略模式解耦核心业务**：通过**策略模式 + 工厂模式**拆分消息内容处理（文本/图片等）与消息推送（单聊/群聊），消除冗长的
  `if-else`，新增消息类型开闭友好。
- **🛡️ 安全可靠的认证体系**：集成 Auth0 Java-JWT 实现无状态 Token 认证，配合拦截器与 `ThreadLocal`（`UserHolder`）管理登录态，依托
  Spring Security Crypto 保障密码安全。
- **🎯 清晰的分层架构**：严格区分 `Entity / DTO / VO`、统一响应封装与全局异常处理，代码逻辑严密，拒绝臃肿的冗余配置。

## 📂 项目结构

```text
wild-im-backend
├── sql/
│   └── wild_im_init.sql                 # 数据库初始化脚本
├── src/main/java/cn/okcl/im/
│   ├── common/                          # 统一响应封装 (Result)
│   ├── config/                          # 框架配置 (MyBatis-Plus / Redis / WebSocket / MVC)
│   ├── constant/                        # 系统常量 (HTTP / Redis Key)
│   ├── controller/                      # 接口层 (认证 / 好友 / 群组 / 会话 / 消息 / WS票据)
│   ├── enums/                           # 业务状态与类型枚举
│   ├── exception/ & handler/            # 自定义业务异常与全局异常处理器
│   ├── interceptor/                     # 登录校验拦截器
│   ├── mapper/                          # MyBatis-Plus 持久层接口
│   ├── model/                           # 数据模型 (entity / dto / vo)
│   ├── properties/                      # 自定义配置属性 (JWT / 文件上传)
│   ├── service/                         # 业务逻辑层 (接口与实现)
│   ├── socket/                          # WebSocket 核心模块
│   │   ├── handler/                     # 实时事件处理器 (心跳 / 输入中)
│   │   └── ...                          # 端点、票据管理、会话管理、消息分发器
│   ├── strategy/                        # 设计模式实战 (策略 + 工厂)
│   │   ├── message/                     # 消息内容处理策略 (文本 / 图片)
│   │   └── push/                        # 消息推送策略 (单聊 / 群聊)
│   └── utils/                           # 工具类 (JWT / SpringContext / UserHolder)
├── src/main/resources/
│   ├── mapper/                          # MyBatis XML 映射文件
│   ├── application.yml                  # 主配置文件
│   └── logback-spring.xml               # 日志配置
└── pom.xml
```

## 🛠 技术栈

- **核心框架**：[Spring Boot 3.2.5](https://spring.io/projects/spring-boot)
- **开发语言**：Java 17
- **即时通讯**：Spring WebSocket
- **持久层框架**：[MyBatis-Plus 3.5.17](https://baomidou.com/)
- **数据存储**：MySQL 8.0+ / Redis
- **安全与加密**：Auth0 Java-JWT / Spring Security Crypto
- **JSON 解析**：[FastJson2](https://github.com/alibaba/fastjson2)
- **辅助工具**：Lombok / Apache Commons Lang3

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone [https://github.com/h-129/wild-im-backend.git](https://github.com/h-129/wild-im-backend.git)
cd wild-im-backend
```

### 2. 初始化数据库

执行 `sql/wild_im_init.sql` 创建数据库及表结构，并在 `src/main/resources/application.yml` 中修改你的 MySQL 与 Redis 连接配置。

### 3. 启动项目

```bash
mvn spring-boot:run
```
