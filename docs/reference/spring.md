# Spring Rules

Default import mode: `WITHOUT_TESTS`.

| Rule | Enforces |
|------|----------|
| [`noAutowiredFields`](#spring-noAutowiredFields) | constructor injection instead of `@Autowired` fields |
| [`noInjectionIntoStaticFields`](#spring-noInjectionIntoStaticFields) | no injection annotations on static fields or methods |
| [`noSelfInvocationOfProxiedMethods`](#spring-noSelfInvocationOfProxiedMethods) | proxied annotations are not bypassed |
| [`boot.applicationClassShouldResideInPackage`](#spring-boot-applicationClassShouldResideInPackage) | `@SpringBootApplication` sits in the base package |
| [`properties.*`](#properties) | `@ConfigurationProperties` conventions |
| [`configurations.*`](#configurations) | `@Configuration` naming |
| [`controllers.*`](#controllers) | controller naming, visibility and dependencies |
| [`services.*`](#services) | service naming and dependencies |
| [`repositories.*`](#repositories) | repository naming and dependencies |
| [`transactional.*`](#transactional) | `@Transactional` is actually effective |

## General

### `noAutowiredFields` { #spring-noAutowiredFields }

Fields must not be annotated `@Autowired`; use constructor injection, which keeps dependencies
explicit and objects testable without a container.

```java
.spring(spring -> spring
    .noAutowiredFields())
```

### `noInjectionIntoStaticFields` { #spring-noInjectionIntoStaticFields }

Spring injects into bean instances only. It skips static fields and methods annotated with
`@Autowired`, `@Value` or `@Inject` and merely logs this at info level, so the application starts,
a static field stays `null` and a static setter is never called. The rule reports these fields and
methods, including those annotated with a composed annotation such as `@LocalServerPort`, which is
meta-annotated with `@Value`.

```java
@Component
class PaymentClient {

  @Value("${payment.timeout}")
  private static int timeout; // never injected, stays 0
}
```

```java
.spring(spring -> spring
    .noInjectionIntoStaticFields())
```

These annotations are checked. None of them has to be on the classpath:

- `org.springframework.beans.factory.annotation.Autowired`
- `org.springframework.beans.factory.annotation.Value`
- `jakarta.inject.Inject`
- `javax.inject.Inject`

!!! note
    Only annotations on the fields and methods themselves are considered. A static `@Bean` method
    whose parameters are annotated with `@Value` works as expected and is not reported.

### `noSelfInvocationOfProxiedMethods` { #spring-noSelfInvocationOfProxiedMethods }

`noSelfInvocationOfProxiedMethods()`
`noSelfInvocationOfProxiedMethods(Collection<String> annotationTypes)`

Spring implements `@Transactional`, `@Async`, caching, method security, retries and concurrency
limits by wrapping the bean in a proxy. A call such as `this.save()` targets the bean instance directly rather than the
proxy, so the annotation on the called method is silently ignored: no transaction is started, no
thread is switched, no cache is consulted, no security check runs. The proxy is only involved when
the call arrives from another bean.

```java
@Service
class OrderService {

  void process(Order order) {
    save(order); // the proxy is bypassed, @Transactional has no effect
  }

  @Transactional
  public void save(Order order) {
  }
}
```

```java
.spring(spring -> spring
    .noSelfInvocationOfProxiedMethods())
```

By default these annotations are checked. None of them has to be on the classpath:

- `org.springframework.transaction.annotation.Transactional`
- `jakarta.transaction.Transactional`
- `org.springframework.scheduling.annotation.Async`
- `org.springframework.cache.annotation.Cacheable`
- `org.springframework.cache.annotation.CacheEvict`
- `org.springframework.cache.annotation.CachePut`
- `org.springframework.cache.annotation.Caching`
- `javax.cache.annotation.CacheResult`
- `javax.cache.annotation.CachePut`
- `javax.cache.annotation.CacheRemove`
- `javax.cache.annotation.CacheRemoveAll`
- `org.springframework.security.access.prepost.PreAuthorize`
- `org.springframework.security.access.prepost.PostAuthorize`
- `org.springframework.security.access.prepost.PreFilter`
- `org.springframework.security.access.prepost.PostFilter`
- `org.springframework.security.access.annotation.Secured`
- `jakarta.annotation.security.RolesAllowed`
- `jakarta.annotation.security.DenyAll`
- `org.springframework.retry.annotation.Retryable`
- `org.springframework.resilience.annotation.Retryable`
- `org.springframework.resilience.annotation.ConcurrencyLimit`

Pass a collection of fully qualified names to replace that list:

```java
.spring(spring -> spring
    .noSelfInvocationOfProxiedMethods(List.of(
        "org.springframework.transaction.annotation.Transactional",
        "org.springframework.scheduling.annotation.Async")))
```

!!! note
    Only annotations declared on the *called method* are considered; class-level annotations are
    ignored. Because the receiver of a call cannot be resolved statically, calls on another instance
    of the same class, such as the self-injection workaround, are reported too. Exclude those
    classes with a `Configuration`:

    ```java
    .spring(spring -> spring
        .noSelfInvocationOfProxiedMethods(
            Configuration.of(List.of(OrderService.class))))
    ```

## Boot

### `applicationClassShouldResideInPackage` { #spring-boot-applicationClassShouldResideInPackage }

`applicationClassShouldResideInPackage()`
`applicationClassShouldResideInPackage(String packageIdentifier)`

The `@SpringBootApplication` class must reside in the given package. Component scanning starts from
that package, so a misplaced application class silently changes which beans are discovered.

The no-argument overload uses the configured `namespace`, which is what you want in almost every
project. Its `Configuration` overload uses the namespace of that configuration if one is set, and
the global `namespace` otherwise. The global namespace is read when `spring(...)` is first
configured, see [Modifying an Existing Configuration](../documentation/core-concepts.md#modifying-an-existing-configuration):

```java
.spring(spring -> spring
    .boot(boot -> boot
        .applicationClassShouldResideInPackage()))
```

```java
.spring(spring -> spring
    .boot(boot -> boot
        .applicationClassShouldResideInPackage("com.company.project")))
```

## Properties

Applies to classes annotated `@ConfigurationProperties`, except
`shouldBeAnnotatedWithConfigurationProperties`, which works the other way round.

| Rule | Enforces |
|------|----------|
| `namesShouldEndWithProperties()` | name ends with `Properties` |
| `namesShouldMatch(String regex)` | name matches a regex |
| `shouldBeAnnotatedWithConfigurationProperties()` | classes ending in `Properties` carry the annotation (interfaces excluded) |
| `shouldBeAnnotatedWithConfigurationProperties(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `shouldBeAnnotatedWithValidated()` | classes carry `@Validated` |
| `shouldBeRecords()` | classes are records |

```java
.spring(spring -> spring
    .properties(properties -> properties
        .namesShouldEndWithProperties()
        .shouldBeAnnotatedWithConfigurationProperties()
        .shouldBeAnnotatedWithValidated()
        .shouldBeRecords()))
```

## Configurations

Applies to classes annotated `@Configuration`, except the `@SpringBootApplication` class: it is a
configuration class too, but its placement is covered by [Boot](#boot) instead.

| Rule | Enforces |
|------|----------|
| `namesShouldEndWithConfiguration()` | name ends with `Configuration` |
| `namesShouldMatch(String regex)` | name matches a regex |

```java
.spring(spring -> spring
    .configurations(configurations -> configurations
        .namesShouldEndWithConfiguration()))
```

## Controllers

Applies to classes annotated `@Controller` or `@RestController`.

| Rule | Enforces |
|------|----------|
| `namesShouldEndWithController()` | name ends with `Controller` |
| `namesShouldMatch(String regex)` | name matches a regex |
| `shouldBeAnnotatedWithController()` | classes ending in `Controller` carry `@Controller` (interfaces excluded) |
| `shouldBeAnnotatedWithController(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `shouldBeAnnotatedWithRestController()` | classes ending in `Controller` carry `@RestController` (interfaces excluded) |
| `shouldBeAnnotatedWithRestController(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `shouldBePackagePrivate()` | controllers are package-private |
| `shouldNotDependOnOtherControllers()` | no controller-to-controller dependencies |
| `shouldNotDependOnRepositories()` | the service layer is not bypassed |
| `methodsShouldNotAccept(DescribedPredicate<? super JavaClass> forbiddenTypes)` | parameters do not accept forbidden types |
| `methodsShouldNotReturn(DescribedPredicate<? super JavaClass> forbiddenTypes)` | return signatures do not expose forbidden types |
| `methodsShouldReturn(DescribedPredicate<? super JavaClass> requiredTypes)` | each method has a matching type in its return signature |
| `shouldBeAnnotatedWithValidated()` | controllers needing `@Validated` carry it |
| `shouldBeAnnotatedWithValidated(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `shouldNotBeAnnotatedWithValidated()` | controllers do not carry `@Validated` |
| `shouldNotBeAnnotatedWithValidated(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `requestBodiesShouldBeValidated()` | `@RequestBody`, `@RequestPart` and `@ModelAttribute` parameters with constraints carry `@Valid` or `@Validated` |

```java
.spring(spring -> spring
    .controllers(controllers -> controllers
        .namesShouldEndWithController()
        .shouldBeAnnotatedWithRestController()
        .shouldBePackagePrivate()
        .shouldNotDependOnOtherControllers()
        .shouldNotDependOnRepositories()
        .shouldBeAnnotatedWithValidated()
        .requestBodiesShouldBeValidated()))
```

The criteria overloads of `shouldBeAnnotatedWith...` select classes by name, package
or another criterion rather than by the controller annotation, which is how you enforce the
annotation on classes that do not carry it yet:

```java
.spring(spring -> spring
    .controllers(controllers -> controllers
        .shouldBeAnnotatedWithRestController(ClassCriteria.inPackage("com.company.project.web.."))
        .shouldBeAnnotatedWithValidated(ClassCriteria.nameMatching(".*Controller"))))
```

Use `methodsShouldNotReturn` to prevent controllers from returning persistence entities or types
from internal and collaborator packages:

```java
.spring(spring -> spring
    .controllers(controllers -> controllers
        .methodsShouldNotReturn(ClassCriteria.annotatedWith("jakarta.persistence.Entity"))
        .methodsShouldNotReturn(ClassCriteria.inPackage("com.company.internal..")
            .or(ClassCriteria.inPackage("com.collaborator.client..")))))
```

Composed controller annotations are recognized. The signature checks and limitations are the
same as the [Java return-type rule](java.md#methodsShouldNotReturnForClass).

Use `methodsShouldNotAccept` to keep persistence entities out of request bodies, where a client
could set fields it should not:

```java
.spring(spring -> spring
    .controllers(controllers -> controllers
        .methodsShouldNotAccept(ClassCriteria.annotatedWith("jakarta.persistence.Entity"))))
```

It checks every parameter of all controller methods, with the same signature checks as the
[Java parameter rule](java.md#methodsShouldNotAcceptForClass). This includes path variables that
Spring Data converts to an entity, such as `@PathVariable("id") User user`; exclude those
controllers with a `Configuration` if you use that feature.

Use `methodsShouldReturn` to require a matching return type, including inside wrappers. For example,
require class names ending in `DTO` and also forbid entities:

```java
.spring(spring -> spring
    .controllers(controllers -> controllers
        .methodsShouldReturn(ClassCriteria.nameMatching(".*DTO"))
        .methodsShouldNotReturn(ClassCriteria.annotatedWith("jakarta.persistence.Entity"))))
```

The requirement applies to each declared controller method, including private helpers and `void`
methods. It has the [same semantics as the Java rule](java.md#methodsShouldReturnForClass).

`shouldBeAnnotatedWithValidated` only flags controllers that actually need it: those with a method
parameter annotated `@PathVariable` or `@RequestParam` that also carries one of the constraints
`@NotNull`, `@NotBlank`, `@Size`, `@Min`, `@Max` or `@Pattern`, from `jakarta.validation` or
`javax.validation`, or an annotation that is annotated with one of them. Other constraints, such as
`@Positive` or `@Email`, and `@Valid` are not recognized. Without `@Validated` on the class, Spring
never evaluates those constraints.
Use `shouldNotBeAnnotatedWithValidated` for the opposite convention, where validation is handled
elsewhere.

`requestBodiesShouldBeValidated` reports parameters annotated `@RequestBody`, `@RequestPart` or
`@ModelAttribute` whose type declares constraints but that are not annotated `@Valid` or
`@Validated`. Spring binds such a parameter without ever evaluating its constraints:

```java
record InviteRequest(@Email @Size(max = 255) String email) {
}

@RestController
class InviteController {

  @PostMapping("/invites")
  void invite(@RequestBody InviteRequest request) { // reported, @Email and @Size are never checked
  }
}
```

The rule makes the same decision as Spring: an annotation that is annotated with `@Validated` or
whose name starts with `Valid` triggers the validation as well. A type declares constraints if it,
an instance field or a method without parameters, including those of its superclasses and
interfaces, carries a Bean Validation constraint from `jakarta.validation` or `javax.validation`,
including custom and composed constraints, or if a field or method is annotated `@Valid`.
Parameters whose type declares no constraints, such as `String` or `MultipartFile`, are not
reported.

Only the annotations of the controller method itself count. Spring also takes the annotations of
the parameter from a method that the controller method overrides, but which methods it considers
depends on the Spring version, so the rule ignores them and gives the same result for every version.
Put `@Valid` next to `@RequestBody` on the controller method, even if an interface, such as one
generated from an OpenAPI specification, already declares it there:

```java
interface InviteApi {

  void invite(@Valid @RequestBody InviteRequest request);
}

@RestController
class InviteController implements InviteApi {

  @Override
  public void invite(@RequestBody InviteRequest request) { // reported, add @Valid here as well
  }
}
```

A controller method without annotations on the parameter, which relies on the interface entirely,
is not checked. The rule also does not see:

- type arguments, so `@RequestBody List<InviteRequest>` and `Optional<InviteRequest>` are not
  checked
- constraints on type arguments only, such as `List<@NotBlank String> tags`, as ArchUnit does not
  import type annotations
- parameters without annotation, which Spring MVC binds as model attributes implicitly

`shouldNotDependOnRepositories` completes the layering rules together with
`services.shouldNotDependOnControllers`, `repositories.shouldNotDependOnServices` and
`repositories.shouldNotDependOnControllers`. It reports controllers that inject a `@Repository`
directly and thereby skip the service layer.

## Services

Applies to classes annotated `@Service`.

| Rule | Enforces |
|------|----------|
| `namesShouldEndWithService()` | name ends with `Service` |
| `namesShouldMatch(String regex)` | name matches a regex |
| `shouldBeAnnotatedWithService()` | classes ending in `Service` carry `@Service` (interfaces excluded) |
| `shouldBeAnnotatedWithService(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `shouldNotDependOnControllers()` | no service-to-controller dependencies |
| `shouldNotDependOnOtherServices()` | no service-to-service dependencies |
| `shouldBePackagePrivate()` | services are package-private |

```java
.spring(spring -> spring
    .services(services -> services
        .namesShouldEndWithService()
        .shouldBeAnnotatedWithService()
        .shouldNotDependOnControllers()))
```

!!! tip
    `shouldNotDependOnOtherServices` is strict, and deliberately so, but many codebases legitimately
    compose services. Adopt it only if that is a convention you actually want to hold.

## Repositories

Applies to classes annotated `@Repository`.

| Rule | Enforces |
|------|----------|
| `namesShouldEndWithRepository()` | name ends with `Repository` |
| `namesShouldMatch(String regex)` | name matches a regex |
| `shouldBeAnnotatedWithRepository()` | classes ending in `Repository` carry `@Repository` (interfaces, such as Spring Data repositories, excluded) |
| `shouldBeAnnotatedWithRepository(DescribedPredicate<? super JavaClass> classes)` | same, for classes matching criteria |
| `shouldNotDependOnControllers()` | no repository-to-controller dependencies |
| `shouldNotDependOnServices()` | no repository-to-service dependencies |
| `shouldBePackagePrivate()` | `@Repository` classes and Spring Data repositories are package-private |

```java
.spring(spring -> spring
    .repositories(repositories -> repositories
        .namesShouldEndWithRepository()
        .shouldBeAnnotatedWithRepository()
        .shouldNotDependOnServices()
        .shouldNotDependOnControllers()
        .shouldBePackagePrivate()))
```

## Transactional

These rules target the ways `@Transactional` silently does not behave as intended at runtime. Both
`org.springframework.transaction.annotation.Transactional` and `jakarta.transaction.Transactional`
are recognized.

| Rule | Enforces |
|------|----------|
| `methodsShouldBePublic()` | `@Transactional` methods are `public` |
| `methodsShouldBeReadOnly(DescribedPredicate<? super JavaMethod> methods)` | matching transactional methods are read-only |
| `shouldNotBeSelfInvoked()` | `@Transactional` methods are not called from within their own class |
| `shouldNotBeUsedInControllers()` | transaction boundaries live in the service layer |

```java
.spring(spring -> spring
    .transactional(transactional -> transactional
        .methodsShouldBePublic()
        .methodsShouldBeReadOnly(MethodCriteria.nameMatching("(find|get|count).*"))
        .shouldNotBeSelfInvoked()
        .shouldNotBeUsedInControllers()))
```

`methodsShouldBePublic` requires the one visibility that is transactional with every kind of Spring
proxy. Since Spring 6, class-based proxies, the default in Spring Boot, also cover protected and
package-private methods, so you can leave this rule out if you use those deliberately. Private
methods are never transactional.

`methodsShouldBeReadOnly` checks each matching method with the transaction attribute that Spring
itself derives for it, with spring-tx's `AnnotationTransactionAttributeSource` as for a call
through a class-based proxy, the default in Spring Boot. All of Spring's rules apply: the
annotation on the method or on a method it overrides comes first, otherwise the one on its class, a
superclass or an interface, and composed annotations and `@AliasFor` are resolved. Methods that do
not run in a transaction are not checked, nor are private and static methods. An annotation on a
method replaces the one on its class entirely, so the following method is not read-only:

```java
@Service
@Transactional(readOnly = true)
class OrderService {

  @Transactional(timeout = 5) // replaces the class annotation, readOnly is false
  public List<Order> findOpenOrders() {
  }
}
```

`jakarta.transaction.Transactional` has no `readOnly` attribute, so the methods it applies to are
reported. The rule loads the checked classes to resolve their transactions and requires spring-tx
and spring-context on the test classpath, which every Spring application using `@Transactional`
has. Taikai declares both as optional dependencies.

`shouldNotBeSelfInvoked` is the `@Transactional`-specific variant of
[`noSelfInvocationOfProxiedMethods`](#spring-noSelfInvocationOfProxiedMethods) and reports the call
site with its line number:

```java
@Service
class OrderService {

  void process(Order order) {
    save(order); // no transaction is created, the proxy is bypassed
  }

  @Transactional
  public void save(Order order) {
  }
}
```

`shouldNotBeUsedInControllers` reports controllers annotated `@Transactional` as well as controllers
declaring `@Transactional` methods.
