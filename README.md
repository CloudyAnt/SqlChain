# SqlChain

SqlChain is a chainable SQL DSL built on top of MyBatis, with Spring Boot integration out of the box.

It supports two main usage styles:

- Build SQL manually through `SqlSupport`
- Define repository interfaces by extending `SqlChainRepository`, with methods proxied by `SqlChainRepositoryProxyImpl`

If you like the experience of `JpaRepository` but still want to keep SQL generation explicit and chainable, SqlChain is designed for that style.

## Highlights

- Combines chainable SQL building with a repository programming model similar to `JpaRepository`
- Supports both direct DSL usage through `SqlSupport` and repository-based usage through `SqlChainRepository`
- Registers repository interfaces as Spring beans through automatic proxy generation
- Lets you keep explicit SQL construction while still getting higher-level repository capabilities

Unlike libraries that only provide a fluent SQL DSL, SqlChain also offers a repository abstraction layer. You can define a repository interface once, use common CRUD methods directly, and still drop into chained query building through `pick()` when you need more control.

## Modules

- `model`: shared models, enums, exceptions, and common domain objects
- `core`: SQL DSL, SQL builders, entity mapping, and repository abstractions
- `spring-boot-starter`: Spring Boot auto-configuration and repository proxy registration

## Spring Boot Integration

Add the starter module to your project:

```kotlin
dependencies {
    implementation(project(":spring-boot-starter"))
}
```

Then enable repository scanning:

```java
import cn.itscloudy.sqlchain.annotation.RepositoryScan;

@SpringBootApplication
@RepositoryScan(basePackages = "com.example.demo.repository")
public class DemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
```

After that, repository interfaces extending `SqlChainRepository` will be registered as Spring beans automatically.

You can choose the SQL executor implementation through configuration:

```yaml
sqlchain:
  executor: mybatis # optional: mybatis (default) / jdbc
```

## Usage Style 1: `SqlSupport`

Use `SqlSupport` when you want to build SQL directly with a fluent API.

```java
SqlSupport.selectFrom(User.class)
    .select("name", "age")
    .when(findByName, b ->
        b.and("name", name, ConditionType.EQUALS))
    .ascend("name")
    .select();
```

`SqlSupport` provides chainable entry points for common operations such as:

- `selectFrom(...)`
- `insert(...)`
- `update(...)`
- `deleteFrom(...)`

This style is suitable when you want fine-grained control over query construction.

## Usage Style 2: `SqlChainRepository`

Besides building SQL manually, you can also define a repository by extending `SqlChainRepository<A, I>`.

Its common CRUD methods are declared in `SqlChainRepository`, and `SqlChainRepositoryProxyImpl` provides their runtime proxy implementation. The usage style is close to `JpaRepository`.

```java
public interface UserRepository extends SqlChainRepository<User, Long> {
}
```

Then you can inject and use it directly:

```java
userRepository.findById(1L);
userRepository.findByIds(List.of(1L, 2L, 3L));
userRepository.findAll();
userRepository.save(user);
userRepository.countAll();
userRepository.delete(user);
```

If you still want chainable query building from the repository side, use `pick()`:

```java
userRepository.pick()
    .and("name", "Alice", ConditionType.EQUALS)
    .list();
```

`pick()` is a repository-oriented entry point for chained queries, combining repository semantics with the fluent SQL builder style.

## Repository Capabilities

`SqlChainRepository` currently provides methods such as:

- `findById`
- `findByIds`
- `findAll`
- `save`
- `saveIgnore`
- `persist`
- `persistIgnore`
- `update`
- `updateIgnore`
- `countAll`
- `delete`
- `pick`

## Summary

Use `SqlSupport` when you want direct and explicit SQL construction.

Use `SqlChainRepository` when you want a higher-level repository abstraction similar to `JpaRepository`, while still being able to drop into chained SQL building through `pick()`.

