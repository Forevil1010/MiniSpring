# 图书模块设计证据（给设计文档用）

## 模式：策略

- 层次：业务
- 要解决的问题：学生借 14 天、教师借 30 天，规则可替换且不在流程里散落数字
- 关键类与接口：`BorrowPolicy`、`StudentBorrowPolicy`、`TeacherBorrowPolicy`、`BorrowPolicyRouter`
- 关键方法：`BorrowPolicyRouter.select(ReaderRole)`、`BorrowPolicy.loanDays()`
- 一次可观察的执行：L01 学生借 AVAILABLE 书 → `loanDays` 为 14；L02 教师借另一本 → 30
- 替代方案及不采用的原因：在 `AbstractBorrowWorkflow` 里按 `ReaderRole` 写死天数，违反「14/30 只出现在两个策略类」
- 对应测试：T15/B01/L01、L02

## 模式：状态

- 层次：业务
- 要解决的问题：可借、已借、维修中三种书态，借还与可否借阅行为不同
- 关键类与接口：`BookState`、`AvailableState`、`BorrowedState`、`MaintenanceState`、`Book`
- 关键方法：`Book.borrowOut()`、`Book.returnBack()` 委托当前状态
- 一次可观察的执行：L03 对已借书再借 → `BorrowRejectedException`；L05 归还 BORROWED → AVAILABLE 后可再借
- 替代方案及不采用的原因：在 `LibraryService` 用 `switch(status)` 判断能否借/还，清单禁止
- 对应测试：B04/L03、L04、B05/L05

## 模式：模板方法

- 层次：业务
- 要解决的问题：固定「查书 → 状态 → 借期 → 改态 → 记记录 → 发事件」主流程，只定制成功文案
- 关键类与接口：`AbstractBorrowWorkflow`、`StandardBorrowWorkflow`
- 关键方法：`borrow(...)`（`final`）、`decorateSuccessNote(BorrowRecord)`
- 一次可观察的执行：成功借阅后事件文案为 `借阅成功:{bookId}:{loanDays}天`（如 L06 邮件内容与审计事件一致）
- 替代方案及不采用的原因：把流程复制到 `LibraryService`，换短信渠道时要改多处
- 对应测试：T15/L06

## 模式：观察者

- 层次：业务
- 要解决的问题：借阅成功后同步通知读者并审计，失败时不触发监听器
- 关键类与接口：`BorrowEventPublisher`、`BorrowEventListener`、`NoticeListener`、`AuditListener`
- 关键方法：`publish(BorrowSucceededEvent)`、`onBorrowSucceeded(...)`
- 一次可观察的执行：T16/B06 成功时邮件与审计各 +1；失败时两者不变
- 替代方案及不采用的原因：在模板方法末尾直接 `new` 两个监听器，无法在 C2 装配里按顺序注册、替换渠道
- 对应测试：T16/B06、L06/L07

## 模式：适配器（短信）

- 层次：业务
- 要解决的问题：业务只认 `NoticeSender.send`，底层对接遗留 `LegacySmsClient.pushText`
- 关键类与接口：`SmsNoticeAdapter`、`LegacySmsClient`
- 关键方法：`SmsNoticeAdapter.send` → `pushText`；`false` → `NotificationFailedException`
- 一次可观察的执行：L07 容器 `openWithSms` 借书成功后 `pushText` 调用 1 次，`phone` 为读者标识，`text` 为成功文案
- 替代方案及不采用的原因：让 `NoticeListener` 直接依赖 `LegacySmsClient`，破坏统一通知接口
- 对应测试：T17/L08、L07

## 计算规则

- 借期：`ReaderRole.STUDENT` + 书态允许 → 14 天；`ReaderRole.TEACHER` + 书态允许 → 30 天（由策略对象计算，路由不写数字）
- 书态：`AVAILABLE` + 借 → `BORROWED`；`BORROWED` + 还 → `AVAILABLE`；`MAINTENANCE` 或已 `BORROWED` 再借 → 拒绝
- 拒绝不变式：抛 `BorrowRejectedException` 时，书态不变、借阅记录条数不变、不发布 `BorrowSucceededEvent`（监听器调用次数不变）
- 成功事件：仅当状态允许并完成借出、记录 +1 后，同步 `publish` 一次，各监听器各调用一次

## 执行路径

正常（经容器）：`LibraryContainerSetup.openWithEmail()` 注册 singleton 并 `start()` → 显式 `publisher.addListener(notice, audit)` → `getBean(LibraryOperations.class)` 得到代理 → `borrow` → 日志→计时→`LibraryService`→`StandardBorrowWorkflow.borrow` → 策略算借期 → 状态改 BORROWED → 记记录 → `decorateSuccessNote` → `publish` → `NoticeListener.send` / `AuditListener` 记录 → 返回 `BorrowRecord` → 计时/日志收尾。

正常（短信）：`openWithSms()` 仅 `noticeSender` 换为 `SmsNoticeAdapter` → 其余路径相同 → `send` 内部 `pushText`。

异常退出：状态不允许 → 状态中 `borrowOut` 抛 `BorrowRejectedException`，未改记录、未 `publish`。短信 `pushText` 返回 `false` → `NotificationFailedException`（记录在借出之后抛出，见 T17 领域测试）。

代理：`borrow` 标 `@Monitored` 且经 `LibraryOperations` 调用 → `lastMonitorTrace()` 为五段；按 `LibraryService` 具体类 `getBean` → `BeanTypeMismatchException`。

## 设计决策

不把 `LegacySmsClient` 注册为 Bean：它有「无参 + boolean」两个 public 构造器的测试需求，与框架「每 Bean 恰好一个 public 构造器」冲突。采用 `SmsNoticeAdapter` 无参构造器内部创建默认客户端；失败测试用包内构造器注入 `LegacySmsClient(false)`，集成测试通过 `SmsNoticeAdapter.legacySmsClient()` 读取调用记录。

## 真实测试输出

见 `C2.md`。`LibraryDomainTest` 7 通过，`LibraryIntegrationTest` 3 通过。