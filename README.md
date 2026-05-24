# AI 智能客服电商平台

基于 **Spring Boot 3 + Vue 3 + AI 大模型** 的全栈电商平台，集成智能客服系统，支持豆包/通义千问大模型，提供自动意图识别、知识库检索（RAG）、转人工等能力。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.4.1、Java 21、MyBatis-Plus、MySQL 8.0+ |
| 前端 | Vue 3、Vite 4、Vant 4（移动端 UI）、Pinia、Axios |
| 认证 | Sa-Token（JWT 风格 Token） |
| AI | 豆包大模型 / 通义千问，支持 RAG 知识库检索 |
| 通信 | WebSocket（实时客服消息） |
| 存储 | MinIO（文件/图片存储） |
| 接口文档 | Knife4j（Swagger 增强） |
| 桌面端 | Electron（打包为 Windows exe） |

## 项目结构

```
ecommerce-ai-platform/
├── backend/                  # Spring Boot 后端
│   └── src/main/java/com/ecommerce/
│       ├── ai/               # AI 服务（意图识别、知识库、大模型调用）
│       ├── config/           # 配置类（CORS、MyBatis、Sa-Token、WebSocket）
│       ├── controller/       # 接口层
│       ├── dto/              # 数据传输对象
│       ├── entity/           # 实体类
│       ├── exception/        # 异常处理
│       ├── repository/       # MyBatis-Plus Mapper
│       ├── service/          # 业务逻辑层
│       └── vo/               # 视图对象
├── frontend/user-app/        # Vue 3 移动端前端
│   └── src/
│       ├── api/              # 接口请求
│       ├── components/       # 公共组件（AI 客服悬浮窗）
│       ├── router/           # 路由配置
│       ├── stores/           # Pinia 状态管理
│       ├── utils/            # 工具函数（Axios 封装）
│       └── views/            # 页面视图
├── database/                 # 数据库脚本
├── electron/                 # Electron 桌面端
└── 启动项目.bat               # 一键启动脚本
```

## 功能模块

### 用户端
- **首页** - 商品推荐、分类导航、搜索
- **商品** - 商品列表、详情、SKU 规格选择
- **购物车** - 加购、数量调整、全选/反选
- **订单** - 下单、订单列表、订单详情、订单状态追踪
- **收货地址** - 地址增删改查、默认地址设置
- **个人中心** - 用户信息、我的订单、收货地址

### AI 智能客服
- **意图识别** - 基于关键词匹配自动识别用户意图（订单查询、退款、商品咨询等）
- **知识库检索（RAG）** - 从知识库中检索相关问答，优先返回精准答案
- **大模型兜底** - 知识库无匹配时调用豆包/通义千问生成回复
- **转人工** - 识别"转人工"意图，切换至人工客服
- **敏感词过滤** - 自动过滤违规内容
- **会话摘要** - 自动生成对话摘要

### 后台管理（数据库已预留）
- 商家管理、商品管理、订单管理
- 客服知识库管理、工单系统
- 优惠券、营销活动

## 快速开始

### 环境要求

- JDK 21+
- MySQL 8.0+
- Node.js 16+
- Maven 3.8+

### 一键启动

```bash
# Windows
双击运行 启动项目.bat
```

### 手动启动

```bash
# 1. 初始化数据库
mysql -u root -p < database/schema.sql

# 2. 启动后端
cd backend
mvn spring-boot:run

# 3. 启动前端
cd frontend/user-app
npm install
npm run dev
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 用户端 | http://localhost:3000 |
| 后端 API | http://localhost:8080/api |
| API 文档 | http://localhost:8080/api/doc.html |

### 默认账号

- 用户名：`admin`
- 密码：`admin123`

## 配置说明

### AI 大模型配置

在 `backend/src/main/resources/application.yml` 中配置：

```yaml
ai:
  doubao:
    enabled: true
    api-key: ${DOUBAO_API_KEY:your_api_key}
    model-id: ${DOUBAO_MODEL_ID:ep-xxx}
  qwen:
    enabled: false
    api-key: ${QWEN_API_KEY:your_api_key}
```

支持豆包和通义千问两种大模型，通过 `enabled` 开关切换。

### 数据库配置

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce
    username: root
    password: ${MYSQL_PASSWORD:your_password}
```

## Electron 桌面端

```bash
cd electron
npm install
npm run start    # 开发模式
npm run build    # 打包 Windows exe
```

## 数据库设计

涵盖 12 个核心模块、20+ 张数据表：

| 模块 | 表 |
|------|----|
| 用户 | user、user_address |
| 商家 | merchant、merchant_staff |
| 商品 | product、product_sku、category、brand |
| 订单 | order、order_item、logistics |
| 支付 | payment |
| 售后 | aftersale |
| 营销 | coupon_template、user_coupon、seckill_activity |
| 购物车 | cart |
| 客服 | cs_session、cs_message、cs_knowledge、cs_quick_reply |
| 工单 | work_order、work_order_log |
| 评价 | review |
| 通知 | notification |

## License

MIT
