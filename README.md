# 个人复式记账与消费分析系统 — 一键运行说明（只用 IDEA）

SpringBoot 3.2 + Vue3 项目，遵循"有借必有贷、借贷必相等"的复式记账规则。
**这是一个标准的单 Maven 工程：前端源码在 `src/main/frontend`，构建好的页面已放进 `src/main/resources/static`，由后端一起提供。只需在 IDEA 里点一次运行，浏览器打开一个链接就能用。**

---

## 一、项目结构（只有一个工程，没有 backend/frontend 之分）

```
ledger-system/
├── pom.xml                       ← Maven 工程配置（JDK 21）
├── src/
│   ├── main/
│   │   ├── java/com/ledger/      ← 后端 Java 源码（含启动类 LedgerApplication）
│   │   ├── resources/
│   │   │   ├── application.yml   ← 数据库/Redis/JWT 配置
│   │   │   ├── schema.sql        ← 唯一的 SQL 文件：建表 + 管理员端 + test01/test02 全部数据
│   │   │   └── static/           ← 前端构建产物（index.html + assets，已生成）
│   │   └── frontend/             ← 前端源码（Vue3 + Vite）
│   │       ├── package.json
│   │       ├── vite.config.js
│   │       └── src/
│   └── test/
├── tests/                        ← 数据灌入 / 冒烟测试脚本
└── README.md
```

---

## 二、最快启动路线（推荐）

1. **打开项目**：IDEA → `File` → `Open...` → 选 **`F:\project\ledger-system`** → Trust Project
2. **配 JDK 21**：`File` → `Project Structure` → `Project` → SDK 选 **JDK 21**，Language level 21
3. **配 Maven**：`Settings` → `Build Tools` → `Maven` → Maven home path 选你的 Maven 解压目录（含 `bin`、`conf` 那层）
4. **准备数据库**：按下面「数据库导入详细步骤」导入脚本，再把 `application.yml` 第 9–10 行的密码改成你本机 MySQL 密码
5. **点运行**：展开 `src/main/java` → `com.ledger` → 右键 **`LedgerApplication.java`** → **`Run 'LedgerApplication'`**
6. **访问**：浏览器打开 **`http://localhost:8099`**，直接跳转到登录页；先注册账号，登录后就能用（本机 8080 被 WorkBuddy 内置服务占用，项目已改用 8099）

> 前端页面已随后端一起提供，**不需要启动 npm、不需要访问 5173**，IDEA 也不用装任何前端插件。

---

## 三、数据库导入详细步骤（三种方式任选一种）

脚本位置：`src/main/resources/schema.sql`（**项目里唯一的 SQL 文件，三合一**：建表 + 管理员端 + test01/test02 全部数据，无需再执行其他脚本）。脚本里已经写了 `CREATE DATABASE ledger_db` 和 `USE ledger_db`，**不用提前手动建库**，直接执行即可，执行完会得到 8 张表和 3 个账号（`test01`、`admin`、`test02`，密码均为 `<your-password>`）。

### 方式 A：只用 IDEA（推荐，不用装别的软件）

1. 在 IDEA 里打开 `src/main/resources/schema.sql`
2. 在 SQL 编辑器上方会有个提示 **「Load SQL Script into Console」** 或直接点右上角 **Execute / 运行图标（▶）**；第一次会让你选数据源
3. 点 **「Connect to database」**，按下面填：
   - Host：`localhost`　Port：`3306`（本机 MySQL 标准端口，见 `C:\ProgramData\MySQL\MySQL Server 8.0\my.ini`）
   - User：`root`　Password：你本机 MySQL 密码
   - Database：先留空（脚本会自己建库）
4. 点 `Test Connection` 测试通过（提示下载驱动就点 Download），确定
5. 回到 SQL 文件，右键编辑器 → **`Run 'schema.sql'`**（或 Ctrl+Shift+F10），控制台执行成功即可
6. 右侧 Database 面板刷新，能看到 `ledger_db` 和里面的 8 张表

### 方式 B：用 Navicat（图形界面，最直观）

1. 打开 Navicat → 菜单 `文件 → 新建连接 → MySQL`，填连接名、主机 `localhost`、**端口 `3306`**、用户名 `root`、密码（你安装 MySQL 时设置的那个），点"测试连接"→ 确定
2. 双击刚建的连接连上服务器
3. 菜单 `文件 → 新建数据库`，库名填 `ledger_db`，字符集选 `utf8mb4`，确定
4. 右键 `ledger_db` → **"运行 SQL 文件…"** → 点 `...` 选择 `F:\project\ledger-system\src\main\resources\schema.sql` → 点"开始"
5. 提示执行成功后，双击 `ledger_db` 刷新，看到 `sys_user`、`acc_account` 等 8 张表即可

> 脚本里已包含 `CREATE DATABASE` 和 `USE`，所以第 3 步建库即使跳过也不会出错。

### 方式 C：用 MySQL 命令行

1. 开始菜单打开 **MySQL 8.0 Command Line Client**，输入 root 密码回车
2. 在 `mysql>` 提示符后执行（Windows 路径用正斜杠）：
   ```sql
   source F:/project/ledger-system/src/main/resources/schema.sql
   ```
3. 屏幕刷过一串 `Query OK` 后，执行 `SHOW DATABASES;` 能看到 `ledger_db`，`USE ledger_db; SHOW TABLES;` 能看到 8 张表即成功

### 导入后必做的一步

打开 `src/main/resources/application.yml`，把数据库密码改成你自己的：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ledger_db?...   ← 端口已是 3306
    username: root
    password: 你本机MySQL密码    ← 改成你安装 MySQL 时设的密码
```

改完再运行 `LedgerApplication`，否则后端连不上数据库会启动失败。

> **连不上的排查顺序**：① MySQL80 服务是否"正在运行"（services.msc）→ ② 端口是不是 3306（Navicat 连接里也要填 3306）→ ③ 密码是不是安装时设的那个（不是默认的 root）。

---

## 四、如果改了前端源码，重新打包一次

1. 在 IDEA 底部终端（Alt + F12）执行：
   ```bash
   cd src/main/frontend
   npm install
   npm run build
   ```
2. `npm run build` 会先生成 `dist/`，再由 `scripts/copy-dist.mjs` 自动覆盖到 `src/main/resources/static/`
3. 重启后端即可看到新页面

---

## 五、技术栈与配色

| 层 | 技术 |
|---|---|
| 后端 | SpringBoot 3.2 / Spring MVC / MyBatis-Plus / MySQL 8.0 / Redis / JWT + Spring Security / Lombok / Validation / EasyExcel |
| 前端 | Vue3 / Vite / Element Plus / Pinia / Vue Router 4 / Axios / ECharts |
| 环境与工具 | IDEA（唯一 IDE）+ JDK 21 + Maven 3.x + Node.js（仅重新打包前端时用）+ MySQL 8.0 + Redis |

主题配色：`#F0FBF8` `#C6EAE5` `#9BCFD8` `#D7DDF4` `#627C91`

---

## 六、核心功能一览

- 用户注册登录（JWT）、个人信息与头像
- 账户科目（预置模板 + 按借贷实时更新余额）
- 复式凭证（借贷平衡校验、删改自动回滚余额、附件上传）
- 收支分类与自定义标签
- 账单流水（友好视图、多条件筛选、Excel 导出）
- 消费分析（ECharts 饼图/折线图/柱状图、资产负债概览）
- 分类月度预算与超支提示

---

## 七、本机已确认的环境（当前这台电脑）

- MySQL 服务：MySQL80（运行中），端口 **3306**，root 密码（已在 `application.yml` 配好）
- 数据库 `ledger_db` 及 8 张表**已导入完成**
- 已预置 IDEA 运行配置 `LedgerApplication`，直接用它运行即可

**现在直接运行**：在 IDEA 右上角运行配置下拉框选 `LedgerApplication` → 点 ▶，然后浏览器打开 **http://localhost:8099**（启动成功后控制台最后也会打印这个网址，按住 Ctrl 点击可直接打开）

---

## 八、常见问题

| 现象 | 处理 |
|---|---|
| Maven 依赖下载慢 | Maven 面板点 Reload，或在 `settings.xml` 配阿里云镜像 |
| 后端启动报数据库连接失败 | 检查 MySQL 是否启动、`application.yml` 密码与库名 `ledger_db` |
| 打开 8099 显示 404 | 确认 `src/main/resources/static/index.html` 存在；不存在就按第三节重新 `npm run build` |
| 前端子页面刷新 404 | `WebConfig` 已配置 history 路由转发，重启后端即可 |
| Redis 没装 | 能启动，但验证码缓存功能失效 |
| `Invalid value type for attribute 'factoryBeanObjectType'` | 已在 `pom.xml` 排除旧版 mybatis-spring 并显式升到 3.0.3，点 Maven 面板 Reload 让依赖生效 |
| `Web server failed to start. Port 8080 was already in use` | 8080 被本机其他程序（如 WorkBuddy 内置服务）占用。项目已把 `application.yml` 的 `server.port` 改成 **8099**，直接访问 `http://localhost:8099` 即可；启动成功后控制台会打印实际网址 |
| 网址没打印出来 | 只有启动成功才会打印；如果没看到，说明启动失败了，往上翻看报错 |
| 登录成功但提示"未登录或登录已过期"、数据加载不出来 | 已修复 `SecurityConfig` 的 `JwtFilter`：解析 token 后同步设置 Spring Security 认证上下文。重启后端即可 |
| 忘记登录密码 | 可用 BCrypt 重置：`用户名 csq123` 密码已重置为 `<your-password>` |

---

## 九、管理员端（新增）

直接访问 **http://localhost:8099/admin/login**（用户端登录页不再放管理员入口链接）。

- 管理员账号：**`admin`**，密码：**`<your-password>`**（与演示用户 `test01` 同密码）
- 管理员端与普通用户端使用**独立登录态**（`admin_token`），可同时在线、互不干扰

### 数据库准备

直接执行项目里唯一的 SQL 文件 `src/main/resources/schema.sql` 即可（它已合并管理员端建表与 admin 账号、test02 数据，无需再执行其他脚本）。可重复执行，每次都会重置为干净的演示数据。

### 管理员端功能

| 页面 | 说明 |
|---|---|
| 系统概览 | 注册用户数、活跃用户数、全站收入/支出、月度收支趋势图、最近注册用户 |
| 用户管理 | 按用户名/昵称/角色/状态检索；查看用户账簿详情；停用/启用账号；重置密码；删除用户及其全部账务数据 |
| 凭证监管 | 跨用户查看凭证列表，按用户、日期、备注筛选，查看借贷分录明细 |
| 科目监管 | 跨用户查看账户科目、余额与启用状态 |
| 操作日志 | 记录管理员登录、启停用户、重置密码、删除用户等操作（含 IP 与时间） |

> 安全设计：注册接口固定写入 `USER` 角色；所有 `/api/admin/**` 接口在服务端重新查库校验 `ADMIN` 角色，
> 普通用户即使拿到管理员页面也无法调用接口；管理员不能停用/删除自身或其他管理员账号。
> 删除用户时在同一事务中清理凭证标签、分录、凭证、预算、标签、分类、科目与用户记录。
