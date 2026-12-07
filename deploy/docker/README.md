# 乡味集容器化部署说明

本目录用于三容器一键部署：MySQL 8、Redis 7 和 Spring Boot 应用。

## 一键启动

```bash
cd hometown-mall
docker compose up -d --build
```

启动完成后访问 `http://localhost:8090`，接口文档位于 `http://localhost:8090/swagger-ui.html`。

## 服务说明

| 服务 | 端口 | 说明 |
| --- | --- | --- |
| app | 8090 → 8080 | Spring Boot 应用，包含前端静态资源 |
| mysql | 3307 → 3306 | MySQL 8，首次启动自动执行 hometown_mall.sql |
| redis | 6380 → 6379 | 缓存与登录态缓存，应用通过 redis profile 接入 |

## 常用命令

```bash
docker compose ps            # 查看容器状态
docker compose logs -f app   # 查看应用日志
docker compose down          # 停止并移除容器
docker compose down -v       # 同时删除数据卷
```

## 配置覆盖

应用默认使用 H2 与本机 Simple 缓存。compose 通过环境变量激活 `mysql` 与 `redis` 两个 profile：

- `SPRING_PROFILES_ACTIVE=mysql,redis`
- `SPRING_DATASOURCE_URL` 指向 `mysql:3306`
- `SPRING_REDIS_HOST` 指向 `redis`

如果本机没有 Docker，可以直接用 `java -jar hometown-mall.jar` 以 H2 模式启动，无需任何外部服务。

