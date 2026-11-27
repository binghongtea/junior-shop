初级 Java 后端配套练习项目（JDK17 / Maven / Spring Boot3.5.16）
先按飞书 00 总导航逐册学习，不要直接把源码复制当作已经掌握。
本项目没有登录与权限控制，仅供本机学习；不要直接对公网开放。

1. mvn test：使用独立 H2 内存测试库，验证核心业务，不需要本机 MySQL/Redis/MQ。
2. 本机安装 MySQL8.4 后执行 schema.sql，设置 DB_PASSWORD，再 mvn spring-boot:run。
   也可安装 Docker Desktop（Linux 容器）后，在 PowerShell 设置 DB_PASSWORD、MYSQL_ROOT_PASSWORD、MQ_PASSWORD；
   执行 docker compose up -d，等待 MySQL 初始化完成后再运行应用。
   容器映射仅绑定127.0.0.1。初始化脚本只在全新数据卷上运行；已有卷需要手动执行 schema.sql。
3. 默认仅需要MySQL。启用Redis：mvn spring-boot:run "-Dspring-boot.run.profiles=redis"。
4. 启用Redis与MQ：mvn spring-boot:run "-Dspring-boot.run.profiles=redis,mq"。
5. GET /products、GET /products/1、POST /orders、GET /orders/{id}、POST /orders/{id}/cancel。
6. POST /demo/messages 仅在mq profile开放，用于独立学习消息与幂等；不是自动可靠的下单通知链路。
7. Redis为允许短时不一致的演示缓存；真实扣库存仍使用MySQL条件更新，不依赖缓存库存。
8. mvn package 生成 target/junior-shop-0.0.1-SNAPSHOT.jar；java -jar 加环境变量运行。
9. MySQL、Redis、RabbitMQ真实联调需自行按飞书验收表执行；H2通过不代表这些组件已全部验证。
10. 不提供任何仓库操作步骤。所有密码使用你自己的本机学习密码，不写真实账号凭证。
