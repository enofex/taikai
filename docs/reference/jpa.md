# JPA Rules

Default import mode: `WITHOUT_TESTS`.

The rules only depend on the `jakarta.persistence` annotations, so they work with any JPA provider
or framework, such as Spring Data JPA, Quarkus Hibernate ORM or plain Jakarta EE. Annotations are
referenced by name, so Taikai does not need the JPA API at compile time. The older
`javax.persistence` annotations are not supported.

| Rule | Enforces |
|------|----------|
| [`entities.*`](#entities) | entity visibility, identifier and field types, enum mapping, optimistic locking and naming |

## Entities

Applies to classes annotated `@Entity`, including composed annotations.

| Rule | Enforces |
|------|----------|
| `shouldBePackagePrivate()` | entities are package-private |
| `idsShouldNotBeOfType(DescribedPredicate<? super JavaClass> forbiddenTypes)` | `@Id` and `@EmbeddedId` fields of entities and mapped superclasses do not use forbidden types |
| `shouldHaveFieldAnnotatedWithVersion()` | entities declare or inherit a `@Version` field |
| `fieldsShouldNotBeOfType(DescribedPredicate<? super JavaClass> forbiddenTypes)` | fields of entities and mapped superclasses do not use forbidden types |
| `enumsShouldBeMappedAsString()` | enum fields of entities, mapped superclasses and embeddables use `@Enumerated(EnumType.STRING)` |
| `namesShouldMatch(String regex)` | entity names match a regex |

```java
.jpa(jpa -> jpa
    .entities(entities -> entities
        .shouldBePackagePrivate()
        .idsShouldNotBeOfType(ClassCriteria.type(UUID.class))
        .shouldHaveFieldAnnotatedWithVersion()
        .fieldsShouldNotBeOfType(
            ClassCriteria.type(Date.class).or(ClassCriteria.assignableTo(Date.class))
                .or(ClassCriteria.type(Calendar.class))
                .or(ClassCriteria.assignableTo(Calendar.class)))
        .enumsShouldBeMappedAsString()
        .namesShouldMatch(".+Entity")))
```
