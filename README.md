# MiniSpring

JDK 21（编译目标 `release 21`）。当前机器若只有更高版本 JDK，也可以用它执行 Maven，只要编译目标保持 21。

## 构建

```bash
mvn clean verify
```

## 测试命令

框架测试（T01–T13 + 五项异常）：

```bash
mvn -pl minispring-tests -Dtest=FrameworkContainerTest,FrameworkFailureTest,AopAndMetricsTest test
```

场地测试（领域 + 集成，V01/V02、T14）：

```bash
mvn -pl demo-venue,minispring-tests -Dtest=VenueServiceTest,VenueIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false test
```

图书测试（领域 + 集成，L01–L08、B01–B07、T15–T18）：

```bash
mvn -pl demo-library,minispring-tests -Dtest=LibraryDomainTest,LibraryIntegrationTest -Dsurefire.failIfNoSpecifiedTests=false test
```

## 模块

- `minispring-core`：显式注册、构造器注入、singleton/prototype、`@Init`/`@Destroy` 生命周期、JDK 接口代理（`@Monitored`）、日志与计时拦截器链、访问统计装饰器。
- `demo-venue`：场地登记业务。`VenueService` 实现 `VenueOperations`，通过 `@Qualifier("emailNotice")` 从两个 `NoticeSender` 中选择邮件通知。`VenueContainerSetup.open()` 装配容器。
- `demo-library`：图书借阅业务。策略（`BorrowPolicy`，学生 14 天 / 教师 30 天）、状态（`BookState`）、模板方法（`AbstractBorrowWorkflow`）、观察者（`BorrowEventPublisher`）、适配器（`SmsNoticeAdapter` 对接 `LegacySmsClient`）。`LibraryContainerSetup.openWithEmail()` / `openWithSms()` 只替换通知渠道。
- `minispring-tests`：框架测试 T01–T13、五项异常补充、场地集成 V01/V02/T14、图书集成 L06/L07/T18/B07。

## 实际限制

- 没有 `@Component` 扫描，Bean 必须显式 `register`。
- 只支持恰好一个 `public` 构造器注入，不做字段注入、Setter 注入或集合注入。
- 只做 JDK 接口代理，不做类代理（CGLIB）。没有接口却标 `@Monitored` 直接失败。
- 拦截器只有日志和耗时，顺序固定：日志在外、计时在内。
- 不发送真实短信/邮件，通知器只在内存记录收件人和内容。
- 容器只保证单线程正确。
- prototype 作用域的 Bean 不由容器销毁。
- 不依赖 Spring、Guice、Lombok、日志框架、数据库或 Web。
