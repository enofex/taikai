# Predefined Exports

Taikai ships [custom exports](../documentation/exports.md) in the package
`com.enofex.taikai.exports`. Taikai does not register them itself, so that a new Taikai version
never writes files on its own. To run them, list the exports you want in the file
`src/test/resources/META-INF/services/com.enofex.taikai.exports.spi.TaikaiExport` of the project,
next to any other exports:

```text
com.enofex.taikai.exports.AgentsMarkdownExport
com.enofex.taikai.exports.MetricsMarkdownExport
com.enofex.taikai.exports.SarifExport
```

Then discover them with `discoverExports()`, [configure](../documentation/exports.md#configuring-the-exports)
them by their class and run them with `export()`:

```java
Taikai.builder()
    .namespace("com.company.project")
    .discoverExports(exports -> exports
        .configure(AgentsMarkdownExport.class,
            AgentsMarkdownExport.file("ARCHITECTURE.md"))
        .configure(MetricsMarkdownExport.class,
            MetricsMarkdownExport.file("docs/METRICS.md"))
        .configure(SarifExport.class, SarifExport.file("target/taikai.sarif")))
    .build()
    .export();
```

| Export | Writes | Settings |
|--------|--------|----------|
| [`AgentsMarkdownExport`](#AgentsMarkdownExport) | the rules as Markdown instructions for coding agents | `AgentsMarkdownExport.file(String)`, required |
| [`MetricsMarkdownExport`](#MetricsMarkdownExport) | the architecture metrics as Markdown, with SVG charts | `MetricsMarkdownExport.file(String)`, required, optionally `.withImageDirectory(String)`, `.withSourceDirectories(String...)` and `.withEntryPoints(EntryPoints...)` |
| [`SarifExport`](#SarifExport) | the rule violations as a SARIF 2.1.0 report | `SarifExport.file(String)`, required, optionally `.withSourceDirectories(String...)` |

The paths in the settings are relative to the project directory.

## `AgentsMarkdownExport` { #AgentsMarkdownExport }

*Rules as Markdown for coding agents*

Coding agents such as Claude Code or Codex read files like `AGENTS.md` or `CLAUDE.md` before they
change code. `AgentsMarkdownExport` writes the description of every configured rule to the
configured file, so agents know the rules before the architecture test fails:

```java
Taikai.builder()
    .namespace("com.company.project")
    .java(java -> java
        .noUsageOfSystemOutOrErr()
        .fieldsShouldNotBePublic())
    .discoverExports(exports -> exports
        .configure(AgentsMarkdownExport.class, AgentsMarkdownExport.file("ARCHITECTURE.md")))
    .build()
    .export();
```

```markdown
# Architecture Rules

The architecture test enforces these rules for `com.company.project`, so code that breaks one of them fails the build.

- Classes should not use System.out or System.err
- Fields should not be public unless they are static
```

The export replaces the whole file and creates missing parent directories. To keep instructions
written by hand, export to a file of its own, as above, and reference it from `AGENTS.md`, or
import it into `CLAUDE.md` with `@ARCHITECTURE.md`. The lines end with `\n` on every platform, so
the file only changes when the rules change.

## `MetricsMarkdownExport` { #MetricsMarkdownExport }

*Architecture metrics as Markdown*

`MetricsMarkdownExport` writes architecture metrics as Markdown with SVG charts, so that the
architecture and its changes can be reviewed in the repository:

```java
Taikai.builder()
    .namespace("com.company.project")
    .discoverExports(exports -> exports
        .configure(MetricsMarkdownExport.class, MetricsMarkdownExport.file("docs/METRICS.md")))
    .build()
    .export();
```

The file explains every metric next to its values:

| Section | Content |
|---------|---------|
| Main Sequence | The abstractness and instability of every package, with the zones of pain and uselessness. |
| Package Map | The packages as a treemap, sized by their classes and colored by their zone. |
| Packages | The classes, couplings, instability, abstractness, distance, visibility, libraries, optionally entry points, and zone of every package. |
| Package Dependencies | The dependencies as a graph and as a matrix: red ones close a cycle, orange ones depend on a less stable package. |
| Libraries | The libraries that every package uses, such as `org.springframework`. |
| Inheritance | The deepest and most extended classes. |
| Coupling | The fan-in and fan-out of the classes as a density map with the hubs, the classes with the highest fan-in and fan-out, the hubs with the highest fan-in × fan-out, and optionally the entry points. |
| Cohesion | The least cohesive classes by LCOM4. Members used through `super` connect no methods. |

Names link to their sources, which are looked up as for the SARIF export. The charts are named after
the file, such as `docs/METRICS-dependencies.svg`, and `.withImageDirectory("docs/images")` writes
them elsewhere. The files only change when the architecture does, so they can be committed.

### Entry points

The coupling only counts dependencies between the measured classes, so a class that only a
framework calls, such as a Spring MVC controller, has a fan-in of 0, and its package an afferent
coupling Ca of 0. Entry points list the methods that a framework calls, so that such a class is not
taken for unused:

```java
.configure(MetricsMarkdownExport.class, MetricsMarkdownExport.file("docs/METRICS.md")
    .withEntryPoints(EntryPoints.springMvc(),
        EntryPoints.annotatedWith("org.springframework.scheduling.annotation.Scheduled")))
```

```markdown
### Entry Points

| Class | Entry points | Kinds | Fan-in |
| --- | ---: | --- | ---: |
| `item.web.ItemController` | 6 | GET 3, POST 3 | 0 |
```

The table lists the classes with the lowest fan-in first, as they would look unused without their
entry points, then those with the most entry points. The summary then counts all entry points and
the Packages table those of every package. An entry point with several kinds, such as GET and POST,
counts once, but for each of its kinds. Entry points do not count as couplings, so they change no
other metric: their callers depend on a contract, such as the path of a request, and not on the
class.

| Entry points | Methods | Kinds |
|--------------|---------|-------|
| `EntryPoints.springMvc()` | The methods of classes annotated with `@Controller` or `@RestController` themselves, as the component scan finds them, annotated with `@RequestMapping` or a composed annotation, such as `@GetMapping` or one of the project | The HTTP methods, together with those of the `@RequestMapping` of the class, also through a superclass or an interface, `ANY` if neither restricts them |
| `EntryPoints.annotatedWith(...)` | The methods annotated with the annotation, such as `@Scheduled`, `@EventListener` or `@KafkaListener`, directly or through a composed annotation | The simple name of the annotation, such as `Scheduled` |

Only concrete classes have entry points, and they also count those they inherit, as the framework
calls them on their objects. A method that overrides an entry point is one as well, so a controller
that implements an interface generated from an OpenAPI specification has the entry points of the
interface. `EntryPoints` is a functional interface, so other frameworks plug in with a lambda that
returns the kinds of a method:

```java
EntryPoints jaxRs = (javaClass, method) -> method.getAnnotations().stream()
    .filter(annotation -> annotation.getRawType().isAnnotatedWith("jakarta.ws.rs.HttpMethod"))
    .map(annotation -> annotation.getRawType().getSimpleName())
    .collect(Collectors.toSet());
```

### Example

Taikai exports the [metrics of its own code](https://github.com/enofex/taikai/blob/main/METRICS.md)
with this export. Two of its charts, the main sequence and the package map:

![Abstractness and instability of the packages of Taikai](https://raw.githubusercontent.com/enofex/taikai/main/metrics/METRICS-main-sequence.svg){ loading=lazy }

![Map of the packages of Taikai](https://raw.githubusercontent.com/enofex/taikai/main/metrics/METRICS-package-map.svg){ loading=lazy }

## `SarifExport` { #SarifExport }

*Rule violations as SARIF*

`SarifExport` evaluates the rules and writes their violations as a SARIF 2.1.0 report, with the
file and line of each violation. The export writes the report even if there are violations, so the
architecture test fails the build and the export runs in a test of its own:

```java
@Test
void architecture() {
  taikai().checkAll();
}

@Test
void architectureReport() {
  taikai().export();
}

private static Taikai taikai() {
  return Taikai.builder()
      .namespace("com.company.project")
      .java(java -> java.noUsageOfSystemOutOrErr())
      .discoverExports(exports -> exports
          .configure(SarifExport.class, SarifExport.file("target/taikai.sarif")))
      .build();
}
```

The level of a violation follows the ArchUnit priority of its rule:

| Priority | Level |
|----------|-------|
| `HIGH` | `error` |
| `MEDIUM` (default) | `warning` |
| `LOW` | `note` |

Source files are looked up by the package of the class, or else as the only file of their name that
declares the package, in `src/main/java`, `src/main/kotlin`, `src/test/java` and `src/test/kotlin`
or the directories set with `.withSourceDirectories("src", "generated")`. GitHub code scanning only
shows violations with a location, so violations without a line, such as of classes, point to the
first line of their file, those of a package, such as of the [metrics rules](metrics.md), to
its `package-info.java` or else its first class by name, and those of a cycle to one of its
dependencies. Violations without a source file have no location.
