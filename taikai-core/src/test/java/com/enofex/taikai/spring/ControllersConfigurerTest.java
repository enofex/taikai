package com.enofex.taikai.spring;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.enofex.taikai.Taikai;
import com.enofex.taikai.configures.ConfigurerContext;
import com.enofex.taikai.configures.Configurers;
import com.enofex.taikai.configures.Customizer;
import com.enofex.taikai.core.ClassCriteria;
import com.enofex.taikai.core.TaikaiRule.Configuration;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import jakarta.validation.Constraint;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;

class ControllersConfigurerTest {

  @Test
  void shouldReturnSameConfigurerFromEveryMethod() {
    ControllersConfigurer configurer =
        new ControllersConfigurer(new ConfigurerContext(null, new Configurers()));
    DescribedPredicate<JavaClass> all = ClassCriteria.nameMatching(".*");
    Configuration configuration = Configuration.defaultConfiguration();

    assertAll(
        () -> assertSame(configurer, configurer.namesShouldEndWithController()),
        () -> assertSame(configurer, configurer.namesShouldEndWithController(configuration)),
        () -> assertSame(configurer, configurer.namesShouldMatch(".*")),
        () -> assertSame(configurer, configurer.namesShouldMatch(".*", configuration)),
        () -> assertSame(configurer, configurer.requestBodiesShouldBeValidated()),
        () -> assertSame(configurer, configurer.requestBodiesShouldBeValidated(configuration)),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithRestController()),
        () -> assertSame(configurer,
            configurer.shouldBeAnnotatedWithRestController(configuration)),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithRestController(all)),
        () -> assertSame(configurer,
            configurer.shouldBeAnnotatedWithRestController(all, configuration)),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithController()),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithController(configuration)),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithController(all)),
        () -> assertSame(configurer,
            configurer.shouldBeAnnotatedWithController(all, configuration)),
        () -> assertSame(configurer, configurer.shouldBePackagePrivate()),
        () -> assertSame(configurer, configurer.shouldBePackagePrivate(configuration)),
        () -> assertSame(configurer, configurer.shouldNotDependOnOtherControllers()),
        () -> assertSame(configurer,
            configurer.shouldNotDependOnOtherControllers(configuration)),
        () -> assertSame(configurer, configurer.shouldNotDependOnRepositories()),
        () -> assertSame(configurer, configurer.shouldNotDependOnRepositories(configuration)),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithValidated(all)),
        () -> assertSame(configurer,
            configurer.shouldBeAnnotatedWithValidated(all, configuration)),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithValidated()),
        () -> assertSame(configurer, configurer.shouldBeAnnotatedWithValidated(configuration)),
        () -> assertSame(configurer, configurer.shouldNotBeAnnotatedWithValidated(all)),
        () -> assertSame(configurer,
            configurer.shouldNotBeAnnotatedWithValidated(all, configuration)),
        () -> assertSame(configurer, configurer.shouldNotBeAnnotatedWithValidated()),
        () -> assertSame(configurer,
            configurer.shouldNotBeAnnotatedWithValidated(configuration)),
        () -> assertSame(configurer, configurer.methodsShouldNotAccept(all)),
        () -> assertSame(configurer, configurer.methodsShouldNotAccept(all, configuration)),
        () -> assertSame(configurer, configurer.methodsShouldNotReturn(all)),
        () -> assertSame(configurer, configurer.methodsShouldNotReturn(all, configuration)),
        () -> assertSame(configurer, configurer.methodsShouldReturn(all)),
        () -> assertSame(configurer, configurer.methodsShouldReturn(all, configuration)),
        () -> assertSame(configurer, configurer.disable()));
  }

  @Nested
  class NamesShouldEndWithController {

    static Stream<Named<Customizer<ControllersConfigurer>>> rules() {
      return Stream.of(
          Named.of("namesShouldEndWithController()",
              ctrl -> ctrl.namesShouldEndWithController()),
          Named.of("namesShouldEndWithController(Configuration)",
              ctrl -> ctrl.namesShouldEndWithController(Configuration.defaultConfiguration())),
          Named.of("namesShouldMatch(String)",
              ctrl -> ctrl.namesShouldMatch(".+Controller")),
          Named.of("namesShouldMatch(String, Configuration)",
              ctrl -> ctrl.namesShouldMatch(".+Controller", Configuration.defaultConfiguration())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenControllerEndsWithController(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(ValidUserController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldThrowWhenAnnotatedControllerDoesNotEndWithController(
        Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(ViolatingHandler.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldNotThrowWhenClassIsNotControllerOrRestController() {
      Taikai taikai = Taikai.builder()
          .classes(InvalidUserHandler.class)
          .spring(spring -> spring.controllers(ControllersConfigurer::namesShouldEndWithController))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenControllerNameDoesNotMatchRegex() {
      Taikai taikai = Taikai.builder()
          .classes(ValidUserController.class)
          .spring(spring -> spring.controllers(
              ctrl -> ctrl.namesShouldMatch(".+Handler")))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }
  }

  @Nested
  class ShouldBeAnnotatedWithRestController {

    static Stream<Named<Customizer<ControllersConfigurer>>> rules() {
      return Stream.of(
          Named.of("shouldBeAnnotatedWithRestController()",
              ctrl -> ctrl.shouldBeAnnotatedWithRestController()),
          Named.of("shouldBeAnnotatedWithRestController(Configuration)",
              ctrl -> ctrl.shouldBeAnnotatedWithRestController(
                  Configuration.defaultConfiguration())),
          Named.of("shouldBeAnnotatedWithRestController(DescribedPredicate)",
              ctrl -> ctrl.shouldBeAnnotatedWithRestController(
                  ClassCriteria.nameMatching(".+Controller"))),
          Named.of("shouldBeAnnotatedWithRestController(DescribedPredicate, Configuration)",
              ctrl -> ctrl.shouldBeAnnotatedWithRestController(
                  ClassCriteria.nameMatching(".+Controller"),
                  Configuration.defaultConfiguration())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenRestControllerAnnotated(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(ValidUserController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldThrowWhenControllerMissingRestControllerAnnotation(
        Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(MissingRestController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenControllerInterfaceIsNotAnnotated(
        Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(OrderController.class, DefaultOrderController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenSelectedClassesAreRestControllers() {
      Taikai taikai = Taikai.builder()
          .classes(OrderApi.class, ApiContract.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithRestController(ClassCriteria.nameMatching(".*Api.*"))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenSelectedClassesAreNotRestControllers() {
      Taikai taikai = Taikai.builder()
          .classes(PlainApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithRestController(ClassCriteria.nameMatching(".*Api"))))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(PlainApi.class.getName()));
    }

    @Test
    void shouldHonorConfiguredClasses() {
      Taikai taikai = Taikai.builder()
          .classes(PlainApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithRestController(ClassCriteria.nameMatching(".*Api"),
                  Configuration.of(new ClassFileImporter().importClasses(OrderApi.class)))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class ShouldBeAnnotatedWithController {

    static Stream<Named<Customizer<ControllersConfigurer>>> rules() {
      return Stream.of(
          Named.of("shouldBeAnnotatedWithController()",
              ctrl -> ctrl.shouldBeAnnotatedWithController()),
          Named.of("shouldBeAnnotatedWithController(Configuration)",
              ctrl -> ctrl.shouldBeAnnotatedWithController(Configuration.defaultConfiguration())),
          Named.of("shouldBeAnnotatedWithController(DescribedPredicate)",
              ctrl -> ctrl.shouldBeAnnotatedWithController(
                  ClassCriteria.nameMatching(".+Controller"))),
          Named.of("shouldBeAnnotatedWithController(DescribedPredicate, Configuration)",
              ctrl -> ctrl.shouldBeAnnotatedWithController(
                  ClassCriteria.nameMatching(".+Controller"),
                  Configuration.defaultConfiguration())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenControllerAnnotated(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(BasicController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldThrowWhenMissingControllerAnnotation(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(UnannotatedController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenControllerInterfaceIsNotAnnotated(
        Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(OrderController.class, DefaultOrderController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenSelectedClassesAreControllers() {
      Taikai taikai = Taikai.builder()
          .classes(PageApi.class, OrderApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithController(ClassCriteria.inPackage("com.enofex.taikai.spring")
                  .and(ClassCriteria.nameMatching(".*Api")))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenSelectedClassesAreNotControllers() {
      Taikai taikai = Taikai.builder()
          .classes(PlainApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithController(ClassCriteria.nameMatching(".*Api"))))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }
  }

  @Nested
  class ShouldBePackagePrivate {

    static Stream<Named<Customizer<ControllersConfigurer>>> rules() {
      return Stream.of(
          Named.of("shouldBePackagePrivate()",
              ctrl -> ctrl.shouldBePackagePrivate()),
          Named.of("shouldBePackagePrivate(Configuration)",
              ctrl -> ctrl.shouldBePackagePrivate(Configuration.defaultConfiguration())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldThrowWhenControllerIsPublic(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(PublicController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenControllerIsPackagePrivate(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(PackagePrivateController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class ShouldBeAnnotatedWithValidated {

    static Stream<Named<Customizer<ControllersConfigurer>>> rules() {
      return Stream.of(
          Named.of("shouldBeAnnotatedWithValidated()",
              ctrl -> ctrl.shouldBeAnnotatedWithValidated()),
          Named.of("shouldBeAnnotatedWithValidated(Configuration)",
              ctrl -> ctrl.shouldBeAnnotatedWithValidated(Configuration.defaultConfiguration())),
          Named.of("shouldBeAnnotatedWithValidated(DescribedPredicate)",
              ctrl -> ctrl.shouldBeAnnotatedWithValidated(
                  ClassCriteria.nameMatching(".+Controller"))),
          Named.of("shouldBeAnnotatedWithValidated(DescribedPredicate, Configuration)",
              ctrl -> ctrl.shouldBeAnnotatedWithValidated(
                  ClassCriteria.nameMatching(".+Controller"),
                  Configuration.defaultConfiguration())));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenControllerIsValidated(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(ValidatedUserController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldThrowWhenControllerIsNotValidated(Customizer<ControllersConfigurer> rule) {
      Taikai taikai = Taikai.builder()
          .classes(UnvalidatedApiController.class)
          .spring(spring -> spring.controllers(rule))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldNotThrowWhenControllerHasNoValidationAnnotations() {
      Taikai taikai = Taikai.builder()
          .classes(UnvalidatedUserController.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldBeAnnotatedWithValidated))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(classes = {UnvalidatedControllerWithValidationAnnotations.class,
        ControllerWithMinAndSizeAnnotations.class})
    void shouldThrowWhenControllerHasValidationAnnotationsButMissingValidatedAnnotation(
        Class<?> controller) {
      Taikai taikai = Taikai.builder()
          .classes(controller)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldBeAnnotatedWithValidated))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldNotThrowWhenSelectedControllersAreValidated() {
      Taikai taikai = Taikai.builder()
          .classes(ValidatedQueryApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithValidated(ClassCriteria.nameMatching(".*QueryApi"))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenSelectedControllersAreNotValidated() {
      Taikai taikai = Taikai.builder()
          .classes(UnvalidatedQueryApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithValidated(ClassCriteria.nameMatching(".*QueryApi"))))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldIgnoreControllersNotMatchingCriteria() {
      Taikai taikai = Taikai.builder()
          .classes(UnvalidatedQueryApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldBeAnnotatedWithValidated(ClassCriteria.inPackage("com.company.web.."))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class ShouldNotBeAnnotatedWithValidated {

    @Test
    void shouldThrowWhenControllerIsValidated() {
      Taikai taikai = Taikai.builder()
          .classes(ValidatedUserController.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotBeAnnotatedWithValidated))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldNotThrowWhenControllerHasNoValidationAnnotations() {
      Taikai taikai = Taikai.builder()
          .classes(UnvalidatedUserController.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotBeAnnotatedWithValidated))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenControllerHasValidationAnnotationsButMissingValidatedAnnotation() {
      Taikai taikai = Taikai.builder()
          .classes(UnvalidatedControllerWithValidationAnnotations.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotBeAnnotatedWithValidated))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenControllerHasMinAndSizeValidationAnnotationsButMissingValidated() {
      Taikai taikai = Taikai.builder()
          .classes(ControllerWithMinAndSizeAnnotations.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotBeAnnotatedWithValidated))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenSelectedControllersAreNotValidated() {
      Taikai taikai = Taikai.builder()
          .classes(UnvalidatedQueryApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldNotBeAnnotatedWithValidated(ClassCriteria.nameMatching(".*QueryApi"))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenSelectedControllersAreValidated() {
      Taikai taikai = Taikai.builder()
          .classes(ValidatedQueryApi.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .shouldNotBeAnnotatedWithValidated(
                  ClassCriteria.annotatedWith(RestController.class))))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }
  }

  @Nested
  class RequestBodiesShouldBeValidated {

    static Stream<Named<Customizer<ControllersConfigurer>>> rules() {
      return Stream.of(
          Named.of("requestBodiesShouldBeValidated()",
              ControllersConfigurer::requestBodiesShouldBeValidated),
          Named.of("requestBodiesShouldBeValidated(Configuration)",
              ctrl -> ctrl.requestBodiesShouldBeValidated(Configuration.defaultConfiguration())));
    }

    private static Taikai taikai(Class<?> controller, Customizer<ControllersConfigurer> rule) {
      return Taikai.builder()
          .classes(controller)
          .spring(spring -> spring.controllers(rule))
          .build();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldNotThrowWhenParametersAreValidated(Customizer<ControllersConfigurer> rule) {
      assertDoesNotThrow(taikai(ValidatedRequestController.class, rule)::check);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rules")
    void shouldThrowWhenRequestBodyIsNotValidated(Customizer<ControllersConfigurer> rule) {
      AssertionError failure = assertThrows(AssertionError.class,
          taikai(UnvalidatedRequestController.class, rule)::check);

      assertTrue(failure.getMessage().contains(
          ("Parameter 0 of method %s.body(%s) is annotated with @RequestBody but not with @Valid "
              + "or @Validated, so the constraints of %s are not validated").formatted(
              UnvalidatedRequestController.class.getName(),
              OrderRequest.class.getName(),
              OrderRequest.class.getName())));
    }

    @Test
    void shouldThrowForEachParameterThatIsNotValidated() {
      AssertionError failure = assertThrows(AssertionError.class,
          taikai(UnvalidatedRequestController.class,
              ControllersConfigurer::requestBodiesShouldBeValidated)::check);

      assertAll(Stream.of("body", "part", "modelAttribute", "classConstraint", "inheritedField",
              "interfaceGetter", "cascade", "cascadeGetter", "secondParameter")
          .map(method -> () -> assertTrue(failure.getMessage().contains(
              "%s.%s(".formatted(UnvalidatedRequestController.class.getName(), method)), method)));
    }

    @Test
    void shouldThrowWhenOnlyOverriddenMethodIsValidated() {
      AssertionError failure = assertThrows(AssertionError.class,
          taikai(InheritedValidationController.class,
              ControllersConfigurer::requestBodiesShouldBeValidated)::check);

      assertTrue(failure.getMessage().contains("%s.create(%s)".formatted(
          InheritedValidationController.class.getName(), OrderRequest.class.getName())));
    }

    @Test
    void shouldNotCheckParameterBoundByOverriddenMethodOnly() {
      assertDoesNotThrow(taikai(InheritedBindingController.class,
          ControllersConfigurer::requestBodiesShouldBeValidated)::check);
    }

    @Test
    void shouldNotCheckClassesThatAreNotControllers() {
      assertDoesNotThrow(taikai(OrderHandler.class,
          ControllersConfigurer::requestBodiesShouldBeValidated)::check);
    }
  }

  @Nested
  class ShouldNotDependOnOtherControllers {

    @Test
    void shouldNotThrowWhenControllerDoesNotDependOnOtherController() {
      Taikai taikai = Taikai.builder()
          .classes(ValidUserController.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotDependOnOtherControllers))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenControllerDependsOnOtherController() {
      Taikai taikai = Taikai.builder()
          .classes(ControllerDependingOnAnotherController.class, ValidUserController.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotDependOnOtherControllers))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }
  }

  @Nested
  class ShouldNotDependOnRepositories {

    @Test
    void shouldNotThrowWhenControllerDoesNotDependOnRepository() {
      Taikai taikai = Taikai.builder()
          .classes(ValidUserController.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotDependOnRepositories))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenControllerDependsOnService() {
      Taikai taikai = Taikai.builder()
          .classes(ControllerDependingOnService.class, OrderService.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotDependOnRepositories))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenClassIsNotControllerOrRestController() {
      Taikai taikai = Taikai.builder()
          .classes(HandlerDependingOnRepository.class, OrderRepository.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotDependOnRepositories))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(classes = {RestControllerDependingOnRepository.class,
        ControllerDependingOnRepository.class})
    void shouldThrowWhenControllerDependsOnRepository(Class<?> controller) {
      Taikai taikai = Taikai.builder()
          .classes(controller, OrderRepository.class)
          .spring(spring -> spring.controllers(
              ControllersConfigurer::shouldNotDependOnRepositories))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldThrowWhenControllerDependsOnRepositoryWithConfiguration() {
      Taikai taikai = Taikai.builder()
          .classes(RestControllerDependingOnRepository.class, OrderRepository.class)
          .spring(spring -> spring.controllers(
              ctrl -> ctrl.shouldNotDependOnRepositories(Configuration.defaultConfiguration())))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }
  }

  @Nested
  class MethodsShouldNotReturn {

    @ParameterizedTest
    @ValueSource(classes = {MvcController.class, RestApi.class, ComposedController.class})
    void shouldRejectForbiddenControllerReturns(Class<?> controller) {
      Taikai taikai = Taikai.builder()
          .classes(controller)
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldNotReturn(ClassCriteria.simpleNameMatching("InternalDTO"))))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldAllowSafeControllersAndIgnoreOtherClasses() {
      Taikai taikai = Taikai.builder()
          .classes(SafeController.class, NonController.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldNotReturn(ClassCriteria.simpleNameMatching("InternalDTO"))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldHonorConfigurationExclusions() {
      Taikai taikai = Taikai.builder()
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldNotReturn(ClassCriteria.simpleNameMatching("InternalDTO"),
                  Configuration.of(
                      new ClassFileImporter().importClasses(SafeController.class,
                          MvcController.class, RestApi.class, ComposedController.class),
                      List.of(MvcController.class.getName(), RestApi.class.getName(),
                          ComposedController.class.getName())))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class MethodsShouldNotAccept {

    @ParameterizedTest
    @ValueSource(classes = {AcceptingMvcController.class, AcceptingRestApi.class,
        AcceptingComposedController.class})
    void shouldRejectForbiddenControllerParameters(Class<?> controller) {
      Taikai taikai = Taikai.builder()
          .classes(controller)
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldNotAccept(ClassCriteria.simpleNameMatching("InternalDTO"))))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains("handle"));
    }

    @Test
    void shouldAllowSafeControllersConstructorsAndIgnoreOtherClasses() {
      Taikai taikai = Taikai.builder()
          .classes(MvcController.class, ConstructorInjectedController.class,
              AcceptingNonController.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldNotAccept(ClassCriteria.simpleNameMatching("InternalDTO"))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldHonorConfigurationExclusions() {
      Taikai taikai = Taikai.builder()
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldNotAccept(ClassCriteria.simpleNameMatching("InternalDTO"),
                  Configuration.of(
                      new ClassFileImporter().importClasses(SafeController.class,
                          AcceptingMvcController.class),
                      List.of(AcceptingMvcController.class.getName())))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class MethodsShouldReturn {

    @ParameterizedTest
    @ValueSource(classes = {MvcController.class, RestApi.class, ComposedController.class})
    void shouldRequireControllerReturnsEndingInDto(Class<?> controller) {
      Taikai taikai = Taikai.builder()
          .classes(controller, SafeReturnOutsideController.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldReturn(ClassCriteria.nameMatching(".*DTO"))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldRejectControllersWithoutRequiredReturnTypes() {
      Taikai taikai = Taikai.builder()
          .classes(SafeController.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldReturn(ClassCriteria.nameMatching(".*DTO"))))
          .build();

      assertThrows(AssertionError.class, taikai::check);
    }

    @Test
    void shouldHonorConfiguredClassesForRequiredReturns() {
      Taikai taikai = Taikai.builder()
          .classes(SafeController.class)
          .spring(spring -> spring.controllers(controllers -> controllers
              .methodsShouldReturn(ClassCriteria.nameMatching(".*DTO"), Configuration.of(
                  new ClassFileImporter().importClasses(
                      MvcController.class, RestApi.class, ComposedController.class)))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class Disable {

    @Test
    void shouldDisableControllersConfigurer() {
      Taikai taikai = Taikai.builder()
          .classes(MissingRestController.class)
          .spring(spring -> spring.controllers(ctrl -> {
            ctrl.shouldBeAnnotatedWithRestController();
            ctrl.disable();
          }))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @RestController
  static class UnvalidatedApiController {

    public String getUser(@RequestParam @NotNull String id) {
      return id;
    }
  }

  @RestController
  static class ValidUserController {

  }

  @Controller
  static class BasicController {

  }

  static class InvalidUserHandler {

  }

  @Controller
  static class MissingRestController {

  }

  @Controller
  public static class PublicController {

  }

  @Controller
  static class PackagePrivateController {

  }

  @RestController
  @Validated
  static class ValidatedUserController {

  }

  @RestController
  static class UnvalidatedUserController {

  }

  @RestController
  static class UnvalidatedControllerWithValidationAnnotations {

    public String getUser(@RequestParam @NotNull String id) {
      return id;
    }

    public String getByPath(@PathVariable @NotNull String userId) {
      return userId;
    }
  }

  static class UnannotatedController {

  }

  interface OrderController {

  }

  @RestController
  static class DefaultOrderController implements OrderController {

  }

  @RestController
  static class ControllerWithMinAndSizeAnnotations {

    public String getById(@PathVariable @Min(1) long id) {
      return String.valueOf(id);
    }

    public String getByName(@PathVariable @Size(min = 1) String name) {
      return name;
    }

    public String getByMaxId(@PathVariable @Max(100) long maxId) {
      return String.valueOf(maxId);
    }

    public String getByTitle(@RequestParam @NotBlank String title) {
      return title;
    }

    public String getByPattern(@RequestParam @Pattern(regexp = ".*") String pattern) {
      return pattern;
    }
  }

  @RestController
  static class ControllerDependingOnAnotherController {

    private final ValidUserController other;

    ControllerDependingOnAnotherController(ValidUserController other) {
      this.other = other;
    }
  }

  @Repository
  static class OrderRepository {

  }

  @Service
  static class OrderService {

  }

  @RestController
  static class RestControllerDependingOnRepository {

    private final OrderRepository orderRepository;

    RestControllerDependingOnRepository(OrderRepository orderRepository) {
      this.orderRepository = orderRepository;
    }
  }

  @Controller
  static class ControllerDependingOnRepository {

    private final OrderRepository orderRepository;

    ControllerDependingOnRepository(OrderRepository orderRepository) {
      this.orderRepository = orderRepository;
    }
  }

  @RestController
  static class ControllerDependingOnService {

    private final OrderService orderService;

    ControllerDependingOnService(OrderService orderService) {
      this.orderService = orderService;
    }
  }

  static class HandlerDependingOnRepository {

    private final OrderRepository orderRepository;

    HandlerDependingOnRepository(OrderRepository orderRepository) {
      this.orderRepository = orderRepository;
    }
  }

  @RestController
  static class ViolatingHandler {
    public String get() { return "test"; }
  }

  record OrderRequest(@NotBlank String name) {

  }

  record UnconstrainedRequest(String name) {

  }

  @Target(ElementType.TYPE)
  @Retention(RetentionPolicy.RUNTIME)
  @Constraint(validatedBy = {})
  @interface ConsistentOrder {

  }

  @ConsistentOrder
  record ClassConstrainedRequest(String name) {

  }

  static class BaseRequest {

    @NotBlank
    String name;
  }

  static class InheritedRequest extends BaseRequest {

  }

  interface NamedRequest {

    @NotBlank
    String getName();
  }

  static class InterfaceRequest implements NamedRequest {

    @Override
    public String getName() {
      return "";
    }
  }

  record CascadingRequest(@Valid UnconstrainedRequest item) {

  }

  static class CascadingGetterRequest {

    @Valid
    public UnconstrainedRequest getItem() {
      return new UnconstrainedRequest("");
    }
  }

  static class StaticConstraintRequest {

    @NotBlank
    static String DEFAULT_NAME = "";

    String name;

    @NotBlank
    static String defaultName() {
      return DEFAULT_NAME;
    }
  }

  @Retention(RetentionPolicy.RUNTIME)
  @interface ValidOrder {

  }

  @Validated
  @Retention(RetentionPolicy.RUNTIME)
  @interface CheckedOrder {

  }

  @RestController
  static class ValidatedRequestController {

    void valid(@RequestBody @Valid OrderRequest request) {
    }

    void validated(@RequestBody @Validated OrderRequest request) {
    }

    void nameStartingWithValid(@RequestBody @ValidOrder OrderRequest request) {
    }

    void annotatedWithValidated(@RequestBody @CheckedOrder OrderRequest request) {
    }

    void part(@RequestPart @Valid ClassConstrainedRequest request) {
    }

    void modelAttribute(@ModelAttribute @Valid InheritedRequest request) {
    }

    void unconstrained(@RequestBody UnconstrainedRequest request) {
    }

    void staticConstraint(@RequestBody StaticConstraintRequest request) {
    }

    void typeArgument(@RequestBody List<OrderRequest> requests) {
    }

    void text(@RequestBody String text) {
    }
  }

  @RestController
  static class UnvalidatedRequestController {

    void body(@RequestBody OrderRequest request) {
    }

    void part(@RequestPart OrderRequest request) {
    }

    void modelAttribute(@ModelAttribute OrderRequest request) {
    }

    void classConstraint(@RequestBody ClassConstrainedRequest request) {
    }

    void inheritedField(@RequestBody InheritedRequest request) {
    }

    void interfaceGetter(@RequestBody InterfaceRequest request) {
    }

    void cascade(@RequestBody CascadingRequest request) {
    }

    void cascadeGetter(@RequestBody CascadingGetterRequest request) {
    }

    void secondParameter(@RequestParam String id, @RequestBody OrderRequest request) {
    }
  }

  interface ValidatingOrderApi {

    void create(@Valid OrderRequest request);
  }

  @RestController
  static class InheritedValidationController implements ValidatingOrderApi {

    @Override
    public void create(@RequestBody OrderRequest request) {
    }
  }

  interface BindingOrderApi {

    void create(@RequestBody OrderRequest request);
  }

  @RestController
  static class InheritedBindingController implements BindingOrderApi {

    @Override
    public void create(OrderRequest request) {
    }
  }

  static class OrderHandler {

    void create(@RequestBody OrderRequest request) {
    }
  }

  @RestController
  static class OrderApi {
  }

  @Controller
  static class PageApi {
  }

  static class PlainApi {
  }

  interface ApiContract {
  }

  @RestController
  @Validated
  static class ValidatedQueryApi {

    public String find(@RequestParam @NotNull String id) {
      return id;
    }
  }

  @RestController
  static class UnvalidatedQueryApi {

    public String find(@RequestParam @NotNull String id) {
      return id;
    }
  }

  static class SafeReturnOutsideController {
    String result() {
      return "safe";
    }
  }

  static class InternalDTO {
  }

  @Controller
  static class MvcController {
    InternalDTO result() {
      return null;
    }
  }

  @RestController
  static class RestApi {
    ResponseEntity<List<InternalDTO>> result() {
      return null;
    }
  }

  @RestController
  @Retention(RetentionPolicy.RUNTIME)
  @interface ApiController {
  }

  @ApiController
  static class ComposedController {
    InternalDTO[] result() {
      return null;
    }
  }

  @RestController
  static class SafeController {
    List<String> result() {
      return null;
    }
  }

  static class NonController {
    InternalDTO result() {
      return null;
    }
  }

  @Controller
  static class AcceptingMvcController {
    void handle(InternalDTO request) {
      // This fixture verifies that a forbidden parameter type is reported.
    }
  }

  @RestController
  static class AcceptingRestApi {
    void handle(String name, List<InternalDTO> requests) {
      // This fixture verifies that forbidden generic arguments are reported.
    }
  }

  @ApiController
  static class AcceptingComposedController {
    void handle(InternalDTO[] requests) {
      // This fixture verifies that forbidden array components are reported.
    }
  }

  @RestController
  static class ConstructorInjectedController {
    private final InternalDTO dependency;

    ConstructorInjectedController(InternalDTO dependency) {
      this.dependency = dependency;
    }

    String result() {
      return dependency.toString();
    }
  }

  static class AcceptingNonController {
    void handle(InternalDTO request) {
      // This fixture verifies that classes other than controllers are ignored.
    }
  }
}
