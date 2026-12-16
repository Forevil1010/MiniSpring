# MiniSpring 三人分工与 AI 交接清单

本文件只用于团队协作。**不要**放进最终提交的总 ZIP。最终 ZIP 根目录只能有 `MiniSpring项目设计文档.docx` 和 `MiniSpring源代码.zip`。

任务书路径：`C:\Users\孙宇桐\Desktop\b16b15899c0eb668715a1cfa58354f8a.docx`。本清单已经把必须遵守的语义写进各任务块。若本清单与任务书冲突，**停下来以任务书为准**，把冲突写进交接笔记，不要擅自改下面已经冻结的类名和方法签名。

## 怎么把清单喂给 AI

1. 给每位同学新建一个独立对话，不要三人共用同一个已经写了一半代码的对话。
2. 每次只粘贴 **一个** 任务块（例如只贴 `A1`，不要把 A1+A2+B2 贴在一起）。
3. 任务块开头若写了“先阅读”，把本文件里的「第 0 部分」一起贴上。
4. 任务块依赖的交接物还没交到群里时，不要开始该任务。可以先做标注为“可并行”的任务。
5. AI 做完后，让它按该任务块末尾的「交接物」把文件写进仓库，并把交接笔记发到群里。下一位同学把交接笔记贴进自己的下一次对话。
6. 不要让 AI 实现进阶选做（`@Component` 扫描、命令模式），除非基础测试全部真实通过且三人明确同意加做。
7. 不要让 AI 声称测试已通过。必须在本机执行任务块里的 Maven 命令，把真实输出留在交接笔记里。失败就如实写失败。

## 三人各拿什么

| 成员 | 角色 | 负责目录 | 对应验收 | 何时开工 |
| --- | --- | --- | --- | --- |
| A | 框架负责人 | 父工程、`minispring-core`、`minispring-tests` 里的框架测试、`README` 骨架 | T01–T13，以及 5 项异常测试 | 立刻做 A0，随后 A1、A2 |
| B | 场地与文档负责人 | `demo-venue`、`minispring-tests` 里的场地集成测试、设计文档汇编 | V01、V02、T14，以及最终 DOCX | B1 可与 A 并行；B2 等 A2 交接；B3 等 A、C 的笔记 |
| C | 图书借阅负责人 | `demo-library`、`minispring-tests` 里的借阅集成测试 | B01–B07、L01–L08、T15–T18 | C1 可与 A 并行；C2 等 A2 交接 |

建议贡献率不要现在写死。设计文档里的个人贡献率按最后真实工作填写。参考工作量：A 的框架最重，C 的业务模式次之，B 的场地代码较少但要负责把设计文档合成一份 DOCX。

## 开工顺序

```text
A0 骨架
 ├─ A1 容器（T01–T08）
 │    └─ A2 代理与统计（T09–T13）
 │         ├─ B2 场地装配与 T14
 │         └─ C2 借阅装配与 T18
 ├─ B1 场地纯领域（不启动容器）
 └─ C1 借阅纯领域（不启动容器）

A2、B2、C2 都完成后
 └─ B3 汇编设计文档，并跑一次 mvn clean verify
```

B1、C1 不调用 `MiniApplicationContext`。这样在框架完成前就可以写完业务规则测试。

## 文件所有权

只改自己拥有的文件。需要改别人的文件时，写进交接笔记，由所有者改。

| 路径 | 所有者 | 其他人 |
| --- | --- | --- |
| 父 `pom.xml` | A | 不改 |
| `minispring-core/**` | A | 不依赖其中未在第 0 部分公开的类 |
| `demo-venue/**` | B | 不引用 |
| `demo-library/**` | C | 不引用 |
| `minispring-tests` 的 `pom.xml` | A | 不改 |
| `minispring-tests` 中 `framework` 包 | A | 不改 |
| `minispring-tests` 中 `venue` 包 | B | 不改 |
| `minispring-tests` 中 `library` 包 | C | 不改 |
| `README.md` | A 写骨架，B 在 B3 合并演示命令 | C 只交笔记 |
| `docs/handover/**` | 谁产生谁写 | 可阅读 |
| 设计文档 DOCX | B 在 B3 生成 | A、C 只交 Markdown 笔记 |

三个业务/测试模块互相不依赖。依赖方向只允许：

```text
demo-venue      → minispring-core
demo-library    → minispring-core
minispring-tests → minispring-core、demo-venue、demo-library
minispring-core  → 不依赖任何 demo，不依赖 Spring / Guice
```

---

# 第 0 部分：全员共享契约

三个对话都要遵守这一部分。签名已经冻结，功能必须与任务书等价。

## 环境

- JDK 21、Maven、JUnit 5。
- `groupId`：`edu.whu`；父 `artifactId`：`minispring-project`；`version`：`1.0.0`。
- 四个模块：`minispring-core`、`demo-venue`、`demo-library`、`minispring-tests`。
- 不引入 Spring、Guice、Lombok、日志框架、数据库、Web。
- 容器只要求单线程正确。
- 业务数据只放内存。不做前端、登录、HTTP、真实邮件、真实短信、事务、并发。

## 框架公开 API（仅这些类型允许被 demo 和测试依赖）

包 `edu.whu.minispring`：

```java
public enum ScopeType { SINGLETON, PROTOTYPE }

public record BeanAccessStats(long totalRequests, long successfulRequests, long failedRequests) {}

public final class MiniApplicationContext implements AutoCloseable {
    public MiniApplicationContext() {}
    public void register(String beanName, Class<?> beanClass, ScopeType scope) {}
    public void start() {}
    public Object getBean(String beanName) { return null; }
    public <T> T getBean(Class<T> requiredType) { return null; }
    public BeanAccessStats getBeanAccessStats() { return null; }
    public java.util.List<String> lastMonitorTrace() { return java.util.List.of(); }
    @Override public void close() {}
}
```

上面的方法体只是签名示意。`lastMonitorTrace()` 不是任务书最小 API 里的名字，但测试必须观察拦截器轨迹，因此冻结这个只读方法：返回**上一次**代理调用的不可变事件列表。没有代理调用时返回空列表。事件名只允许：

```text
log-enter → timer-start → target → timer-end → log-exit
```

包 `edu.whu.minispring.annotation`，全部 `RetentionPolicy.RUNTIME`：

| 注解 | Target | 语义 |
| --- | --- | --- |
| `@Qualifier("name")` | 构造器参数 | 多个同类型候选时按 Bean 名称选择 |
| `@Init` | 方法 | `public`、无参、`void`；注入完成后、创建代理前，对目标对象调用 |
| `@Destroy` | 方法 | `public`、无参、`void`；只销毁已成功初始化的 singleton 目标对象 |
| `@Monitored` | 方法 | 标在实现类的 `public` 业务方法上；通过接口调用时才增强 |

一个类的 `@Init` 最多一个，`@Destroy` 最多一个，多了要报错。

包 `edu.whu.minispring.exception`，都继承 `MiniSpringException extends RuntimeException`：

| 异常 | 何时使用 |
| --- | --- |
| `BeanRegistrationException` | 重名、不在 NEW 状态注册、空名称、非法类 |
| `NoSuchBeanException` | 名称不存在，或按类型零候选 |
| `AmbiguousBeanException` | 按类型多个候选且注入点没有可用的 Qualifier |
| `BeanTypeMismatchException` | Qualifier 指向的 Bean 类型不符；或按具体类获取一个已经代理的 Bean |
| `BeanCreationException` | 构造器数量不合法、依赖缺失、循环依赖、创建失败 |
| `AopConfigurationException` | 有 `@Monitored` 但类没有实现接口 |
| `ContainerClosedException` | 关闭后 `getBean` |
| `ContainerStateException` | 未 `start` 就 `getBean`，或重复 `start` |

循环依赖异常消息必须包含完整路径，例如 `cycle[A -> B -> A]`。

## 框架行为（A 必须实现，B/C 必须按此使用）

- `register` 只保存 Bean 名称、实现类、作用域。禁止在 `register` 里 `new` 对象。
- 状态：`NEW` → `start()` → `RUNNING` → `close()` → `CLOSED`。只有 `NEW` 能注册。只有 `RUNNING` 能 `getBean`。`close()` 可重复调用，销毁只发生一次。
- 不在 `start()` 时预创建 singleton。第一次外部获取或解析依赖时才创建。
- 每个 Bean 必须是具体类，且**恰好一个** `public` 构造器。0 个或多个 `public` 构造器都抛 `BeanCreationException`。非 public 构造器忽略。
- 构造器参数只能是已注册 Bean。按类型找候选；只有一个就用它；多个必须靠 `@Qualifier`。缺少依赖不许注入 `null`。不支持基本类型、字符串字面量、可选依赖。
- 未注册的类不许因为出现在构造器参数里就被自动创建。
- 能发现 `A → B → A`。失败对象不得进入 singleton 缓存，正在创建的标记必须清除。
- singleton：同一名称成功创建后，多次获取返回同一个对外对象；若做了代理，返回的是同一个代理。`@Init` 只对实际目标执行一次。
- prototype：每次请求新建目标、注入、初始化；需要增强时新建代理。注入进别人时，注入的是当时那一次拿到的对象。prototype 不自动销毁。
- `@Destroy` 按成功初始化的**逆序**执行，执行对象是原始目标，不是代理。某个销毁方法抛异常后，继续销毁其余 singleton，并把异常报告出去（可用抑制异常）。
- 只有类实现了接口且存在 `@Monitored` 方法时才做 JDK 动态代理。代理按接口方法匹配实现类方法。没标注的方法不走日志和计时。不代理 `equals`、`hashCode`、`toString`。
- 对外注入和按类型获取增强 Bean 时使用业务接口。按具体实现类获取已代理 Bean，抛 `BeanTypeMismatchException`。
- 拦截器顺序固定：日志在外，计时在内。业务方法抛运行时异常时，原异常继续向外抛，`timer-end` 和 `log-exit` 仍要发生。每次调用使用新的调用上下文，`proceed()` 往下走，目标方法只执行一次。目标内部的 `this.other()` 不要求经过代理。
- 访问统计用装饰器：`BeanFactory` 是获取接口，`DefaultBeanFactory` 做真正的查找和创建，`MetricsBeanFactory` 组合并包装它。`MiniApplicationContext` 的外部 `getBean(String)` 和 `getBean(Class)` 各计 1 次。内部递归解析依赖不计。`register`、`start`、`close`、`getBeanAccessStats`、`lastMonitorTrace` 都不计。失败也计数，并且异常继续抛出。`totalRequests = successfulRequests + failedRequests`。快照不可变。装饰器不得改变作用域和代理语义。

## 框架内部类型（只允许出现在 `minispring-core`，demo 禁止 import）

`BeanDefinition`、`BeanDefinitionRegistry`、`BeanFactory`、`DefaultBeanFactory`、`MetricsBeanFactory`、`Scope`、`SingletonScope`、`PrototypeScope`、`ProxyFactory`、`MethodInterceptor`、`MethodInvocation`、`LoggingInterceptor`、`TimingInterceptor`。

这些类以后如果要加 `@Component` 扫描，扫描器只能把定义放进同一个 `BeanDefinitionRegistry`，不能自己 `new` Bean。本次不实现扫描器。

## 场地模块冻结契约（B 实现）

包 `edu.whu.demo.venue`。不要依赖 `demo-library`。

```java
public interface VenueOperations {
    String reserve(String activityId, String room, String leader);
    int getRegisteredCount();
}

public interface NoticeSender {
    void send(String recipient, String message);
}
```

Bean 注册名与类：

| 注册名 | 类 | 作用域 | 说明 |
| --- | --- | --- | --- |
| `venueStore` | `VenueStore` | SINGLETON | 内存保存 `activityId + ":" + room` |
| `emailNotice` | `EmailNoticeSender` | SINGLETON | 实现 `NoticeSender`，记录收件人、内容、次数 |
| `campusNotice` | `CampusNoticeSender` | SINGLETON | 第二个 `NoticeSender`，用来迫使 Qualifier 生效；V01 不应调用它 |
| `venueService` | `VenueService` | SINGLETON | 实现 `VenueOperations` |

`VenueService` 的唯一 public 构造器：

```java
public VenueService(VenueStore store, @Qualifier("emailNotice") NoticeSender notice)
```

`reserve` 的实现方法标注 `@Monitored`。顺序固定：保存记录 → 生成回执 → 发送通知 → 返回回执。

- 保存文本：`activityId + ":" + room`（room 原样保存，不要自行删空格）
- 回执与通知内容同一字符串：`"场地已登记:" + activityId + ":" + room`
- 通知收件人是 `leader`
- `getRegisteredCount()` 返回已保存条数

验收输入必须按这个字符串测一次：`activityId=A-801`，`room=教学楼 201`（201 前有一个空格），`leader=小林`。

装配入口：

```java
public final class VenueContainerSetup {
    public static MiniApplicationContext open() { ... }
}
```

`open()` 完成四次 `register` 并 `start()`。测试通过 `ctx.getBean(VenueOperations.class)` 取服务。邮件发送器通过 `ctx.getBean("emailNotice")` 强转，不要 `getBean(NoticeSender.class)`，因为有两个候选。

## 图书模块冻结契约（C 实现）

包 `edu.whu.demo.library`。不要依赖 `demo-venue`，也不要 import `edu.whu.demo.venue.NoticeSender`。图书模块使用自己的 `NoticeSender`。

### 对外接口

```java
public enum ReaderRole { STUDENT, TEACHER }
public enum BookStatus { AVAILABLE, BORROWED, MAINTENANCE }

public interface LibraryOperations {
    BorrowRecord borrow(String readerId, ReaderRole role, String bookId);
    void returnBook(String bookId);
}

public final class BorrowRecord {
    public BorrowRecord(String readerId, String bookId, int loanDays) {}
    public String readerId() { return null; }
    public String bookId() { return null; }
    public int loanDays() { return 0; }
}
```

失败抛 `BorrowRejectedException extends RuntimeException`。拒绝时：图书状态不变、借阅记录条数不变、不发布 `BorrowSucceededEvent`。

### 谁是 Bean，谁不是

由容器管理的 singleton：`BookCatalog`、`BorrowRecordStore`、`StudentBorrowPolicy`、`TeacherBorrowPolicy`、`BorrowPolicyRouter`、`BorrowEventPublisher`、`NoticeListener`、`AuditListener`、`StandardBorrowWorkflow`、`LibraryService`，以及名字为 `noticeSender` 的通知实现。

不是 Bean，由业务代码 `new`：`Book`、`BorrowRecord`、`BorrowSucceededEvent`、三个 `BookState` 对象。

### 模式必须落在这些类上

- 策略：`BorrowPolicy` 接口；`StudentBorrowPolicy` 固定返回 14；`TeacherBorrowPolicy` 固定返回 30。数字 14 和 30 只能写在这两个类里。`BorrowPolicyRouter` 只按本次 `ReaderRole` 选择策略对象。
- 状态：`BookState` 接口，`AvailableState`、`BorrowedState`、`MaintenanceState`。`Book` 把借出/归还委托给状态对象。`Book` 和 `LibraryService` 里禁止用 `switch(status)` 决定能不能借。
- 模板方法：`AbstractBorrowWorkflow.borrow(...)` 是 `final`，固定主流程。`StandardBorrowWorkflow` 覆盖钩子 `decorateSuccessNote(BorrowRecord)`，返回 `借阅成功:{bookId}:{loanDays}天`。这个字符串要进入成功事件，不能是空钩子。
- 观察者：`BorrowEventPublisher` 只依赖 `BorrowEventListener`。`NoticeListener` 和 `AuditListener` 各实现该接口。成功时同步各调用一次；失败零次。监听器在装配入口里 `publisher.addListener(...)`，不要做集合注入，也不要在框架里写事件总线。
- 适配器：`LegacySmsClient` 必须是 `public final class`，公开方法保持 `public boolean pushText(String phone, String text)`。默认返回 `true`，并记录每次的 phone、text。允许额外增加构造器 `LegacySmsClient(boolean pushResult)`，供 false 测试使用；禁止改 `pushText` 签名，禁止去掉 `final`，禁止改成接口。`SmsNoticeAdapter implements NoticeSender`，`send` 里调用 `pushText`。返回 `false` 时抛 `NotificationFailedException`。全模块只有适配器可以引用 `LegacySmsClient`。

`Book` 至少支持：

```java
public Book(String bookId, BookState initialState) {}
public String bookId() { return null; }
public BookStatus status() { return null; }
```

`BookCatalog` 提供 `add(Book)` 和按 id 查找。测试自己放入 AVAILABLE 或 MAINTENANCE 图书。

`NoticeListener` 构造器：

```java
public NoticeListener(@Qualifier("noticeSender") NoticeSender noticeSender)
```

它在事件回调里把 `readerId` 当收件人，把事件里的成功文案当内容。`AuditListener` 用列表记录收到的事件，并提供测试可读的次数或副本。

`LibraryService` 实现 `LibraryOperations`。`borrow` 的实现方法标注 `@Monitored`，内部把工作交给 `AbstractBorrowWorkflow`。

装配入口：

```java
public final class LibraryContainerSetup {
    public static MiniApplicationContext openWithEmail() { ... }
    public static MiniApplicationContext openWithSms() { ... }
}
```

两个方法注册的 Bean 除 `noticeSender` 的实现类外必须相同：邮件用 `EmailNoticeSender`，短信用 `SmsNoticeAdapter`。`start()` 之后取出 publisher、noticeListener、auditListener，按「通知、审计」顺序 `addListener`。替换渠道时不许改 `AbstractBorrowWorkflow` 和 `NoticeListener` 的主体逻辑。

借阅主流程固定为：按当前状态判断 → 按身份得到借期 → 成功则变为 BORROWED 并新增记录 → 同步发布一次事件。只有 AVAILABLE 可借。只有 BORROWED 可归还，归还后变为 AVAILABLE。

## 测试归属

| 编号 | 写在哪里 | 所有者 |
| --- | --- | --- |
| T01–T13 | `minispring-tests` 的 `edu.whu.minispring.framework` | A |
| 五项异常补充 | 同上 | A |
| 场地领域断言 | `demo-venue/src/test` | B |
| T14、V01、V02 | `minispring-tests` 的 `edu.whu.minispring.venue` | B |
| T15–T17、B01–B07、L01–L05、L08 | `demo-library/src/test` | C |
| L06、L07、T18 | `minispring-tests` 的 `edu.whu.minispring.library` | C |

用断言检查记录器、列表、调用次数。不要用 `System.out.println` 当验证。测试方法名里带上编号，例如 `t01_registerAndGetByNameAndType`。

五项异常补充必须都做：重复注册、缺失 Bean、多个 public 构造器、关闭后获取、无接口却标注 `@Monitored`。

## 设计证据笔记格式

A 和 C 交给 B 的笔记使用下面的小标题，方便 B 贴进 Word：

```text
## 模式：<名称>
- 层次：框架或业务
- 要解决的问题：
- 关键类与接口：
- 关键方法：
- 一次可观察的执行：
- 替代方案及不采用的原因：
- 对应测试：

## 计算规则
用「输入 + 当前状态 → 结果 + 状态变化」写，不要只写调用顺序。

## 执行路径
写清对象和方法顺序，并分开写正常返回和异常退出。

## 设计决策
写一条被放弃的做法和放弃原因。

## 真实测试输出
贴命令和终端结果。失败也要贴。
```

---

# A0：建立可编译的空反应器

**负责人：A。可立刻开始。完成后 B、C 才能把代码放进自己的模块。**

把下面整段交给 AI：

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。请只完成 Maven 多模块骨架，不要实现容器逻辑。

创建父工程 edu.whu:minispring-project:1.0.0，packaging pom，Java release 21，JUnit Jupiter 5.11.4 放在 dependencyManagement。模块顺序：minispring-core、demo-venue、demo-library、minispring-tests。

minispring-core 暂不依赖任何第三方。
demo-venue、demo-library 只依赖 minispring-core。
minispring-tests 依赖三个模块，并依赖 junit-jupiter（测试范围）。surefire 使用 JUnit Platform。

在 minispring-core 中按「第 0 部分」创建公开类型的空实现或可编译桩：
MiniApplicationContext、ScopeType、BeanAccessStats、四个注解、异常类。
内部类先不要创建。桩方法可以先抛 UnsupportedOperationException，但类型和方法签名必须与第 0 部分完全一致。

在 demo-venue 放一个空的 VenueOperations 接口桩，包名 edu.whu.demo.venue。
在 demo-library 放一个空的 LibraryOperations 接口桩，包名 edu.whu.demo.library。
这两个桩会立刻被模块所有者替换，签名若与第 0 部分不同就算失败。

minispring-tests 放一个空测试类 edu.whu.minispring.framework.ReactorSmokeTest，只断言 true，用来证明反应器能跑测试。

写 README.md 骨架：JDK 21、mvn clean verify、当前限制是“只有骨架”。不要写假的通过结果。

不要创建 Spring 依赖、不要写业务、不要写扫描器。

完成后在本机执行 mvn clean verify。
把结果写到 docs/handover/A0.md：模块列表、你创建的公开类型、命令输出摘要、未完成项。
```

**交接物：** 可编译的四模块工程、`docs/handover/A0.md`。B 和 C 从这一刻起只改自己的模块。

---

# A1：容器核心（注册、注入、作用域、生命周期）

**负责人：A。依赖 A0。不要做 AOP 和统计。**

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。先阅读本清单「第 0 部分」。你只改 minispring-core，以及 minispring-tests 里 edu.whu.minispring.framework 包。不要改 demo-venue、demo-library。

目标：实现显式注册、按名/按类型查找、唯一 public 构造器注入、singleton/prototype、循环依赖检测、@Init/@Destroy。本任务不要创建 JDK 代理，不要写 MetricsBeanFactory。lastMonitorTrace() 先返回空列表。getBeanAccessStats() 可以先返回全 0，但 getBean 的查找和创建语义必须正确。

请实现这些内部类型，放在 edu.whu.minispring.internal，不要让它们成为 demo 需要依赖的 API：
BeanDefinition、BeanDefinitionRegistry、BeanFactory、DefaultBeanFactory、Scope、SingletonScope、PrototypeScope。
MiniApplicationContext 是外观，只把 register/start/getBean/close 委托给内部组件。

必须遵守的计算规则：
1. register 在 NEW 状态只保存定义。重复注册抛 BeanRegistrationException，不得覆盖。
2. start 进入 RUNNING，不预创建对象。重复 start 抛 ContainerStateException。
3. 外部 getBean 在非 RUNNING 时拒绝：未启动用 ContainerStateException，已关闭用 ContainerClosedException。
4. 按名称精确查找。按类型使用 requiredType.isAssignableFrom(注册的实现类)。零候选 NoSuchBeanException，多候选 AmbiguousBeanException。
5. 创建时若 public 构造器不是恰好一个，抛 BeanCreationException。
6. 解析每个构造器参数：先按类型收集候选；1 个直接用；多个则读取参数上的 @Qualifier；没有 Qualifier 抛 AmbiguousBeanException；名称不存在抛 NoSuchBeanException；名称存在但类型不是该参数的候选抛 BeanTypeMismatchException。
7. 依赖缺失不得 new 未注册对象，不得注入 null。
8. 用 ThreadLocal 或创建栈记录正在创建的名称。再次遇到则抛 BeanCreationException，消息包含 cycle[A -> B -> A] 这种完整路径。失败时弹出栈，且不得 put 进 singleton 缓存。
9. singleton 成功后缓存对外对象。本阶段对外对象就是目标对象。prototype 每次新建且不缓存。
10. 构造完成后调用唯一 @Init。同一个目标只调用一次。
11. close 对已成功初始化的 singleton 目标按初始化完成逆序调用 @Destroy。某个 @Destroy 抛异常时继续其余对象，最后抛出带 suppressed 的 MiniSpringException。重复 close 不再销毁。prototype 不销毁。

用最小测试 Bean 写这些测试，类名 FrameworkContainerTest：
T01 注册后按名称和按接口类型取得同一对象。
T02 singleton 两次 getBean 是同一引用；构造器和 @Init 各一次。用静态计数器或实例计数器断言。
T03 prototype 两次 getBean 不是同一引用，@Init 各一次。
T04 A 的构造器依赖 B；B 是 singleton 时，两次创建依赖它的 prototype 得到的是同一个 B。
T05 两个同类型实现都注册，且没有 Qualifier，获取或注入时报 AmbiguousBeanException。
T06 Qualifier 指定名称成功；名称不存在、类型不兼容分别失败。
T07 A→B→A 报循环路径；失败后再次注册一个正常 Bean 仍能创建，证明创建标记已复位。
T08 两个 singleton 的 @Init 顺序与 @Destroy 逆序；重复 close 不重复销毁；prototype 的 @Destroy 不被调用。

另外写 FrameworkFailureTest，至少包含：重复注册、缺失 Bean、两个 public 构造器、close 之后 getBean。无接口 @Monitored 留到 A2。

每个测试方法名包含编号。禁止只打印不断言。

完成后执行：
mvn -pl minispring-tests -Dtest=FrameworkContainerTest,FrameworkFailureTest test

把真实输出、已通过编号、失败编号和原因写入 docs/handover/A1.md。
同时用「设计证据笔记格式」写下工厂思想、策略（Scope）、外观这三行，以及“Bean 获取”和“依赖装配/循环依赖”两条计算规则。不要编造还没跑的 AOP 结果。
```

**交接物：** `docs/handover/A1.md`。此时 B/C 仍不要接容器，继续做 B1/C1 即可。

---

# A2：JDK 代理、拦截器链、访问统计

**负责人：A。依赖 A1。这是 B2 和 C2 的前置条件。**

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。先阅读第 0 部分和 docs/handover/A1.md。你只改 minispring-core，以及 minispring-tests 的 edu.whu.minispring.framework 包。不要改两个 demo。

在 A1 的创建流程末尾补上代理与装饰器，保持 A1 已通过的测试继续通过。

代理规则：
- 扫描目标类 public 方法上的 @Monitored。没有则返回原始目标，lastMonitorTrace 保持空。
- 有 @Monitored 但目标类没有接口，抛 AopConfigurationException，不得放入 singleton 缓存。
- 有接口时用 Proxy.newProxyInstance 生成代理，接口集合取目标类直接实现的接口，排除 MiniApplicationContext 不需要的框架类型。
- 调用接口方法时，找到实现类上同名、同参数的方法。仅当实现方法有 @Monitored 才进入拦截器链。
- 链的结构：LoggingInterceptor 外层，TimingInterceptor 内层，最后反射调用目标。事件依次追加到本次调用的列表：log-enter、timer-start、target、timer-end、log-exit。
- 用新的 MethodInvocation 保存拦截器下标，proceed 只向前。目标只调用一次。
- 目标抛 RuntimeException 时原样抛出，finally 里仍追加 timer-end 和 log-exit。把 InvocationTargetException 的 cause 解开。
- equals/hashCode/toString 走 Object 默认语义，不记轨迹。
- @Init 在创建代理之前对目标调用。singleton 缓存代理，另存目标供 @Destroy 使用。prototype 每次新建代理且不登记销毁。
- 按接口 getBean 返回代理。按具体实现类 getBean 时，若对外对象不是该具体类的实例，抛 BeanTypeMismatchException。

统计规则：
- 定义 BeanFactory，包含 getBean(String) 与 <T> T getBean(Class<T>)。
- DefaultBeanFactory 保留 A1 的真实逻辑。递归创建依赖时直接调用 DefaultBeanFactory，不经过装饰器。
- MetricsBeanFactory 持有 BeanFactory 并用组合转发。每次外部调用总次数 +1；成功则成功 +1；失败则失败 +1 后原样抛出。
- MiniApplicationContext 的两个 getBean 只通过 MetricsBeanFactory。因此一次外部 getBean 即使内部再创建多个依赖，也只计 1。
- getBeanAccessStats 返回记录的不可变副本。total = success + failed。
- 不要把 DefaultBeanFactory 改成只打印计数的空类。

lastMonitorTrace() 返回上一次代理业务调用的不可变副本。

测试类 AopAndMetricsTest：
T09 对接口方法调用一次，轨迹等于 [log-enter, timer-start, target, timer-end, log-exit]，目标计数为 1。未标注方法的调用不产生这五段轨迹。
T10 目标抛 IllegalStateException，调用方收到同一异常，轨迹仍包含 timer-end 和 log-exit。
T11 另一个 Bean 通过构造器注入业务接口，调用时仍产生五段轨迹；对该 Bean 的具体类 getBean 抛 BeanTypeMismatchException。
T12 外部两次成功 getBean、一次失败 getBean。统计 3/2/1。失败异常仍抛出。
T13 一个外部 getBean 触发对依赖的内部创建。统计只增加 1 次成功。之后再取 singleton 仍是同一代理，证明装饰器没有改变作用域和代理。

FrameworkFailureTest 补上：无接口的类标了 @Monitored，创建时抛 AopConfigurationException。

执行：
mvn -pl minispring-tests -Dtest=FrameworkContainerTest,FrameworkFailureTest,AopAndMetricsTest test

更新 README 里的框架测试命令和真实限制：没有组件扫描、没有字段注入、没有类代理、单线程。
写 docs/handover/A2.md，包含：
- 真实命令输出
- 代理、责任链、装饰器三行模式证据
- 四条执行路径的文字：普通获取、依赖装配、AOP 调用（含异常退出）、关闭容器
- 一段“为什么扫描器以后只能调用 BeanDefinitionRegistry”的说明
- 一条框架设计决策：写明你放弃了哪种做法（例如放弃 CGLIB，或放弃在 getBean 内部递归时计数）
- 给 B/C 的集成说明：他们只能 import edu.whu.minispring 和 edu.whu.minispring.annotation，按第 0 部分的装配入口使用容器
```

**交接物：** `docs/handover/A2.md`。发到群里后，B 可以开始 B2，C 可以开始 C2。

---

# B1：场地领域（不启动容器）

**负责人：B。可与 A1/A2 并行。依赖 A0 的模块目录；若 A0 未完成，只在 `demo-venue` 目录里写源码也可以，但包名必须遵守第 0 部分。**

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。先阅读第 0 部分的场地契约。你只改 demo-venue。不要改 minispring-core、demo-library、父 pom。

实现场地登记的纯领域行为，本任务不要调用 MiniApplicationContext，不要写 @Monitored 和 @Qualifier。那些注解留到 B2 再加到已经存在的 VenueService 上。

类都放在 edu.whu.demo.venue：
VenueOperations、VenueService、VenueStore、NoticeSender、EmailNoticeSender、CampusNoticeSender。

VenueService 现在可以提供一个包内可见或 public 的构造器，参数顺序固定为 (VenueStore, NoticeSender)，B2 会在 NoticeSender 参数上加 @Qualifier("emailNotice")。

reserve 的顺序：store.add(activityId + ":" + room) → 构造“场地已登记:”回执 → notice.send(leader, 回执) → 返回回执。
room 原样拼接，不要 trim 掉中间空格。
EmailNoticeSender 保存每次 recipient、message，并能读出调用次数和最后一次内容。
CampusNoticeSender 同样记录，但本测试不使用它。
VenueStore.getRegisteredCount 与内部列表大小一致。

在 demo-venue/src/test 写 VenueServiceTest：
- 输入 A-801、教学楼 201、小林
- 断言保存内容是 A-801:教学楼 201
- 断言返回值是 场地已登记:A-801:教学楼 201
- 断言邮件次数为 1，收件人小林，内容与返回值相同
- 断言登记总数从 0 变为 1
- 再登记一次，总数为 2

执行 mvn -pl demo-venue test。
把真实输出写到 docs/handover/B1.md。不要写容器、代理、设计文档。
```

**交接物：** `docs/handover/B1.md` 和已通过的领域测试。

---

# B2：场地接入容器

**负责人：B。依赖 A2 和 B1。**

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。先阅读第 0 部分、docs/handover/A2.md、docs/handover/B1.md。你只改 demo-venue，以及 minispring-tests 里新建包 edu.whu.minispring.venue。不要改框架源码。如果公开 API 和 A2 笔记不一致，停止并写明差异。

在 B1 的类上补容器所需标记：
- VenueService.reserve 实现方法加 @Monitored
- 构造器第二个参数加 @Qualifier("emailNotice")
- 保持构造器只有一个 public

新增 VenueContainerSetup.open()：按第 0 部分注册 venueStore、emailNotice、campusNotice、venueService，然后 start()。

在 minispring-tests 写 VenueIntegrationTest：
V01 / T14：open 容器后 getBean(VenueOperations.class)，用 A-801、教学楼 201、小林登记。断言回执、store 中的记录、总数 1、emailNotice 的收件人和内容。campusNotice 次数为 0。lastMonitorTrace() 等于五段轨迹。Proxy.isProxyClass 为 true。
V02：两次 getBean(VenueOperations.class) 是同一引用。

用 try-with-resources 关闭容器。

执行：
mvn -pl demo-venue,minispring-tests -Dtest=VenueServiceTest,VenueIntegrationTest test

写 docs/handover/B2.md：真实输出、场地需求的输入输出、对象协作、V01/V02 结果。
另写 docs/handover/venue-notes.md，给设计文档用，说明场地如何验证注册、Qualifier、接口代理。不要代写图书部分。
```

**交接物：** `docs/handover/B2.md`、`docs/handover/venue-notes.md`。

---

# C1：借阅领域（不启动容器）

**负责人：C。可与 A、B1 并行。**

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。先阅读第 0 部分的图书契约。你只改 demo-library。不要改框架、不要改 demo-venue、不要调用 MiniApplicationContext。不要在本任务给方法加 @Monitored。

按冻结类名实现完整内存借阅模型。LibraryService 可以通过构造器手工 new 出来测试，参数使用工作流、目录、记录存储。

硬性设计约束：
- 14 只出现在 StudentBorrowPolicy，30 只出现在 TeacherBorrowPolicy。
- BorrowPolicyRouter 只选择策略，不写天数。
- Book 的借出和归还委托给 BookState，禁止 switch(status) 决定是否允许操作。
- AbstractBorrowWorkflow.borrow 是 final 模板方法。StandardBorrowWorkflow 覆盖 decorateSuccessNote，返回“借阅成功:”+bookId+“:”+天数+“天”，并放入 BorrowSucceededEvent。
- 成功路径：状态允许 → 计算借期 → 变为 BORROWED → 记录 +1 → publisher 同步通知全部监听器。
- 失败路径：抛 BorrowRejectedException，状态不变，记录数不变，监听器次数不变。
- 只有 BORROWED 可以归还；归还后 AVAILABLE，并且可以再次借。
- NoticeListener 把 readerId 发给 NoticeSender，内容用事件文案。AuditListener 记录事件。
- SmsNoticeAdapter 是唯一引用 LegacySmsClient 的类。pushText 返回 false 时抛 NotificationFailedException。LegacySmsClient 保持 final，pushText 签名不变，并提供 LegacySmsClient(boolean) 以便测试 false。
- Book、BorrowRecord、事件、状态对象不要做成必须注册的 Bean。

demo-library/src/test 写 LibraryDomainTest，覆盖：
T15 / B01 / L01：学生借 AVAILABLE，14 天，状态 BORROWED，记录 +1。
L02：教师借另一本，30 天。
B04 / L03：再借 BORROWED，拒绝且状态和记录不变。
L04：借 MAINTENANCE，拒绝且状态和记录不变。
B05 / L05：归还 BORROWED 后变为 AVAILABLE，可以再借；归还 AVAILABLE 或 MAINTENANCE 被拒绝。
T16 / B06：成功时通知监听器和审计监听器各 +1；失败时两者都不增加。
T17 / L08：适配器在 pushText 返回 true 时记录 phone 与 text；返回 false 时抛 NotificationFailedException，且没有修改 LegacySmsClient 的公开签名。
B07 的代理断言留到 C2。

执行 mvn -pl demo-library test。
写 docs/handover/C1.md，包含真实输出，以及五个业务模式各自的「问题、类、方法、替代方案」。失败不要写成通过。
```

**交接物：** `docs/handover/C1.md`。

---

# C2：借阅接入容器

**负责人：C。依赖 A2 和 C1。**

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。先阅读第 0 部分、docs/handover/A2.md、docs/handover/C1.md。你只改 demo-library，以及 minispring-tests 的新建包 edu.whu.minispring.library。不要改 minispring-core。不要为了测试方便去改 LegacySmsClient.pushText 的签名。

给 LibraryService 的借阅实现方法加 @Monitored。给 NoticeListener 的 NoticeSender 参数加 @Qualifier("noticeSender")。确认相关 Bean 类都只有一个 public 构造器。

实现 LibraryContainerSetup.openWithEmail() 和 openWithSms()。两者只允许 noticeSender 的实现类不同。start 后显式 addListener，顺序为 NoticeListener、AuditListener。

在装配里注册第 0 部分列出的 singleton。Book 仍由测试调用 BookCatalog.add 放入，不要把某一本书写死在框架或工作流里。

minispring-tests 写 LibraryIntegrationTest：
L06 / T18 的代理部分：openWithEmail 后 getBean(LibraryOperations.class)，确认是 JDK 代理。放入一本 AVAILABLE 书并借出。业务结果与 C1 一致，lastMonitorTrace 为五段轨迹，目标效果只发生一次（记录只 +1）。
L07：openWithSms，借阅成功后，SmsNoticeAdapter 背后的 LegacySmsClient 被调用一次，phone 是借阅者标识，text 与成功文案一致。此测试不得要求修改 AbstractBorrowWorkflow 或 NoticeListener 的分支。
再断言按 LibraryService 具体类 getBean 会失败（BeanTypeMismatchException），按 LibraryOperations 获取成功。

demo-library 的领域测试必须仍然通过。

执行：
mvn -pl demo-library,minispring-tests -Dtest=LibraryDomainTest,LibraryIntegrationTest test

写 docs/handover/C2.md（真实输出）和 docs/handover/library-notes.md。
library-notes.md 使用设计证据笔记格式，覆盖五个业务模式、图书借阅计算规则（借期、三种状态、拒绝时不变式、成功事件条件）、一次从代理进入策略/状态/模板/观察者/适配器的执行顺序、一条业务设计决策。
计算规则要写成“条件 → 结果”，不要只用时序代替规则。
```

**交接物：** `docs/handover/C2.md`、`docs/handover/library-notes.md`。

---

# B3：汇编设计文档并做总验证

**负责人：B。依赖 A2、B2、C2 的笔记。不要在文档里补写没有测试记录的功能。**

```text
你在 D:\03_Program\软件架构大作业\MiniSpring 工作。阅读 docs/handover 下全部笔记和第 0 部分。你负责把设计说明合成一份 DOCX，并更新 README。不要改 minispring-core 的行为。不要把未通过的测试写成通过。

先在本机执行 mvn clean verify。把完整相关输出保存进 docs/handover/verify.txt。若失败，DOCX 里如实写未通过项。

README.md 必须包含：JDK 21、mvn clean verify、场地测试命令、图书测试命令、实际限制（无扫描、无字段注入、无类代理、无真实短信、单线程、prototype 不销毁）。

生成 MiniSpring项目设计文档.docx，章节至少包括：
1. 封面信息留出专业、课程、团队名、指导教师、三名成员姓名和学号的占位，不要编造姓名学号。
2. 目标、边界、实际完成情况、已知限制。
3. 问题模型：注册、装配、作用域、生命周期、透明增强分别解决什么；业务规则和框架职责的边界。
4. 两个计算模型：Bean 获取（含循环依赖和失败后的缓存/创建栈）；图书借阅（14/30、三种状态、拒绝时不变式、成功事件）。
5. 四条执行路径：普通获取、依赖装配、AOP 与一次借阅如何进入五个业务模式、关闭容器。写明正常返回和异常退出。
6. 结构模型：模块依赖方向、容器管理的对象和普通领域对象、显式注册与将来扫描共用 BeanDefinitionRegistry。说明扫描本次未实现。
7. 四张图：模块依赖图；框架核心结构图（Context、BeanFactory、MetricsBeanFactory、Scope、创建/注入、生命周期、ProxyFactory）；Bean 创建注入时序图；AOP 与业务调用时序图（正常和异常）。可以用图加清晰的编号步骤。图中依赖方向必须是 demo 指向 core，core 不指向 demo。
8. 十一处模式矩阵。框架六处来自 A 的笔记（工厂思想、策略 Scope、外观、代理、责任链、装饰器），业务五处来自 C 的笔记（借阅策略、状态、模板方法、观察者、短信适配器）。每处包含问题、类与接口、关键方法、原因、替代方案。
9. 场地与图书两套需求、输入输出、规则、协作、短信适配、访问统计、V01–V02 与 L01–L08。
10. 测试环境、mvn clean verify 的真实结果、T01–T18 与五项异常测试的通过情况。
11. 两条设计决策：框架一条、业务一条，都来自交接笔记。
12. AI 使用说明：工具、哪类决策由人核对、如何用测试核对。不要粘贴整段提示词。
13. 分工与个人总结：列出 A/B/C 的目录所有权。姓名、学号、贡献率、个人总结留空表，让三位同学自己写。不要代写体会。

文档不要包含密钥，不要伪造命令输出。把 docx 放在仓库根目录，并在 docs/handover/B3.md 写明：verify 是否成功、文档路径、仍需人工填写的空白项。
```

**交接物：** `MiniSpring项目设计文档.docx`、更新后的 `README.md`、`docs/handover/verify.txt`、`docs/handover/B3.md`。

---

# 三人最后一起核对的提交清单

这些步骤由人执行，不要只相信 AI 的总结。

1. 三个人各自把 DOCX 里自己的姓名、学号、贡献率、个人总结填上。
2. 再执行一次 `mvn clean verify`，把结果和文档里的文字比对。
3. 确认 `minispring-core` 的 `pom.xml` 没有 Spring、Guice，也没有 demo 依赖。
4. 打源代码包时排除 `target/`、`.idea/`、`.git/`、`docs/handover/` 可以保留在开发仓库，但源代码 ZIP 里不要塞进设计过程笔记以外的无关大文件。`README.md` 要在源代码 ZIP 内。
5. 总 ZIP 根目录只有两个文件：`MiniSpring项目设计文档.docx` 和 `MiniSpring源代码.zip`。不要把本分工清单放进去。
