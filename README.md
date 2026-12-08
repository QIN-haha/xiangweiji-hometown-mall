# 乡味集·家乡特色产品交易平台

乡味集是《JAVA+WEB 应用开发》课程设计项目，采用 Spring Boot 2.7 与 Vue 3 构建面向买家、商家和平台管理员的家乡特色产品交易平台。系统覆盖商品浏览、购物车、订单、模拟支付、退款、评价、店铺入驻和后台审核等完整业务链路。

## 技术栈

| 层次 | 主要技术 |
| --- | --- |
| 后端 | Java 8、Spring Boot 2.7.18、Spring MVC、Spring Validation、Spring Cache |
| 数据访问 | MyBatis-Plus 3.5.3.2、H2 2.1.214、MySQL 8 |
| 安全与接口 | JWT、拦截器、图形验证码、SpringDoc OpenAPI |
| 前端 | Vue 3、Vite 5、Vue Router、Pinia、Element Plus、Axios、ECharts |
| 测试 | JUnit 5、MockMvc、JaCoCo、PowerShell 接口回归、JMeter、Lighthouse |
| 部署 | 可执行 JAR、Dockerfile、Docker Compose、MySQL 8、Redis 7 |

## 主要功能

- 买家端：首页、分类、搜索、商品与店铺详情、收藏、购物车、收货地址、下单、模拟支付、退款、确认收货、评价和个人资料。
- 商家端：经营概览、店铺资料、商品发布与上下架、订单查询、发货和退款处理。
- 管理端：平台概览、用户状态、店铺入驻审核、商品审核、分类、轮播图和审核记录管理。
- 寻味地图：覆盖 31 个省级地区，每省收录 10 种地方特产，并按省份、大区筛选浏览；餐厅列表通过高德地图检索本省 20 家餐饮地点，展示评分、电话、营业时间与地图入口。
- 悬浮助手：全站可唤起“乡味小助手”，结合当前省份的特产目录与餐厅信息回答特产、餐饮和短途寻味路线问题；模型不可用时会自动切换为本地精选建议。
- 公共能力：统一响应与异常处理、参数校验、角色权限、JWT 登录态、操作日志、分页和缓存。

## 工程结构

```text
hometown-mall/
├─ mall-common/       通用响应、异常、常量与工具
├─ mall-domain/       实体、DTO、VO 与 MyBatis-Plus Mapper
├─ mall-service/      认证、商品、购物车、订单、店铺和后台业务
├─ mall-web/          Controller、配置、安全拦截、测试与前端静态资源
├─ mall-ui/           Vue 3 前端源码
├─ deploy/docker/     容器化部署说明
├─ docs/              OpenAPI、PDM、测试统计等工程文档
├─ Dockerfile
├─ docker-compose.yml
└─ hometown_mall.sql  MySQL 8 初始化脚本
```

## 快速运行

环境要求：JDK 8、Maven 3.9。默认配置使用本地 H2 文件数据库，无需安装 MySQL 或 Redis。

```bash
mvn clean package -DskipTests
java -jar mall-web/target/hometown-mall.jar
```

访问 `http://localhost:8080`。源码路径包含中文时，建议先将工程映射或复制到纯 ASCII 路径再执行 Maven 构建。

寻味地图使用 `/#/regional?province=河南` 形式的地址，切换省份后会同步更新查询参数。未配置外部服务密钥时，特产目录、地区筛选和本地助手仍可正常使用，餐厅区域会显示明确的地图服务降级提示。

交付包中已包含可执行 JAR，也可直接运行：

```bash
java -jar hometown-mall.jar
```

默认账号密码均为 `123456`。

| 角色 | 用户名 |
| --- | --- |
| 买家 | buyer |
| 商家 | merchant |
| 管理员 | admin |

## 外部服务配置

高德地图 Web 服务和阿里云百炼兼容接口均通过进程环境变量注入，密钥不会写入源码或前端产物。可参考以下变量名配置，实际值请在运行终端中填写。

| 环境变量 | 用途 | 默认值 |
| --- | --- | --- |
| `AMAP_API_KEY` | 高德地图 Web 服务密钥，用于检索省级餐厅 | 空，餐厅功能降级 |
| `AI_API_KEY` | 阿里云百炼兼容接口密钥，用于悬浮助手 | 空，助手使用本地回答 |
| `AI_BASE_URL` | 模型兼容接口地址 | `https://dashscope.aliyuncs.com/compatible-mode/v1` |
| `AI_MODEL` | 模型名称 | `qwen-plus` |

PowerShell 示例：

```powershell
$env:AMAP_API_KEY = "<高德 Web 服务密钥>"
$env:AI_API_KEY = "<百炼 API 密钥>"
java -jar hometown-mall.jar
```

后端只在进程内读取密钥。高德餐厅结果按省份缓存 10 分钟，接口失败、无结果或密钥无效时返回可展示的降级状态；智能助手调用失败时自动改用本地特产与餐厅建议。

## 数据库与接口

- 默认 H2 数据文件位于运行目录下的 `data/`。
- MySQL 8 可执行 `hometown_mall.sql` 后，以 `--spring.profiles.active=mysql` 启动。默认连接参数见 `application-mysql.yml`，部署时可通过环境变量覆盖。
- OpenAPI 文档入口为 `http://localhost:8080/swagger-ui.html`，原始规范位于 `docs/openapi.yaml` 与 `docs/openapi.json`。
- 数据库表说明与 PowerDesigner XML 位于 `docs/pdm/`。
- H2 控制台在交付配置中关闭，避免部分中文 Windows 主机名触发 H2 的本地地址解析异常；演示数据由 `db/schema.sql` 与 `db/data.sql` 自动初始化。

寻味地图与助手接口均为公开只读接口：

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| `GET` | `/api/regional/provinces` | 获取 31 个省级地区、10 种/省的特产目录概览 |
| `GET` | `/api/regional/specialties?province=河南` | 按省份获取 10 种特产 |
| `GET` | `/api/regional/restaurants?province=河南` | 按省份获取高德餐厅，目标展示 20 家 |
| `POST` | `/api/assistant/chat` | 根据省份与问题返回 AI 或本地助手回答 |

## 前端开发

前端使用 Node.js 18 及以上版本与 pnpm。

```bash
cd mall-ui
pnpm install
pnpm dev
```

生产构建执行 `npm run build`，产物输出到 `mall-ui/dist/`。后端运行所需的静态文件已同步在 `mall-web/src/main/resources/static/`。

## 容器化配置

`docker-compose.yml` 编排 MySQL 8、Redis 7 和应用服务，宿主机访问端口为 `8090`。详细命令见 `deploy/docker/README.md`。验收环境未安装 Docker，因此提交中的容器配置保留为部署方案。

## 测试与质量记录

```powershell
mvn clean verify
```

2026-12-08 对加入寻味地图与助手后的最终源码重新执行 `mvn clean verify`，6 个测试类共 18 个 JUnit 测试全部通过，耗时约 59 秒。JaCoCo 行覆盖 388/485（80.0%），分支覆盖 79/142（55.6%），方法覆盖 125/143（87.4%），类覆盖 22/23（95.7%）。新增测试覆盖 31 个省级地区、310 条特产、省份筛选、非法省份、无高德密钥时的餐厅降级和无 AI 密钥时的本地助手回答。此前的 8081 环境接口回归 86/86 记录、JMeter 原始统计、Lighthouse 报告和 P3C 整改明细继续随交付材料保存。JMeter 原始统计为 740346 次请求、平均响应 70.98 ms、P90 220 ms、P95 444 ms、P99 867 ms、最大响应 3139 ms、平均吞吐 6166.5 次/秒，错误率 0%。

## 实现边界

- 支付流程为模拟支付，不接入真实支付渠道。
- 数据库采用逻辑关联、唯一约束和索引，没有建立物理外键。
- 容器配置未在本次验收机器上实际构建运行。
- 用户调研文档保留空白回收登记，未补造问卷样本或统计数据。

## Git 提交

本仓库按模块、页面和工程交付内容组织提交记录，当前提交数量已超过任务书要求的 30 次，完整数量以 `Git提交记录.txt` 中的计数为准。

GitHub 仓库地址：<https://github.com/QIN-haha/xiangweiji-hometown-mall>，远端默认分支为 `main`，与本地 `master` 的提交历史一致。

