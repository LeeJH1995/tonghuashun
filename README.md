# SmartStock AI - 同花顺 AI 炒股投研平台

一个基于 Spring Boot + Vue 3 + DeepSeek AI 的智能股票分析平台，支持实时行情、AI投研分析、模拟交易等功能。

## 功能特性

* 实时行情数据（集成 Tushare）
* AI 智能投研分析（DeepSeek API）
* K 线图展示（Lightweight Charts）
* 模拟持仓管理
* 自选股功能

## 技术栈

### 后端

* Java 17
* Spring Boot 3.4
* Spring AI (DeepSeek/OpenAI)
* MyBatis Plus
* MySQL 8.0
* Redis 7

### 前端

* Vue 3.5 + TypeScript 5
* Element Plus
* Pinia
* Lightweight Charts
* Vite 6

## 快速开始

### 方式一：Docker Compose 部署（推荐）

1. 配置环境变量
  
      export DEEPSEEK_API_KEY=your_deepseek_api_key
      export TUSHARE_TOKEN=your_tushare_token
  
2. 启动服务
  
      docker-compose up -d
  
3. 访问 http://localhost
  

### 方式二：本地开发

#### 后端

1. 创建数据库
  
      mysql -u root -p < backend/src/main/resources/db/schema.sql
  
2. 配置环境变量
  
      export DEEPSEEK_API_KEY=your_deepseek_api_key
      export TUSHARE_TOKEN=your_tushare_token
  
3. 启动后端
  
      cd backend
      ./mvnw spring-boot:run
  

#### 前端

    cd frontend
    npm install
    npm run dev

访问 http://localhost:5173

## 项目结构

    tonghuashun/
    ├── backend/              # Spring Boot 后端
    │   ├── src/main/java/
    │   │   └── com/smartstock/
    │   │       ├── client/   # 外部 API 客户端
    │   │       ├── config/   # 配置类
    │   │       ├── controller/ # API 控制器
    │   │       ├── domain/   # 实体、DTO、VO
    │   │       ├── mapper/   # MyBatis 接口
    │   │       └── service/  # 业务逻辑
    │   └── src/main/resources/
    │       └── db/schema.sql # 数据库脚本
    ├── frontend/             # Vue 3 前端
    │   ├── src/
    │   │   ├── api/          # API 封装
    │   │   ├── components/   # 组件
    │   │   ├── router/       # 路由
    │   │   ├── stores/       # Pinia 状态
    │   │   ├── types/        # TypeScript 类型
    │   │   ├── utils/        # 工具函数
    │   │   └── views/        # 页面视图
    │   └── package.json
    ├── docker-compose.yml    # Docker 编排
    └── README.md

## API 文档

### 股票行情

* `GET /api/stocks/{code}` - 获取股票详情
* `GET /api/stocks/{code}/kline?period=day&limit=30` - 获取K线数据

### AI 投研

* `POST /api/ai/analyze` - AI 分析股票
* `GET /api/ai/reports/{stockCode}` - 获取分析历史

### 模拟交易

* `GET /api/portfolio/holdings` - 获取持仓
* `POST /api/portfolio/buy` - 买入
* `POST /api/portfolio/sell` - 卖出

### 自选股

* `GET /api/watchlist` - 获取列表
* `POST /api/watchlist` - 添加
* `DELETE /api/watchlist/{id}` - 删除

## 环境变量

| 变量名 | 说明  | 必填  |
| --- | --- | --- |
| DEEPSEEK_API_KEY | DeepSeek API Key | 是   |
| TUSHARE_TOKEN | Tushare Token | 否（使用模拟数据） |
| MYSQL_PASSWORD | MySQL 密码 | 否（默认: password） |
| REDIS_HOST | Redis 主机 | 否（默认: localhost） |

## 开发说明

### AI 分析缓存

* Redis 缓存 30 分钟
* 分析结果自动持久化到 MySQL

### 数据来源

* 优先使用 Tushare API
* Tushare 不可用时自动生成模拟数据

## 免责声明

本系统仅供参考学习使用，不构成任何投资建议。股市有风险，投资需谨慎。

## License

MIT
