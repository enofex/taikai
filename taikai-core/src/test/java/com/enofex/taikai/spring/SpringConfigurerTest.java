package com.enofex.taikai.spring;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.enofex.taikai.Taikai;
import com.enofex.taikai.configures.Customizer;
import com.enofex.taikai.core.TaikaiRule.Configuration;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.stream.Stream;
import javax.cache.annotation.CachePut;
import javax.cache.annotation.CacheRemove;
import javax.cache.annotation.CacheRemoveAll;
import javax.cache.annotation.CacheResult;
import javax.cache.annotation.CacheValue;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Bean;
import org.springframework.resilience.annotation.ConcurrencyLimit;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreFilter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

class SpringConfigurerTest {

  @Nested
  class NoAutowiredFields {

    @Test
    void shouldThrowWhenFieldAnnotatedWithAutowired() {
      Taikai taikai = Taikai.builder()
          .classes(ClassWithAutowiredField.class)
          .spring(SpringConfigurer::noAutowiredFields)
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldNotThrowWhenNoFieldAnnotatedWithAutowired() {
      Taikai taikai = Taikai.builder()
          .classes(ClassWithConstructorInjection.class)
          .spring(SpringConfigurer::noAutowiredFields)
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class NoInjectionIntoStaticFields {

    @Test
    void shouldThrowWhenStaticFieldAnnotatedWithValue() {
      Taikai taikai = Taikai.builder()
          .classes(ClassWithStaticValueField.class)
          .spring(SpringConfigurer::noInjectionIntoStaticFields)
          .build();

      AssertionError error = assertThrows(AssertionError.class, taikai::check);
      assertTrue(error.getMessage().contains(
          ClassWithStaticValueField.class.getName() + ".timeout"), error.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(classes = {ClassWithStaticAutowiredField.class, ClassWithStaticInjectField.class,
        ClassWithStaticComposedValueField.class})
    void shouldThrowWhenStaticFieldIsAnnotatedForInjection(Class<?> type) {
      Taikai taikai = Taikai.builder()
          .classes(type)
          .spring(SpringConfigurer::noInjectionIntoStaticFields)
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldThrowWhenStaticSetterAnnotatedWithValue() {
      Taikai taikai = Taikai.builder()
          .classes(ClassWithStaticValueSetter.class)
          .spring(SpringConfigurer::noInjectionIntoStaticFields)
          .build();

      AssertionError error = assertThrows(AssertionError.class, taikai::check);
      assertTrue(error.getMessage().contains(
          ClassWithStaticValueSetter.class.getName() + ".setTimeout(int)"), error.getMessage());
    }

    @Test
    void shouldNotThrowWhenInstanceMembersAreInjected() {
      Taikai taikai = Taikai.builder()
          .classes(ClassWithInstanceInjection.class)
          .spring(SpringConfigurer::noInjectionIntoStaticFields)
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenParameterOfStaticBeanMethodAnnotatedWithValue() {
      Taikai taikai = Taikai.builder()
          .classes(ConfigurationWithStaticBeanMethod.class)
          .spring(SpringConfigurer::noInjectionIntoStaticFields)
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldSupportConfigurationOverload() {
      Taikai taikai = Taikai.builder()
          .classes(ClassWithStaticValueField.class)
          .spring(spring -> spring
              .noInjectionIntoStaticFields(Configuration.defaultConfiguration()))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }
  }

  @Nested
  class NoSelfInvocationOfProxiedMethods {

    static Stream<Named<Customizer<SpringConfigurer>>> rules() {
      List<String> async = List.of("org.springframework.scheduling.annotation.Async");

      return Stream.of(
          Named.of("noSelfInvocationOfProxiedMethods()",
              spring -> spring.noSelfInvocationOfProxiedMethods()),
          Named.of("noSelfInvocationOfProxiedMethods(Configuration)",
              spring -> spring.noSelfInvocationOfProxiedMethods(
                  Configuration.defaultConfiguration())),
          Named.of("noSelfInvocationOfProxiedMethods(Collection)",
              spring -> spring.noSelfInvocationOfProxiedMethods(async)),
          Named.of("noSelfInvocationOfProxiedMethods(Collection, Configuration)",
              spring -> spring.noSelfInvocationOfProxiedMethods(async,
                  Configuration.defaultConfiguration())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldThrowWhenAsyncMethodIsCalledFromSameClass(Customizer<SpringConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(ServiceWithSelfInvokedAsyncMethod.class)
          .spring(rule)
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(classes = {ServiceWithSelfInvokedCacheableMethod.class,
        ServiceWithSelfInvokedCacheEvictMethod.class,
        ServiceWithSelfInvokedCachingMethod.class,
        ServiceWithSelfInvokedCacheResultMethod.class,
        ServiceWithSelfInvokedJCacheCachePutMethod.class,
        ServiceWithSelfInvokedCacheRemoveMethod.class,
        ServiceWithSelfInvokedCacheRemoveAllMethod.class,
        ServiceWithSelfInvokedPreAuthorizeMethod.class,
        ServiceWithSelfInvokedPostAuthorizeMethod.class,
        ServiceWithSelfInvokedPreFilterMethod.class,
        ServiceWithSelfInvokedPostFilterMethod.class,
        ServiceWithSelfInvokedSecuredMethod.class,
        ServiceWithSelfInvokedRolesAllowedMethod.class,
        ServiceWithSelfInvokedDenyAllMethod.class,
        ServiceWithSelfInvokedTransactionalMethod.class,
        ServiceWithSelfInvokedRetryableMethod.class,
        ServiceWithSelfInvokedConcurrencyLimitMethod.class})
    void shouldThrowWhenProxiedMethodIsCalledFromSameClass(Class<?> service) {
      Taikai taikai = Taikai.builder()
          .classes(service)
          .spring(SpringConfigurer::noSelfInvocationOfProxiedMethods)
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldThrowWhenTransactionalMethodIsReferencedFromSameClass() {
      Taikai taikai = Taikai.builder()
          .classes(ServiceWithSelfReferencedTransactionalMethod.class)
          .spring(SpringConfigurer::noSelfInvocationOfProxiedMethods)
          .build();

      AssertionError error = assertThrows(AssertionError.class, taikai::check);

      assertTrue(error.getMessage().contains("save(java.lang.String)"), error.getMessage());
    }

    @Test
    void shouldNotThrowWhenProxiedMethodIsCalledFromAnotherClass() {
      Taikai taikai = Taikai.builder()
          .classes(ServiceCallingAnotherService.class, ServiceWithAsyncMethod.class)
          .spring(SpringConfigurer::noSelfInvocationOfProxiedMethods)
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenSelfInvokedMethodIsNotProxied(Customizer<SpringConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(ServiceWithSelfInvokedPlainMethod.class)
          .spring(rule)
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenAnnotationIsNotPartOfCustomAnnotations() {
      Taikai taikai = Taikai.builder()
          .classes(ServiceWithSelfInvokedAsyncMethod.class)
          .spring(spring -> spring.noSelfInvocationOfProxiedMethods(
              List.of("org.springframework.transaction.annotation.Transactional")))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class Disable {

    @Test
    void shouldDisableSpringConfigurer() {
      Taikai taikai = Taikai.builder()
          .classes(ClassWithAutowiredField.class)
          .spring(spring -> {
            spring.noAutowiredFields();
            spring.disable();
          })
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  static class ClassWithAutowiredField {

    @Autowired
    private String dependency;
  }

  static class ClassWithConstructorInjection {

    private final String dependency;

    ClassWithConstructorInjection(String dependency) {
      this.dependency = dependency;
    }
  }

  static class ClassWithStaticValueField {

    @Value("${timeout}")
    private static int timeout;
  }

  static class ClassWithStaticAutowiredField {

    @Autowired
    private static String dependency;
  }

  static class ClassWithStaticInjectField {

    @Inject
    private static String dependency;
  }

  static class ClassWithStaticValueSetter {

    private static int timeout;

    @Value("${timeout}")
    static void setTimeout(int timeout) {
      ClassWithStaticValueSetter.timeout = timeout;
    }
  }

  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.FIELD)
  @Value("${server.port}")
  @interface ServerPort {
  }

  static class ClassWithStaticComposedValueField {

    @ServerPort
    private static int port;
  }

  static class ClassWithInstanceInjection {

    private static final int DEFAULT_TIMEOUT = 30;

    @Value("${timeout}")
    private int timeout = DEFAULT_TIMEOUT;

    private String dependency;

    @Autowired
    void setDependency(String dependency) {
      this.dependency = dependency;
    }
  }

  @org.springframework.context.annotation.Configuration
  static class ConfigurationWithStaticBeanMethod {

    @Bean
    static String name(@Value("${name}") String name) {
      return name;
    }
  }

  @Service
  static class ServiceWithSelfInvokedAsyncMethod {

    public void process() {
      send();
    }

    @Async
    public void send() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedCacheableMethod {

    public void process() {
      load();
    }

    @Cacheable("values")
    public String load() {
      return "value";
    }
  }

  @Service
  static class ServiceWithSelfInvokedCacheEvictMethod {

    public void process() {
      evict();
    }

    @CacheEvict("values")
    public void evict() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedCachingMethod {

    public void process() {
      evict();
    }

    @Caching(evict = @CacheEvict("values"))
    public void evict() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedPreAuthorizeMethod {

    public void process() {
      send();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void send() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedPostAuthorizeMethod {

    public void process() {
      load();
    }

    @PostAuthorize("returnObject == authentication.name")
    public String load() {
      return "value";
    }
  }

  @Service
  static class ServiceWithSelfInvokedPreFilterMethod {

    public void process() {
      send(List.of());
    }

    @PreFilter("filterObject.startsWith(authentication.name)")
    public void send(List<String> values) {
    }
  }

  @Service
  static class ServiceWithSelfInvokedPostFilterMethod {

    public void process() {
      load();
    }

    @PostFilter("filterObject.startsWith(authentication.name)")
    public List<String> load() {
      return List.of();
    }
  }

  @Service
  static class ServiceWithSelfInvokedSecuredMethod {

    public void process() {
      send();
    }

    @Secured("ROLE_ADMIN")
    public void send() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedRolesAllowedMethod {

    public void process() {
      send();
    }

    @RolesAllowed("ADMIN")
    public void send() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedDenyAllMethod {

    public void process() {
      send();
    }

    @DenyAll
    public void send() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedCacheResultMethod {

    public void process() {
      load();
    }

    @CacheResult
    public String load() {
      return "value";
    }
  }

  @Service
  static class ServiceWithSelfInvokedJCacheCachePutMethod {

    public void process() {
      store("value");
    }

    @CachePut
    public void store(@CacheValue String value) {
    }
  }

  @Service
  static class ServiceWithSelfInvokedCacheRemoveMethod {

    public void process() {
      evict();
    }

    @CacheRemove
    public void evict() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedCacheRemoveAllMethod {

    public void process() {
      evictAll();
    }

    @CacheRemoveAll
    public void evictAll() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedRetryableMethod {

    public void process() {
      send();
    }

    @Retryable
    public void send() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedConcurrencyLimitMethod {

    public void process() {
      send();
    }

    @ConcurrencyLimit(1)
    public void send() {
    }
  }

  @Service
  static class ServiceWithSelfInvokedTransactionalMethod {

    public void process() {
      save();
    }

    @Transactional
    public void save() {
    }
  }

  @Service
  static class ServiceWithSelfReferencedTransactionalMethod {

    public void processAll(List<String> orders) {
      orders.forEach(this::save);
    }

    @Transactional
    public void save(String order) {
    }
  }

  @Service
  static class ServiceWithSelfInvokedPlainMethod {

    public void process() {
      send();
    }

    public void send() {
    }
  }

  @Service
  static class ServiceWithAsyncMethod {

    @Async
    public void send() {
    }
  }

  @Service
  static class ServiceCallingAnotherService {

    private final ServiceWithAsyncMethod delegate;

    ServiceCallingAnotherService(ServiceWithAsyncMethod delegate) {
      this.delegate = delegate;
    }

    public void process() {
      this.delegate.send();
    }
  }
}
