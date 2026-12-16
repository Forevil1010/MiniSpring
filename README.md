# MiniSpring

JDK 21（编译目标 `release 21`）。当前机器若只有更高版本 JDK，也可以用它执行 Maven，只要编译目标保持 21。

## 构建

```bash
mvn clean verify
```

只跑框架测试：

```bash
mvn -pl minispring-tests -Dtest=FrameworkContainerTest,FrameworkFailureTest,AopAndMetricsTest test
```

## 模块

- `minispring-core`：显式注册、构造器注入、singleton/prototype、初始化与销毁、JDK 动态代理、访问统计。
- `demo-venue`、`demo-library`：目前只有给后续业务使用的公开类型，业务逻辑尚未实现。
- `minispring-tests`：框架测试 T01–T13，以及重复注册、缺失 Bean、多个 public 构造器、关闭后获取、无接口却标注 `@Monitored`。

## 实际限制

- 没有 `@Component` 扫描，Bean 必须 `register`。
- 只支持恰好一个 public 构造器，不做字段注入、Setter 注入或集合注入。
- 只做 JDK 接口代理，不做类代理。拦截器只有日志和耗时，顺序是日志在外、计时在内。
- 容器只保证单线程。
- prototype 不由容器销毁。
- 不依赖 Spring 或 Guice。
