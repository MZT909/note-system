# 个人便签系统（note-system）

毕业设计项目，基于 Spring Boot + Vue3 的前后端分离个人便签管理系统。

## 技术栈

- 后端：Spring Boot、MyBatis-Plus、JWT、拦截器
- 前端：Vue3、Vue Router、Pinia、Axios、Element Plus
- 数据库：MySQL
- 工具：Maven、IDEA、Postman

## 核心功能

- 用户模块：用户注册、登录、退出登录
- 便签模块：便签的新增、查看、修改、删除
- 分类管理：自定义便签分类，按分类筛选便签
- 登录鉴权：基于 JWT + 拦截器的无状态登录校验

## 实现要点

- 使用 JWT + 拦截器实现无状态登录鉴权，未登录请求统一拦截
- 统一封装接口返回结构，搭配全局异常处理，减少重复代码
- 前后端分离开发，前端通过 Axios 调用 RESTful 接口
- 完成需求分析、数据库设计、接口文档编写及前后端联调测试

## 项目结构

```
note-system
├── backend      # Spring Boot 后端服务
├── frontend     # Vue3 前端页面
├── sql          # 数据库初始化脚本
└── docs         # 需求分析、数据库设计、接口文档
```

## 本地运行

### 后端

1. 导入 `sql/init.sql`，修改 `backend/src/main/resources/application.yml` 中的数据库配置
2. 启动后端

   ```bash
   cd backend
   mvn spring-boot:run
   ```

### 前端

```bash
cd frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`，演示账号：`mzt / 123456`。

## 学习收获

- 掌握 Spring Boot + Vue3 前后端分离项目的完整开发流程
- 理解 JWT 鉴权、统一返回结构与全局异常处理的实现方式
- 提升需求分析、数据库设计与接口文档编写能力
