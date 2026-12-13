# T47 AI 订单异常识别助手 —— 数据库设计

> 数据库：MySQL 8　库名：`t47_anomaly`　字符集：`utf8mb4` / `utf8mb4_general_ci`
> 脚本：`database/schema.sql`（建表）、`database/seed.sql`（初始化数据）

## 1. ER 图

```mermaid
erDiagram
    sys_role ||--o{ sys_user : "拥有"
    sys_user ||--o{ biz_order : "下单"
    sys_user ||--o{ order_verify_record : "核实"
    sys_user ||--o{ order_handle_record : "处理"
    biz_order ||--o{ ai_anomaly_result : "标注"
    biz_order ||--o| order_verify_record : "核实"
    biz_order ||--o{ order_handle_record : "处理"
    biz_order ||--o{ order_status_log : "流转"
    sys_user ||--o{ sys_operation_log : "操作"

    sys_role {
        bigint id PK
        varchar code UK
        varchar name
    }
    sys_user {
        bigint id PK
        varchar username UK
        varchar password
        bigint role_id FK
        tinyint status
    }
    biz_order {
        bigint id PK
        varchar order_no UK
        bigint customer_id FK
        decimal amount
        varchar status
        int version
        tinyint deleted
    }
    ai_anomaly_result {
        bigint id PK
        bigint order_id FK
        varchar rule_code
        int score
        varchar reason
    }
    order_verify_record {
        bigint id PK
        bigint order_id FK
        bigint auditor_id FK
        varchar result
    }
    order_handle_record {
        bigint id PK
        bigint order_id FK
        bigint handler_id FK
        varchar action
    }
    order_status_log {
        bigint id PK
        bigint order_id FK
        varchar from_status
        varchar to_status
        bigint operator_id
    }
    sys_operation_log {
        bigint id PK
        bigint user_id
        varchar module
        varchar uri
    }
```

## 2. 表结构

### 2.1 sys_role（角色表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| code | VARCHAR(32) | NOT NULL, UNIQUE | ADMIN / AUDITOR / CUSTOMER |
| name | VARCHAR(64) | NOT NULL | 角色名称 |
| description | VARCHAR(255) | NULL | 说明 |
| created_at | DATETIME | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |

### 2.2 sys_user（用户表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| username | VARCHAR(64) | NOT NULL, UNIQUE | 登录账号 |
| password | VARCHAR(100) | NOT NULL | BCrypt 哈希 |
| real_name | VARCHAR(64) | NOT NULL | 姓名（模拟数据） |
| phone | VARCHAR(20) | NULL | 手机号（模拟数据） |
| role_id | BIGINT | NOT NULL, FK → sys_role(id) | 角色 |
| status | TINYINT | NOT NULL DEFAULT 1 | 1 正常 / 0 禁用 |
| created_at / updated_at | DATETIME | NOT NULL | 时间 |

### 2.3 biz_order（订单表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK, AUTO_INCREMENT | 主键 |
| order_no | VARCHAR(32) | NOT NULL, UNIQUE | 订单号（防重复下单） |
| customer_id | BIGINT | NOT NULL, FK → sys_user(id) | 下单客户 |
| item_name | VARCHAR(128) | NOT NULL | 商品名称 |
| amount | DECIMAL(12,2) | NOT NULL | 金额（精确小数） |
| receiver_name | VARCHAR(64) | NOT NULL | 收货人 |
| receiver_phone | VARCHAR(20) | NOT NULL | 收货电话 |
| receiver_address | VARCHAR(255) | NOT NULL | 收货地址 |
| status | VARCHAR(16) | NOT NULL DEFAULT 'CREATED' | 7 种状态 |
| anomaly_flag | TINYINT | NOT NULL DEFAULT 0 | 是否被标注异常 |
| risk_score | INT | NOT NULL DEFAULT 0 | 综合风险分 0-100 |
| version | INT | NOT NULL DEFAULT 0 | 乐观锁版本号 |
| remark | VARCHAR(255) | NULL | 备注 |
| deleted | TINYINT | NOT NULL DEFAULT 0 | 逻辑删除 |
| created_at / updated_at | DATETIME | NOT NULL | 时间 |

### 2.4 ai_anomaly_result（AI 标注结果表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | 主键 |
| order_id | BIGINT | NOT NULL, FK → biz_order(id) | 订单 |
| rule_code | VARCHAR(32) | NOT NULL | R1_AMOUNT 等 |
| rule_name | VARCHAR(64) | NOT NULL | 规则名称 |
| score | INT | NOT NULL | 该规则评分 |
| level | VARCHAR(16) | NOT NULL | HIGH / MEDIUM / LOW |
| reason | VARCHAR(255) | NOT NULL | 命中理由（可解释） |
| model_version | VARCHAR(32) | NOT NULL DEFAULT 'rule-engine-v1' | 引擎版本 |
| created_at | DATETIME | NOT NULL | 时间 |

### 2.5 order_verify_record（人工核实记录表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | 主键 |
| order_id | BIGINT | NOT NULL, **UNIQUE** | 一单只能核实一次 |
| auditor_id | BIGINT | NOT NULL, FK → sys_user(id) | 核实人 |
| result | VARCHAR(16) | NOT NULL | CONFIRMED / FALSE_POSITIVE |
| remark | VARCHAR(255) | NULL | 备注 |
| created_at | DATETIME | NOT NULL | 核实时间 |

### 2.6 order_handle_record（处理记录表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | 主键 |
| order_id | BIGINT | NOT NULL, FK → biz_order(id) | 订单 |
| handler_id | BIGINT | NOT NULL, FK → sys_user(id) | 处理人 |
| action | VARCHAR(16) | NOT NULL | REFUND / BLOCK / RELEASE |
| remark | VARCHAR(255) | NULL | 备注 |
| created_at | DATETIME | NOT NULL | 时间 |

### 2.7 order_status_log（状态变更日志表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | 主键 |
| order_id | BIGINT | NOT NULL, FK → biz_order(id) | 订单 |
| from_status | VARCHAR(16) | NULL | 原状态，NULL 表示创建 |
| to_status | VARCHAR(16) | NOT NULL | 新状态 |
| operator_id | BIGINT | NULL | 操作人，NULL 表示系统 |
| operator_role | VARCHAR(16) | NULL | ADMIN / AUDITOR / CUSTOMER / SYSTEM |
| remark | VARCHAR(255) | NULL | 备注 |
| created_at | DATETIME | NOT NULL | 时间 |

### 2.8 sys_operation_log（操作日志表）

| 字段 | 类型 | 约束 | 说明 |
|---|---|---|---|
| id | BIGINT | PK | 主键 |
| user_id | BIGINT | NULL | 操作人 |
| module | VARCHAR(32) | NOT NULL | AUTH / ORDER / VERIFY / HANDLE / STATS |
| action | VARCHAR(64) | NOT NULL | 操作描述 |
| method | VARCHAR(10) | NOT NULL | HTTP 方法 |
| uri | VARCHAR(255) | NOT NULL | 请求路径 |
| ip | VARCHAR(64) | NULL | 客户端 IP |
| cost_ms | INT | NOT NULL DEFAULT 0 | 耗时（毫秒） |
| success | TINYINT | NOT NULL DEFAULT 1 | 是否成功 |
| error_msg | VARCHAR(500) | NULL | 失败原因（脱敏） |
| created_at | DATETIME | NOT NULL | 时间 |

## 3. 索引设计说明

| 索引 | 表 | 作用 |
|---|---|---|
| `uk_role_code(code)` | sys_role | 角色编码唯一 |
| `uk_user_username(username)` | sys_user | 账号唯一，登录查询走索引 |
| `idx_user_role(role_id)` | sys_user | 按角色筛用户；外键支撑索引 |
| `uk_order_no(order_no)` | biz_order | 订单号唯一，防重复下单 |
| `idx_order_status_created(status, created_at)` | biz_order | 列表"按状态筛 + 按时间排"复合索引，遵循最左前缀 |
| `idx_order_customer(customer_id)` | biz_order | 客户查自己的订单；外键支撑索引 |
| `uk_anomaly_order_rule(order_id, rule_code)` | ai_anomaly_result | 同一单同一规则只记一条，保证重复扫描幂等 |
| `idx_anomaly_rule(rule_code)` | ai_anomaly_result | 按规则统计 |
| `uk_verify_order(order_id)` | order_verify_record | 一单只能核实一次，防重复审批 |
| `idx_verify_auditor(auditor_id)` | order_verify_record | 按审核员统计 |
| `idx_handle_order(order_id)` | order_handle_record | 查询处理记录 |
| `idx_status_log_order(order_id)` | order_status_log | 按订单查流转历史 |
| `idx_status_log_time(created_at)` | order_status_log | 按时间审计 |
| `idx_op_user(user_id)` / `idx_op_time(created_at)` | sys_operation_log | 操作日志查询 |

设计原则：

- 主键自增、短小、稳定，供外键引用；
- 业务唯一性（角色编码、账号、订单号、一单一次核实）用唯一索引，数据库层兜底并发；
- 查询高频字段（状态、客户、时间）建普通/复合索引；
- 低区分度字段（如 `anomaly_flag`）单独建索引收益低，不建。

## 4. 关系说明

| 关系 | 类型 | 说明 |
|---|---|---|
| sys_role → sys_user | 1 : N | 一个角色多个用户 |
| sys_user → biz_order | 1 : N | 一个客户多笔订单 |
| biz_order → ai_anomaly_result | 1 : N | 一笔订单可命中多条规则 |
| biz_order → order_verify_record | 1 : 1 | 一笔订单只核实一次（唯一索引） |
| biz_order → order_handle_record | 1 : N | 一笔订单可多次处理 |
| biz_order → order_status_log | 1 : N | 每次流转一条日志 |

外键均采用默认 `RESTRICT`：父记录被引用时不允许删除，避免产生孤儿数据。

## 5. 初始化数据

`seed.sql` 在空库执行后包含：

| 表 | 条数 | 说明 |
|---|---|---|
| sys_role | 3 | 管理员 / 审核员 / 客户 |
| sys_user | 10 | 1 管理员、3 审核员、6 客户（模拟数据） |
| biz_order | 15 | 覆盖 7 种状态，含异常与误报样本 |
| ai_anomaly_result | 15 | 覆盖 R1–R4 规则 |
| order_verify_record | 10 | 8 条确认异常、2 条误报 |
| order_handle_record | 10 | 退款 / 拦截 / 放行 |
| order_status_log | 46 | 由 `INSERT ... SELECT` 按状态批量生成 |
| sys_operation_log | 10 | 示例操作记录 |

所有账号密码明文均为 `123456`（仅课程演示），库中保存 BCrypt 哈希。

## 6. 脚本执行

```bash
mysql -u root -p < database/schema.sql
mysql -u root -p t47_anomaly < database/seed.sql
```

`schema.sql` 先删后建，可重复执行；`seed.sql` 使用事务，全部成功才提交。
