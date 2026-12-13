# 答辩演示指南（照着点即可）

> 演示工具：Postman（或 Apifox 导入同一个集合）
> 演示集合：`docs/api-test/T47-demo.postman_collection.json`
> 演示时长：约 2 分钟

## 一、演示前 5 分钟准备

1. 启动后端：
   ```cmd
   cd /d "D:\creation\xiangmu\JavaWeb\T47-order-anomaly"
   .\build.cmd spring-boot:run
   ```
   看到 `Tomcat started on port 8080` 即可。

2. 重置数据（可选，但推荐，保证演示干净）：
   ```cmd
   mysql -u root -p < database/schema.sql
   mysql -u root -p t47_anomaly < database/seed.sql
   ```

3. 打开 Postman → Import → 选 `T47-demo.postman_collection.json`；
4. 确认集合变量 `baseUrl = http://localhost:8080`；
5. 按下面顺序点每个请求的 **Send**。

## 二、演示顺序与话术

| 步 | 请求 | 你会看到 | 建议话术 |
|---|---|---|---|
| 1 | 01 审核员登录 | 200，返回 token | "登录后签发 JWT，后续请求带 Bearer Token" |
| 2 | 02 客户登录 | 200，返回 token | "三种角色：管理员、审核员、客户" |
| 3 | 03 创建订单 | 200，`status=CREATED` | "客户下单，状态已下单，等待 AI 扫描" |
| 4 | 04 AI 扫描 | 200，`status=FLAGGED`，`riskScore=63` | "规则引擎打分，超过 60 判定异常，转待核实" |
| 5 | 05 查看命中理由 | 200，`R1_AMOUNT` 与中文理由 | "每条命中都存了理由，可解释，不是黑盒" |
| 6 | 06 核实确认 | 200 | "审核员核实确认真异常，状态转已确认" |
| 7 | 07 处理退款 | 200 | "确认异常后处理，转已处理" |
| 8 | 08 关闭订单 | 200 | "处理完成关闭，终态" |
| 9 | 09 订单详情 | 200，`logs` 有 5 条 | "每次状态变更都有日志，处理人、时间、备注齐全" |
| 10 | 10 统计概览 | 200，含误报率 | "系统统计异常订单数、误报率" |
| 11 | 11 越权（客户访问管理员接口） | **403** | "接口级权限：角色不匹配直接拒绝" |
| 12 | 12 越权（客户访问他人订单） | **403** | "数据级权限：客户只能看自己的单" |

## 三、2 分钟时间分配

| 时间 | 内容 |
|---|---|
| 0:00–0:15 | 开场：项目一句话（AI 标注 → 人工核实 → 处理 → 关闭） |
| 0:15–0:45 | 步骤 1–4：登录、下单、AI 扫描（重点看 FLAGGED 和分数） |
| 0:45–1:15 | 步骤 5–8：核实、处理、关闭（重点看状态变化） |
| 1:15–1:35 | 步骤 9–10：详情日志、统计概览 |
| 1:35–2:00 | 步骤 11–12：两次 403 越权 |

## 四、常见问题

| 现象 | 原因 | 处理 |
|---|---|---|
| 401 未登录 | 没点登录，或 Token 变量没保存 | 先点 01/02 登录；检查集合变量 |
| 409 非法状态 | 订单已经流转过（重复演示） | 重新执行 seed.sql，再点 03 创建新订单 |
| 403 但预期成功 | Token 用了错的角色 | 检查请求头用的 `auditorToken` 还是 `customerToken` |
| 连接失败 | 后端没启动 | 先 `build.cmd spring-boot:run` |
| 数据是旧的 | 演示过多次 | 重跑 `schema.sql` + `seed.sql` |

## 五、用 Apifox 演示（课程推荐）

### 5.1 导入集合

1. 打开 Apifox → 进入项目；
2. 左侧「导入」或 `项目设置 → 导入数据 → Postman`；
3. 选择 `docs/api-test/T47-demo.postman_collection.json` → 导入；
4. 右上角「环境管理」新建环境，变量：`baseUrl = http://localhost:8080`。

### 5.2 保存 Token 和订单号（Apifox 手动方式）

Apifox 对 Postman 的 `pm.*` 脚本支持有限，导入后脚本可能不执行，**手动保存三个变量即可**：

| 步骤 | 操作 |
|---|---|
| 发送 01 审核员登录 | 响应里复制 `data.token`，粘贴到环境变量 `auditorToken` |
| 发送 02 客户登录 | 复制 `data.token`，粘贴到环境变量 `customerToken` |
| 发送 03 创建订单 | 复制 `data.id`，粘贴到环境变量 `orderId` |

之后 04–12 的请求会自动使用 `{{auditorToken}}`、`{{customerToken}}`、`{{orderId}}`。

### 5.3 更省事的做法：后置提取变量

在 01/02/03 请求的「后置操作」里添加「提取变量」：

| 请求 | JSONPath | 变量名 |
|---|---|---|
| 01 审核员登录 | `$.data.token` | `auditorToken` |
| 02 客户登录 | `$.data.token` | `customerToken` |
| 03 创建订单 | `$.data.id` | `orderId` |

设置一次，之后每次发送都会自动更新变量。

### 5.4 查看接口文档

Apifox 也支持直接导入 OpenAPI：`导入数据 → OpenAPI`，选择 `docs/api-doc/openapi.json`，会得到 27 个接口的文档（但没有演示顺序，演示仍用上面的集合）。

### 5.5 备用方案

打开 `http://localhost:8080/doc.html`，在对应接口点「调试」逐个发送，效果一样，只是慢一点。
