# Core Concepts

## Selecting Classes with a Namespace

`namespace` is the base package Taikai imports and analyzes.

```java
Taikai.builder()
    .namespace("com.company.project")
    .build()
    .check();
```

If the namespace contains no classes to check, for example because it is misspelled, the rules
check nothing and pass. Taikai does not fail in that case, but logs a warning through
`System.Logger` before the rules run:

```text
WARNING: Namespace com.compnay.project contains no production classes, so the rules for them check nothing. Is the namespace correct?
```

## Selecting Classes Directly

Instead of a namespace you can hand Taikai an explicit set of
[JavaClasses](https://www.archunit.org/userguide/html/000_Index.html#_importing_classes), or a list
of class literals.

```java
JavaClasses classes = new ClassFileImporter()
    .importClasses(ClassToCheck.class);

Taikai.builder()
    .classes(classes)
    .build()
    .check();
```

```java
Taikai.builder()
    .classes(ClassToCheck.class, AnotherClassToCheck.class)
    .build()
    .check();
```

!!! warning
    Setting both `namespace` and `classes` is not supported and throws an
    `IllegalArgumentException` at `build()` time. Choose one.

## Namespace Import Modes

`Namespace.Import` controls whether test classes take part in a check.

| Mode             | Imports                              |
|------------------|--------------------------------------|
| `WITHOUT_TESTS`  | production classes only              |
| `WITH_TESTS`     | production and test classes          |
| `ONLY_TESTS`     | test classes only                    |

Each rule group has a default mode, so in practice you rarely set this yourself:

| Rule group                                                                             | Default mode    |
|----------------------------------------------------------------------------------------|-----------------|
| `java(...)`, `logging(...)`, `spring(...)`, `quarkus(...)`, `jpa(...)`, `metrics(...)` | `WITHOUT_TESTS` |
| `test(...)` / `junit(...)`                                                             | `ONLY_TESTS`    |

Override it per rule through [`Configuration`](#per-rule-configuration):

```java
.java(java -> java
    .fieldsShouldNotBePublic(Configuration.of(Namespace.Import.WITH_TESTS)))
```

## Excluding Classes Globally

`excludeClasses(...)` removes classes from *every* rule. It accepts class literals or string
patterns.

Supported string patterns:

- **Fully qualified class name** — `com.company.project.foo.ClassToExclude`
- **Package wildcard (`*`)** — classes directly in that package: `com.company.project.foo.*`
- **Recursive package wildcard (`..`)** — the package and all subpackages:
  `com.company.project.internal..`

```java
Taikai.builder()
    .namespace("com.company.project")
    .excludeClasses(
        "com.company.project.foo.ClassToExclude",
        "com.company.project.bar.*",
        "com.company.project.internal..")
    .excludeClasses(GeneratedMapper.class, LegacyFacade.class)
    .build()
    .check();
```

`excludeClasses(...)` also accepts [criteria](#selecting-with-criteria), which can
exclude classes by annotation or any other property instead of by name. A class matching any of the
registered criteria is excluded. This is the typical way to skip generated code everywhere:

```java
Taikai.builder()
    .namespace("com.company.project")
    .excludeClasses(ClassCriteria.inPackage("com.company.project.generated.."))
    .excludeClasses(ClassCriteria.annotatedWith(Legacy.class))
    .build()
    .check();
```

!!! warning
    Class criteria only see annotations that are kept in the class files.
    `jakarta.annotation.Generated` and `javax.annotation.processing.Generated`, which code
    generators commonly add, have `SOURCE` retention, so `ClassCriteria.annotatedWith(...)` never
    matches them. Exclude generated code by package, or by an annotation with `CLASS` or `RUNTIME`
    retention.

An exclusion that matches no class has no effect, typically because the class was renamed or
deleted. Taikai logs a warning for such an exclusion, whether it is global or belongs to a single
rule, so stale exclusions can be removed:

```text
WARNING: Exclusion 'com.company.project.foo.ClassToExclude' matches no class, so it can be removed
```

To exclude classes from a single rule only, use [`Configuration`](#per-rule-configuration)
instead.

!!! warning
    Exclusions, whether by name or by criteria, are only applied on the namespace path, so they take
    effect only when the classes come from `namespace(...)`. If you supply the classes yourself —
    globally via [`classes(...)`](#selecting-classes-directly) or per rule via
    `Configuration.of(JavaClasses)` — `excludeClasses(...)` is silently ignored. Filter the
    `JavaClasses` before handing them over, or pass the exclusions together with a rule's classes
    in `Configuration.of(JavaClasses, Collection<T>)`.

## Failing on Empty Rule Results

By default an ArchUnit rule that matches no classes passes silently. That hides typos in regexes and
rules that quietly stopped applying after a refactoring. `failOnEmpty(true)` turns those into
failures.

```java
Taikai.builder()
    .namespace("com.company.project")
    .failOnEmpty(true)
    .build()
    .check();
```

The default is `false`. Turning it on is recommended for any long-lived configuration.

## Running the Checks

All three methods evaluate every configured rule and [custom check](custom-checks.md); they
differ in how they report.

| Method           | Behavior                                                                                    |
|------------------|---------------------------------------------------------------------------------------------|
| `check()`        | Stops at the first violated rule or check and throws immediately.                           |
| `checkAll()`     | Evaluates all rules and checks, aggregates every violation, then throws one combined report. |
| `dynamicTests()` | Returns one JUnit dynamic test per rule and check, each passing or failing on its own.      |

```java
Taikai.builder()
    .namespace("com.company.project")
    .build()
    .check();      // fail fast
```

```java
Taikai.builder()
    .namespace("com.company.project")
    .build()
    .checkAll();   // full report
```

Prefer `checkAll()` when introducing Taikai to an existing codebase, so you see the whole backlog in
one run. `check()` gives a shorter, more focused failure once the codebase is clean.

`dynamicTests()` turns every rule into its own JUnit Jupiter test, named after the rule's
description. The IDE and the test reports then show which rules pass and which fail, and a single
rule can be rerun from the IDE. Return the stream from a `@TestFactory` method:

```java
@DisplayName("Check architecture constraints")
@TestFactory
Stream<DynamicTest> architecture() {
  return Taikai.builder()
      .namespace("com.company.project")
      .java(java -> java
          .noUsageOfSystemOutOrErr()
          .fieldsShouldNotBePublic())
      .build()
      .dynamicTests();
}
```

```text
Check architecture constraints
├─ ✔ Classes should not use System.out or System.err
└─ ✘ Fields should not be public unless they are static
```

## Reading the Failure Report

`check()` propagates ArchUnit's own `AssertionError` for the first failing rule.

`checkAll()` produces an aggregated report with a violation count, a rule count and the individual
violations grouped per rule. Violated [custom checks](custom-checks.md) are counted separately,
as in `Found 3 Taikai violations for 1 rules and 1 checks!`, and listed with `Check:` instead of
`Rule:`:

```text
java.lang.AssertionError: Found 2 Taikai violations for 2 rules!

Rule: Classes should not use System.out or System.err
	Method com.company.project.OrderService.process() calls java.lang.System.out

Rule: Fields should not be public unless they are static
	Field total in class com.company.project.Order is public
```

The rule line is the rule's own description, which is also what you grep for when you want to find
the configuration that produced a violation.

Detail lines that come from stock ArchUnit conditions end with the source file and line number, so
they are one click away in an IDE:

```text
Rule: Classes should not have names matching .*Service
	Class <com.company.project.OrderService> has name matching '.*Service' in (OrderService.java:0)
```

Rules built on Taikai's own conditions — among them `noUsageOfSystemOutOrErr`,
`fieldsShouldNotBePublic`, `classesShouldImplementHashCodeAndEquals` and the logger rules — name the
offending element without a location, as in the report above.

## Per-Rule Configuration

Every rule method has an overload taking a `TaikaiRule.Configuration`. It overrides the global
settings for that one rule: a different namespace, a different import mode, an explicit class set or
additional excluded classes.

| Factory                                                                | Purpose                                      |
|------------------------------------------------------------------------|----------------------------------------------|
| `Configuration.defaultConfiguration()`                                 | Global namespace, `WITHOUT_TESTS`            |
| `Configuration.of(String namespace)`                                   | Different namespace                          |
| `Configuration.of(Namespace.Import namespaceImport)`                   | Different import mode                        |
| `Configuration.of(String namespace, Namespace.Import namespaceImport)` | Both                                         |
| `Configuration.of(JavaClasses javaClasses)`                            | An explicit class set                        |
| `Configuration.of(Collection<T> excludedClasses)`                      | Exclusions (`String` patterns or `Class<?>`) |
| `Configuration.of(String, Collection<T>)`                              | Namespace plus exclusions                    |
| `Configuration.of(Namespace.Import, Collection<String>)`               | Import mode plus exclusions                  |
| `Configuration.of(String, Namespace.Import, Collection<T>)`            | Namespace, import mode and exclusions        |
| `Configuration.of(JavaClasses, Collection<T>)`                         | Class set plus exclusions                    |

`Collection<T>` accepts either `String` patterns or `Class<?>` literals, but not both in the same
collection — the type is decided from the first element. The `Namespace.Import` plus exclusions
overload is the one exception: it takes `Collection<String>` only, so pass class *names* there
rather than class literals.

!!! warning
    A `Configuration` that does not name an import mode always means `WITHOUT_TESTS`. It does *not*
    inherit the rule group's default. This matters for the JUnit rules, which are the only ones
    defaulting to `ONLY_TESTS`: attaching a `Configuration` for some unrelated reason silently
    switches them to production classes, where they match nothing and pass.

    ```java
    // ONLY_TESTS - checks every test method
    .test(test -> test
        .junit(junit -> junit
            .methodsShouldMatch("should.*")))

    // WITHOUT_TESTS - silently checks nothing
    .test(test -> test
        .junit(junit -> junit
            .methodsShouldMatch("should.*", Configuration.of(List.of("com.company.project.Legacy")))))

    // ONLY_TESTS restored explicitly
    .test(test -> test
        .junit(junit -> junit
            .methodsShouldMatch("should.*",
                Configuration.of(Namespace.Import.ONLY_TESTS, List.of("com.company.project.Legacy")))))
    ```

    Pairing this with [`failOnEmpty(true)`](#failing-on-empty-rule-results) turns such a silent
    pass into a failure.

```java
.java(java -> java
    .imports(imports -> imports
        .shouldNotImport(ClassCriteria.inPackage("com.company.project.legacy.."),
            Configuration.of("com.company.project.different", Namespace.Import.WITHOUT_TESTS))
        .shouldNotImport(lombok(),
            Configuration.of(Namespace.Import.ONLY_TESTS))))
```

```java
.spring(spring -> spring
    .noSelfInvocationOfProxiedMethods(
        Configuration.of(List.of(OrderService.class))))
```

## Disabling a Rule Group

Every rule configurer implements `disable()`, which clears all rules registered on that configurer.
This is mainly useful when a shared [profile](#reusable-rule-profiles) enables a group that a
particular module must not run.

```java
Taikai.builder()
    .namespace("com.company.project")
    .java(DEFAULT_JAVA_PROFILE)
    .spring(spring -> spring
        .controllers(controllers -> controllers
            .disable()))         // drop every controller rule the profile added
    .build()
    .checkAll();
```

`disable()` cascades to nested configurers: `java(...)` also clears `naming` and `imports`,
`spring(...)` clears all its sub-configurers, `quarkus(...)` clears `resources`, `panache` and `ai`,
`jpa(...)` clears `entities`, and `test(...)` clears `junit`.

## Modifying an Existing Configuration

`toBuilder()` returns a builder pre-populated from an existing `Taikai` instance, so a shared base
configuration can be adapted per module.

```java
Taikai base = Taikai.builder()
    .namespace("com.company.project")
    .excludeClasses("com.company.project.SomeClassToExclude")
    .failOnEmpty(true)
    .java(java -> java
        .fieldsShouldNotBePublic())
    .build();

Taikai adapted = base.toBuilder()
    .namespace("com.company.newproject")
    .excludeClasses("com.company.project.AnotherClassToExclude")
    .java(java -> java
        .classesShouldImplementHashCodeAndEquals()
        .finalClassesShouldNotHaveProtectedMembers())
    .build();

adapted.check();
```

`toBuilder()` copies the rules of the instance. They stay in the new configuration even if you call
`disable()` on the new builder, which only removes the rules added through that builder. To drop a
rule group per module, share a [profile](#reusable-rule-profiles) instead of a built instance.

!!! warning
    Two rules read the namespace when their rule group is first configured, rather than when they
    run: [`imports.shouldHaveNoCycles()`](../reference/java.md#imports-shouldHaveNoCycles) and
    [`boot.applicationClassShouldResideInPackage()`](../reference/spring.md#spring-boot-applicationClassShouldResideInPackage).
    They throw a `TaikaiException` if no namespace is set yet, and they keep that namespace if it
    changes later, also through `toBuilder().namespace(...)`. Call `namespace(...)` before
    configuring them, or give them a namespace with `Configuration.of(String namespace)`.

## Reusable Rule Profiles

A profile is a `Customizer<T>`, where `T` is a configurer type such as `JavaConfigurer` or
`TestConfigurer`. It packages a set of rules that can be applied to many modules or repositories,
and it can be combined with project-specific rules.

```java
private static final Customizer<JavaConfigurer> DEFAULT_JAVA_PROFILE = java -> java
    .noUsageOf(Date.class)
    .fieldsShouldNotBePublic();

private static final Customizer<TestConfigurer> DEFAULT_TEST_PROFILE = test -> test
    .junit(junit -> junit
        .methodsShouldBePackagePrivate()
        .methodsShouldMatch("should.*")
        .methodsShouldContainAssertionsOrVerifications()
        .classesShouldBePackagePrivate(ClassCriteria.nameMatching(".*Test"))
        .classesShouldNotBeAnnotatedWithDisabled());
```

```java
Taikai.builder()
    .namespace("com.company.project")
    .java(java -> {
      DEFAULT_JAVA_PROFILE.customize(java);                         // apply the profile
      java.classesShouldBeRecords(ClassCriteria.nameMatching(".*Dto"));  // plus a local rule
    })
    .test(DEFAULT_TEST_PROFILE)                                     // use the profile directly
    .build()
    .checkAll();
```

## Adding Custom ArchUnit Rules

Anything Taikai does not cover can be expressed as a plain ArchUnit rule and registered with
`addRule` or `addRules`. Custom rules participate in `check()` and `checkAll()` like built-in ones,
and accept the same `Configuration`.

```java
ArchRule rule = classes()
    .that().resideInAPackage("..domain..")
    .should().onlyBeAccessed().byAnyPackage("..domain..", "..application..");

Taikai.builder()
    .namespace("com.company.project")
    .addRule(TaikaiRule.of(rule))
    .addRule(TaikaiRule.of(rule, Configuration.of(Namespace.Import.WITH_TESTS)))
    .addRules(List.of(TaikaiRule.of(rule), TaikaiRule.of(anotherRule)))
    .build()
    .checkAll();
```

## Selecting with Criteria

Rules that apply to a selection of classes, fields or methods take an ArchUnit `DescribedPredicate`,
so the selection can be expressed precisely and combined freely. The parameter type tells you which
factory builds it:

| Parameter type | Factory | Listed as |
|----------------|---------|-----------|
| `DescribedPredicate<? super JavaClass>` | `com.enofex.taikai.core.ClassCriteria` | `classes`, and types such as `forbiddenTypes` |
| `DescribedPredicate<? super JavaField>` | `com.enofex.taikai.core.FieldCriteria` | `fields` |
| `DescribedPredicate<? super JavaMethod>` | `com.enofex.taikai.core.MethodCriteria` | `methods` |

Passing criteria of the wrong kind does not compile, so a `FieldCriteria` can never end up in a rule
that selects methods.

### Class criteria

`ClassCriteria` selects the classes a rule applies to. Rules that restrict sets of types, such as
[`noUsageOf`](../reference/java.md#noUsageOf), [`shouldNotImport`](../reference/java.md#imports-shouldNotImport),
[`methodsShouldNotReturnForClass`](../reference/java.md#methodsShouldNotReturnForClass) or
[`fieldsShouldNotBeOfType`](../reference/java.md#fieldsShouldNotBeOfType), take class criteria for those
types too, and `FieldCriteria.ofType(...)` selects fields by class criteria on their type.

| Criterion | Matches |
|-----------|---------|
| `ClassCriteria.annotatedWith(Class<? extends Annotation> annotationType)` | classes directly or meta-annotated with the annotation; `SOURCE`-retention annotations never match |
| `ClassCriteria.type(Class<?> clazz)` | exactly the type, without its subtypes, for example `Optional` |
| `ClassCriteria.assignableTo(Class<?> clazz)` | classes extending or implementing the type, directly or indirectly; the type itself does not match |
| `ClassCriteria.implementing(Class<?> clazz)` | classes implementing the interface, directly or indirectly; interfaces never match |
| `ClassCriteria.nameMatching(String regex)` | the entire **fully qualified** class name, for example `.*Dto` |
| `ClassCriteria.simpleNameMatching(String regex)` | the entire **simple** class name, for example `OrderDto` |
| `ClassCriteria.inPackage(String packageIdentifier)` | classes in an ArchUnit package identifier, for example `com.company.internal..` |

Combine criteria with `.and(...)` and `.or(...)`, and negate them with
`DescribedPredicate.not(...)`. Any other ArchUnit class predicate works as well, for example
`JavaClass.Predicates.assignableTo(Repository.class)`.

```java
.java(java -> java
    .classesShouldBeRecords(ClassCriteria.nameMatching(".*Dto")
        .and(ClassCriteria.inPackage("..api..")))
    .classesShouldBePackagePrivate(ClassCriteria.annotatedWith("jakarta.persistence.Entity")
        .or(ClassCriteria.inPackage("..internal..")))
    .noUsageOf(ClassCriteria.inPackage("..domain.."),
        ClassCriteria.inPackage("com.company.legacy..")))
```

The description of the criteria becomes part of the rule name shown in failure reports.

Class criteria can also [exclude classes from every rule](#excluding-classes-globally) with
`excludeClasses(criteria)`, which also covers the rules that take no parameters, such as
`noUsageOfSystemOutOrErr()` or `fieldsShouldNotBePublic()`.

### Field and method criteria

Rules that select fields or methods, such as
[`fieldsShouldHaveModifiers`](../reference/java.md#fieldsShouldHaveModifiers) or
[`methodsShouldBeAnnotatedWith`](../reference/java.md#methodsShouldBeAnnotatedWith), take field or method criteria:

| Criterion | Matches |
|-----------|---------|
| `FieldCriteria.nameMatching(String regex)` | the entire field name, without the declaring class, for example `logger` |
| `FieldCriteria.annotatedWith(Class<? extends Annotation> annotationType)` | fields directly or meta-annotated with the annotation |
| `FieldCriteria.ofType(Class<?> clazz)` | fields whose declared raw type is exactly the type; `List<String>` has the type `List` |
| `FieldCriteria.ofType(DescribedPredicate<? super JavaClass> types)` | fields whose declared raw type matches class criteria |
| `MethodCriteria.nameMatching(String regex)` | the entire method name, without the declaring class, for example `find.*` |
| `MethodCriteria.annotatedWith(Class<? extends Annotation> annotationType)` | methods directly or meta-annotated with the annotation |

Every `annotatedWith`, `type`, `assignableTo`, `implementing` and `ofType(Class)` criterion also
has an overload taking the fully qualified name as a `String`. Field and method criteria combine
like class criteria, and with ArchUnit member predicates such as
`HasModifiers.Predicates.modifier(PUBLIC)`. This allows selections that no single rule variant
offers:

```java
.java(java -> java
    .fieldsShouldHaveModifiers(FieldCriteria.ofType(Logger.class), List.of(PRIVATE, STATIC, FINAL))
    .methodsShouldHaveModifiers(MethodCriteria.annotatedWith(GetMapping.class)
        .and(MethodCriteria.nameMatching("find.*")), List.of(PUBLIC)))
```

To select fields or methods by their declaring class, use the `…ForClass` variants, such as
[`methodsShouldBeAnnotatedWithForClass`](../reference/java.md#methodsShouldBeAnnotatedWithForClass) or
[`fieldsShouldHaveModifiersForClass`](../reference/java.md#fieldsShouldHaveModifiersForClass), which take class
criteria.
