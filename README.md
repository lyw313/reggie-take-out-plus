# 瑞吉外卖升级版（Reggie Take-Out Plus）

[![Java](https://img.shields.io/badge/Java-8-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.4.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![MyBatis-Plus](https://img.shields.io/badge/MyBatis--Plus-3.4.2-blue.svg)](https://baomidou.com/)
[![Redis](https://img.shields.io/badge/Redis-Token%20Auth-red.svg)](https://redis.io/)
[![WebSocket](https://img.shields.io/badge/WebSocket-Chat-purple.svg)](https://developer.mozilla.org/docs/Web/API/WebSocket)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](./LICENSE)
[![Stars](https://img.shields.io/github/stars/lyw313/reggie-take-out-plus?style=social)](https://github.com/lyw313/reggie-take-out-plus)

基于黑马 / 传智「瑞吉外卖」教学项目二次开发的**功能增强版**外卖系统。在保留标准点餐、后台管理能力的基础上，升级了登录鉴权架构，并新增 **客服聊天、优惠券、订单评价、经营数据统计** 等业务模块，更贴近真实外卖业务场景。

> 适合课程大作业、毕业设计扩展演示，或作为学习 **Spring Boot + Redis + WebSocket** 的综合实践项目。

**仓库地址：** https://github.com/lyw313/reggie-take-out-plus

---

## 目录

- [项目截图](#项目截图)
- [项目介绍](#项目介绍)
- [技术栈](#技术栈)
- [环境要求](#环境要求)
- [配置成自己的项目](#配置成自己的项目)
- [启动项目](#启动项目)
- [升级功能模块](#与标准瑞吉外卖对比升级功能模块)
- [当前不足与后续优化](#当前不足与后续优化方向)
- [致谢](#致谢)

---

## 项目截图

### 用户端

| 店铺客服（WebSocket） | 优惠券中心 | 菜品评价 |
|:---:|:---:|:---:|
| ![用户端客服](docs/screenshots/01-front-chat.png) | ![优惠券中心](docs/screenshots/02-front-coupon.png) | ![菜品评价](docs/screenshots/03-front-dish-comment.png) |

### 管理端

**客服工作台**

![管理端客服工作台](docs/screenshots/04-admin-chat.png)

**评论管理**

![评论管理](docs/screenshots/05-admin-comment.png)

**优惠券管理**

![优惠券管理](docs/screenshots/06-admin-coupon.png)

**数据统计大屏**

![数据统计](docs/screenshots/07-admin-statistics.png)

---

## 项目介绍

本项目面向餐饮外卖场景，包含：

- **管理端（Backend）**：员工登录、分类 / 菜品 / 套餐 / 订单 / 员工管理，以及统计大屏、优惠券、评价审核、客服工作台
- **用户端（Front）**：短信验证码登录、点餐加购、地址管理、下单支付流程、优惠券领取与使用、订单评价、在线客服

---

## 技术栈

| 分层 | 技术 |
|------|------|
| 后端 | Java 8、Spring Boot 2.4.5、Spring MVC |
| 持久层 | MyBatis-Plus 3.4.2、Druid 连接池、MySQL 8 |
| 缓存 / 会话 | Spring Data Redis（验证码、登录 Token） |
| 实时通信 | Spring WebSocket（客服聊天） |
| 短信（可选） | 阿里云 SMS SDK（开发环境默认打日志，不真实发送） |
| 管理端前端 | Vue 2 + Element UI（静态页面） |
| 用户端前端 | Vue 2 + Vant（静态页面） |
| 数据可视化 | ECharts 5（数据统计页） |
| 构建 | Maven 3.x |

相对标准瑞吉外卖，本项目额外引入了 **Redis、WebSocket、commons-pool2** 等依赖。

---

## 环境要求

- JDK **1.8**（推荐；勿直接用过高版本启动 Spring Boot 2.4）
- Maven 3.6+
- MySQL 5.7 / 8.x
- Redis 5+
- 可选：IDEA / VS Code

---

## 配置成自己的项目

### 1. 克隆仓库

```bash
git clone https://github.com/lyw313/reggie-take-out-plus.git
cd reggie-take-out-plus
```

### 2. 修改配置文件

编辑 `src/main/resources/application.yml`：

```yaml
server:
  port: 8080                    # 服务端口，可按需修改

spring:
  redis:
    host: localhost             # Redis 地址
    port: 6379
    database: 0
  datasource:
    druid:
      url: jdbc:mysql://localhost:3306/reggie?serverTimezone=Asia/Shanghai&useUnicode=true&characterEncoding=utf-8&useSSL=false&allowPublicKeyRetrieval=true
      username: root            # 改成你的 MySQL 用户名
      password: 123456          # 改成你的 MySQL 密码

reggie:
  path: D:\img\                 # 图片上传本地目录（请改成你自己的路径，并确保目录存在）
```

**必改项：**

| 配置项 | 说明 |
|--------|------|
| `spring.datasource.druid.username / password` | 数据库账号密码 |
| `spring.datasource.druid.url` | 库名、主机、时区等 |
| `spring.redis.host / port` | Redis 连接信息 |
| `reggie.path` | 菜品图片等静态文件落盘路径 |

**可选：** 若需真实短信，在 `SMSUtils.java` 配置阿里云 AccessKey，并取消 `UserController` 中 `SMSUtils.sendMessage(...)` 的注释。

### 3. 初始化数据库

1. 创建数据库：`CREATE DATABASE reggie DEFAULT CHARACTER SET utf8mb4;`
2. 导入**标准瑞吉外卖**完整 SQL（课程资料中的 `reggie.sql` 等），保证基础表齐全（`employee`、`category`、`dish`、`orders` 等）
3. 再执行本项目升级脚本：

```bash
mysql -uroot -p reggie < src/main/resources/sql/upgrade.sql
```

该脚本会创建：`coupon`、`user_coupon`、`order_comment`、`dish_comment`、`chat_session`、`chat_message`，并为 `orders` / `user` 等表补充 `coupon_id`、`create_time` 等字段（可重复执行，幂等）。

> 仓库内另有 `sql/coupon.sql`、`db/alter_add_create_time.sql`，功能已合并进 `upgrade.sql`，一般只需执行这一份即可。

### 4. 准备图片目录

按 `reggie.path` 创建本地目录，例如 Windows 下 `D:\img\`。可将课程资料中的菜品图片拷入该目录，否则菜品图可能显示默认占位图。

---

## 启动项目

1. **启动 MySQL、Redis**
2. 在项目根目录执行：

```bash
# Windows PowerShell 示例（指定 JDK8）
$env:JAVA_HOME = "D:\jdk1.8"
$env:PATH = "$env:JAVA_HOME\bin;" + $env:PATH
mvn spring-boot:run -DskipTests
```

或在 IDEA 中运行主类：`com.itheima.reggie.ReggieApplication`。

3. 看到日志 `Started ReggieApplication` 即表示启动成功。

### 访问地址

| 端 | 地址 |
|----|------|
| 管理端登录 | http://localhost:8080/backend/page/login/login.html |
| 管理端首页 | http://localhost:8080/backend/index.html |
| 用户端 | http://localhost:8080/front/index.html |
| 用户登录 | http://localhost:8080/front/page/login.html |

### 默认账号说明

- **管理端**：员工账号一般为 `admin`，密码 `123456`（数据库中存 MD5）
- **用户端**：输入任意 11 位手机号 → 点击「获取验证码」→ 到**后端控制台日志**查看 4 位验证码（短信未真实发送）

日志示例：

```text
向 13800138000 发送验证码：4826
```

---

## 与标准瑞吉外卖对比：升级功能模块

### 架构升级

| 对比项 | 标准瑞吉 | 本项目 |
|--------|----------|--------|
| 登录态 | HttpSession | **Redis + Bearer Token**（员工端 / 用户端） |
| 短信验证码 | Session | **Redis**，5 分钟过期 |
| 前端鉴权 | Cookie / Session | axios 拦截器自动携带 `Authorization` |

### 新增业务模块

#### 1. 客服聊天（Chat）

- 用户端在线咨询，管理端「客服工作台」接待
- 消息持久化 + **WebSocket** 实时推送（聊天、已读、心跳等）
- 支持会话列表、未读数、关闭会话

相关页面：`front/page/chat/index.html`、`backend/page/chat/workbench.html`

#### 2. 优惠券（Coupon）

- 管理端：满减券 / 折扣券的增删改查、启停、库存
- 用户端：领券、我的优惠券（未用 / 已用 / 过期）
- 下单页选券、优惠试算，提交订单时扣减实付并核销优惠券

相关页面：`backend/page/coupon/list.html`、`front/page/coupon.html`、`front/page/add-order.html`

#### 3. 订单 / 菜品评价（Comment）

- 用户对已完成订单评分、写评、传图，支持按菜品分项评价
- 首页可查看菜品评价列表
- 管理端可筛选、隐藏不当评价

相关页面：`front/page/comment-submit.html`、`backend/page/comment/list.html`

#### 4. 经营数据统计（Statistics）

- 今日营业额、订单数、新增用户、完成率
- 营业额趋势、菜品销量 TOP、用户增长趋势（ECharts）

相关页面：`backend/page/statistics.html`

### 功能对照一览

| 能力 | 标准版 | 升级版 |
|------|:------:|:------:|
| 员工 / 分类 / 菜品 / 套餐 / 购物车 / 订单 / 地址 | ✅ | ✅ |
| Redis Token 登录 | ❌ | ✅ |
| 优惠券领取与下单抵扣 | ❌ | ✅ |
| 订单与菜品评价 | ❌ | ✅ |
| WebSocket 客服聊天 | ❌ | ✅ |
| 经营数据大屏 | ❌ | ✅ |

---

## 项目结构（简要）

```text
reggie-take-out-plus
├── LICENSE
├── README.md
├── docs/screenshots/            # 项目演示截图
├── pom.xml
└── src/main
    ├── java/com/itheima/reggie
    │   ├── controller/          # 业务接口（含 chat / coupon / comment / statistics）
    │   ├── service/
    │   ├── mapper/
    │   ├── entity/
    │   ├── filter/
    │   ├── config/              # Redis / WebSocket / WebMvc
    │   └── utils/
    └── resources
        ├── application.yml
        ├── backend/             # 管理端静态资源
        ├── front/               # 用户端静态资源
        └── sql/upgrade.sql      # 升级模块建表脚本
```

---

## 当前不足与后续优化方向

### 不足

1. **短信未真正接入**：验证码仅打印到控制台，不适合生产环境
2. **单店铺模型**：`storeId` 多处默认写死为 `1`，暂不支持多门店
3. **统计口径较简**：部分指标未严格区分订单支付 / 完成状态，适合演示
4. **WebSocket 跨域过宽**：`allowedOrigins("*")`，生产需收紧
5. **调试日志较多**：部分聊天逻辑仍有 `System.out` / MyBatis SQL 全量输出
6. **客服新会话通知**：部分通知能力尚未完善
7. **依赖外网 CDN**：统计页 ECharts 默认走 CDN，离线环境需改为本地资源
8. **标准基础 SQL 未随仓库提供**：需自行准备课程原版建库脚本后再执行升级脚本

### 可优化方向

- 接入真实短信 / 图形验证码，完善风控与限流
- 多门店、多角色权限（RBAC）
- 订单状态机与支付对接（微信 / 支付宝沙箱）
- 统计指标统一口径，支持导出报表
- 聊天支持图片消息、会话分配、客服忙碌状态
- 优惠券规则引擎（品类限制、叠加规则、定时投放）
- 前后端分离重构（Vue3 / React + RESTful / OpenAPI）
- Docker Compose 一键启动（MySQL + Redis + 应用）
- 单元测试与接口自动化测试补齐

---

## 致谢

感谢黑马程序员 / 传智教育「瑞吉外卖」教学项目打下的扎实基础；感谢 Spring Boot、MyBatis-Plus、Redis、Vue、Element UI、Vant、ECharts 等开源社区；也感谢在开发与调试过程中给予帮助的同学与老师。

如果这个项目对你有帮助，欢迎点个 **Star ⭐**，或提交 Issue / PR。

也可以在掘金 / CSDN / 博客园写一篇「瑞吉外卖升级实践」文章并挂上本仓库链接，这是学生项目获取真实访问量最有效的方式之一。

---

## License

本项目基于 [MIT License](./LICENSE) 开源，仅供学习与交流使用。
