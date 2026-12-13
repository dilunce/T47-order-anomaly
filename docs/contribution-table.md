# 贡献表（contribution-table）

> 课程：《JavaWeb 后端开发技术》　项目：T47 AI 订单异常识别助手
> 说明：本项目按三人小组要求编写本表；组员尚未由老师分配，先由当前成员完成全部模块，待组员确定后补充各自负责模块与提交记录。

## 1. 成员分工

| 成员 | 学号 | 负责模块 | 主要类 / 文件 | Git 提交数 |
|---|---|---|---|---|
| （本人） | 待填 | 全部后端模块：工程骨架、数据库、认证权限、订单、AI 引擎、核实处理、统计、文档 | `backend/src/main/java/com/t47/anomaly/**`、`database/**`、`docs/**` | 7 |
| （组员 1） | 待定 | 待分配（建议：订单模块与统计） | 待定 | 0 |
| （组员 2） | 待定 | 待分配（建议：核实处理与前端/文档） | 待定 | 0 |

> 组员确定后，请把实际负责的类与提交数填入上表，并保证每人都有独立提交。

## 2. 模块与类对应

| 模块 | 主要类 | 说明 |
|---|---|---|
| 工程骨架 | `T47Application`、`pom.xml`、`application.yml`、`build.cmd` | 启动、依赖、配置外置、构建脚本 |
| 公共层 | `Result`、`ResultCode`、`PageResult`、`BizException`、`GlobalExceptionHandler` | 统一响应、错误码、全局异常 |
| 认证 | `JwtUtil`、`JwtInterceptor`、`CurrentUser`、`RequireRole`、`PasswordConfig` | JWT 签发解析、拦截器、BCrypt |
| 用户 | `AuthController`、`UserController`、`AuthService`、`UserService`、`SysUserMapper` | 登录注册、用户管理、角色 |
| 订单 | `OrderController`、`OrderService`、`OrderMapper`、`BizOrder` | 创建、分页、详情、修改、取消、日志 |
| AI 标注 | `AnomalyController`、`AnomalyService`、`AnomalyEngine`、5 个规则类 | 规则引擎、标注结果、待核实列表 |
| 核实处理 | `VerifyController`、`HandleController`、`VerifyService`、`HandleService` | 核实、处理、关闭、状态日志 |
| 统计 | `StatsController`、`StatsService`、`Statistics` 相关 SQL | 概览、趋势、规则分布 |
| 数据库 | `schema.sql`、`seed.sql` | 8 张表、索引、外键、模拟数据 |

## 3. 提交记录（git log）

| 提交 | 说明 |
|---|---|
| `5decc0a` | 初始化后端骨架与数据库脚本 |
| `8dfabaf` | 注册登录、JWT 拦截器、角色校验与用户管理 |
| `60b91f5` | 重写 README 为课程提交说明并补充 Dockerfile |
| `efc8d8a` | 构建脚本改为纯 ASCII，避免 cmd 按 GBK 解析中文报错 |
| `aea7a18` | 订单、AI 标注、核实、处理、统计全流程 |
| `cf4c413` | 增加修改订单与规则字典接口，接口数 27 |
| （后续） | docs 文档、题库、README 更新、tag 冻结 |

## 4. 诚信声明

- 所有数据均为模拟数据，不含真实个人信息、真实密码或密钥；
- 代码与文档的实际编写过程如实记录在 `ai-usage-statement.md`；
- 每位成员需能解释自己提交的代码，答辩时接受口头追问。
