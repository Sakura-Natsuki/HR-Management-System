# 人事管理系统(课程设计)


一个面向课程设计与演示场景的前后端分离人事管理系统，覆盖员工、部门、薪资、
考勤、AI 人事数据分析和系统偏好设置。

## 功能概览

- 登录与注册：简化居中登录页，支持管理员与普通用户两种权限。
- 账号安全：密码以 SHA-256 哈希存储；同一账号连续失败 10 次后锁定 30 秒。
- 本地日志：按 `INFO`、`WARN`、`ERROR` 三级写入本地文件，登录页展示最近登录记录。
- 员工管理：员工总数、在职人数、平均薪资等统计，以及员工档案的增删改查。
- 部门管理：部门经理、员工人数、平均薪资等信息和组织结构维护。
- 薪资管理：月度薪资明细、实发金额计算、发放状态及增删改查。
- 考勤管理：全员考勤概况、个人考勤详情、手动补录及记录维护。
- AI 智能总结：汇总人事数据，分析员工积极性并识别高贡献员工，输出纯正向奖励建议和部门协作建议。
- 系统设置：浅色/深色主题切换、登录偏好、表格密度和退出登录。

## 项目结构

```text
.
├─ vue/           Vue 3 + TypeScript + Element Plus 前端
├─ springboot/    Spring Boot + MyBatis-Plus 后端
├─ .github/       GitHub 自动化配置
└─ .vscode/       VS Code 工作区配置
```

## 环境要求

- JDK 21
- Maven 3.9+
- Node.js 20.19+ 或 22.12+
- MySQL 8.0

## 初始化数据库

后端默认连接 `localhost:3306/cooperate`，用户名 `root`，密码 `etoak`。
如需调整，请修改 `springboot/src/main/resources/application.yml`。

执行初始化脚本：

```powershell
mysql -uroot -petoak --default-character-set=utf8mb4 `
  -e "source springboot/sql/schema.sql"
```

脚本会创建业务表，并写入 4 个部门、12 名员工、12 条薪资和近一周考勤演示数据。
重复执行不会重复插入种子数据。

## 演示账号与权限

| 角色 | 用户名 | 密码 | 权限 |
| --- | --- | --- | --- |
| 管理员 | `test` | `test123` | 查看、新增、修改、删除及用户日志 |
| 普通用户 | `staff` | `staff123` | 只读查看与 AI 分析 |

数据库中的密码字段只保存 SHA-256 哈希值。新注册账号默认为普通用户。

## 启动后端

AI 配置为可选。未配置环境变量时，后端及其余业务仍可正常运行；AI 接口会返回友好提示。

```powershell
$env:DEEPSEEK_API_KEY = "你的 API Key"
```

```powershell
cd springboot
mvn spring-boot:run
```

后端默认运行于 `http://127.0.0.1:9090`。

也可以构建并运行可执行 JAR：

```powershell
mvn clean package
java -jar target/springboot-shixun-1.0-SNAPSHOT.jar
```

## 启动前端

```powershell
cd vue
npm install
npm run dev
```

前端默认运行于 `http://127.0.0.1:5173`，开发服务器会将 `/api` 请求代理到后端。

生产构建：

```powershell
npm run build
```

## 主要接口

| 模块 | 接口 |
| --- | --- |
| 登录/注册 | `POST /auth/login`、`POST /auth/register`、`POST /auth/logout` |
| 登录日志 | `GET /auth/login-logs` |
| 员工 | `GET/POST /employees`、`PUT/DELETE /employees/{id}`、`GET /employees/stats` |
| 部门 | `GET/POST /departments`、`PUT/DELETE /departments/{id}`、`GET /departments/stats` |
| 薪资 | `GET/POST /salaries`、`PUT/DELETE /salaries/{id}`、`GET /salaries/stats` |
| 考勤 | `GET/POST /attendance`、`PUT/DELETE /attendance/{id}`、`GET /attendance/overview` |
| 个人考勤 | `GET /attendance/employees/{employeeId}` |
| AI 分析 | `POST /ai/summary` |

## AI 配置

AI 功能通过 OpenAI 兼容 HTTP 接口调用 DeepSeek。密钥只从 `DEEPSEEK_API_KEY`
环境变量读取，不写入前端、代码或 `application.yml`：

```yaml
spring:
  ai:
    openai:
      api-key: ${DEEPSEEK_API_KEY:not-configured}
```

如果未配置密钥、模型请求超时或返回空内容，系统会自动切换到本地人事分析引擎，
仍然生成员工积极性、高贡献员工、正向奖励和部门协作四部分报告。

管理员可以在“AI 智能总结”页面点击“API 设置”，实时录入或替换 DeepSeek API Key。
输入内容始终以星号遮罩，保存前会验证密钥，保存后只返回固定星号状态，不回显密钥。
运行时密钥仅保存在后端内存中并立即生效，后端重启后需重新录入或通过环境变量配置。

## 本地日志

后端运行时将简要日志写入执行目录下的 `logs/hr-system.log`，并按以下等级区分：

- `INFO`：启动、登录成功、注册成功、退出登录。
- `WARN`：登录失败、锁定、权限不足、AI 调用失败。
- `ERROR`：未处理系统异常。

日志文件超过 1 MB 时自动轮换为 `hr-system.log.1`，避免无限增长。

## 主题说明

主题切换入口位于“系统设置”。选择会保存在浏览器 `localStorage` 中：

- 浅色主题使用浅蓝、白色和柔和阴影。
- 深色主题使用黑灰背景、提高对比度的文字和蓝色强调色。
