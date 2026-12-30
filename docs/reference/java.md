# Java Rules

Default import mode: `WITHOUT_TESTS`.

| Rule | Enforces |
|------|----------|
| [`classesShouldImplementHashCodeAndEquals`](#classesShouldImplementHashCodeAndEquals) | `hashCode` and `equals` overridden together |
| [`classesShouldResideInPackage`](#classesShouldResideInPackage) | classes live in a given package |
| [`classesShouldResideOutsidePackage`](#classesShouldResideOutsidePackage) | classes stay out of a given package |
| [`classesShouldBeRecords`](#classesShouldBeRecords) | matching classes are records |
| [`classesShouldBeInterfaces`](#classesShouldBeInterfaces) | matching classes are interfaces |
| [`classesShouldBeAssignableTo`](#classesShouldBeAssignableTo) | matching classes are assignable to a type |
| [`classesShouldImplement`](#classesShouldImplement) | matching classes implement an interface |
| [`classesShouldHaveModifiers`](#classesShouldHaveModifiers) | matching classes carry modifiers |
| [`classesShouldNotHaveModifiers`](#classesShouldNotHaveModifiers) | matching classes lack modifiers |
| [`classesShouldBePackagePrivate`](#classesShouldBePackagePrivate) | matching classes are package-private |
| [`classesShouldBeAnnotatedWith`](#classesShouldBeAnnotatedWith) | matching classes carry an annotation |
| [`classesShouldNotBeAnnotatedWith`](#classesShouldNotBeAnnotatedWith) | matching classes lack an annotation |
| [`classesShouldBeAnnotatedWithAll`](#classesShouldBeAnnotatedWithAll) | matching classes carry all given annotations |
| [`classesShouldHaveField`](#classesShouldHaveField) | matching classes declare or inherit a matching field |
| [`classesShouldBeNullMarked`](#classesShouldBeNullMarked) | classes are in a `@NullMarked` scope |
| [`finalClassesShouldNotHaveProtectedMembers`](#finalClassesShouldNotHaveProtectedMembers) | `final` classes have no `protected` members |
| [`utilityClassesShouldBeFinalAndHavePrivateConstructor`](#utilityClassesShouldBeFinalAndHavePrivateConstructor) | utility classes cannot be instantiated or extended |
| [`fieldsShouldNotBePublic`](#fieldsShouldNotBePublic) | no `public` fields except `static` ones |
| [`fieldsShouldHaveModifiers`](#fieldsShouldHaveModifiers) | matching fields carry modifiers |
| [`fieldsShouldNotHaveModifiers`](#fieldsShouldNotHaveModifiers) | matching fields lack modifiers |
| [`fieldsShouldHaveModifiersForClass`](#fieldsShouldHaveModifiersForClass) | fields of matching classes carry modifiers |
| [`fieldsShouldNotHaveModifiersForClass`](#fieldsShouldNotHaveModifiersForClass) | fields of matching classes lack modifiers |
| [`fieldsShouldNotBeOfType`](#fieldsShouldNotBeOfType) | matching fields do not use forbidden types in their declared type |
| [`fieldsShouldNotBeOfTypeForClass`](#fieldsShouldNotBeOfTypeForClass) | fields of matching classes do not use forbidden types in their declared type |
| [`serialVersionUIDFieldsShouldBeStaticFinalLong`](#serialVersionUIDFieldsShouldBeStaticFinalLong) | `serialVersionUID` is `static final long` |
| [`methodsShouldNotDeclareGenericExceptions`](#methodsShouldNotDeclareGenericExceptions) | no `throws Exception` / `RuntimeException` |
| [`methodsShouldNotDeclareException`](#methodsShouldNotDeclareException) | matching methods do not declare a type |
| [`methodsShouldNotDeclareExceptionForClass`](#methodsShouldNotDeclareExceptionForClass) | methods of matching classes do not declare a type |
| [`methodsShouldNotAccept`](#methodsShouldNotAccept) | matching methods do not accept forbidden types in their parameters |
| [`methodsShouldNotAcceptForClass`](#methodsShouldNotAcceptForClass) | selected classes do not accept forbidden types in method parameters |
| [`methodsShouldNotReturn`](#methodsShouldNotReturn) | matching methods do not expose forbidden types in their return signatures |
| [`methodsShouldNotReturnForClass`](#methodsShouldNotReturnForClass) | selected classes do not expose forbidden types in method return signatures |
| [`methodsShouldReturn`](#methodsShouldReturn) | each matching method has a matching type in its return signature |
| [`methodsShouldReturnForClass`](#methodsShouldReturnForClass) | each selected method has a matching type in its return signature |
| [`methodsShouldBeAnnotatedWith`](#methodsShouldBeAnnotatedWith) | matching methods carry an annotation |
| [`methodsShouldBeAnnotatedWithForClass`](#methodsShouldBeAnnotatedWithForClass) | methods of matching classes carry an annotation |
| [`methodsShouldBeAnnotatedWithAll`](#methodsShouldBeAnnotatedWithAll) | matching methods carry several annotations |
| [`methodsShouldBeAnnotatedWithAllForClass`](#methodsShouldBeAnnotatedWithAllForClass) | methods of matching classes carry several annotations |
| [`methodsShouldNotBeAnnotatedWith`](#methodsShouldNotBeAnnotatedWith) | matching methods do not carry an annotation |
| [`methodsShouldNotBeAnnotatedWithForClass`](#methodsShouldNotBeAnnotatedWithForClass) | methods of matching classes do not carry an annotation |
| [`methodsShouldHaveModifiers`](#methodsShouldHaveModifiers) | matching methods carry modifiers |
| [`methodsShouldNotHaveModifiers`](#methodsShouldNotHaveModifiers) | matching methods lack modifiers |
| [`methodsShouldHaveModifiersForClass`](#methodsShouldHaveModifiersForClass) | methods of matching classes carry modifiers |
| [`methodsShouldNotHaveModifiersForClass`](#methodsShouldNotHaveModifiersForClass) | methods of matching classes lack modifiers |
| [`noUsageOf`](#noUsageOf) | a type is not used |
| [`noUsageOfDeprecatedAPIs`](#noUsageOfDeprecatedAPIs) | nothing `@Deprecated` is used |
| [`noUsageOfSystemOutOrErr`](#noUsageOfSystemOutOrErr) | no `System.out` / `System.err` |

Import and naming rules live in nested configurers, documented in [Imports](#imports) and
[Naming](#naming).

## Classes

### `classesShouldImplementHashCodeAndEquals` { #classesShouldImplementHashCodeAndEquals }

A class that overrides one of `hashCode` or `equals` must override both. Overriding only one breaks
the contract and produces objects that misbehave in hash-based collections.

```java
.java(java -> java
    .classesShouldImplementHashCodeAndEquals())
```

### `classesShouldResideInPackage` { #classesShouldResideInPackage }

`classesShouldResideInPackage(String packageIdentifier)`
`classesShouldResideInPackage(DescribedPredicate<? super JavaClass> classes, String packageIdentifier)`

With one argument, *all* imported classes must reside in the given package identifier, which
supports the `*` and `..` wildcards. With criteria, only the matching classes are constrained.

```java
.java(java -> java
    .classesShouldResideInPackage("com.company.project..")
    .classesShouldResideInPackage(ClassCriteria.nameMatching(".*Utils"),
        "com.company.project.utils")
    .classesShouldResideInPackage(ClassCriteria.annotatedWith(Entity.class),
        "com.company.project.domain.."))
```

### `classesShouldResideOutsidePackage` { #classesShouldResideOutsidePackage }

`classesShouldResideOutsidePackage(DescribedPredicate<? super JavaClass> classes, String packageIdentifier)`

The inverse of the two-argument form above. Useful for keeping transport types out of the domain.

```java
.java(java -> java
    .classesShouldResideOutsidePackage(ClassCriteria.nameMatching(".*Dto"),
        "com.company.project.domain..")
    .classesShouldResideOutsidePackage(ClassCriteria.annotatedWith(RestController.class),
        "com.company.project.domain.."))
```

### `classesShouldBeRecords` { #classesShouldBeRecords }

`classesShouldBeRecords(DescribedPredicate<? super JavaClass> classes)`

```java
.java(java -> java
    .classesShouldBeRecords(ClassCriteria.nameMatching(".*Dto"))
    .classesShouldBeRecords(ClassCriteria.annotatedWith(ConfigurationProperties.class))
    .classesShouldBeRecords(ClassCriteria.nameMatching(".*Event")
        .and(ClassCriteria.inPackage("..events.."))))
```

### `classesShouldBeInterfaces` { #classesShouldBeInterfaces }

`classesShouldBeInterfaces(DescribedPredicate<? super JavaClass> classes)`

```java
.java(java -> java
    .classesShouldBeInterfaces(ClassCriteria.nameMatching(".*Repository"))
    .classesShouldBeInterfaces(ClassCriteria.inPackage("..port..")))
```

### `classesShouldBeAssignableTo` { #classesShouldBeAssignableTo }

`classesShouldBeAssignableTo(DescribedPredicate<? super JavaClass> classes, Class<?> clazz)`

Classes matching the criteria must be assignable to the type, whether by extending a
class or implementing an interface.

```java
.java(java -> java
    .classesShouldBeAssignableTo(ClassCriteria.nameMatching(".*Repository"), BaseRepository.class)
    .classesShouldBeAssignableTo(ClassCriteria.annotatedWith(Repository.class),
        BaseRepository.class))
```

### `classesShouldImplement` { #classesShouldImplement }

`classesShouldImplement(DescribedPredicate<? super JavaClass> classes, Class<?> clazz)`

Unlike `classesShouldBeAssignableTo`, an interface never satisfies this rule: the class itself must
implement the interface, directly or through a superclass or another interface.

```java
.java(java -> java
    .classesShouldImplement(ClassCriteria.nameMatching(".*Repository"), CrudRepository.class)
    .classesShouldImplement(ClassCriteria.annotatedWith(Repository.class), CrudRepository.class))
```

### `classesShouldHaveModifiers` { #classesShouldHaveModifiers }

`classesShouldHaveModifiers(DescribedPredicate<? super JavaClass> classes, Collection<JavaModifier> requiredModifiers)`

```java
.java(java -> java
    .classesShouldHaveModifiers(ClassCriteria.nameMatching(".*Config"), List.of(PUBLIC, FINAL))
    .classesShouldHaveModifiers(ClassCriteria.annotatedWith(PublicApi.class), List.of(PUBLIC)))
```

### `classesShouldNotHaveModifiers` { #classesShouldNotHaveModifiers }

`classesShouldNotHaveModifiers(DescribedPredicate<? super JavaClass> classes, Collection<JavaModifier> forbiddenModifiers)`

```java
.java(java -> java
    .classesShouldNotHaveModifiers(ClassCriteria.nameMatching(".*Internal"), List.of(PUBLIC))
    .classesShouldNotHaveModifiers(ClassCriteria.inPackage("..internal.."), List.of(PUBLIC))
    .classesShouldNotHaveModifiers(ClassCriteria.annotatedWith(InternalApi.class), List.of(PUBLIC)))
```

### `classesShouldBePackagePrivate` { #classesShouldBePackagePrivate }

`classesShouldBePackagePrivate(DescribedPredicate<? super JavaClass> classes)`

Keeps module internals such as mappers hidden from other packages. With
`ClassCriteria.assignableTo`, the subtypes are constrained but not the type itself, for example
Spring Data repositories but not the `Repository` interface.

```java
.java(java -> java
    .classesShouldBePackagePrivate(ClassCriteria.nameMatching(".*Mapper"))
    .classesShouldBePackagePrivate(
        ClassCriteria.assignableTo("org.springframework.data.repository.Repository"))
    .classesShouldBePackagePrivate(ClassCriteria.annotatedWith("jakarta.persistence.Entity")
        .or(ClassCriteria.inPackage("..internal.."))))
```

### `classesShouldBeAnnotatedWith` { #classesShouldBeAnnotatedWith }

`classesShouldBeAnnotatedWith(DescribedPredicate<? super JavaClass> classes, Class<? extends Annotation> annotationType)`

```java
.java(java -> java
    .classesShouldBeAnnotatedWith(ClassCriteria.nameMatching(".*Api"), PublicApi.class)
    .classesShouldBeAnnotatedWith(ClassCriteria.nameMatching(".*Api"),
        "com.company.project.PublicApi")
    .classesShouldBeAnnotatedWith(ClassCriteria.inPackage("..api.."), PublicApi.class))
```

### `classesShouldNotBeAnnotatedWith` { #classesShouldNotBeAnnotatedWith }

`classesShouldNotBeAnnotatedWith(DescribedPredicate<? super JavaClass> classes, Class<? extends Annotation> annotationType)`

Selecting the classes by another annotation makes two annotations mutually exclusive.

```java
.java(java -> java
    .classesShouldNotBeAnnotatedWith(ClassCriteria.annotatedWith(PublicApi.class),
        InternalApi.class)
    .classesShouldNotBeAnnotatedWith(ClassCriteria.nameMatching(".*Internal"), PublicApi.class)
    .classesShouldNotBeAnnotatedWith(ClassCriteria.inPackage("..internal.."), PublicApi.class))
```

### `classesShouldBeAnnotatedWithAll` { #classesShouldBeAnnotatedWithAll }

`classesShouldBeAnnotatedWithAll(DescribedPredicate<? super JavaClass> classes, Collection<String> requiredAnnotationTypes)`

Classes matching the criteria must carry all the annotations in the collection, given as fully
qualified annotation names.

```java
.java(java -> java
    .classesShouldBeAnnotatedWithAll(ClassCriteria.nameMatching(".*Controller"),
        List.of(RestController.class.getName(), RequestMapping.class.getName()))
    .classesShouldBeAnnotatedWithAll(ClassCriteria.annotatedWith(RestController.class),
        List.of(RequestMapping.class.getName())))
```

### `classesShouldHaveField` { #classesShouldHaveField }

`classesShouldHaveField(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaField> requiredFields)`

Classes matching the criteria must have at least one field matching the field criteria. Select the
field by annotation, type or name with `FieldCriteria`, and combine criteria with `.and(...)` when a
single field must satisfy all of them. The example requires an optimistic-locking `@Version` field
in every entity, and a `Long` version in aggregates:

```java
.java(java -> java
    .classesShouldHaveField(ClassCriteria.annotatedWith("jakarta.persistence.Entity"),
        FieldCriteria.annotatedWith("jakarta.persistence.Version"))
    .classesShouldHaveField(ClassCriteria.inPackage("..aggregate.."),
        FieldCriteria.annotatedWith("jakarta.persistence.Version")
            .and(FieldCriteria.ofType(Long.class))))
```

### `classesShouldBeNullMarked` { #classesShouldBeNullMarked }

`classesShouldBeNullMarked()`
`classesShouldBeNullMarked(NullMarking nullMarking)`

Every class must be null-marked: the class itself, an enclosing class or its package
(`package-info.java`) must be annotated with JSpecify's `@NullMarked`. Null checkers such as
NullAway in `OnlyNullMarked` mode silently skip every class outside of a null-marked scope, and a
`@NullMarked` package does not mark its subpackages, so each package needs its own
`package-info.java`.

The closest scope annotated with `@NullMarked` or `@NullUnmarked` decides, including the method or
constructor that declares a local or anonymous class, and a scope annotated with both is opted out.
A class opted out with `@NullUnmarked` is reported as well; exclude deliberate exceptions with a
`Configuration`. Compiler-generated classes, such as the `package-info` class, are not checked.
A `@NullMarked` module (`module-info.java`) is not taken into account, so annotate the packages
instead.

```java
.java(java -> java
    .classesShouldBeNullMarked())
```

The annotations are given by name, so JSpecify does not have to be on the classpath of Taikai.
`NullMarking.annotations` uses another pair of annotations, one that marks a scope and one that
opts it out again:

```java
.java(java -> java
    .classesShouldBeNullMarked(NullMarking.annotations(
        "com.example.NonNullByDefault", "com.example.NullUnmarked")))
```

### `finalClassesShouldNotHaveProtectedMembers` { #finalClassesShouldNotHaveProtectedMembers }

A `final` class cannot be subclassed, so `protected` members are misleading and should be `private`
or package-private.

```java
.java(java -> java
    .finalClassesShouldNotHaveProtectedMembers())
```

### `utilityClassesShouldBeFinalAndHavePrivateConstructor` { #utilityClassesShouldBeFinalAndHavePrivateConstructor }

Classes whose methods are all `static` must be `final` and have only private constructors, so they
can neither be extended nor instantiated.

A class declaring a `main` method is not treated as a utility class and is left alone entirely, so
application entry points do not need a private constructor. Interfaces are not utility classes
either, and neither are classes that extend a class other than `Object`, such as enums, records
and exceptions with static factory methods.

```java
.java(java -> java
    .utilityClassesShouldBeFinalAndHavePrivateConstructor())
```

## Fields

### `fieldsShouldNotBePublic` { #fieldsShouldNotBePublic }

No instance field may be `public`. **Every** `static` field is exempt, whether or not it is `final`,
so a mutable `public static` field passes this rule. Combine it with
[`fieldsShouldHaveModifiers`](#fieldsShouldHaveModifiers) if you also want constants pinned down:

```java
.java(java -> java
    .fieldsShouldNotBePublic()
    .fieldsShouldHaveModifiers(FieldCriteria.nameMatching("^[A-Z][A-Z0-9_]*$"),
        List.of(STATIC, FINAL)))
```

### `fieldsShouldHaveModifiers` { #fieldsShouldHaveModifiers }

`fieldsShouldHaveModifiers(DescribedPredicate<? super JavaField> fields, Collection<JavaModifier> requiredModifiers)`

Fields matching the criteria, selected by name, annotation or type with `FieldCriteria`, must have
all the modifiers. To select fields by their declaring class, use
[`fieldsShouldHaveModifiersForClass`](#fieldsShouldHaveModifiersForClass).

```java
.java(java -> java
    .fieldsShouldHaveModifiers(FieldCriteria.nameMatching("^[A-Z][A-Z0-9_]*$"),
        List.of(STATIC, FINAL))
    .fieldsShouldHaveModifiers(FieldCriteria.annotatedWith(Constant.class),
        List.of(PUBLIC, STATIC, FINAL)))
```

### `fieldsShouldNotHaveModifiers` { #fieldsShouldNotHaveModifiers }

`fieldsShouldNotHaveModifiers(DescribedPredicate<? super JavaField> fields, Collection<JavaModifier> forbiddenModifiers)`

```java
.java(java -> java
    .fieldsShouldNotHaveModifiers(FieldCriteria.nameMatching(".*Cache"), List.of(PUBLIC))
    .fieldsShouldNotHaveModifiers(FieldCriteria.annotatedWith(Autowired.class), List.of(STATIC)))
```

### `fieldsShouldHaveModifiersForClass` { #fieldsShouldHaveModifiersForClass }

`fieldsShouldHaveModifiersForClass(DescribedPredicate<? super JavaClass> classes, Collection<JavaModifier> requiredModifiers)`

Selects fields by their *declaring class*, so every field of a matching class is constrained, for
example to enforce constructor injection in services or encapsulated entities.

```java
.java(java -> java
    .fieldsShouldHaveModifiersForClass(ClassCriteria.annotatedWith(Service.class),
        List.of(PRIVATE, FINAL))
    .fieldsShouldHaveModifiersForClass(ClassCriteria.annotatedWith("jakarta.persistence.Entity"),
        List.of(PRIVATE)))
```

### `fieldsShouldNotHaveModifiersForClass` { #fieldsShouldNotHaveModifiersForClass }

`fieldsShouldNotHaveModifiersForClass(DescribedPredicate<? super JavaClass> classes, Collection<JavaModifier> forbiddenModifiers)`

Fails for a field that has any of the given modifiers.

```java
.java(java -> java
    .fieldsShouldNotHaveModifiersForClass(ClassCriteria.annotatedWith(RestController.class),
        List.of(STATIC)))
```

### `fieldsShouldNotBeOfType` { #fieldsShouldNotBeOfType }

`fieldsShouldNotBeOfType(DescribedPredicate<? super JavaField> fields, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Like [`fieldsShouldNotBeOfTypeForClass`](#fieldsShouldNotBeOfTypeForClass), with the same checks
and limitations, but the fields are selected with field criteria, for example by name or
annotation. The example keeps entity identifiers away from `UUID`:

```java
.java(java -> java
    .fieldsShouldNotBeOfType(FieldCriteria.annotatedWith("jakarta.persistence.Id"),
        ClassCriteria.type(UUID.class)))
```

### `fieldsShouldNotBeOfTypeForClass` { #fieldsShouldNotBeOfTypeForClass }

`fieldsShouldNotBeOfTypeForClass(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Keeps types out of the fields of selected classes while allowing them to be used elsewhere, for
example legacy date types in entities. `ClassCriteria.type` matches exactly the type, so combine it
with `ClassCriteria.assignableTo` to ban subtypes such as `java.sql.Timestamp` as well:

```java
.java(java -> java
    .fieldsShouldNotBeOfTypeForClass(ClassCriteria.annotatedWith("jakarta.persistence.Entity"),
        ClassCriteria.type(Date.class).or(ClassCriteria.assignableTo(Date.class))
            .or(ClassCriteria.type(Calendar.class))
            .or(ClassCriteria.assignableTo(Calendar.class))))
```

### `serialVersionUIDFieldsShouldBeStaticFinalLong` { #serialVersionUIDFieldsShouldBeStaticFinalLong }

Fields named `serialVersionUID` must be declared `static final long`. Any other declaration is
ignored by Java serialization and silently fails to pin the class version.

```java
.java(java -> java
    .serialVersionUIDFieldsShouldBeStaticFinalLong())
```

## Methods

### `methodsShouldNotDeclareGenericExceptions` { #methodsShouldNotDeclareGenericExceptions }

Methods must not declare `Exception` or `RuntimeException`; use specific types instead.

```java
.java(java -> java
    .methodsShouldNotDeclareGenericExceptions())
```

### `methodsShouldNotDeclareException` { #methodsShouldNotDeclareException }

`methodsShouldNotDeclareException(DescribedPredicate<? super JavaMethod> methods, Class<? extends Throwable> clazz)`
`methodsShouldNotDeclareException(DescribedPredicate<? super JavaMethod> methods, DescribedPredicate<? super JavaClass> forbiddenTypes)`

The member criteria select methods, usually by name with `MethodCriteria.nameMatching`. The second
overload forbids every exception type that matches class criteria, such as all exceptions of a
technical package.

```java
.java(java -> java
    .methodsShouldNotDeclareException(MethodCriteria.nameMatching("should.*"),
        SpecificException.class)
    .methodsShouldNotDeclareException(MethodCriteria.nameMatching(".*"),
        ClassCriteria.inPackage("java.sql")))
```

### `methodsShouldNotDeclareExceptionForClass` { #methodsShouldNotDeclareExceptionForClass }

`methodsShouldNotDeclareExceptionForClass(DescribedPredicate<? super JavaClass> classes, Class<? extends Throwable> clazz)`
`methodsShouldNotDeclareExceptionForClass(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Selects methods by their *declaring class* rather than by name, so no method of a matching class
may declare the exception type. The second overload forbids every exception type that matches the
criteria.

```java
.java(java -> java
    .methodsShouldNotDeclareExceptionForClass(ClassCriteria.annotatedWith(RestController.class),
        SQLException.class)
    .methodsShouldNotDeclareExceptionForClass(ClassCriteria.inPackage("..domain.."),
        ClassCriteria.inPackage("java.sql")))
```

### `methodsShouldNotAccept` { #methodsShouldNotAccept }

`methodsShouldNotAccept(DescribedPredicate<? super JavaMethod> methods, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Like [`methodsShouldNotAcceptForClass`](#methodsShouldNotAcceptForClass), with the same checks and
limitations, but the methods are selected with method criteria, for example by name or annotation.

```java
.java(java -> java
    .methodsShouldNotAccept(MethodCriteria.nameMatching("find.*"),
        ClassCriteria.type(Optional.class)))
```

### `methodsShouldNotAcceptForClass` { #methodsShouldNotAcceptForClass }

`methodsShouldNotAcceptForClass(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Keeps types out of a layer's method parameters while allowing them to be used internally, for
example web types out of services.

```java
.java(java -> java
    .methodsShouldNotAcceptForClass(
        ClassCriteria.inPackage("com.company.service.."),
        ClassCriteria.inPackage("jakarta.servlet..")))
```

The rule checks every parameter of all methods declared in selected classes, including private
methods, with the same signature checks as
[`methodsShouldNotReturnForClass`](#methodsShouldNotReturnForClass): nested generic arguments,
wildcard and type-variable bounds, and array components. Constructors are not checked, so
constructor injection of a forbidden type is allowed. The continuation parameter that Kotlin adds
to suspend functions is ignored, so their return type is not reported. Kotlin lambdas and function
references are not checked either, so a forbidden type can be used in them internally. Types hidden
by an erased signature such as `Object` or a raw `List` cannot be detected.

### `methodsShouldNotReturn` { #methodsShouldNotReturn }

`methodsShouldNotReturn(DescribedPredicate<? super JavaMethod> methods, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Like [`methodsShouldNotReturnForClass`](#methodsShouldNotReturnForClass), with the same checks and
limitations, but the methods are selected with method criteria, for example by name or annotation.

```java
.java(java -> java
    .methodsShouldNotReturn(MethodCriteria.nameMatching("find.*"),
        ClassCriteria.type(Optional.class)))
```

### `methodsShouldNotReturnForClass` { #methodsShouldNotReturnForClass }

`methodsShouldNotReturnForClass(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Keeps implementation types out of a layer's return signatures while allowing them to be used
internally.

```java
.java(java -> java
    .methodsShouldNotReturnForClass(
        ClassCriteria.inPackage("com.company.controller.."),
        ClassCriteria.annotatedWith("jakarta.persistence.Entity"))
    .methodsShouldNotReturnForClass(
        ClassCriteria.nameMatching(".*Controller"),
        ClassCriteria.inPackage("com.company.internal..")
            .or(ClassCriteria.inPackage("com.collaborator.client.."))))
```

The rule checks all methods declared in selected classes, including private methods. It checks the
declared return type, nested generic arguments, wildcard and type-variable bounds, and array
components. For example, banning entities rejects `Entity`, `Entity[]`, `List<Entity>` and
`ResponseEntity<List<Entity>>`. It does not inspect fields, parameters, method bodies or inherited
methods declared in other classes. Types hidden by an erased signature such as `Object` or a raw
`List` cannot be detected.

### `methodsShouldReturn` { #methodsShouldReturn }

`methodsShouldReturn(DescribedPredicate<? super JavaMethod> methods, DescribedPredicate<? super JavaClass> requiredTypes)`

Like [`methodsShouldReturnForClass`](#methodsShouldReturnForClass), with the same checks and
limitations, but the methods are selected with method criteria.

```java
.java(java -> java
    .methodsShouldReturn(MethodCriteria.annotatedWith(GetMapping.class),
        ClassCriteria.nameMatching(".*DTO")))
```

### `methodsShouldReturnForClass` { #methodsShouldReturnForClass }

`methodsShouldReturnForClass(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> requiredTypes)`

Requires every method declared in the selected classes to have at least one matching type in its
return signature. For example, require controllers to return objects whose class names end in
`DTO`:

```java
.java(java -> java
    .methodsShouldReturnForClass(ClassCriteria.nameMatching(".*Controller"),
        ClassCriteria.nameMatching(".*DTO")))
```

`OrderDTO`, `OrderDTO[]`, `List<OrderDTO>` and `ResponseEntity<List<OrderDTO>>` satisfy this rule.
Nested generic arguments, wildcard and type-variable bounds, and array components are considered.
`String`, `Object`, primitives and `void` fail the DTO criterion. Both `ClassCriteria.annotatedWith`
overloads and `ClassCriteria.inPackage` also work with this rule.

Matching one type satisfies the requirement even if the signature contains other types, such as
`Map<Entity, OrderDTO>`. Combine `methodsShouldReturnForClass` with
`methodsShouldNotReturnForClass` to prohibit entities or internal types as well. The
[same scope and limitations](#methodsShouldNotReturnForClass) apply: all visibilities are checked,
inherited declarations are excluded and only declared types are inspected.

### `methodsShouldBeAnnotatedWith` { #methodsShouldBeAnnotatedWith }

`methodsShouldBeAnnotatedWith(DescribedPredicate<? super JavaMethod> methods, Class<? extends Annotation> annotationType)`

Every method matching the criteria, usually selected by name with `MethodCriteria.nameMatching`,
must carry the annotation.

```java
.java(java -> java
    .methodsShouldBeAnnotatedWith(MethodCriteria.nameMatching(".*Api"), PublicApi.class))
```

### `methodsShouldBeAnnotatedWithForClass` { #methodsShouldBeAnnotatedWithForClass }

`methodsShouldBeAnnotatedWithForClass(DescribedPredicate<? super JavaClass> classes, Class<? extends Annotation> annotationType)`

Selects methods by their *declaring class*, so every method of a matching class must carry the
annotation. Meta-annotations count, so in the example below `@GetMapping` satisfies
`@RequestMapping` and every method of a Feign client must map to an endpoint.

```java
.java(java -> java
    .methodsShouldBeAnnotatedWithForClass(ClassCriteria.annotatedWith(FeignClient.class),
        RequestMapping.class))
```

The rule checks methods of every visibility, including private and static helpers, so it suits
classes whose methods all form an API, such as client interfaces. It does not suit controllers:
their private helpers would have to carry the annotation too, for example a `@PreAuthorize` that
Spring ignores on private methods. Select the endpoint methods by name with
[`methodsShouldBeAnnotatedWith`](#methodsShouldBeAnnotatedWith) instead.

### `methodsShouldBeAnnotatedWithAll` { #methodsShouldBeAnnotatedWithAll }

`methodsShouldBeAnnotatedWithAll(DescribedPredicate<? super JavaMethod> methods, Collection<String> requiredAnnotationTypes)`

Methods matching the criteria must carry all the annotations in the collection, given as fully
qualified annotation names. A classic use is Spring Data: `@Modifying` is only correct together
with `@Transactional` and `@Query`.

```java
.java(java -> java
    .methodsShouldBeAnnotatedWithAll(MethodCriteria.annotatedWith(Modifying.class),
        List.of(Transactional.class.getName(), Query.class.getName())))
```

### `methodsShouldBeAnnotatedWithAllForClass` { #methodsShouldBeAnnotatedWithAllForClass }

`methodsShouldBeAnnotatedWithAllForClass(DescribedPredicate<? super JavaClass> classes, Collection<String> requiredAnnotationTypes)`

Every method declared in a matching class must carry all the annotations, given as fully
qualified names.

```java
.java(java -> java
    .methodsShouldBeAnnotatedWithAllForClass(ClassCriteria.annotatedWith(FeignClient.class),
        List.of(RequestMapping.class.getName())))
```

### `methodsShouldNotBeAnnotatedWith` { #methodsShouldNotBeAnnotatedWith }

`methodsShouldNotBeAnnotatedWith(DescribedPredicate<? super JavaMethod> methods, Class<? extends Annotation> annotationType)`

Selecting the methods by another annotation makes two annotations mutually exclusive.

```java
.java(java -> java
    .methodsShouldNotBeAnnotatedWith(MethodCriteria.annotatedWith(PublicApi.class),
        InternalApi.class))
```

### `methodsShouldNotBeAnnotatedWithForClass` { #methodsShouldNotBeAnnotatedWithForClass }

`methodsShouldNotBeAnnotatedWithForClass(DescribedPredicate<? super JavaClass> classes, Class<? extends Annotation> annotationType)`

No method declared in a matching class may carry the annotation.

```java
.java(java -> java
    .methodsShouldNotBeAnnotatedWithForClass(ClassCriteria.annotatedWith(RestController.class),
        Transactional.class))
```

### `methodsShouldHaveModifiers` { #methodsShouldHaveModifiers }

`methodsShouldHaveModifiers(DescribedPredicate<? super JavaMethod> methods, Collection<JavaModifier> requiredModifiers)`

Selects methods with method criteria, by *method* name or annotation.

```java
.java(java -> java
    .methodsShouldHaveModifiers(MethodCriteria.nameMatching("create.*"), List.of(PUBLIC))
    .methodsShouldHaveModifiers(MethodCriteria.annotatedWith(Transactional.class),
        List.of(PUBLIC)))
```

### `methodsShouldNotHaveModifiers` { #methodsShouldNotHaveModifiers }

`methodsShouldNotHaveModifiers(DescribedPredicate<? super JavaMethod> methods, Collection<JavaModifier> forbiddenModifiers)`

```java
.java(java -> java
    .methodsShouldNotHaveModifiers(MethodCriteria.nameMatching("internal.*"), List.of(PUBLIC))
    .methodsShouldNotHaveModifiers(MethodCriteria.annotatedWith(Test.class), List.of(PUBLIC)))
```

### `methodsShouldHaveModifiersForClass` { #methodsShouldHaveModifiersForClass }

`methodsShouldHaveModifiersForClass(DescribedPredicate<? super JavaClass> classes, Collection<JavaModifier> requiredModifiers)`

Selects methods by the *declaring class*, so every method of a matching class is constrained.

```java
.java(java -> java
    .methodsShouldHaveModifiersForClass(ClassCriteria.nameMatching(".*Controller"), List.of(PUBLIC))
    .methodsShouldHaveModifiersForClass(ClassCriteria.annotatedWith(RestController.class),
        List.of(PUBLIC)))
```

### `methodsShouldNotHaveModifiersForClass` { #methodsShouldNotHaveModifiersForClass }

`methodsShouldNotHaveModifiersForClass(DescribedPredicate<? super JavaClass> classes, Collection<JavaModifier> forbiddenModifiers)`

```java
.java(java -> java
    .methodsShouldNotHaveModifiersForClass(ClassCriteria.nameMatching(".*Internal"),
        List.of(PUBLIC))
    .methodsShouldNotHaveModifiersForClass(ClassCriteria.inPackage("..internal.."),
        List.of(PUBLIC)))
```

## Usage Restrictions

### `noUsageOf` { #noUsageOf }

`noUsageOf(Class<?> clazz)`
`noUsageOf(DescribedPredicate<? super JavaClass> forbiddenTypes)`
`noUsageOf(DescribedPredicate<? super JavaClass> classes, Class<?> clazz)`
`noUsageOf(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> forbiddenTypes)`

Forbids all usage of a type. With two arguments, the first one selects the classes to check, which
lets you retire an API layer by layer, for example with `ClassCriteria.inPackage(...)`. A type
passed as `Class` or name is banned together with its subtypes; with `forbiddenTypes`, every type
that matches the criteria is banned, for example a whole package. Classes that match
`forbiddenTypes` themselves are not checked, so the classes of a banned package may still use each
other.

```java
.java(java -> java
    .noUsageOf(Date.class)
    .noUsageOf(ClassCriteria.inPackage("com.company.project.domain.."), Calendar.class)
    .noUsageOf("com.company.legacy.UnwantedClass")
    .noUsageOf(ClassCriteria.annotatedWith(Entity.class), Date.class)
    .noUsageOf(ClassCriteria.inPackage("com.company.legacy.."))
    .noUsageOf(ClassCriteria.inPackage("..domain.."),
        ClassCriteria.inPackage("org.springframework.web..")))
```

Use this rule to keep HTTP exceptions out of service and repository packages, including unchecked
exceptions constructed without a `throws` declaration:

```java
.java(java -> java
    .noUsageOf(ClassCriteria.inPackage("com.company.service.."),
        "org.springframework.web.server.ResponseStatusException")
    .noUsageOf(ClassCriteria.inPackage("com.company.repository.."),
        "org.springframework.web.server.ResponseStatusException"))
```

The restriction includes subclasses and bans every dependency on the exception: construction,
declarations, catches, fields and other references. It is a layer dependency rule, not an analysis
of which exceptions might propagate from called methods. `methodsShouldNotDeclareException` only
checks `throws` declarations and does not catch unchecked exceptions thrown without one.

### `noUsageOfDeprecatedAPIs` { #noUsageOfDeprecatedAPIs }

Nothing annotated `@Deprecated` may be used.

```java
.java(java -> java
    .noUsageOfDeprecatedAPIs())
```

### `noUsageOfSystemOutOrErr` { #noUsageOfSystemOutOrErr }

Forbids `System.out` and `System.err` in favor of a logging framework.

```java
.java(java -> java
    .noUsageOfSystemOutOrErr())
```

## Imports

Import rules live in the nested `imports(...)` configurer.

| Rule | Enforces |
|------|----------|
| [`shouldHaveNoCycles`](#imports-shouldHaveNoCycles) | no cycles between the first-level subpackages of the namespace |
| [`shouldImport`](#imports-shouldImport) | matching classes import something |
| [`shouldNotImport`](#imports-shouldNotImport) | a package or import is forbidden |

### `shouldHaveNoCycles` { #imports-shouldHaveNoCycles }

Fails on cyclic dependencies between the slices of your namespace. Each first-level subpackage
forms one slice together with all its subpackages: for `com.company.project`, everything in
`com.company.project.order..` is one slice and everything in `com.company.project.billing..`
another. Cycles inside a slice, such as between `order.api` and `order.internal`, are not reported,
and neither are cycles involving classes directly in `com.company.project`.

```java
.java(java -> java
    .imports(imports -> imports
        .shouldHaveNoCycles()))
```

The rule needs a namespace, the global one or one given with `Configuration.of(String namespace)`.
It throws a `TaikaiException` if the classes are [set directly](../documentation/core-concepts.md#selecting-classes-directly)
without a namespace, and it reads the global namespace when `java(...)` is first configured, see
[Modifying an Existing Configuration](../documentation/core-concepts.md#modifying-an-existing-configuration).

### `shouldImport` { #imports-shouldImport }

`shouldImport(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> requiredImports)`

Classes matching the first criteria must import something matching the second.

```java
.java(java -> java
    .imports(imports -> imports
        .shouldImport(ClassCriteria.nameMatching(".*Service"),
            ClassCriteria.nameMatching("com.company.project.BusinessException"))
        .shouldImport(ClassCriteria.annotatedWith(Service.class),
            ClassCriteria.nameMatching(".*BusinessException"))))
```

### `shouldNotImport` { #imports-shouldNotImport }

`shouldNotImport(DescribedPredicate<? super JavaClass> forbiddenImports)`
`shouldNotImport(DescribedPredicate<? super JavaClass> classes, DescribedPredicate<? super JavaClass> forbiddenImports)`

With one argument, nothing may import classes matching the criteria; use
`ClassCriteria.inPackage(...)` to ban a package. With two, only classes matching the first criteria
are constrained. As with [`noUsageOf`](#noUsageOf), classes that match the disallowed criteria
themselves are not checked, so the classes of a banned package may still import each other.

```java
.java(java -> java
    .imports(imports -> imports
        .shouldNotImport(ClassCriteria.inPackage("com.company.project.legacy.."))
        .shouldNotImport(ClassCriteria.nameMatching(".*Service"),
            ClassCriteria.nameMatching("com.company.project.SpecificException"))
        .shouldNotImport(ClassCriteria.annotatedWith(Deprecated.class))
        .shouldNotImport(ClassCriteria.inPackage("..domain.."),
            ClassCriteria.inPackage("org.springframework.web.."))))
```

A one-argument ban applies to every class outside the banned package, including the module that
owns it. To keep a module's `internal` package private to that module, constrain only the classes
outside the module:

```java
.java(java -> java
    .imports(imports -> imports
        .shouldNotImport(
            DescribedPredicate.not(ClassCriteria.inPackage("com.company.project.order..")),
            ClassCriteria.inPackage("com.company.project.order.internal.."))))
```

### Predefined import patterns

`com.enofex.taikai.java.ImportPatterns` provides criteria for packages that are commonly banned
from production code or from a particular layer. Each one is `ClassCriteria.inPackage(...)` for the
package identifier below, so they work anywhere criteria are accepted, such as `shouldNotImport`,
`noUsageOf` or `excludeClasses`.

```java
import static com.enofex.taikai.java.ImportPatterns.lombok;
import static com.enofex.taikai.java.ImportPatterns.shaded;
```

```java
.java(java -> java
    .imports(imports -> imports
        .shouldNotImport(lombok())
        .shouldNotImport(shaded())))
```

| Method               | Package identifier          |
|----------------------|-----------------------------|
| `apacheCommons()`    | `org.apache.commons..`      |
| `assertJ()`          | `org.assertj..`             |
| `hamcrest()`         | `org.hamcrest..`            |
| `hibernate()`        | `org.hibernate..`           |
| `jspecify()`         | `org.jspecify..`            |
| `junit()`            | `org.junit.jupiter..`       |
| `logback()`          | `ch.qos.logback..`          |
| `lombok()`           | `lombok..`                  |
| `mockito()`          | `org.mockito..`             |
| `shaded()`           | `..shaded..`                |
| `springBoot()`       | `org.springframework.boot..` |
| `springData()`       | `org.springframework.data..` |
| `springFramework()`  | `org.springframework..`     |
| `springSecurity()`   | `org.springframework.security..` |
| `testcontainers()`   | `org.testcontainers..`      |

## Naming

Naming rules live in the nested `naming(...)` configurer.

| Rule | Enforces |
|------|----------|
| [`packagesShouldMatchDefault`](#naming-packagesShouldMatchDefault) | Taikai's default package convention |
| [`packagesShouldMatch`](#naming-packagesShouldMatch) | packages match a regex |
| [`classesShouldMatch`](#naming-classesShouldMatch) | class names match a regex |
| [`classesShouldNotMatch`](#naming-classesShouldNotMatch) | class names do not match a regex |
| [`methodsShouldMatch`](#naming-methodsShouldMatch) | method names match a regex |
| [`methodsShouldNotMatch`](#naming-methodsShouldNotMatch) | method names do not match a regex |
| [`methodsShouldMatchForClass`](#naming-methodsShouldMatchForClass) | methods of matching classes match a regex |
| [`methodsShouldNotMatchForClass`](#naming-methodsShouldNotMatchForClass) | methods of matching classes do not match a regex |
| [`fieldsShouldMatch`](#naming-fieldsShouldMatch) | field names match a regex |
| [`fieldsShouldNotMatch`](#naming-fieldsShouldNotMatch) | field names do not match a regex |
| [`fieldsShouldMatchForClass`](#naming-fieldsShouldMatchForClass) | fields of matching classes match a regex |
| [`fieldsShouldNotMatchForClass`](#naming-fieldsShouldNotMatchForClass) | fields of matching classes do not match a regex |
| [`constantsShouldFollowConventions`](#naming-constantsShouldFollowConventions) | constants are `UPPER_SNAKE_CASE` |
| [`enumConstantsShouldFollowConventions`](#naming-enumConstantsShouldFollowConventions) | enum constants are `UPPER_SNAKE_CASE` |
| [`booleanMethodsShouldStartWith`](#naming-booleanMethodsShouldStartWith) | methods returning `boolean` use a prefix |
| [`interfacesShouldNotHavePrefixI`](#naming-interfacesShouldNotHavePrefixI) | no `IFoo` interfaces |

### `packagesShouldMatchDefault` { #naming-packagesShouldMatchDefault }

Applies Taikai's default package convention, `^[a-z_]+(\.[a-z_][a-z0-9_]*)*$`: lowercase segments,
no digits in the first character of a segment, no camel case.

```java
.java(java -> java
    .naming(naming -> naming
        .packagesShouldMatchDefault()))
```

### `packagesShouldMatch` { #naming-packagesShouldMatch }

`packagesShouldMatch(String regex)`

```java
.java(java -> java
    .naming(naming -> naming
        .packagesShouldMatch("^com\\.company\\.project(\\.[a-z]+)*$")))
```

### `classesShouldMatch` { #naming-classesShouldMatch }

`classesShouldMatch(String regex)`
`classesShouldMatch(DescribedPredicate<? super JavaClass> classes, String regex)`

Remember that the regex is matched against the fully qualified name, so it has to cover the package
too. The criteria overload restricts the rule to matching classes, for example annotated classes,
implementations of an interface or subtypes of a class.

```java
.java(java -> java
    .naming(naming -> naming
        .classesShouldMatch("com\\.company\\.project\\..*")
        .classesShouldMatch(ClassCriteria.inPackage("..web.."), ".*(Controller|Dto)")
        .classesShouldMatch(ClassCriteria.annotatedWith(Entity.class), ".*Entity")
        .classesShouldMatch(ClassCriteria.implementing(Configurer.class), ".*Configurer")
        .classesShouldMatch(ClassCriteria.assignableTo(AbstractConfigurer.class), ".*Configurer")))
```

### `classesShouldNotMatch` { #naming-classesShouldNotMatch }

`classesShouldNotMatch(String regex)`
`classesShouldNotMatch(DescribedPredicate<? super JavaClass> classes, String regex)`

```java
.java(java -> java
    .naming(naming -> naming
        .classesShouldNotMatch(".*Impl")
        .classesShouldNotMatch(ClassCriteria.inPackage("..domain.."), ".*(Dto|Entity)")))
```

### `methodsShouldMatch` { #naming-methodsShouldMatch }

`methodsShouldMatch(String regex)`
`methodsShouldMatch(DescribedPredicate<? super JavaMethod> methods, String regex)`

With one argument, all methods must match. The criteria overload restricts the rule to matching
methods.

```java
.java(java -> java
    .naming(naming -> naming
        .methodsShouldMatch("[a-z][a-zA-Z0-9]*")
        .methodsShouldMatch(MethodCriteria.annotatedWith(Scheduled.class), "^scheduled[A-Z].*")))
```

### `methodsShouldNotMatch` { #naming-methodsShouldNotMatch }

`methodsShouldNotMatch(String regex)`
`methodsShouldNotMatch(DescribedPredicate<? super JavaMethod> methods, String regex)`

With one argument, no method may match. The criteria overload restricts the rule to matching
methods.

```java
.java(java -> java
    .naming(naming -> naming
        .methodsShouldNotMatch("^(foo|bar)$")
        .methodsShouldNotMatch(MethodCriteria.annotatedWith(Test.class), "^test.*")))
```

### `methodsShouldMatchForClass` { #naming-methodsShouldMatchForClass }

`methodsShouldMatchForClass(DescribedPredicate<? super JavaClass> classes, String regex)`

Selects methods by their *declaring class*, so every method of a matching class must have a name
matching the regex.

```java
.java(java -> java
    .naming(naming -> naming
        .methodsShouldMatchForClass(ClassCriteria.annotatedWith(Repository.class),
            "(find|save|delete).*")))
```

### `methodsShouldNotMatchForClass` { #naming-methodsShouldNotMatchForClass }

`methodsShouldNotMatchForClass(DescribedPredicate<? super JavaClass> classes, String regex)`

Selects methods by their *declaring class*, so no method of a matching class may have a name
matching the regex.

```java
.java(java -> java
    .naming(naming -> naming
        .methodsShouldNotMatchForClass(ClassCriteria.annotatedWith(RestController.class), "get.*")))
```

### `fieldsShouldMatch` { #naming-fieldsShouldMatch }

`fieldsShouldMatch(String regex)`
`fieldsShouldMatch(DescribedPredicate<? super JavaField> fields, String regex)`

With one argument, all fields must match. The criteria overload constrains the *name* of fields
matching the criteria, for example by their declared **type** with `FieldCriteria.ofType`. The
example below requires every field name to start with a letter and contain only letters, digits and
underscores, every field of type `Matcher` to be named `matcher`, every field whose type is a
repository to end with `Repository`, and every `@Value` field to be camel case.

```java
.java(java -> java
    .naming(naming -> naming
        .fieldsShouldMatch("[A-Za-z][A-Za-z0-9_]*")
        .fieldsShouldMatch(FieldCriteria.ofType(Matcher.class), "matcher")
        .fieldsShouldMatch(FieldCriteria.ofType(ClassCriteria.annotatedWith(Repository.class)),
            ".*Repository")
        .fieldsShouldMatch(FieldCriteria.annotatedWith(Value.class), "^[a-z][a-zA-Z0-9]*$")))
```

To select fields by their *declaring class* instead, use
[`fieldsShouldMatchForClass`](#naming-fieldsShouldMatchForClass).

### `fieldsShouldNotMatch` { #naming-fieldsShouldNotMatch }

`fieldsShouldNotMatch(String regex)`
`fieldsShouldNotMatch(DescribedPredicate<? super JavaField> fields, String regex)`

With one argument, no field may match. The criteria overload restricts the rule to matching fields.

```java
.java(java -> java
    .naming(naming -> naming
        .fieldsShouldNotMatch(".*(List|Set|Map)$")
        .fieldsShouldNotMatch(FieldCriteria.ofType(Logger.class), "^log$")))
```

### `fieldsShouldMatchForClass` { #naming-fieldsShouldMatchForClass }

`fieldsShouldMatchForClass(DescribedPredicate<? super JavaClass> classes, String regex)`

Selects fields by their *declaring class*, so every field of a matching class must have a name
matching the regex. Unlike [`fieldsShouldMatch`](#naming-fieldsShouldMatch), the criteria select the
class the field is declared in, not the field's type.

```java
.java(java -> java
    .naming(naming -> naming
        .fieldsShouldMatchForClass(ClassCriteria.annotatedWith("jakarta.persistence.Entity"),
            "[a-z][a-zA-Z0-9]*")))
```

### `fieldsShouldNotMatchForClass` { #naming-fieldsShouldNotMatchForClass }

`fieldsShouldNotMatchForClass(DescribedPredicate<? super JavaClass> classes, String regex)`

```java
.java(java -> java
    .naming(naming -> naming
        .fieldsShouldNotMatchForClass(ClassCriteria.inPackage("..api.."), ".*(Entity|Dao)$")))
```

### `constantsShouldFollowConventions` { #naming-constantsShouldFollowConventions }

`constantsShouldFollowConventions()`
`constantsShouldFollowConventions(Collection<String> excludedFields)`

`static final` fields must match `^[A-Z][A-Z0-9_]*$`. `serialVersionUID` is excluded by default.
Passing a collection **replaces** that default exclusion list, so include `serialVersionUID`
yourself if you still want it exempt.

```java
.java(java -> java
    .naming(naming -> naming
        .constantsShouldFollowConventions()))
```

```java
.java(java -> java
    .naming(naming -> naming
        .constantsShouldFollowConventions(List.of("serialVersionUID", "log"))))
```

### `enumConstantsShouldFollowConventions` { #naming-enumConstantsShouldFollowConventions }

Enum constants must match `^[A-Z][A-Z0-9_]*$`.

```java
.java(java -> java
    .naming(naming -> naming
        .enumConstantsShouldFollowConventions()))
```

### `booleanMethodsShouldStartWith` { #naming-booleanMethodsShouldStartWith }

`booleanMethodsShouldStartWith()`
`booleanMethodsShouldStartWith(Collection<String> prefixes)`

Methods returning `boolean` or `Boolean` must start with one of the given prefixes. The default set
is `is`, `has`, `can`, `should`; passing a collection replaces it. A prefix has to be followed by an
uppercase letter, a digit or nothing at all, so `is`, `isValid` and `is64Bit` pass but `issue` does
not.

`equals(Object)` and record component accessors are exempt.

```java
.java(java -> java
    .naming(naming -> naming
        .booleanMethodsShouldStartWith()))
```

```java
.java(java -> java
    .naming(naming -> naming
        .booleanMethodsShouldStartWith(List.of("is", "was"))))
```

### `interfacesShouldNotHavePrefixI` { #naming-interfacesShouldNotHavePrefixI }

Rejects Hungarian-style interface names such as `IOrderService`.

```java
.java(java -> java
    .naming(naming -> naming
        .interfacesShouldNotHavePrefixI()))
```
