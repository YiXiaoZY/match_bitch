# 晋级之路赛事管理系统

[English](README.md) | 简体中文

基于 Vue 3 和 Spring Boot 的赛事管理平台，支持多赛道比赛管理、积分统计和淘汰赛功能。

## 功能特性

### 赛道一：机器人对抗赛
- 两轮 BO2 小组赛（每轮 10 场比赛 + 1 轮空）
- 积分排名前 8 名晋级
- 八强、四强、决赛 BO3 淘汰赛
- 支持拖拽队伍到对战框
- 自动计算积分和排名

### 赛道二：障碍运输赛
- 积分统计表
- 管理员可编辑积分
- 支持清零积分功能

### 赛道三：视觉识别赛
- 积分统计表
- 管理员可编辑积分
- 支持清零积分功能

## 技术栈

### 前端
- Vue 3
- Vite
- Pinia (状态管理)
- Vue Router
- Axios

### 后端
- Spring Boot 3.2.5
- Spring Data JPA
- Spring Security (Basic Auth)
- MySQL
- Lombok

## 快速开始

### 后端

1. 配置数据库（修改 `backend/src/main/resources/application.yml`）
2. 运行：
```bash
cd backend
mvn spring-boot:run
```

### 前端

1. 安装依赖：
```bash
cd frontend
npm install
```

2. 启动开发服务器：
```bash
npm run dev
```

## 配置说明

### 数据库配置
在 `backend/src/main/resources/application.yml` 中配置：
- 数据库连接信息
- 管理员账号密码（默认：admin/123456）

### 背景图片
将背景图片放在 `frontend/public/background.jpg`，或修改 `frontend/src/style.css` 中的路径。

## 权限说明

- **管理员**：可以执行所有操作（拖拽、编辑、保存等）
- **普通用户**：只能查看，无法进行任何修改操作

默认管理员账号：`admin` / `123456`

## 部署

### 前端构建
```bash
cd frontend
npm run build
```
构建产物在 `frontend/dist/` 目录

### 后端打包
```bash
cd backend
mvn clean package
```
JAR 文件在 `backend/target/` 目录

