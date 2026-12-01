# Test Rules

Default import mode: `ONLY_TESTS`. All rules live in the nested `junit(...)` configurer.

| Rule | Enforces |
|------|----------|
| [`classesShouldEndWithTest`](#junit-classesShouldEndWithTest) | test classes end with `Test` |
| [`classesShouldMatch`](#junit-classesShouldMatch) | test class names match a regex |
| [`classesShouldBePackagePrivate`](#junit-classesShouldBePackagePrivate) | matching classes are package-private |
| [`classesShouldNotBeAnnotatedWithDisabled`](#junit-classesShouldNotBeAnnotatedWithDisabled) | no `@Disabled` classes |
| [`nestedClassesShouldBeAnnotatedWithNested`](#junit-nestedClassesShouldBeAnnotatedWithNested) | inner test classes carry `@Nested` |
| [`testsShouldBeExecutable`](#junit-testsShouldBeExecutable) | JUnit does not skip invalid test classes or methods |
| [`methodsShouldMatch`](#junit-methodsShouldMatch) | test method names match a regex |
| [`methodsShouldBePackagePrivate`](#junit-methodsShouldBePackagePrivate) | test methods are package-private |
| [`methodsShouldBeAnnotatedWithDisplayName`](#junit-methodsShouldBeAnnotatedWithDisplayName) | test methods carry `@DisplayName` |
| [`methodsShouldNotBeAnnotatedWithDisabled`](#junit-methodsShouldNotBeAnnotatedWithDisabled) | no `@Disabled` methods |
| [`methodsShouldNotDeclareExceptions`](#junit-methodsShouldNotDeclareExceptions) | test methods declare no `throws` |
| [`methodsShouldContainAssertionsOrVerifications`](#junit-methodsShouldContainAssertionsOrVerifications) | tests actually assert something |

Throughout this page, "test method" means a method meta-annotated `@Test` or
`@ParameterizedTest`, and "test class" a class containing such methods.

Four rules select differently. This matters because the `ONLY_TESTS` import contains every class of
the test sources, including helpers and fixtures without test methods:

- `classesShouldBePackagePrivate(classes)` selects by criteria, and skips interfaces.
- `classesShouldNotBeAnnotatedWithDisabled` applies to *all* imported classes.
- `methodsShouldNotBeAnnotatedWithDisabled` applies to *all* imported methods, so it also catches
  `@Disabled` on a `@BeforeEach` or a helper.
- [`testsShouldBeExecutable`](#junit-testsShouldBeExecutable) applies to all imported classes and
  follows JUnit's own definition of a test method, which also includes `@TestTemplate` and
  `@TestFactory` methods.

## JUnit

### `classesShouldEndWithTest` { #junit-classesShouldEndWithTest }

```java
.test(test -> test
    .junit(junit -> junit
        .classesShouldEndWithTest()))
```

!!! note
    For `@Nested` classes the enclosing top-level class is checked, so inner classes do not need to
    match themselves.

### `classesShouldMatch` { #junit-classesShouldMatch }

`classesShouldMatch(String regex)`

Same selection as above, with your own pattern. The `@Nested` handling is identical.

```java
.test(test -> test
    .junit(junit -> junit
        .classesShouldMatch(".*(Test|IT)")))
```

### `classesShouldBePackagePrivate` { #junit-classesShouldBePackagePrivate }

`classesShouldBePackagePrivate(DescribedPredicate<? super JavaClass> classes)`

Unlike the rules above, this one selects by criteria, not by the presence of test methods.
Interfaces are excluded.

```java
.test(test -> test
    .junit(junit -> junit
        .classesShouldBePackagePrivate(ClassCriteria.nameMatching(".*Test"))
        .classesShouldBePackagePrivate(
            ClassCriteria.annotatedWith("org.springframework.boot.test.context.SpringBootTest"))))
```

### `classesShouldNotBeAnnotatedWithDisabled` { #junit-classesShouldNotBeAnnotatedWithDisabled }

```java
.test(test -> test
    .junit(junit -> junit
        .classesShouldNotBeAnnotatedWithDisabled()))
```

### `nestedClassesShouldBeAnnotatedWithNested` { #junit-nestedClassesShouldBeAnnotatedWithNested }

JUnit does not run an inner (non-static) class without `@Nested`. It only reports a discovery
warning, so the build stays green while the tests inside are silently skipped:

```java
class OrderServiceTest {

  class WhenCancelled {   // missing @Nested, never runs

    @Test
    void shouldRefundPayment() { ... }
  }
}
```

The rule checks inner classes containing test methods. Static nested classes are not inner classes,
and abstract inner classes are skipped because JUnit allows them as base classes for `@Nested`
classes. Meta-annotations carrying `@Nested` are accepted.

```java
.test(test -> test
    .junit(junit -> junit
        .nestedClassesShouldBeAnnotatedWithNested()))
```

!!! note
    A project without inner test classes matches nothing, so this rule fails under
    `failOnEmpty(true)`.

### `testsShouldBeExecutable` { #junit-testsShouldBeExecutable }

JUnit does not execute invalid test declarations. It only reports a discovery warning, so the build
stays green while the affected tests never run:

```java
class OrderServiceTest {

  @Test
  private void shouldRejectEmptyOrder() { ... }   // private, never runs

  @Test
  boolean shouldAcceptOrder() { ... }              // returns a value, never runs

  @Nested
  static class WhenCancelled { ... }               // static, only runs if discovered on its own
}
```

The rule follows the discovery validation of JUnit Jupiter and reports:

- methods annotated with `@Test`, `@TestTemplate` or `@TestFactory` that are `private` or
  `static`, including meta-annotations such as `@ParameterizedTest`, `@RepeatedTest` or your own
  composed annotations
- such methods that return a value, except `@TestFactory` methods, which must return a
  `DynamicNode` or a `Stream`, `Collection`, `Iterable`, `Iterator` or array of `DynamicNode`
- static classes annotated with `@Nested`
- private classes annotated with `@Nested` or containing test methods, unless they are abstract
- local and anonymous classes containing test methods

```java
.test(test -> test
    .junit(junit -> junit
        .testsShouldBeExecutable()))
```

!!! note
    Inner classes containing test methods without `@Nested` are skipped by JUnit as well.
    [`nestedClassesShouldBeAnnotatedWithNested`](#junit-nestedClassesShouldBeAnnotatedWithNested)
    reports them.

!!! tip
    JUnit can fail the build on these warnings itself. Set the critical severity for discovery
    issues to `WARNING` in `src/test/resources/junit-platform.properties`:

    ```properties
    junit.platform.discovery.issue.severity.critical=WARNING
    ```

    The rule is still useful for projects that do not set this property, and it fails the
    architecture test directly with a precise message.

### `methodsShouldMatch` { #junit-methodsShouldMatch }

`methodsShouldMatch(String regex)`

```java
.test(test -> test
    .junit(junit -> junit
        .methodsShouldMatch("should[A-Z].*")))
```

### `methodsShouldBePackagePrivate` { #junit-methodsShouldBePackagePrivate }

JUnit Jupiter does not require `public` test methods, so `public` is noise.

```java
.test(test -> test
    .junit(junit -> junit
        .methodsShouldBePackagePrivate()))
```

### `methodsShouldBeAnnotatedWithDisplayName` { #junit-methodsShouldBeAnnotatedWithDisplayName }

```java
.test(test -> test
    .junit(junit -> junit
        .methodsShouldBeAnnotatedWithDisplayName()))
```

### `methodsShouldNotBeAnnotatedWithDisabled` { #junit-methodsShouldNotBeAnnotatedWithDisabled }

```java
.test(test -> test
    .junit(junit -> junit
        .methodsShouldNotBeAnnotatedWithDisabled()))
```

### `methodsShouldNotDeclareExceptions` { #junit-methodsShouldNotDeclareExceptions }

Test methods must not declare `throws`; assert on the exception instead.

```java
.test(test -> test
    .junit(junit -> junit
        .methodsShouldNotDeclareExceptions()))
```

### `methodsShouldContainAssertionsOrVerifications` { #junit-methodsShouldContainAssertionsOrVerifications }

Every test method must contain at least one assertion or verification. A call to any of the
following counts:

| Framework      | Recognized call                                                              |
|----------------|-------------------------------------------------------------------------------|
| JUnit          | any method on `org.junit.jupiter.api.Assertions`                             |
| AssertJ        | any method on `org.assertj.core.api.Assertions`, `BDDAssertions` or `WithAssertions`, and on soft assertions such as `SoftAssertions` |
| Hamcrest       | any method on `org.hamcrest.MatcherAssert`                                   |
| Truth          | any method on `com.google.common.truth.Truth`                                |
| Playwright     | any method on `com.microsoft.playwright.assertions.PlaywrightAssertions`     |
| Mockito        | `org.mockito.Mockito.verify*`, `inOrder`, `capture`, `BDDMockito.then(...).should*`, `MockedStatic.verify*` |
| Cucumber       | any method on `io.cucumber.java.en.Then` or `io.cucumber.java.en.Given`      |
| Spring MockMvc | `org.springframework.test.web.servlet.ResultActions.andExpect` / `andExpectAll` |
| Spring RestTestClient | `expect*` methods on `org.springframework.test.web.servlet.client.RestTestClient$ResponseSpec` |
| Spring WebTestClient | `expect*` methods on `org.springframework.test.web.reactive.server.WebTestClient$ResponseSpec` |
| Reactor        | `verify*` methods on `reactor.test.StepVerifier`, except `verifyLater`       |
| ArchUnit       | `com.tngtech.archunit.lang.ArchRule.check`                                   |
| Taikai         | `com.enofex.taikai.Taikai.check` / `checkAll`                                |

Calls made indirectly through helper methods also count, for example a private `assertValid(...)`
method in the same test class, a method inherited from a base test class or a shared assertion
utility. Helper methods are followed transitively as long as their classes are part of the imported
classes.

```java
.test(test -> test
    .junit(junit -> junit
        .methodsShouldContainAssertionsOrVerifications()))
```
