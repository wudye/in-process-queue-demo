线程池（mysqlWorkerExecutor）控制并发执行任务的线程数。
Hikari（spring.datasource.hikari.maximum-pool-size 等）控制可同时打开的数据库连接数。
当异步任务在执行期间会访问数据库（`@Transactional` / JPA 操作）时，每个并发执行的任务通常会占用一个连接；因此线程池并发数不应超过可用 DB 连接数（留出给同步请求和其他后台任务的保留连接）。
关键要点（要做的事）
把线程池最大并发数设置为小于或等于 Hikari 的 max minus 预留连接（比如给 web 请求/监控/迁移任务保留 2–5 个连接）。
例：Hikari max = 20，保留 5 → 线程池 max ≈ 15。
根据任务类型调整：如果任务 CPU 密集，线程数按 CPU 核数；若 I/O/DB 密集，按 DB 连接数限制。
使用有界队列或合理拒绝策略来做回压（避免无限排队导致 OOM 或请求积压）。常用策略：CallerRunsPolicy（降级到调用线程）或记录并写入 DLQ。
监控并发连接/队列长度/等待时间，基于指标调整配置。
记得在异步任务中为每个线程使用独立事务（`@Transactional`）以避免 EntityManager 线程安全问题

# common way
    简短总结：可以直接用线程池 + 普通 JPA（Repository/\@Transactional）来做异步 CRUD，关键在于保证每个异步任务在独立事务中执行，并将线程池大小与数据库连接池容量对齐以避免资源争用。
    
    直接用 Spring 的线程池把 JPA 操作放到异步线程里是常见做法，但要注意几条关键点：
    EntityManager 不是线程安全的：不要在多个线程复用同一个 EntityManager 实例。把数据库操作放到带事务的方法里（@Transactional）或在任务内部使用 TransactionTemplate，这样每个线程会有独立的 EntityManager/事务上下文。
    Repository 代理是线程安全的，可以在多线程中注入并使用。
    线程数不要超过数据库连接池最大连接数（最大并发写入 ≲ datasource maxConnections），否则会出现等待/超时。
    批量写入建议开启 JDBC batch（hibernate.jdbc.batch_size）并在长批次里手动 flush/clear 提高性能。
    异常/重试、幂等性、顺序性需要按业务设计（异步时不能假定顺序或自动重放）
        异常/重试：用 Spring Retry（或 RetryTemplate）做幂等重试 + 指数退避 + 最终 Recover 将失败写入 DLQ/错误表。
    幂等性：用业务唯一键/唯一索引 + 事前存在检查 / upsert / 捕获唯一约束异常来保证幂等。
    顺序性：按业务实体（比如 ID）做串行化处理（单线程 Executor per-key）或使用 Kafka 分区键保证同键顺序。
    下面给出两个最常用的代码片段：带重试的异步 JPA 写入（含幂等判断），以及按实体键串行提交的简单实现。

# 开启 JDBC batch
    在 DB 驱动层启用批量（MySQL 常用 rewriteBatchedStatements=true），
    在 Hibernate 层设置 hibernate.jdbc.batch_size、并按批次调用 EntityManager#flush() 
    和 EntityManager#clear() 释放上下文与一批次绑定的内存。

    # 驱动/连接层（MySQL 推荐）
    spring.datasource.url=jdbc:mysql://localhost:3306/yourdb?useSSL=false&serverTimezone=UTC&rewriteBatchedStatements=true
    spring.datasource.username=youruser
    spring.datasource.password=yourpass
    
    # Hibernate 批量相关
    spring.jpa.properties.hibernate.jdbc.batch_size=50
    spring.jpa.properties.hibernate.order_inserts=true
    spring.jpa.properties.hibernate.order_updates=true
    spring.jpa.properties.hibernate.generate_statistics=false
    
    # 可选：开启日志以观察批量 SQL（部署时关闭）
    logging.level.org.hibernate.SQL=debug
    logging.level.org.hibernate.type.descriptor.sql.BasicBinder=trace
        

# config way
    public class md MysqlThreadPoolConfig.java - 线程池配置类
    DatabaseOperation.java - 单个数据库操作模型
    BatchOperation.java - 批量数据库操作模型
    MysqlOperationProcessor.java - 单操作处理器
    MysqlBatchProcessor.java - 批量操作处理器{
    }
