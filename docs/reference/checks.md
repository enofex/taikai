# Predefined Checks

Taikai ships [custom checks](../documentation/custom-checks.md) for common project conventions in the package
`com.enofex.taikai.checks`. Taikai does not register them itself, so that a new Taikai version
never adds checks on its own. To run them, list the checks you want in the file
`src/test/resources/META-INF/services/com.enofex.taikai.checks.spi.TaikaiCheck` of the project,
next to any other checks:

```text
com.enofex.taikai.checks.ClassFileVersionCheck
com.enofex.taikai.checks.FileContentCheck
com.enofex.taikai.checks.ForbiddenFilesCheck
com.enofex.taikai.checks.GradleWrapperCheck
com.enofex.taikai.checks.MavenWrapperCheck
com.enofex.taikai.checks.RequiredFilesCheck
com.enofex.taikai.checks.ServiceRegistrationsCheck
```

Then discover them with `discoverChecks()`. Checks with settings are
[configured](../documentation/custom-checks.md#configuring-a-single-check) by their class:

```java
Taikai.builder()
    .namespace("com.company.project")
    .discoverChecks(checks -> checks
        .configure(RequiredFilesCheck.class, RequiredFilesCheck.files("README.md", "LICENSE"))
        .configure(ForbiddenFilesCheck.class,
            ForbiddenFilesCheck.files("src/main/**/*.key", "src/main/**/.env"))
        .configure(ClassFileVersionCheck.class, ClassFileVersionCheck.javaVersion(17)))
    .build()
    .checkAll();
```

| Check | Checks that | Configuration |
|-------|-------------|---------------|
| [`ClassFileVersionCheck`](#ClassFileVersionCheck) | classes are not compiled for a newer Java version than allowed | required |
| [`FileContentCheck`](#FileContentCheck) | the content of the project files follows the configured rules | required |
| [`ForbiddenFilesCheck`](#ForbiddenFilesCheck) | the project contains no forbidden files, such as private keys | required |
| [`GradleWrapperCheck`](#GradleWrapperCheck) | the project has the Gradle Wrapper | optional |
| [`MavenWrapperCheck`](#MavenWrapperCheck) | the project has the Maven Wrapper | optional |
| [`RequiredFilesCheck`](#RequiredFilesCheck) | the project has the required files, none of them empty | required |
| [`ServiceRegistrationsCheck`](#ServiceRegistrationsCheck) | the `META-INF/services` registrations refer to valid providers | optional |

The checks that look at files resolve them against the project directory, which is the directory
of the module under test. Every path in the settings of a check is relative to it. In a
multi-module build, files such as the README or the Maven or Gradle Wrapper usually lie in the root
directory instead, so point the settings of these checks there with `..`, while the other checks
keep looking at the module:

```java
.discoverChecks(checks -> checks
    .configure(RequiredFilesCheck.class, RequiredFilesCheck.files("../README.md", "../LICENSE"))
    .configure(MavenWrapperCheck.class, MavenWrapperCheck.directories(".."))
    .configure(ForbiddenFilesCheck.class, ForbiddenFilesCheck.files("src/main/**/*.key")))
```

## `ClassFileVersionCheck` { #ClassFileVersionCheck }

*Classes should not be compiled for a newer Java version than configured*

Reads the Java version from the header of every class file of the configuration and reports the
classes compiled for a newer Java version than allowed. Classes imported from the namespace exclude
test classes and the [globally excluded classes](../documentation/core-concepts.md#excluding-classes-globally); classes set with
[`classes(...)`](../documentation/core-concepts.md#selecting-classes-directly) are checked as given. Use it to keep a library
usable on older Java versions, even when the build runs on a newer JDK. The check needs the newest
allowed Java version:

```java
.discoverChecks(checks -> checks
    .configure(ClassFileVersionCheck.class, ClassFileVersionCheck.javaVersion(17)))
```

```text
Check: Classes should not be compiled for a newer Java version than configured
	Class com.company.project.OrderService is compiled for Java 21, but at most Java 17 is allowed
```

## `FileContentCheck` { #FileContentCheck }

*Project files should follow the content rules*

Checks the content of project files, for what the compiled classes do not show, such as imports,
comments or source-only annotations. A rule applies to the files matching a glob pattern, as in the
[`ForbiddenFilesCheck`](#ForbiddenFilesCheck). The check needs its rules:

```java
.discoverChecks(checks -> checks
    .configure(FileContentCheck.class, FileContentCheck.rules(
        FileContentCheck.forbid("src/main/**/*.java", "^import .*\\*;"),
        FileContentCheck.require("src/main/**/package-info.java", "@NullMarked"),
        FileContentCheck.rule("src/main/**/*.java", (file, content) -> content.lines().count() > 500
            ? List.of(file + " has more than 500 lines") : List.of()))))
```

`forbid` reports every line that matches, `require` every file that does not, and `rule` the
violations of a custom `Condition`. In a regex, `^` and `$` match at every line. Files
are read as UTF-8; binary files are skipped.

```text
Check: Project files should follow the content rules
	src/main/java/com/company/project/OrderService.java:3 contains forbidden content (matches ^import .*\*;)
	src/main/java/com/company/project/order/package-info.java does not contain required content (should match @NullMarked)
```

## `ForbiddenFilesCheck` { #ForbiddenFilesCheck }

*Project should not contain forbidden files*

Reports files that must not be in the project, for example private keys or `.env` files. The files
are glob patterns relative to the project directory, as in `FileSystem.getPathMatcher(String)`. As
in `.gitignore`, `**/` also matches no directory, so `**/.env` also finds the `.env` in the project
directory itself.

The check needs the patterns of the forbidden files. Patterns in `src/main` are a good start,
because everything in there ends up in the artifact, whether it is committed or not: a key that
`.gitignore` keeps out of the repository would still be packaged from there. `src/test`, on the
other hand, often contains test keystores on purpose. A configuration for private keys and
certificates, `.env` files, and compiled or packaged files could look like this:

```java
.discoverChecks(checks -> checks
    .configure(ForbiddenFilesCheck.class, ForbiddenFilesCheck.files(
        "src/main/**/*.pem", "src/main/**/*.key", "src/main/**/*.p12", "src/main/**/*.jks",
        "src/main/**/.env", "src/main/**/*.class", "src/main/**/*.jar")))
```

Only the directory before the first wildcard of a pattern is searched, and only as deep as the
pattern reaches, so `src/main/**/*.key` does not look into `target` or `.git`. A pattern such as
`**/.env` searches the whole project directory, including files that `.gitignore` keeps out of the
repository, such as a local `.env`. A pattern outside of the project directory starts with `..`,
for example `../.env` in the root of a multi-module build.

```text
Check: Project should not contain forbidden files
	src/main/resources/server.key is forbidden (matches src/main/**/*.key)
```

## `GradleWrapperCheck` { #GradleWrapperCheck }

*Project should have the Gradle Wrapper*

Checks that the project can be built without a local Gradle installation: the scripts `gradlew`
and `gradlew.bat` and the files `gradle/wrapper/gradle-wrapper.jar` and
`gradle/wrapper/gradle-wrapper.properties` must exist in the project directory and must not be
empty.

The check needs no configuration. When the wrapper lies elsewhere, for example in the root of a
multi-project build while the project directory is the subproject under test, configure its
directories instead, relative to the project directory. Every configured directory must have the
wrapper, so a repository with several builds can check all of them:

```java
.discoverChecks(checks -> checks
    .configure(GradleWrapperCheck.class, GradleWrapperCheck.directories("..")))
```

```text
Check: Project should have the Gradle Wrapper
	gradle/wrapper/gradle-wrapper.jar is missing in /home/dev/project
```

## `MavenWrapperCheck` { #MavenWrapperCheck }

*Project should have the Maven Wrapper*

Checks that the project can be built without a local Maven installation: the scripts `mvnw` and
`mvnw.cmd` and the file `.mvn/wrapper/maven-wrapper.properties` must exist in the project
directory and must not be empty.

The check needs no configuration. When the wrapper lies elsewhere, for example in the root of a
multi-module build while the project directory is the module under test, configure its directories
instead, relative to the project directory. Every configured directory must have the wrapper, so a
repository with several builds can check all of them:

```java
.discoverChecks(checks -> checks
    .configure(MavenWrapperCheck.class, MavenWrapperCheck.directories("..")))
```

```text
Check: Project should have the Maven Wrapper
	mvnw.cmd is missing in /home/dev/project
```

## `RequiredFilesCheck` { #RequiredFilesCheck }

*Project should have the required files*

Reports required files that are missing in the project directory or empty; a directory with the
name of a required file counts as missing. The check needs the required files; their paths are
relative to the project directory and may point into subdirectories, or with `..` outside of it,
for example to `../README.md` in the root of a multi-module build:

```java
.discoverChecks(checks -> checks
    .configure(RequiredFilesCheck.class,
        RequiredFilesCheck.files("README.md", "LICENSE", "SECURITY.md", ".github/CODEOWNERS")))
```

```text
Check: Project should have the required files
	/home/dev/project/LICENSE is empty
	SECURITY.md is missing in /home/dev/project
```

A missing file outside of the project directory is reported with its path, such as
`/home/dev/README.md is missing`.

## `ServiceRegistrationsCheck` { #ServiceRegistrationsCheck }

*Service registrations should refer to valid providers*

Checks the `ServiceLoader` registrations of the project, the files in
`src/main/resources/META-INF/services` and `src/test/resources/META-INF/services` of the project
directory. Every registered service must exist, and every provider must exist, implement the
service and be a public class with a public constructor without parameters, as the
`ServiceLoader` requires. Comments and blank lines are ignored, and the classes are loaded with the
class loader of the context without being initialized. Taikai uses it to validate its own
registration of the predefined checks.

The check needs no configuration. A project directory without these directories has nothing to
check, so the check passes. When the registrations lie elsewhere, configure the directories
instead, relative to the project directory. Unlike the default directories, a configured directory
must exist, so a wrong path is reported rather than silently checking nothing:

```java
.discoverChecks(checks -> checks
    .configure(ServiceRegistrationsCheck.class, ServiceRegistrationsCheck.directories(
        "src/integration-test/resources/META-INF/services")))
```

```text
Check: Service registrations should refer to valid providers
	Provider com.company.checks.LicenceCheck registered in src/test/resources/META-INF/services/com.enofex.taikai.checks.spi.TaikaiCheck does not exist
```
