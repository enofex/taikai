# Custom Checks

Not every architecture or setup convention is visible in the compiled classes. A `TaikaiCheck`
checks anything else a test run can see, such as files in the project directory, resources or the
classpath. Checks are shipped in a library, for example with the conventions of a whole company,
and discovered with the Java `ServiceLoader`. They run after the rules and are part of `check()`,
`checkAll()` and `dynamicTests()`, where each check becomes a test of its own.

```java
public final class LicenseCheck implements TaikaiCheck {

  @Override
  public String description() {
    return "Project should have a LICENSE";
  }

  @Override
  public List<String> violations(CheckContext context) {
    return Files.exists(context.projectDirectory().resolve("LICENSE"))
        ? List.of()
        : List.of("LICENSE is missing in " + context.projectDirectory());
  }
}
```

`TaikaiCheck` and `CheckContext` are in the package `com.enofex.taikai.checks.spi`. A check
returns one message per violation, or an empty list if it passes. Violations are reported like
those of a rule, but labeled and counted as checks:

```text
java.lang.AssertionError: Found 1 Taikai violations for 1 checks!

Check: Project should have a LICENSE
	LICENSE is missing in /home/dev/project
```

The `CheckContext` describes the project that is checked:

| Method | Returns |
|--------|---------|
| `check()` | The class of the check that receives the context. |
| `projectDirectory()` | The working directory of the test run, which Maven and Gradle set to the directory of the module under test. The paths in the settings of a check are relative to it, and may point outside of it with `..`, for example to the root of a [multi-module build](../reference/checks.md). |
| `namespace()` | The configured namespace, or `null` if classes are configured instead. |
| `classes()` | The configured classes. Classes imported from the namespace exclude test classes and the [globally excluded classes](core-concepts.md#excluding-classes-globally); classes set with [`classes(...)`](core-concepts.md#selecting-classes-directly) are used as given, as for the rules. The import of a namespace is cached and shared with the rules. |
| `classLoader()` | The class loader of the test run, for example to find resources with `getResources(String)`. |
| `configuration(Class<T>)` | The [configuration](#configuring-a-single-check) of the check as an `Optional`, for example its settings. |
| `requireConfiguration(Class<T>)` | The configuration of the check, or an `IllegalStateException` naming the check if it is not configured. |

## Registering and discovering checks

The library lists the fully qualified class names of its checks in the file
`META-INF/services/com.enofex.taikai.checks.spi.TaikaiCheck`, one per line:

```text
com.company.checks.LicenseCheck
com.company.checks.CodeownersCheck
```

A project that has the library on its test classpath runs these checks with `discoverChecks()`:

```java
Taikai.builder()
    .namespace("com.company.project")
    .discoverChecks()
    .build()
    .checkAll();
```

Discovery is opt-in, so adding a library never changes what a test checks on its own. The rules
for discovered checks are:

- A check must be a public class with a public constructor without parameters.
- Checks are discovered when `build()` is called, and run sorted by their description, so that the
  order is the same in Maven, Gradle and the IDE.
- A check that throws an exception, fails an assertion or misses a class does not escape as an
  error of its own. The failure is reported as a violation of that check, like any other:
  `checkAll()` and `dynamicTests()` still run the other rules and checks, while `check()` stops
  there, as it does at every violation.

## Predefined checks

Taikai ships ready-made checks for common project conventions, such as required or forbidden
files, the Maven or Gradle Wrapper, or the Java version of the classes. They are documented in
[Predefined Checks](../reference/checks.md).

## Configuring the checks

`discoverChecks` also takes a customizer for a `ChecksConfigurer`, in the same style as the rule
configurers:

```java
Taikai.builder()
    .namespace("com.company.project")
    .discoverChecks(checks -> checks
        .configure(RequiredFilesCheck.class, RequiredFilesCheck.files("README.md")) // settings
        .exclude(LicenseCheck.class))                                               // switch off
    .build()
    .checkAll();
```

| Method | Behavior |
|--------|----------|
| `exclude(Class<? extends TaikaiCheck>...)` | Switches off single checks. An excluded check is not even instantiated. |
| `configure(Class<C>, Object)` | [Configures a single check](#configuring-a-single-check), for example with its settings. |
| `context(UnaryOperator<CheckContext>)` | [Changes the context](#changing-the-context) of every check. |
| `context(Class<C>, UnaryOperator<CheckContext>)` | Changes the context of a single check. |

`discoverChecks()` is the same as `discoverChecks(checks -> {})`. Calling `discoverChecks` several
times customizes the same `ChecksConfigurer`, so the settings add up, and `toBuilder()` keeps them.

`build()` fails with a `TaikaiException` if a registered check cannot be loaded or instantiated,
if `exclude(...)`, `configure(...)` or `context(...)` names a check that is not registered, or if
`configure(...)` or `context(...)` names an excluded check. A misspelled or outdated configuration
therefore does not go unnoticed.

## Configuring a single check

A check is created through its constructor without parameters, so a project cannot pass settings
to it directly. Instead, the project configures the check by its class, and the check reads its
configuration from the context. A check in a library can define its settings as a record and fall
back to defaults when the project does not configure it:

```java
public record ForbiddenDependencies(List<String> artifacts) {
}

public final class ForbiddenDependenciesCheck implements TaikaiCheck {

  private static final ForbiddenDependencies DEFAULTS =
      new ForbiddenDependencies(List.of("log4j:log4j"));

  @Override
  public String description() {
    return "Forbidden dependencies should not be on the classpath";
  }

  @Override
  public List<String> violations(CheckContext context) {
    List<String> forbidden = context.configuration(ForbiddenDependencies.class)
        .orElse(DEFAULTS)
        .artifacts();
    // ...
  }
}
```

The project configures the check:

```java
Taikai.builder()
    .namespace("com.company.project")
    .discoverChecks(checks -> checks
        .configure(ForbiddenDependenciesCheck.class,
            new ForbiddenDependencies(List.of("log4j:log4j", "commons-logging"))))
    .build()
    .checkAll();
```

- Every check only sees its own configuration, so two checks can use the same type, such as
  `List<String>`, without getting each other's settings.
- A check has one configuration, typically a record with all its settings. Configuring a check
  again replaces its configuration.
- `configuration(...)` also accepts a supertype of the configured object. It throws an
  `IllegalStateException` if the check is configured with an object of another type, instead of
  silently falling back to the defaults.
- A check that cannot run without configuration uses `requireConfiguration(...)`; a missing
  configuration is then reported as a violation of that check.

## Changing the context

A `context(...)` function receives the context of a check, which already contains the
configuration of the check, and returns the context the check gets instead. Extend
`ForwardingCheckContext` from `com.enofex.taikai.checks.spi` to override only the methods you want
to change; it forwards all others to the wrapped context:

```java
.discoverChecks(checks -> checks
    .context(context -> new ForwardingCheckContext(context) {                      // every check
      @Override
      public ClassLoader classLoader() {
        return pluginClassLoader;
      }
    })
    .context(PomCheck.class, context -> new ForwardingCheckContext(context) {      // one check
      @Override
      public Path projectDirectory() {
        return super.projectDirectory().resolve("parent");
      }
    }))
```

The functions are applied in the order they are configured, each wrapping the result of the
previous one; a function for a single check is skipped for all other checks. To give a function the
last word, configure it last. A function can override every method of the context, including
`configuration(...)`, although `configure(...)` is the usual way to configure a check.

The functions are applied once per check and `Taikai` instance, and the resulting context is used
by `check()`, `checkAll()` and `dynamicTests()` alike. Anything expensive, such as creating a class
loader, belongs outside of the function. The context only changes what the checks see; checks are
always discovered with the class loader of the test run.
