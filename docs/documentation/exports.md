# Custom Exports

A `TaikaiExport` exports the configuration, for example its rules into a file that coding agents
read. Exports work like [custom checks](custom-checks.md): they are registered and discovered
through the Java `ServiceLoader`, configured per export, and get an `ExportContext` with the
project. They only run when `export()` is called, never with the rules and checks.

```java
public final class RuleCountExport implements TaikaiExport {

  @Override
  public String description() {
    return "Number of rules";
  }

  @Override
  public void export(ExportContext context) {
    try {
      Files.writeString(context.projectDirectory().resolve("rules.txt"),
          context.rules().size() + " rules");
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
```

`description()` names the export in failure messages. If an export throws, `export()` stops and
throws a `TaikaiException` that names the export, with the failure as its cause.

## Registering and discovering exports

List the fully qualified class name of every export in
`src/test/resources/META-INF/services/com.enofex.taikai.exports.spi.TaikaiExport`, or in
`src/main/resources/...` of a library that ships exports:

```text
com.enofex.taikai.exports.AgentsMarkdownExport
com.company.architecture.RuleCountExport
```

`discoverExports()` finds them when `build()` is called, and `export()` runs them sorted by their
description:

```java
Taikai.builder()
    .namespace("com.company.project")
    .java(java -> java.noUsageOfSystemOutOrErr())
    .discoverExports()
    .build()
    .export();
```

Like checks, an export must be a public class with a public constructor without parameters, and
Taikai does not register its predefined exports itself, so that a new Taikai version never writes
files on its own. `exports()` returns the discovered exports.

## Predefined exports

Taikai ships ready-made exports for instructions for coding agents, SARIF reports of the rule
violations and architecture metrics with charts. They are documented in
[Predefined Exports](../reference/exports.md).

## Configuring the exports

`ExportsConfigurer` excludes exports and configures them with their settings, like
`ChecksConfigurer`. An export gets its settings with `ExportContext.configuration(...)` or
`requireConfiguration(...)`; other exports do not see them. `build()` fails if an excluded or
configured export is not registered, or if a configured export is excluded.

```java
.discoverExports(exports -> exports
    .configure(AgentsMarkdownExport.class, AgentsMarkdownExport.file("ARCHITECTURE.md"))
    .exclude(RuleCountExport.class))
```

`ExportContext` offers the same as `CheckContext` (the project directory, the namespace, the
classes, the class loader and the configuration of the export), and in addition the configured
rules with `rules()`. `evaluate(rule)` evaluates a rule as `check()` does, with the rule's own
configuration, and returns the ArchUnit `EvaluationResult` with its violations instead of failing.
The paths in the settings of an export are relative to the project directory.
