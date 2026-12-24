# 多语言校园失物招领系统（中英文切换）

Java Web 课程实践大作业 · 选题 9 · Spring Boot 3.3.5 + Spring MVC + Thymeleaf + Spring Data JPA + MySQL/H2

---

## 一、快速启动

### 方式 1：双击 `run.bat`（推荐）

脚本会自动探测本机 JDK（17 及以上），在 jar 不存在时先执行 Maven 打包，然后启动服务。

浏览器打开：<http://localhost:8080/items>

### 方式 2：命令行

```bash
# JDK 17+ + Maven
mvn spring-boot:run

# 或打包后运行
mvn package
java -jar target/campus-lost-found-1.0.0.jar
```

### 方式 3：切换到 MySQL（默认使用内存 H2，开箱即用）

先创建数据库：

```sql
CREATE DATABASE campus_lost_found DEFAULT CHARACTER SET utf8mb4;
```

然后按实际账号密码修改 `src/main/resources/application-mysql.yml`，再启动：

```bash
java -jar target/campus-lost-found-1.0.0.jar --spring.profiles.active=mysql
```

> 默认 profile 使用 H2 内存库并自动写入 20 条演示数据，便于直接查看分页与检索效果；启用 MySQL profile 后同样会自动建表并初始化数据。

### 演示账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| `admin` | `Admin@123` | 管理员 |
| `alice` / `bob` / `carol` | `123456` | 普通用户 |

---

## 二、功能清单

### 核心功能（选题 9 要求）

| 功能 | 说明 | 入口 |
| --- | --- | --- |
| 列表分页 | `Pageable` + JPA Specification，按时间倒序，每页可调 | `GET /items` |
| 条件检索 | 关键字（名称/描述模糊）+ 类别 + 状态组合筛选 | `GET /items?keyword=&category=&status=` |
| 新增 | 表单校验（10 个字段），失败回显中文/英文错误提示 | `GET/POST /items`, `/items/new` |
| 编辑 | 数据回显，仅发布者本人或管理员可编辑 | `GET/POST /items/{id}/edit` |
| 删除 | 前端二次确认 + POST 提交 + 重定向回列表 | `POST /items/{id}/delete` |
| 详情 | 单条信息完整展示 | `GET /items/{id}` |
| 中英切换 | `?lang=zh_CN` / `?lang=en_US`，Cookie 记忆 30 天 | 页面右上角语言按钮 |

### 扩展功能（加分项）

| 功能 | 说明 | 入口 |
| --- | --- | --- |
| 账号体系 | 注册 / 登录 / 退出，密码 PBKDF2 派生存储，Session 会话 | `/login` `/register` `/logout` |
| 权限控制 | 拦截器保护发布/编辑/删除；`/admin/**` 仅管理员 | `AuthInterceptor` |
| 管理后台 | 用户角色管理、全站信息管理 | `GET /admin` |
| 个人中心 | 我的发布统计与管理 | `GET /me` |

---

## 三、国际化实现要点

| 组件 | 位置 | 作用 |
| --- | --- | --- |
| `MessageSource` | `config/WebConfig.java#messageSource()` | `ReloadableResourceBundleMessageSource` 读取 `classpath:i18n/messages`，UTF-8 编码 |
| `LocaleResolver` | `config/WebConfig.java#localeResolver()` | `CookieLocaleResolver`，默认 `zh_CN`，语言偏好写入 Cookie |
| `LocaleChangeInterceptor` | `config/WebConfig.java#localeChangeInterceptor()` | 识别 `lang` 请求参数，实现一键切换 |
| 资源文件 | `i18n/messages_zh_CN.properties`、`messages_en_US.properties` | 所有页面文案、枚举显示名、校验提示、日期格式模板 |
| 页面表达式 | 所有 Thymeleaf 模板 | 静态文案一律 `#{...}`，不写死中文 |
| 动态文案 | `config/I18nHelper.java`（Bean 名 `i18n`） | 枚举显示名 `@i18n.category(...)`、状态 `@i18n.status(...)`、日期 `@i18n.formatDate(...)` |

**加分项实现：**

1. **校验提示随语言切换**：DTO 上写 `@NotBlank(message = "{validation.itemName.notblank}")`，资源文件分别给出中英文文案。
2. **日期格式随语言切换**：`date.pattern` 在中文为 `yyyy年MM月dd日`，英文为 `MMM d, yyyy`；`I18nHelper` 读取当前 Locale 的格式模板渲染，底层 `LocalDate` 数据始终是 ISO 值。
3. **表单数据不受语言影响**：类别与状态按枚举名（`ELECTRONICS`、`LOST` 等）入库；日期用 `@DateTimeFormat(iso = ISO.DATE)` 绑定 `yyyy-MM-dd`；物品名称、地点等按原文保存。切换语言只改变展示，不修改任何字段值。

---

## 四、项目结构

```
campus-lost-found/
├── pom.xml
├── run.bat                        # 一键启动脚本（自动探测 JDK）
├── src/main/java/com/campus/lostfound/
│   ├── LostFoundApplication.java  # 启动类
│   ├── config/
│   │   ├── WebConfig.java         # MessageSource / LocaleResolver / 拦截器
│   │   ├── I18nHelper.java        # 动态文案与日期格式化
│   │   ├── GlobalModelAdvice.java # 全局注入当前用户 / 管理员标记 / 语言
│   │   └── DataInitializer.java   # 演示账号与数据
│   ├── controller/
│   │   ├── HomeController.java    # 首页重定向
│   │   ├── AuthController.java    # 登录 / 注册 / 退出
│   │   ├── ItemController.java    # CRUD / 分页 / 检索
│   │   ├── AdminController.java   # 用户 / 信息管理
│   │   └── MeController.java      # 个人中心
│   ├── dto/
│   │   ├── ItemForm.java          # 表单绑定 + Bean Validation
│   │   ├── LoginForm.java
│   │   └── RegisterForm.java
│   ├── entity/
│   │   ├── AppUser.java           # 用户
│   │   ├── UserRole.java          # 用户角色枚举
│   │   ├── LostFoundItem.java     # 失物/招领信息
│   │   ├── ItemCategory.java      # 物品类别枚举
│   │   └── ItemStatus.java        # 状态枚举
│   ├── repository/
│   │   ├── AppUserRepository.java
│   │   └── LostFoundItemRepository.java
│   ├── security/
│   │   ├── AuthContext.java       # 基于 Session 的登录上下文
│   │   ├── AuthInterceptor.java   # 登录/管理员路径保护
│   │   └── PasswordHasher.java    # PBKDF2 密码派生
│   └── service/
│       ├── AppUserService.java
│       ├── LostFoundItemService.java
│       └── impl/
│           ├── AppUserServiceImpl.java
│           └── LostFoundItemServiceImpl.java
├── src/main/resources/
│   ├── application.yml            # 默认 H2
│   ├── application-mysql.yml      # MySQL profile
│   ├── i18n/messages*.properties  # 中英文资源
│   ├── static/css/app.css
│   └── templates/
│       ├── fragments.html         # 页头/页脚/通用脚本
│       ├── me.html
│       ├── auth/{login,register}.html
│       ├── admin/{dashboard,users,items}.html
│       └── items/{list,form,detail}.html
└── src/test/java/com/campus/lostfound/
    ├── LostFoundApplicationTests.java      # 容器启动
    ├── ItemControllerIntegrationTest.java  # CRUD / 分页 / 检索 / 国际化
    └── AuthIntegrationTest.java            # 认证 / 权限
```

---

## 五、数据表设计

共 2 张表，通过外键关联：

| 表 | 说明 | 关键字段 |
| --- | --- | --- |
| `app_users` | 用户 | `username`(唯一)、`password_hash`、`role` |
| `lost_found_items` | 失物/招领信息 | `item_name`、`category`、`location`、`floor/row_no/seat_no`、`found_date`、`contact`、`status`、`posted_by`(FK) |

表 `lost_found_items` 字段明细：

| 字段 | 类型 | 约束 | 说明 |
| --- | --- | --- | --- |
| `id` | BIGINT | PK, AUTO_INCREMENT | 主键 |
| `item_name` | VARCHAR(80) | NOT NULL | 物品名称 |
| `category` | VARCHAR(30) | NOT NULL, 索引 | 枚举名：ELECTRONICS/BOOKS/... |
| `location` | VARCHAR(120) | NOT NULL | 地点（建筑级） |
| `floor` | VARCHAR(60) | NULL | 楼层 / 区域 |
| `row_no` | VARCHAR(20) | NULL | 排号 |
| `seat_no` | VARCHAR(20) | NULL | 座位号 / 柜位号 |
| `found_date` | DATE | NOT NULL | 时间（ISO） |
| `contact` | VARCHAR(100) | NOT NULL | 联系方式 |
| `status` | VARCHAR(20) | NOT NULL, 索引 | LOST/FOUND/CLAIMED |
| `description` | VARCHAR(500) | NULL | 描述 |
| `posted_by` | BIGINT | NULL, FK→app_users | 发布者 |
| `created_at` | DATETIME | NOT NULL | 创建时间，自动填充 |

**ER 关系**：`app_users` 1—N `lost_found_items`（发布）。`category` / `status` / `role` 通过 Java 枚举约束取值，避免脏数据。

---

## 六、测试

```bash
mvn test
```

**`LostFoundApplicationTests`（1 个）**

- `contextLoads` — Spring 容器启动

**`ItemControllerIntegrationTest`（7 个）**

- 列表默认中文、中英一键切换且数据不被翻译、校验提示随语言、日期格式随语言
- 新增/详情/编辑回显/编辑/删除全流程、类别与状态筛选 + 分页、精确位置保存回显

**`AuthIntegrationTest`（5 个）**

- 登录/注册页公开、未登录跳转、登录成功与密码错误分支
- 仅作者或管理员可编辑删除、非管理员被挡在后台之外、个人中心渲染

---

## 七、接口清单

### 信息（核心）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/` | 重定向到 `/items` |
| GET | `/items` | 列表（支持 page/size/keyword/category/status/lang） |
| GET | `/items/new` | 新增表单（需登录） |
| POST | `/items` | 新增提交（需登录） |
| GET | `/items/{id}` | 详情 |
| GET | `/items/{id}/edit` | 编辑表单（作者/管理员） |
| POST | `/items/{id}/edit` | 编辑提交（作者/管理员） |
| POST | `/items/{id}/delete` | 删除（作者/管理员） |

### 账号与权限

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET/POST | `/login` | 登录（支持 `next` 回跳） |
| GET/POST | `/register` | 注册 |
| POST | `/logout` | 退出 |
| GET | `/me` | 个人中心（我的发布） |

### 管理后台（仅管理员）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/admin` | 数据概览 |
| GET | `/admin/users` | 用户列表 |
| POST | `/admin/users/{id}/role` | 切换用户角色 |
| GET | `/admin/items` | 全站信息 |
| POST | `/admin/items/{id}/delete` | 删除信息 |

### 其他

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/h2-console` | H2 控制台（仅默认 profile） |
