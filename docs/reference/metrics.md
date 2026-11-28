# Metrics Rules

Default import mode: `WITHOUT_TESTS`.

A value equal to the maximum passes; a negative maximum throws an `IllegalArgumentException`. Only
checked classes count, so the JDK, frameworks and
[excluded classes](../documentation/core-concepts.md#excluding-classes-globally) never do, while classes outside the criteria of a
rule do. Every package counts as a component of its own, without its subpackages.

| Rule | Enforces |
|------|----------|
| [`classesShouldNotExceedMaxInheritanceDepth`](#classesShouldNotExceedMaxInheritanceDepth) | class hierarchies have at most a given number of levels |
| [`classesShouldNotExceedMaxSubclasses`](#classesShouldNotExceedMaxSubclasses) | classes have at most a given number of direct subclasses |
| [`methodsShouldNotExceedMaxParameters`](#methodsShouldNotExceedMaxParameters) | methods have at most a given number of parameters |
| [`methodsShouldNotExceedMaxParametersForClass`](#methodsShouldNotExceedMaxParametersForClass) | methods of matching classes have at most a given number of parameters |
| [`packagesShouldNotExceedMaxClasses`](#packagesShouldNotExceedMaxClasses) | packages contain at most a given number of classes |
| [`classesShouldNotExceedMaxDependencies`](#classesShouldNotExceedMaxDependencies) | classes depend on at most a given number of classes |
| [`packagesShouldNotExceedMaxDependencies`](#packagesShouldNotExceedMaxDependencies) | packages depend on at most a given number of packages |
| [`packagesShouldNotExceedMaxRelativeVisibility`](#packagesShouldNotExceedMaxRelativeVisibility) | packages have at most a given share of public classes |

```java
.metrics(metrics -> metrics
    .classesShouldNotExceedMaxInheritanceDepth(3)
    .classesShouldNotExceedMaxDependencies(20)
    .classesShouldNotExceedMaxDependencies(ClassCriteria.annotatedWith(RestController.class), 5))
```

## Inheritance

### `classesShouldNotExceedMaxInheritanceDepth` { #classesShouldNotExceedMaxInheritanceDepth }

`classesShouldNotExceedMaxInheritanceDepth(int maxInheritanceDepth)`
`classesShouldNotExceedMaxInheritanceDepth(DescribedPredicate<? super JavaClass> classes, int maxInheritanceDepth)`

A class must not have more superclasses than the given maximum. Interfaces and anonymous classes
are not checked.

```java
.metrics(metrics -> metrics
    .classesShouldNotExceedMaxInheritanceDepth(3))
```

### `classesShouldNotExceedMaxSubclasses` { #classesShouldNotExceedMaxSubclasses }

`classesShouldNotExceedMaxSubclasses(int maxSubclasses)`
`classesShouldNotExceedMaxSubclasses(DescribedPredicate<? super JavaClass> classes, int maxSubclasses)`

A class must not have more direct subclasses than the given maximum. Anonymous classes, including
enum constant bodies, do not count. Interfaces are not checked.

```java
.metrics(metrics -> metrics
    .classesShouldNotExceedMaxSubclasses(10))
```

## Size

### `methodsShouldNotExceedMaxParameters` { #methodsShouldNotExceedMaxParameters }

`methodsShouldNotExceedMaxParameters(int maxMethodParameters)`
`methodsShouldNotExceedMaxParameters(DescribedPredicate<? super JavaMethod> methods, int maxMethodParameters)`

Methods must not declare more parameters than the given maximum. Constructors are not checked. For
Kotlin, see `functionsShouldNotExceedMaxParameters` in the [Kotlin manual](../kotlin.md).

```java
.metrics(metrics -> metrics
    .methodsShouldNotExceedMaxParameters(6)
    .methodsShouldNotExceedMaxParameters(MethodCriteria.annotatedWith(GetMapping.class), 3))
```

### `methodsShouldNotExceedMaxParametersForClass` { #methodsShouldNotExceedMaxParametersForClass }

`methodsShouldNotExceedMaxParametersForClass(DescribedPredicate<? super JavaClass> classes, int maxMethodParameters)`

Selects methods by their *declaring class*, so no method of a matching class may declare more
parameters than the given maximum.

```java
.metrics(metrics -> metrics
    .methodsShouldNotExceedMaxParametersForClass(
        ClassCriteria.annotatedWith(RestController.class), 3))
```

### `packagesShouldNotExceedMaxClasses` { #packagesShouldNotExceedMaxClasses }

`packagesShouldNotExceedMaxClasses(int maxClasses)`

A package must not contain more top-level classes than the given maximum.

```java
.metrics(metrics -> metrics
    .packagesShouldNotExceedMaxClasses(40))
```

## Coupling

### `classesShouldNotExceedMaxDependencies` { #classesShouldNotExceedMaxDependencies }

`classesShouldNotExceedMaxDependencies(int maxDependencies)`
`classesShouldNotExceedMaxDependencies(DescribedPredicate<? super JavaClass> classes, int maxDependencies)`

A class must not depend on more classes than the given maximum. Dependencies are counted per
top-level class: those of nested, local and anonymous classes count for their top-level class, and
`Order`, `Order.Status` and `Order.Builder` count once. Only top-level classes are checked.

```java
.metrics(metrics -> metrics
    .classesShouldNotExceedMaxDependencies(20))
```

### `packagesShouldNotExceedMaxDependencies` { #packagesShouldNotExceedMaxDependencies }

`packagesShouldNotExceedMaxDependencies(int maxDependencies)`

A package must not depend on more packages than the given maximum. The violation lists them.

```java
.metrics(metrics -> metrics
    .packagesShouldNotExceedMaxDependencies(10))
```

## Visibility

### `packagesShouldNotExceedMaxRelativeVisibility` { #packagesShouldNotExceedMaxRelativeVisibility }

`packagesShouldNotExceedMaxRelativeVisibility(double maxRelativeVisibility)`

The share of public top-level classes in a package, its relative visibility, must not exceed the
given maximum between 0 and 1. The share is rounded to two decimal places; a maximum outside 0 to 1
throws an `IllegalArgumentException`.

```java
.metrics(metrics -> metrics
    .packagesShouldNotExceedMaxRelativeVisibility(0.5))
```

## Metrics of Other Modules

Other modules, such as `taikai-kotlin`, add rules to the group through
`configure(customizer, supplier)`. `disable()` removes them with the rest of the group.

To see the values instead of enforcing limits, export them with the
[`MetricsMarkdownExport`](exports.md#MetricsMarkdownExport).
