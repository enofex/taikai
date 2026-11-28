# Getting Started

## Introduction

Taikai is an automated architecture testing tool for Java projects. It builds on
[ArchUnit](https://www.archunit.org) and adds a large set of ready-made, fluently configurable
architectural rules, so that enforcing conventions does not require writing ArchUnit predicates and
conditions by hand.

A Taikai check is an ordinary unit test. It imports your compiled classes, evaluates every
configured rule against them and fails the build when a rule is violated.

```java
class ArchitectureTest {

  @Test
  void architecture() {
    Taikai.builder()
        .namespace("com.company.project")
        .java(java -> java
            .noUsageOfDeprecatedAPIs()
            .fieldsShouldNotBePublic())
        .build()
        .checkAll();
  }
}
```

## Requirements

| Requirement | Version      |
|-------------|--------------|
| Java        | 17 or higher |
| ArchUnit    | 1.5.1        |

ArchUnit is a regular (compile-scope) dependency of Taikai, so it arrives transitively and you do
not need to declare it yourself. Taikai only relies on the stable ArchUnit core API, so a newer
patch or minor ArchUnit release normally works unchanged. If you pin a different ArchUnit version
in your own build, verify it after upgrading Taikai.

## Installation

Taikai belongs on the test classpath only. To upgrade from an earlier major version, follow the
[migration guide](migration.md).

=== "Maven"

    ```xml
    <dependency>
      <groupId>com.enofex</groupId>
      <artifactId>taikai</artifactId>
      <version>${taikai.version}</version>
      <scope>test</scope>
    </dependency>
    ```

=== "Gradle"

    ```groovy
    testImplementation "com.enofex:taikai:${taikaiVersion}"
    ```

=== "Gradle (Kotlin)"

    ```kotlin
    testImplementation("com.enofex:taikai:$taikaiVersion")
    ```

ArchUnit comes along transitively; no separate declaration is required.

!!! tip "Kotlin/JVM"
    Taikai supports Kotlin callers and compiled Kotlin/JVM applications. The optional
    `taikai-kotlin` artifact adds source-aware rules and a receiver DSL without adding
    Kotlin dependencies to core. See the [Kotlin manual](../kotlin.md) for installation,
    all rules, Java rule compatibility and the Spring Kotlin demo.

## Quick Start

The example below is a complete, runnable test. Every other code sample in this documentation is a
*fragment* that plugs into this same skeleton (see [How to Read the Rule Reference](../reference/index.md)).

```java
import static com.tngtech.archunit.core.domain.JavaModifier.FINAL;
import static com.tngtech.archunit.core.domain.JavaModifier.PRIVATE;

import com.enofex.taikai.Taikai;
import com.enofex.taikai.java.ImportPatterns;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

class ArchitectureTest {

  @Test
  void architecture() {
    Taikai.builder()
        .namespace("com.company.project")
        .failOnEmpty(true)
        .java(java -> java
            .noUsageOfDeprecatedAPIs()
            .noUsageOfSystemOutOrErr()
            .fieldsShouldNotBePublic()
            .methodsShouldNotDeclareGenericExceptions()
            .utilityClassesShouldBeFinalAndHavePrivateConstructor()
            .imports(imports -> imports
                .shouldHaveNoCycles()
                .shouldNotImport(ImportPatterns.shaded()))
            .naming(naming -> naming
                .packagesShouldMatchDefault()
                .classesShouldNotMatch(".*Impl")
                .constantsShouldFollowConventions()
                .interfacesShouldNotHavePrefixI()))
        .logging(logging -> logging
            .loggersShouldFollowConventions(Logger.class, "logger", List.of(PRIVATE, FINAL)))
        .test(test -> test
            .junit(junit -> junit
                .classesShouldEndWithTest()
                .methodsShouldBePackagePrivate()
                .methodsShouldContainAssertionsOrVerifications()))
        .build()
        .checkAll();
  }
}
```
