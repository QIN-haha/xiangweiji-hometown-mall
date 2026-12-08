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

## 数据库与接口

- 默认 H2 数据文件位于运行目录下的 `data/`。
- MySQL 8 可执行 `hometown_mall.sql` 后，以 `--spring.profiles.active=mysql` 启动。默认连接参数见 `application-mysql.yml`，部署时可通过环境变量覆盖。
- OpenAPI 文档入口为 `http://localhost:8080/swagger-ui.html`，原始规范位于 `docs/openapi.yaml` 与 `docs/openapi.json`。
- 数据库表说明与 PowerDesigner XML 位于 `docs/pdm/`。
- H2 控制台在交付配置中关闭，避免部分中文 Windows 主机名触发 H2 的本地地址解析异常；演示数据由 `db/schema.sql` 与 `db/data.sql` 自动初始化。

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

2026-12-08 对最终源码重新执行 `mvn clean verify`，5 个测试类共 14 个 JUnit 测试全部通过，耗时约 19 秒；8081 环境接口回归 86/86 通过。JaCoCo 行覆盖 373/470（79.4%），分支覆盖 79/142（55.6%），方法覆盖 118/136（86.8%），类覆盖 20/21（95.2%）。接口回归日志、JMeter 原始统计、Lighthouse 报告、Surefire 与 JaCoCo 明细均随交付材料保存。JMeter 原始统计为 740346 次请求、平均响应 70.98 ms、P90 220 ms、P95 444 ms、P99 867 ms、最大响应 3139 ms、平均吞吐 6166.5 次/秒，错误率 0%。阿里巴巴 P3C 2.1.1 对 84 个主源码文件完成扫描，首次记录 120 条告警，整改后四个模块均复扫为 0；P3C 明细随交付材料保存。

## 实现边界

- 支付流程为模拟支付，不接入真实支付渠道。
- 数据库采用逻辑关联、唯一约束和索引，没有建立物理外键。
- 容器配置未在本次验收机器上实际构建运行。
- 用户调研文档保留空白回收登记，未补造问卷样本或统计数据。

## Git 提交

本仓库按模块、页面和工程交付内容组织提交记录，当前提交数量已超过任务书要求的 30 次，完整数量以 `Git提交记录.txt` 中的计数为准。

GitHub 仓库地址：<https://github.com/QIN-haha/xiangweiji-hometown-mall>，远端默认分支为 `main`，与本地 `master` 的提交历史一致。

