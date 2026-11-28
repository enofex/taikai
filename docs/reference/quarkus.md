# Quarkus Rules

Default import mode: `WITHOUT_TESTS`.

| Rule | Enforces |
|------|----------|
| [`noInjectionFields`](#quarkus-noInjectionFields) | constructor injection instead of `@Inject` fields |
| [`resources.*`](#resources) | `@Path` resource naming, annotation, visibility and dependencies |
| [`panache.*`](#panache) | Panache entity and repository conventions |
| [`ai.*`](#ai-services) | `@RegisterAiService` naming, scope and tools |

## General

### `noInjectionFields` { #quarkus-noInjectionFields }

Fields must not be annotated `@Inject`; use constructor injection.

```java
.quarkus(quarkus -> quarkus
    .noInjectionFields())
```

## Resources

Applies to classes annotated `@Path`.

| Rule | Enforces |
|------|----------|
| `namesShouldEndWithResource()` | name ends with `Resource` |
| `namesShouldMatch(String regex)` | name matches a regex |
| `shouldBeAnnotatedWithPath()` | classes ending in `Resource` carry `@Path` (interfaces excluded) |
| `shouldBeAnnotatedWithPath(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `shouldBePublic()` | resource classes are `public` |
| `shouldNotDependOnOtherResources()` | no resource-to-resource dependencies |

```java
.quarkus(quarkus -> quarkus
    .resources(resources -> resources
        .namesShouldEndWithResource()
        .shouldBeAnnotatedWithPath()
        .shouldBePublic()
        .shouldNotDependOnOtherResources()))
```

## Panache

| Rule | Enforces |
|------|----------|
| `shouldBeAnnotatedWithEntityWhenActiveRecordPattern()` | classes extending `PanacheEntity` carry `@Entity` |
| `namesShouldEndWithRepository()` | classes implementing `PanacheRepository` end with `Repository` |
| `namesShouldMatch(String regex)` | those classes match a regex |

```java
.quarkus(quarkus -> quarkus
    .panache(panache -> panache
        .shouldBeAnnotatedWithEntityWhenActiveRecordPattern()
        .namesShouldEndWithRepository()))
```

## AI Services

Applies to classes annotated `@RegisterAiService` (Quarkus LangChain4j).

| Rule | Enforces |
|------|----------|
| `namesShouldEndWithAssistantOrService()` | name ends with `Assistant` or `Service` |
| `namesShouldMatch(String regex)` | name matches a regex |
| `shouldBeAnnotatedWithApplicationScoped()` | AI services carry `@ApplicationScoped` |
| `shouldNotUseToolsAttributeInAiService()` | tools are not declared via the `tools` attribute |

```java
.quarkus(quarkus -> quarkus
    .ai(ai -> ai
        .namesShouldEndWithAssistantOrService()
        .shouldBeAnnotatedWithApplicationScoped()
        .shouldNotUseToolsAttributeInAiService()))
```

`shouldNotUseToolsAttributeInAiService` steers you towards `@Toolbox` on the method, which scopes
tools per call instead of per service.
