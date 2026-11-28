# Logging Rules

Default import mode: `WITHOUT_TESTS`.

| Rule | Enforces |
|------|----------|
| [`loggersShouldFollowConventions`](#loggersShouldFollowConventions) | logger fields have a fixed name and modifiers |
| [`classesShouldUseLogger`](#classesShouldUseLogger) | matching classes have a logger field |

## Loggers

### `loggersShouldFollowConventions` { #loggersShouldFollowConventions }

`loggersShouldFollowConventions(Class<?> clazz, String regex)`
`loggersShouldFollowConventions(Class<?> clazz, String regex, Collection<JavaModifier> requiredModifiers)`

Fields declared with the given logger type or a subtype of it must have a name matching the regex
and, optionally, the listed modifiers.

```java
.logging(logging -> logging
    .loggersShouldFollowConventions(Logger.class, "logger", List.of(PRIVATE, STATIC, FINAL)))
```

The `String` overload avoids a compile-time dependency on the logging API:

```java
.logging(logging -> logging
    .loggersShouldFollowConventions("org.slf4j.Logger", "logger", List.of(PRIVATE, FINAL)))
```

### `classesShouldUseLogger` { #classesShouldUseLogger }

`classesShouldUseLogger(DescribedPredicate<? super JavaClass> classes, Class<?> clazz)`

Classes matching the criteria must have a field of exactly the given logger type. A field inherited
from a superclass counts, a field of a subtype of the logger type does not. The rule complements the
one above: one fixes *how* loggers are declared, the other *that* a class has one.

```java
.logging(logging -> logging
    .classesShouldUseLogger(ClassCriteria.nameMatching(".*Service"), Logger.class)
    .classesShouldUseLogger(ClassCriteria.annotatedWith(Service.class), Logger.class))
```
