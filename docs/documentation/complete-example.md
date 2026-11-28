# Complete Example

The configuration Taikai applies to its own codebase, from
[`ArchitectureTest.java`](https://github.com/enofex/taikai/blob/main/taikai-core/src/test/java/com/enofex/taikai/ArchitectureTest.java).
Every rule and check runs as a test of its own:

```java
import static com.enofex.taikai.java.ImportPatterns.lombok;
import static com.enofex.taikai.java.ImportPatterns.shaded;
import static com.tngtech.archunit.core.domain.JavaModifier.FINAL;
import static com.tngtech.archunit.core.domain.JavaModifier.STATIC;

class ArchitectureTest {

  @DisplayName("Should fulfill architecture constraints")
  @TestFactory
  Stream<DynamicTest> architecture() {
    return Taikai.builder()
        .namespace("com.enofex.taikai")
        .java(java -> java
            .noUsageOfDeprecatedAPIs()
            .noUsageOfSystemOutOrErr()
            .noUsageOf(Date.class)
            .noUsageOf(Calendar.class)
            .noUsageOf(SimpleDateFormat.class)
            .fieldsShouldHaveModifiers(FieldCriteria.nameMatching("^[A-Z][A-Z0-9_]*$"),
                List.of(STATIC, FINAL))
            .classesShouldImplementHashCodeAndEquals()
            .finalClassesShouldNotHaveProtectedMembers()
            .utilityClassesShouldBeFinalAndHavePrivateConstructor()
            .methodsShouldNotDeclareGenericExceptions()
            .fieldsShouldNotBePublic()
            .serialVersionUIDFieldsShouldBeStaticFinalLong()
            .classesShouldBeNullMarked()
            .classesShouldResideInPackage("com.enofex.taikai..")
            .imports(imports -> imports
                .shouldHaveNoCycles()
                .shouldNotImport(ClassCriteria.inPackage("org.springframework.core.annotation.."))
                .shouldNotImport(ClassCriteria.inPackage("jakarta.annotation.."))
                .shouldNotImport(ClassCriteria.inPackage("javax.annotation.."))
                .shouldNotImport(ClassCriteria.inPackage("org.jetbrains.annotations.."))
                .shouldNotImport(shaded())
                .shouldNotImport(lombok()))
            .naming(naming -> naming
                .packagesShouldMatchDefault()
                .fieldsShouldNotMatch(".*(List|Set|Map)$")
                .classesShouldNotMatch(".*Impl")
                .classesShouldMatch(ClassCriteria.assignableTo(AbstractConfigurer.class),
                    ".*Configurer")
                .classesShouldMatch(ClassCriteria.implementing(Configurer.class), ".*Configurer")
                .classesShouldMatch(ClassCriteria.implementing(TaikaiCheck.class), ".*Check")
                .classesShouldMatch(ClassCriteria.implementing(TaikaiExport.class), ".*Export")
                .classesShouldMatch(ClassCriteria.implementing(CheckContext.class),
                    ".*CheckContext")
                .classesShouldMatch(ClassCriteria.implementing(ExportContext.class),
                    ".*ExportContext")
                .interfacesShouldNotHavePrefixI()
                .enumConstantsShouldFollowConventions()
                .constantsShouldFollowConventions()))
        .metrics(metrics -> metrics
            .classesShouldNotExceedMaxInheritanceDepth(2)
            .packagesShouldNotExceedMaxClasses(20)
            .classesShouldNotExceedMaxDependencies(25))
        .discoverChecks(checks -> checks
            .configure(RequiredFilesCheck.class, RequiredFilesCheck.files(
                "../README.md", "../LICENSE", "../CONTRIBUTING.md", "../CODE_OF_CONDUCT.md",
                "../SECURITY.md"))
            .configure(MavenWrapperCheck.class, MavenWrapperCheck.directories(".."))
            .configure(ForbiddenFilesCheck.class, ForbiddenFilesCheck.files(
                "src/main/**/*.pem", "src/main/**/*.key", "src/main/**/*.p12", "src/main/**/*.jks",
                "src/main/**/.env", "src/main/**/*.class", "src/main/**/*.jar"))
            .configure(FileContentCheck.class, FileContentCheck.rules(
                FileContentCheck.forbid("src/main/**/*.java", "^import .*\\*;"),
                FileContentCheck.require("src/main/**/package-info.java",
                    "^@org\\.jspecify\\.annotations\\.NullMarked$")))
            .configure(ClassFileVersionCheck.class, ClassFileVersionCheck.javaVersion(17)))
        .build()
        .dynamicTests();
  }
}
```

The [predefined checks](../reference/checks.md) are registered in
`src/test/resources/META-INF/services/com.enofex.taikai.checks.spi.TaikaiCheck`:

```text
com.enofex.taikai.checks.ClassFileVersionCheck
com.enofex.taikai.checks.FileContentCheck
com.enofex.taikai.checks.ForbiddenFilesCheck
com.enofex.taikai.checks.MavenWrapperCheck
com.enofex.taikai.checks.RequiredFilesCheck
com.enofex.taikai.checks.ServiceRegistrationsCheck
```

See the [Spring Java demo](https://github.com/enofex/taikai/tree/main/examples/spring-java)
for an HTTP application with its architecture tests and project checks.
