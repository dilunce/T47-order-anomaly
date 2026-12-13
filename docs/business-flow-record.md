# T47 AI 订单异常识别助手 —— 业务流程与测试记录

> 测试时间：2026-12-13　环境：本机 JDK 21 + MySQL 8.3 + 服务端口 18080（正式端口 8080）
> 测试账号：admin / auditor01 / customer01（密码均为 123456）

## 1. 主流程测试（正常路径）

| 步骤 | 请求 | 实际结果 |
|---|---|---|
| 1. 客户登录 | POST /api/auth/login，customer01 | 200，返回 Token，role=CUSTOMER |
| 2. 创建订单 | POST /api/orders，金额 6800 | 200，订单 ID=16，状态 CREATED |
| 3. AI 扫描 | POST /api/orders/16/ai-scan（auditor01） | 200，状态 FLAGGED，风险分 63，命中 R1_AMOUNT |
| 4. 查看标注 | GET /api/orders/16/anomalies | 200，1 条：`R1_AMOUNT 63 分`，理由"订单金额 6800.00 元，超过风险阈值 5000 元" |
| 5. 待核实列表 | GET /api/anomalies/todo | 200，总数 3，按风险分倒序 |
| 6. 核实确认 | POST /api/orders/16/verify，CONFIRMED | 200，状态 FLAGGED → CONFIRMED |
| 7. 处理退款 | POST /api/orders/16/handle，REFUND | 200，状态 CONFIRMED → PROCESSED |
| 8. 关闭订单 | POST /api/orders/16/close | 200，状态 PROCESSED → CLOSED |
| 9. 查看详情 | GET /api/orders/16 | 200，标注 1 条、核实 1 条、处理 1 条、状态日志 5 条 |

订单 16 的完整状态日志：

```
NULL      → CREATED     CUSTOMER  用户下单
CREATED   → FLAGGED     SYSTEM    AI 规则引擎命中异常，综合分 63
FLAGGED   → CONFIRMED   AUDITOR   核实为异常，转处理
CONFIRMED → PROCESSED   AUDITOR   处理动作：REFUND
PROCESSED → CLOSED      AUDITOR   处理完成，关闭订单
```

## 2. 异常分支测试

### 2.1 误报驳回（FLAGGED → DISMISSED → CLOSED）

| 步骤 | 请求 | 实际结果 |
|---|---|---|
| 核实为误报 | POST /api/orders/{id}/verify，FALSE_POSITIVE | 200，状态 DISMISSED |
| 关闭 | POST /api/orders/{id}/close | 200，状态 CLOSED |
| 统计 | GET /api/stats/overview | 误报数 +1，误报率随之变化 |

### 2.2 客户取消（CREATED → CANCELED）

| 步骤 | 请求 | 实际结果 |
|---|---|---|
| 创建订单 | POST /api/orders | 200，状态 CREATED |
| 取消订单 | POST /api/orders/{id}/cancel（本人） | 200，状态 CANCELED |
| 取消后修改 | PUT /api/orders/{id} | 409 / 1001，"只有待识别（CREATED）状态的订单可以修改" |

### 2.3 非法状态流转

| 场景 | 请求 | 实际结果 |
|---|---|---|
| 重复关闭 | 对 CLOSED 订单再次 close | 409 / 1001，"订单当前状态为 CLOSED，不允许关闭" |
| 重复扫描 | 对 FLAGGED 订单 ai-scan | 409 / 1001，"只有待识别（CREATED）状态的订单可以执行 AI 扫描" |
| 重复核实 | 对已核实订单再次 verify | 409（条件更新影响 0 行，唯一索引兜底） |

## 3. 权限与越权测试

| 场景 | 请求 | 实际结果 |
|---|---|---|
| 无 Token | GET /api/auth/me | 401 / 401 |
| 伪造 Token | GET /api/auth/me（Bearer abc.def.ghi） | 401 / 401 |
| 客户访问管理员接口 | GET /api/admin/users（customer token） | 403 / 403 |
| 客户访问他人订单 | GET /api/orders/5（customer06 token） | 403 / 403 |
| 客户在列表接口传他人参数 | GET /api/orders（customer token） | 服务端强制按本人过滤，看不到他人订单 |

## 4. 参数校验测试

| 场景 | 请求 | 实际结果 |
|---|---|---|
| 密码过短 | POST /api/auth/register，password=1 | 400 / 400，"密码长度需为 6-32 位" |
| 金额为 0 | POST /api/orders，amount=0 | 400，金额必须大于 0 |
| 电话格式错误 | POST /api/orders，receiverPhone=123 | 400，收货电话格式不正确 |
| 非法状态值 | GET /api/orders?status=XXX | 400，"状态取值不合法" |
| 重复注册 | 同账号注册两次 | 409 / 409，"账号已存在" |

## 5. 统计测试

| 指标 | 查询 | 实际结果 |
|---|---|---|
| 概览 | GET /api/stats/overview | 总单 16，异常 13，待核实 2，误报 2，误报率 18.18% |
| 按天趋势 | GET /api/stats/trend?days=7 | 返回按天分组的订单数与异常订单数 |
| 规则分布 | GET /api/stats/rules | 4 类规则有命中，R1_AMOUNT 命中 9 次，平均分正常 |

## 6. 构建与启动验证

| 项 | 命令 | 结果 |
|---|---|---|
| 编译打包 | `build.cmd clean package` | BUILD SUCCESS，产出 `target/t47-order-anomaly.jar` |
| 启动 | `java -jar t47-order-anomaly.jar` | Tomcat started on port 8080 |
| 健康检查 | GET /api/health | `{"code":0,"data":{"status":"UP"}}` |
| 接口文档 | GET /doc.html | HTTP 200，7 组 27 个接口 |

## 7. 数据库脚本验证

| 脚本 | 结果 |
|---|---|
| `schema.sql` 空库执行 | 成功，8 张表创建完成 |
| `seed.sql` 执行 | 成功，角色 3 / 用户 10 / 订单 15 / 标注 15 / 核实 10 / 处理 10 / 日志 46 / 操作日志 10 |
| 重复执行 `schema.sql` | 成功（先删后建） |

## 8. 结论

主流程、两条异常分支、越权、参数校验、统计、构建启动均通过，满足课程考查的功能要求。
