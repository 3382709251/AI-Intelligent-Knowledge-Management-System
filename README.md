# AI 智能知识库管理系统

一个**用 AI 帮你整理笔记**的知识库系统。写笔记是输入，AI 负责帮你分类、打标签、生成摘要，还能像聊天一样从你的笔记里找答案。

> 后端 Spring Boot 3 + 前端 Vue 3 + DeepSeek 大模型 + MySQL

## 它能做什么

写笔记谁都会，但笔记多了以后，找起来很痛苦。这个系统让 AI 帮你：

- **自动分类** — 写完笔记，AI 自动判断属于哪个技术领域（一级分类）和具体技术点（二级分类）
- **自动打标签** — 提取 3-5 个关键词标签，不用手动填
- **自动生成摘要** — 一句话总结、短摘要、长摘要三种粒度
- **知识关联** — 分析笔记之间的前置/后置/相似/应用/对比关系，把零散知识点串成知识图谱
- **AI 问答** — 像问 ChatGPT 一样，基于你自己的笔记内容回答问题，答案会标注出处
- **学习统计** — 看看自己主要学了哪些方向，每个方向积累了多少笔记

除了 AI 功能，还有完整的笔记管理：Markdown 编辑、分类管理、标签管理、归档、个人中心。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3.3.5、MyBatis-Plus 3.5.7、Spring Security + JWT |
| 前端 | Vue 3.5、Vite 6、Pinia、Element Plus、Axios |
| AI | DeepSeek API（deepseek-chat 模型） |
| 数据库 | MySQL 8.0 |
| 部署 | Docker Compose 一键启动 |

## 项目结构

```
knowledge-base/
├── backend/                  # Spring Boot 后端
│   └── src/main/java/com/knowledgebase/
│       ├── ai/               # AI 相关：5 个 Agent + DeepSeek Client + Prompt
│       │   ├── agent/        # ClassificationAgent TaggingAgent SummaryAgent QaAgent RelationAgent
│       │   ├── client/       # DeepSeek API 客户端
│       │   ├── prompt/       # 各场景的 Prompt 模板
│       │   └── model/        # AI 返回结果模型
│       ├── modules/          # 业务模块
│       │   ├── note/         # 笔记 CRUD
│       │   ├── category/     # 分类管理
│       │   ├── tag/          # 标签管理
│       │   ├── archive/      # 归档
│       │   ├── learning/     # 学习统计
│       │   ├── user/         # 用户注册登录
│       │   └── dashboard/    # 仪表盘
│       ├── common/           # 公共配置、异常处理、响应体
│       └── security/         # JWT 认证过滤器
├── frontend/                 # Vue 3 前端
│   └── src/
│       ├── views/            # 页面组件（笔记/分类/标签/AI聊天/归档/学习/个人中心）
│       ├── api/              # 后端接口封装
│       ├── components/       # 公共组件（布局/Markdown编辑器）
│       ├── router/           # 路由配置（含登录守卫）
│       └── stores/           # Pinia 状态管理（用户信息）
└── docker-compose.yml        # 一键部署：MySQL + 后端 + 前端
```

## 快速启动

### 前提条件

- 安装了 Docker 和 Docker Compose
- 有一个 [DeepSeek API Key](https://platform.deepseek.com/)（注册就送额度）

### 1. 配置环境变量

把 `.env.example` 复制为 `.env`，填上你的信息：

```bash
cp .env.example .env
```

需要改的只有两个：

```env
DEEPSEEK_API_KEY=sk-你的DeepSeek密钥    # 必填
JWT_SECRET=随便写一串随机字符             # 建议改
```

数据库密码用默认的 `123456` 就行（本地开发不用担心）。

### 2. 启动

```bash
docker-compose up -d
```

三个容器会自动启动：MySQL → 后端 → 前端。第一次启动需要拉镜像和编译，等几分钟。

### 3. 打开浏览器

```
http://localhost
```

注册一个账号就能用了。写一篇笔记试试 AI 自动分类和打标签！

## 不想用 Docker？手动跑也行

**后端：**

```bash
cd backend
# 先确保本地 MySQL 在 3306 端口运行，并创建 knowledge_base 数据库
# 设置环境变量
export DB_HOST=localhost DB_PORT=3306 DB_USER=root DB_PASSWORD=你的密码
export JWT_SECRET=随便写 DEEPSEEK_API_KEY=你的Key

# Maven 启动（项目自带 mvnw）
./mvnw spring-boot:run
```

**前端：**

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器跑在 `http://localhost:5173`，后端在 `http://localhost:8080`。

## AI 功能是怎么工作的

系统里有 5 个 AI Agent，各干各的活：

1. **ClassificationAgent** — 读笔记内容 → 推荐一级+二级分类，优先匹配已有分类
2. **TaggingAgent** — 提取 3-5 个技术关键词作为标签
3. **SummaryAgent** — 生成三种长短的摘要
4. **QaAgent** — 先把用户问题转成搜索关键词 → 去笔记里全文搜索 → 把搜到的内容喂给 AI → AI 基于搜索结果回答
5. **RelationAgent** — 分析当前笔记和已有笔记之间的关系（前置知识、后续深入、相似内容等）

这些 Agent 在笔记创建/更新时自动触发，不需要手动点按钮。

## 注意事项

- **DeepSeek API 需要花钱**，但很便宜（百万 token 几块钱）。记得去 platform.deepseek.com 充值。
- 笔记内容会发送给 DeepSeek 做 AI 处理，**别写敏感信息**。
- 生产环境部署记得改 JWT_SECRET 和数据库密码。
