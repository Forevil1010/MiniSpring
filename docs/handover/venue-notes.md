# 场地模块设计证据（给设计文档用）

## 模式：构造器注入 + Qualifier 消歧

- 层次：框架使用
- 要解决的问题：`VenueService` 需要一个 `NoticeSender`，但容器里注册了 `emailNotice` 和 `campusNotice` 两个实现，按类型会有歧义。
- 关键类与接口：`VenueService`、`NoticeSender`、`EmailNoticeSender`、`CampusNoticeSender`
- 关键方法：`VenueService` 构造器 `(VenueStore store, @Qualifier("emailNotice") NoticeSender notice)`
- 一次可观察的执行：V01 中 `venueService` 创建时，`notice` 参数拿到的是 `emailNotice`，`campusNotice` 没有被调用，次数保持 0。
- 替代方案及不采用的原因：用 `getBean("emailNotice")` 手动查找会让业务代码依赖容器；在 `VenueService` 里写死 `EmailNoticeSender` 类型会丢失可替换性。
- 对应测试：V01/T14

## 模式：接口代理（@Monitored）

- 层次：框架使用
- 要解决的问题：不修改 `reserve` 方法体，就能记录调用轨迹和计时。
- 关键类与接口：`VenueOperations`、`VenueService`（实现接口，`reserve` 标 `@Monitored`）
- 关键方法：`reserve`
- 一次可观察的执行：V01 中 `getBean(VenueOperations.class)` 返回 JDK 动态代理（`Proxy.isProxyClass` 为 true），调用 `reserve` 后 `lastMonitorTrace()` 等于五段 `[log-enter, timer-start, target, timer-end, log-exit]`。
- 替代方案及不采用的原因：在 `reserve` 里直接写计时/日志会污染业务方法；CGLIB 类代理不在本次范围内。
- 对应测试：V01/T14

## 计算规则

场地登记：输入 `activityId`、`room`、`leader`，当前 `venueStore` 已有 n 条 → `venueStore` 新增 `activityId + ":" + room`（room 原样，不删空格），生成回执 `"场地已登记:" + activityId + ":" + room`，`emailNotice.send(leader, 回执)`，返回回执，总数 n+1。`campusNotice` 不参与，次数不变。

## 执行路径

正常：`VenueContainerSetup.open()` 注册 4 个 Bean 并 `start()` → `getBean(VenueOperations.class)` → 创建 `venueService`（注入 `venueStore` 与 `emailNotice`）→ 生成代理 → 调用 `reserve` → 日志→计时→目标→`store.add`→`notice.send`→返回回执 → 计时结束→日志退出。

异常退出：本模块正常路径不抛异常。若 `notice.send` 抛运行时异常，原异常继续向外抛，`timer-end` 和 `log-exit` 仍发生，`store.add` 已执行的记录保留。

## 设计决策

没有让 `VenueService` 直接依赖 `EmailNoticeSender` 具体类，而是依赖 `NoticeSender` 接口并通过 `@Qualifier("emailNotice")` 选择实现。这样将来要换短信或校园通知渠道时，只需更换注册的 Bean，不需要改 `VenueService`。

## 真实测试输出

见 `B2.md`。`VenueServiceTest` 2 个通过，`VenueIntegrationTest` 2 个通过。
