# T47 AI 订单异常识别助手 —— 接口文档说明

> 在线文档：启动服务后访问 `http://localhost:8080/doc.html`（Knife4j）
> 基础路径：`http://localhost:8080`
> 共 27 个接口，覆盖认证、用户、订单、AI 标注、核实、处理、统计

## 1. 通用规范

### 1.1 认证

除登录、注册、健康检查外，所有接口都需要在请求头携带 Token：

```
Authorization: Bearer <token>
```

Token 由 `POST /api/auth/login` 签发，默认有效期 120 分钟。

### 1.2 统一响应

```json
{
  "code": 0,
  "message": "成功",
  "data": {},
  "timestamp": 1765353600000
}
```

### 1.3 错误码

| code | HTTP | 含义 |
|---|---|---|
| 0 | 200 | 成功 |
| 400 | 400 | 参数校验失败 |
| 401 | 401 | 未登录或 Token 过期 |
| 403 | 403 | 无权限访问 |
| 404 | 404 | 资源不存在 |
| 409 | 409 | 数据冲突 / 重复提交 |
| 1001 | 409 | 非法状态流转 |
| 1002 | 409 | 重复提交 |
| 500 | 500 | 系统异常 |

### 1.4 分页

请求参数：`current`（从 1 开始，默认 1）、`size`（默认 10，最大 100）。
响应结构：

```json
{
  "total": 15,
  "pages": 2,
  "current": 1,
  "size": 10,
  "records": []
}
```

## 2. 认证与健康检查

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/api/auth/login` | 公开 | 登录，返回 Token 与用户信息 |
| POST | `/api/auth/register` | 公开 | 注册，角色固定 CUSTOMER |
| GET | `/api/auth/me` | 登录 | 当前登录用户 |
| GET | `/api/health` | 公开 | 健康检查，供容器探针 |

**登录示例**

```http
POST /api/auth/login
Content-Type: application/json

{"username": "admin", "password": "123456"}
```

```json
{
  "code": 0,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "tokenType": "Bearer",
    "expiresIn": 7200,
    "user": {"id": 1, "username": "admin", "roleCode": "ADMIN", "roleName": "管理员"}
  }
}
```

失败：账号或密码错误 → HTTP 401，`{"code":401,"message":"账号或密码错误"}`。

## 3. 用户与角色（管理员）

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/api/admin/users` | ADMIN | 用户分页，支持 `keyword`、`roleId` |
| PATCH | `/api/admin/users/{id}/status` | ADMIN | 启用/禁用，body `{"status":0|1}` |
| PATCH | `/api/admin/users/{id}/role` | ADMIN | 调整角色，body `{"roleId":2}` |
| GET | `/api/roles` | ADMIN | 角色列表 |

约束：不能修改自己的状态；不能把最后一个管理员降级。

## 4. 订单

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/api/orders` | CUSTOMER/ADMIN | 创建订单，状态 CREATED |
| GET | `/api/orders` | AUDITOR/ADMIN | 多条件分页 |
| GET | `/api/orders/my` | 登录 | 我的订单 |
| GET | `/api/orders/{id}` | 登录 | 订单详情（多表关联 + 明细） |
| PUT | `/api/orders/{id}` | 登录（客户仅本人） | 修改收货信息，仅 CREATED |
| POST | `/api/orders/{id}/cancel` | 登录（客户仅本人） | 取消，仅 CREATED |
| GET | `/api/orders/{id}/logs` | 登录（客户仅本人） | 状态日志 |

**查询参数**（`/api/orders`、`/api/orders/my`）：

| 参数 | 类型 | 说明 |
|---|---|---|
| keyword | string | 订单号 / 商品名 / 收货人，模糊匹配 |
| status | string | CREATED / FLAGGED / CONFIRMED / PROCESSED / DISMISSED / CANCELED / CLOSED |
| minAmount / maxAmount | decimal | 金额区间 |
| startDate / endDate | date | 创建日期区间（yyyy-MM-dd） |
| current / size | int | 分页 |

**创建订单示例**

```http
POST /api/orders
Authorization: Bearer <customer-token>

{
  "itemName": "模拟商品-智能手表",
  "amount": 6800.00,
  "receiverName": "模拟用户05",
  "receiverPhone": "13800000005",
  "receiverAddress": "模拟省A市B区模拟路1号",
  "remark": "演示订单"
}
```

**详情响应结构**（`OrderDetailVO`）：

```json
{
  "order": { "id": 16, "orderNo": "T47...", "customerName": "模拟用户01", "status": "CLOSED", "riskScore": 63 },
  "anomalies": [ { "ruleCode": "R1_AMOUNT", "score": 63, "reason": "订单金额 6800.00 元，超过风险阈值 5000 元" } ],
  "verify": { "result": "CONFIRMED", "remark": "核实为异常" },
  "handles": [ { "action": "REFUND" } ],
  "logs": [ { "fromStatus": "CREATED", "toStatus": "FLAGGED" } ]
}
```

## 5. AI 标注

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/api/orders/{id}/ai-scan` | AUDITOR/ADMIN | 执行规则引擎，仅 CREATED 可扫描 |
| GET | `/api/orders/{id}/anomalies` | 登录（客户仅本人） | 标注明细 |
| GET | `/api/anomalies/todo` | AUDITOR/ADMIN | 待核实列表（FLAGGED，按风险分倒序） |
| GET | `/api/rules` | 登录 | 规则字典（5 条） |

扫描逻辑：5 条规则并行打分 → 综合分取最高 → ≥60 转 FLAGGED 并写 `ai_anomaly_result`；否则仅记录风险分。

## 6. 人工核实

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/api/orders/{id}/verify` | AUDITOR/ADMIN | 核实：CONFIRMED / FALSE_POSITIVE |
| GET | `/api/orders/{id}/verify-record` | AUDITOR/ADMIN | 核实记录 |

```http
POST /api/orders/16/verify
Authorization: Bearer <auditor-token>

{"result": "CONFIRMED", "remark": "核实为异常，转处理"}
```

- `CONFIRMED` → 订单转 `CONFIRMED`
- `FALSE_POSITIVE` → 订单转 `DISMISSED`（计入误报率）
- 重复核实 → HTTP 409（条件更新影响 0 行 + 唯一索引兜底）

## 7. 处理与关闭

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| POST | `/api/orders/{id}/handle` | AUDITOR/ADMIN | REFUND / BLOCK / RELEASE，CONFIRMED → PROCESSED |
| GET | `/api/orders/{id}/handle-records` | 登录（客户仅本人） | 处理记录 |
| POST | `/api/orders/{id}/close` | AUDITOR/ADMIN | PROCESSED / DISMISSED → CLOSED |

```http
POST /api/orders/16/handle
Authorization: Bearer <auditor-token>

{"action": "REFUND", "remark": "已原路退款"}
```

## 8. 统计

| 方法 | 路径 | 权限 | 说明 |
|---|---|---|---|
| GET | `/api/stats/overview` | AUDITOR/ADMIN | 概览：异常订单数、待核实、误报率等 |
| GET | `/api/stats/trend?days=7` | AUDITOR/ADMIN | 按天趋势（1–90 天） |
| GET | `/api/stats/rules` | AUDITOR/ADMIN | 规则命中分布（次数 + 平均分） |

概览示例：

```json
{
  "code": 0,
  "data": {
    "totalOrders": 16,
    "anomalyOrders": 13,
    "pendingVerify": 2,
    "verifiedCount": 11,
    "falsePositive": 2,
    "misreportRate": 18.18,
    "processedCount": 4,
    "closedCount": 5
  }
}
```

## 9. 越权与异常场景（测试用）

| 场景 | 请求 | 预期 |
|---|---|---|
| 无 Token | GET /api/auth/me | 401 |
| 伪造 Token | GET /api/auth/me（Bearer abc.def.ghi） | 401 |
| 客户访问管理员接口 | GET /api/admin/users（customer token） | 403 |
| 客户访问他人订单 | GET /api/orders/5（customer06 token） | 403 |
| 非法状态流转 | 对 CLOSED 订单再次 close | 409 / 1001 |
| 重复扫描 | 对 FLAGGED 订单 ai-scan | 409 / 1001 |
| 参数错误 | 注册密码 1 位 | 400 |

## 10. 测试账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | 123456 | 管理员 |
| auditor01 / auditor02 / auditor03 | 123456 | 审核员 |
| customer01 ~ customer06 | 123456 | 客户 |
