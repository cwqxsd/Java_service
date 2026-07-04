"# 🍕 美食外卖系统 (Food Delivery System)

一个功能完整的 **Java 外卖系统**，提供 **Web 网页版**（Spring Boot + Thymeleaf）和 **控制台版**（CLI）两种交互方式。

> 📦 技术栈：Spring Boot 2.7 + Thymeleaf + Maven + Java 8

---

## 🚀 快速开始

### 环境要求
- JDK 8+
- Maven 3.6+

### 运行 Web 版（推荐）

```bash
cd food-delivery-system
mvn spring-boot:run
```

浏览器访问：**http://localhost:8080**

### 运行控制台版

```bash
mvn compile
mvn exec:java -Dexec.mainClass="com.fooddelivery.ui.MainApp"
```

---

## ✨ 功能模块

### 1. 🔐 用户认证系统
- 用户注册（密码使用 **SHA-256 + 随机盐值** 哈希存储）
- 用户登录 / 退出
- 会话管理（Web 版基于 HttpSession）
- 密码强度校验（至少6位）

### 2. 🍽️ 菜品管理系统
- 16 款精选美食（川菜、日料、韩餐、粤菜、甜品等）
- 按**分类**筛选
- **关键词搜索**
- 菜品详情查看

### 3. 🛒 购物车系统
- 添加 / 删除商品
- 修改商品数量
- 实时计算总价
- **满 ¥50 免配送费**
- 清空购物车

### 4. 💰 支付系统
| 支付方式 | 说明 |
|----------|------|
| 💚 微信支付 | 模拟调起支付 |
| 💙 支付宝 | 模拟跳转支付 |
| 💳 银行卡 | 卡号掩码显示，仅保留末4位 |

- 订单自动生成（格式：`FD` + 时间戳 + UUID）
- 订单历史查询

---

## 📁 项目结构

```
food-delivery-system/
├── pom.xml                            # Maven 配置
├── src/main/java/com/fooddelivery/
│   ├── FoodDeliveryApplication.java   # Spring Boot 启动类
│   ├── controller/                    # Web 控制器
│   │   ├── AuthController.java        #   登录/注册/退出
│   │   ├── FoodController.java        #   菜品浏览/搜索/详情
│   │   ├── CartController.java        #   购物车 CRUD
│   │   └── OrderController.java       #   结算/支付/订单历史
│   ├── model/                         # 数据模型
│   │   ├── User.java                  #   用户模型
│   │   ├── FoodItem.java              #   菜品模型
│   │   ├── CartItem.java              #   购物车项目
│   │   └── Order.java                 #   订单模型
│   ├── service/                       # 业务逻辑层
│   │   ├── AuthService.java           #   认证服务（SHA-256加盐）
│   │   ├── FoodService.java           #   菜品查询服务
│   │   ├── CartService.java           #   购物车服务
│   │   └── PaymentService.java        #   支付与订单服务
│   ├── ui/                            # 控制台 UI
│   │   └── MainApp.java               #   控制台版主程序
│   └── web/                           # 内嵌 HTTP 服务器
│       └── WebServer.java             #   纯 JDK HttpServer 版
├── src/main/resources/
│   ├── application.properties         # Spring 配置
│   ├── static/css/
│   │   └── style.css                  # 全局样式表
│   └── templates/                     # Thymeleaf 模板
│       ├── login.html                 #   登录页
│       ├── register.html              #   注册页
│       ├── food.html                  #   菜品菜单页
│       ├── cart.html                  #   购物车页
│       ├── checkout.html              #   结算支付页
│       └── orders.html                #   订单历史页
```

---

## 🖥️ Web 界面预览

| 页面 | 路由 | 说明 |
|------|------|------|
| 登录 | `/login` | 用户登录，含消息提示 |
| 注册 | `/register` | 新用户注册，密码确认 |
| 菜品菜单 | `/food` | 分类导航 + 搜索框 + 菜品网格 |
| 购物车 | `/cart` | 数量调整 + 删除 + 汇总 |
| 结算支付 | `/order/checkout` | 配送信息 + 三种支付方式 |
| 订单历史 | `/order/history` | 订单详情列表 |

---

## 🔒 安全设计

- **密码哈希**：SHA-256 + 16 字节随机盐值，存储格式为十六进制字符串
- **盐值管理**：每个用户独立盐值，Base64 编码存储
- **会话安全**：Web 版使用 HttpSession 管理登录态
- **输入校验**：前后端双重校验

---

## 🧱 架构设计

```
┌─────────────────────────────────────┐
│         View Layer (视图层)          │
│  Thymeleaf模板 / 控制台CLI / WebServer│
├─────────────────────────────────────┤
│      Controller Layer (控制层)       │
│  Spring MVC @Controller             │
├─────────────────────────────────────┤
│       Service Layer (业务逻辑层)      │
│  @Service: Auth/Food/Cart/Payment   │
├─────────────────────────────────────┤
│        Model Layer (数据模型层)       │
│  User / FoodItem / CartItem / Order │
└─────────────────────────────────────┘
```

---

## 🛠️ Maven 依赖

| 依赖 | 版本 | 用途 |
|------|------|------|
| spring-boot-starter-web | 2.7.18 | Web 框架 |
| spring-boot-starter-thymeleaf | 2.7.18 | 模板引擎 |
| spring-boot-devtools | 2.7.18 | 热重载（开发用） |
| spring-boot-starter-test | 2.7.18 | 单元测试 |

---

## 📋 使用流程（Web 版）

1. 访问 `http://localhost:8080` → 自动跳转登录页
2. 点击「立即注册」创建新账号
3. 登录后浏览菜品菜单，可按分类筛选或搜索
4. 点击「➕」将菜品加入购物车
5. 进入购物车调整数量，满 ¥50 免配送费
6. 点击「去结算」选择支付方式
7. 支付成功后自动跳转订单历史页

---

## 🔄 控制台版 vs Web 版

| 特性 | 控制台版 (MainApp) | Web 版 (Spring Boot) |
|------|-------------------|---------------------|
| 界面 | 命令行交互 | 浏览器网页 |
| 登录态 | 内存变量 | HttpSession |
| 多用户 | 单用户 | 支持多用户并发 |
| 启动方式 | `java MainApp` | `mvn spring-boot:run` |

---

## 📝 扩展建议

- [ ] 接入真实数据库（MySQL / H2）
- [ ] 添加管理员后台（菜品 CRUD、订单管理）
- [ ] 接入真实支付 SDK（微信/支付宝）
- [ ] 添加骑手配送状态追踪
- [ ] 菜品图片上传（七牛云/OSS）
- [ ] Docker 容器化部署
- [ ] 添加 Redis 缓存层"