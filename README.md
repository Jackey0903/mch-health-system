# 妇幼健康信息管理系统

基于 `Spring Boot 3 + Vue 3 + MySQL 8` 的前后端分离项目，面向家长用户、医护人员和系统管理员，覆盖孕产妇档案、产检记录、分娩记录、儿童健康管理、疫苗接种、预约服务、在线咨询、健康提醒、健康知识和后台管理等业务。

本文档重点说明两件事：

1. 如何把系统稳定跑起来
2. 启动失败时应该先查什么

---

## 1. 运行方式说明

项目提供两种运行方式：

- 推荐方式：`Docker Compose` 一键启动
- 开发方式：本地分别启动 `MySQL + 后端 + 前端`

如果你的目标是提交、答辩、演示，优先使用 `Docker Compose`。  
如果你的目标是改代码、调试接口、查看页面热更新，使用本地开发方式。

---

## 2. 项目结构

```text
mch-health-system/
├── backend/                      # Spring Boot 后端
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/resources/
│       ├── application.yml
│       └── data.sql             # 默认演示数据
├── frontend/                     # Vue 3 前端
│   ├── Dockerfile
│   ├── package.json
│   ├── vite.config.js
│   └── nginx.conf
├── docker-compose.yml            # 一键启动编排文件
├── start.sh                      # macOS/Linux 启动脚本
├── stop.sh                       # macOS/Linux 停止脚本
├── reset-demo.sh                 # macOS/Linux 重置演示环境
├── start.bat                     # Windows 一键启动脚本
├── stop.bat                      # Windows 停止脚本
├── reset-demo.bat                # Windows 重置演示环境
└── database/
    └── schema.sql               # 数据库结构参考
```

---

## 3. 技术栈

### 后端

- Java 17
- Spring Boot 3.2.0
- Spring Security + JWT
- Spring Data JPA
- MySQL 8

### 前端

- Vue 3
- Element Plus
- Pinia
- Vue Router
- Axios
- ECharts

### 部署

- Docker Compose
- Nginx

客户端部署只依赖 Docker Desktop。后端 Maven 构建、前端 Node 构建、MySQL、Nginx 都由 Docker 自动完成，客户电脑不需要单独安装 Java、Maven、Node.js 或 MySQL。

---

## 4. 核心功能

### 家长端

- 注册、登录、个人资料维护、修改密码
- 家庭成员管理
- 孕产妇档案、产检记录、分娩记录查看
- 儿童档案、生长曲线、疫苗记录查看
- 服务预约、预约反馈
- 在线咨询、提醒查看、健康知识学习

### 医生端

- 医生工作台
- 孕产妇管理、高危标记
- 分娩记录维护
- 儿童健康管理
- 预约处理、咨询回复
- 主动推送健康指导提醒

### 管理端

- 用户管理
- 角色管理
- 内容管理
- 统计分析

---

## 5. 推荐启动方式：Docker Compose

这是最推荐的运行方式。  
优点是环境统一，不需要你自己手工装 MySQL、配置前后端联调地址，也不需要自己导入 SQL。

### 5.1 启动前检查

请先确认以下条件成立：

- 已安装 `Docker Desktop`
- Docker Desktop 已经启动
- 当前机器的 `3000`、`3306`、`8080` 端口没有被其他程序长期占用
- 网络可以访问 Docker Hub

你可以先执行：

```bash
docker info
```

如果这里报错，一般说明 Docker 守护进程还没启动。

### 5.2 进入项目目录

Windows 客户机可以直接解压项目文件夹，然后双击：

```text
start.bat
```

脚本会自动启动 Docker Compose，并在服务就绪后打开 `http://localhost:3000`。

如果 Windows 首次运行较慢，属于正常情况，Docker 需要拉取基础镜像并完成后端、前端构建。

macOS/Linux 使用下面的命令行方式：

```bash
cd /Users/jack/work/外包/基于\ Java\ 的妇幼健康信息管理的设计与实现/mch-health-system
```

第一次运行前建议给脚本执行权限：

```bash
chmod +x start.sh stop.sh reset-demo.sh
```

### 5.3 正常启动

Windows：

```text
双击 start.bat
```

macOS/Linux：

```bash
./start.sh
```

脚本会自动完成以下事情：

1. 启动 MySQL 容器
2. 启动后端容器
3. 启动前端容器
4. 等待后端接口就绪
5. 等待前端页面就绪

启动成功后访问：

- 前端：`http://localhost:3000`
- 后端：`http://localhost:8080/api`

### 5.4 首次启动为什么会很慢

第一次执行 `./start.sh` 很慢是正常现象，常见耗时点包括：

- 拉取基础镜像：`mysql`、`maven`、`node`、`nginx`、`jdk`
- 后端镜像执行 Maven 依赖下载
- 前端镜像执行 `npm install`
- 前端镜像执行生产构建

首次通常需要几分钟。  
第一次成功后，后续再次启动通常会明显更快。

### 5.5 什么时候用 `--build`

平时正常启动：

Windows：

```text
双击 start.bat
```

macOS/Linux：

```bash
./start.sh
```

只有在下面这些情况才需要强制重建镜像：

- 你改了后端代码
- 你改了前端代码
- 你改了 Dockerfile、nginx 配置、依赖版本
- 你发现容器里运行的不是最新代码

强制重建命令：

Windows：

```bat
start.bat --build
```

macOS/Linux：

```bash
./start.sh --build
```

### 5.6 停止系统

Windows：

```text
双击 stop.bat
```

macOS/Linux：

```bash
./stop.sh
```

这个命令会停止并移除容器，但默认不会删除 MySQL 数据卷。

### 5.7 重置演示数据

如果你把测试数据改乱了，或者想恢复默认账号和默认演示数据，执行：

Windows：

```text
双击 reset-demo.bat
```

macOS/Linux：

```bash
./reset-demo.sh
```

这个命令会：

1. 停止当前容器
2. 删除数据库卷
3. 重新构建并启动容器
4. 重新生成默认演示数据

注意：这会清空你当前 MySQL 容器中的数据和上传的演示文件。正常停止系统不会清空数据，数据库和上传文件会保存在 Docker volume 中。

---

## 6. 默认账号

默认密码统一为：

```text
123456
```

默认账号如下：

- 家长用户：`parent_demo`
- 医生账号：`doctor_demo`
- 管理员账号：`admin_demo`

---

## 7. Docker 运行后的基本检查

### 7.1 检查容器是否都起来了

```bash
docker ps
```

正常情况下你应该能看到：

- `mch-mysql`
- `mch-backend`
- `mch-frontend`

### 7.2 检查首页能不能打开

浏览器访问：

```text
http://localhost:3000
```

如果页面能打开，说明前端容器正常。

### 7.3 检查后端接口是否正常

执行：

```bash
curl -i http://localhost:8080/api/user/info
```

如果返回 `401` 或 `403`，通常说明后端已经启动成功，只是当前请求没有带登录 Token。  
这属于正常现象，不代表后端有问题。

---

## 8. 启动失败时怎么排查

### 8.1 Docker 没启动

常见提示：

```text
Docker 守护进程未运行，请先启动 Docker Desktop。
```

处理方式：

- 打开 `Docker Desktop`
- 等状态稳定后重新执行 `./start.sh`

### 8.2 基础镜像拉取失败

如果日志里出现这类信息：

```text
failed to authorize
failed to fetch anonymous token
i/o timeout
```

说明是 Docker Hub 网络问题，不是项目代码问题。  
处理方式：

- 检查网络
- 稍后重试
- 或者配置可用的镜像加速

### 8.3 前端能开、但点页面 403

先确认后端容器是否真的起来了：

```bash
docker ps
```

再看后端日志：

```bash
docker compose -f docker-compose.yml logs -f backend
```

如果后端根本没启动成功，前端页面虽然能打开，但业务请求会失败。

### 8.4 看日志的命令

看后端日志：

```bash
docker compose -f docker-compose.yml logs -f backend
```

看前端日志：

```bash
docker compose -f docker-compose.yml logs -f frontend
```

看数据库日志：

```bash
docker compose -f docker-compose.yml logs -f mysql
```

### 8.5 端口被占用

如果你怀疑 `3000`、`3306`、`8080` 被占用，可以执行：

```bash
lsof -i :3000
lsof -i :3306
lsof -i :8080
```

如果端口已经被别的程序占用，要先关闭对应程序，或者改配置后再启动。

---

## 9. 本地开发方式

如果你不想用 Docker，也可以本地直接跑。

这种方式更适合：

- 你要改代码
- 你要开前端热更新
- 你要调试接口

### 9.1 本地开发环境要求

- JDK 17
- Maven 3.9+
- Node.js 20+
- MySQL 8

### 9.2 启动 MySQL

请先准备一个本地 MySQL 数据库，并创建数据库：

```sql
CREATE DATABASE mch_health DEFAULT CHARACTER SET utf8mb4;
```

默认本地数据库配置为：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/mch_health?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: root123
```

如果你的本地 MySQL 账号密码不同，可以通过环境变量覆盖：

- `SPRING_DATASOURCE_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`

### 9.3 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端特点：

- JPA 会自动建表
- `src/main/resources/data.sql` 会自动插入默认数据

后端默认地址：

```text
http://localhost:8080/api
```

### 9.4 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器默认地址：

```text
http://localhost:3000
```

开发环境下，Vite 会自动把 `/api` 代理到：

```text
http://localhost:8080
```

### 9.5 本地开发启动顺序

建议顺序如下：

1. 先启动 MySQL
2. 再启动后端
3. 最后启动前端

如果顺序反了，前端页面能开，但接口可能会报错。

---

## 10. 主要接口

### 用户模块

- `POST /api/user/login`
- `POST /api/user/register`
- `GET /api/user/info`
- `PUT /api/user/info`
- `PUT /api/user/password`
- `GET /api/user/family`

### 孕产妇模块

- `GET /api/maternal/profile`
- `POST /api/maternal/profile`
- `GET /api/maternal/checkups`
- `GET /api/maternal/delivery`

### 儿童模块

- `GET /api/child/list`
- `GET /api/child/{id}/growth`
- `GET /api/child/{id}/vaccination`

### 预约模块

- `GET /api/appointment/services`
- `POST /api/appointment`
- `GET /api/appointment/list`
- `POST /api/appointment/{id}/feedback`
- `POST /api/appointment/{id}/feedback/reply`

### 在线咨询模块

- `POST /api/consultation`
- `GET /api/consultation/my`
- `GET /api/consultation/doctor`
- `POST /api/consultation/{id}/reply`
- `POST /api/consultation/{id}/evaluate`

### 医生主动提醒模块

- `POST /api/doctor/maternal/{maternalId}/reminder`
- `POST /api/doctor/child/{childId}/reminder`

---

## 11. 交付说明

当前项目已经整理为可交付状态：

- 支持 Docker 一键启动
- 支持本地源码启动
- 默认自动初始化演示数据
- 已提供默认账号
- 已提供论文文档与论文图片资源

论文文件位于项目外层目录，对应资源在上层 `thesis_assets` 中。

---

## 12. 说明

- `database/schema.sql` 主要用于数据库结构参考，不是当前推荐启动路径。
- 如果你只是要运行系统，不建议手工导入 SQL，直接使用 `./start.sh` 即可。
- 如果你改过代码但页面没变化，优先执行 `./start.sh --build`。
