package com.enofex.taikai.jpa;

import static com.enofex.taikai.core.TaikaiRule.Configuration.defaultConfiguration;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.enofex.taikai.Taikai;
import com.enofex.taikai.configures.ConfigurerContext;
import com.enofex.taikai.configures.Configurers;
import com.enofex.taikai.core.ClassCriteria;
import com.enofex.taikai.core.TaikaiRule.Configuration;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumeratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import jakarta.persistence.Version;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EntitiesConfigurerTest {

  @Test
  void shouldReturnSameConfigurerFromEveryMethod() {
    EntitiesConfigurer configurer =
        new EntitiesConfigurer(new ConfigurerContext(null, new Configurers()));
    DescribedPredicate<JavaClass> uuid = ClassCriteria.type(UUID.class);

    assertAll(
        () -> assertSame(configurer, configurer.shouldBePackagePrivate()),
        () -> assertSame(configurer, configurer.shouldBePackagePrivate(defaultConfiguration())),
        () -> assertSame(configurer, configurer.idsShouldNotBeOfType(uuid)),
        () -> assertSame(configurer,
            configurer.idsShouldNotBeOfType(uuid, defaultConfiguration())),
        () -> assertSame(configurer, configurer.shouldHaveFieldAnnotatedWithVersion()),
        () -> assertSame(configurer,
            configurer.shouldHaveFieldAnnotatedWithVersion(defaultConfiguration())),
        () -> assertSame(configurer, configurer.fieldsShouldNotBeOfType(uuid)),
        () -> assertSame(configurer,
            configurer.fieldsShouldNotBeOfType(uuid, defaultConfiguration())),
        () -> assertSame(configurer, configurer.enumsShouldBeMappedAsString()),
        () -> assertSame(configurer,
            configurer.enumsShouldBeMappedAsString(defaultConfiguration())),
        () -> assertSame(configurer, configurer.namesShouldMatch(".+Entity")),
        () -> assertSame(configurer,
            configurer.namesShouldMatch(".+Entity", defaultConfiguration())),
        () -> assertSame(configurer, configurer.disable()));
  }

  @Nested
  class ShouldBePackagePrivate {

    @Test
    void shouldNotThrowWhenEntityIsPackagePrivate() {
      Taikai taikai = Taikai.builder()
          .classes(PackagePrivateEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::shouldBePackagePrivate))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenEntityIsPublic() {
      Taikai taikai = Taikai.builder()
          .classes(PublicEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::shouldBePackagePrivate))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(PublicEntity.class.getName()));
    }

    @Test
    void shouldIgnoreClassesThatAreNotEntities() {
      Taikai taikai = Taikai.builder()
          .classes(PublicNonEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::shouldBePackagePrivate))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class IdsShouldNotBeOfType {

    @Test
    void shouldNotThrowWhenIdHasAllowedTypeAndOtherFieldsHaveForbiddenType() {
      Taikai taikai = Taikai.builder()
          .classes(LongIdEntity.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .idsShouldNotBeOfType(ClassCriteria.type(UUID.class))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenIdHasForbiddenType() {
      Taikai taikai = Taikai.builder()
          .classes(UuidIdEntity.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .idsShouldNotBeOfType(ClassCriteria.type(UUID.class))))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(UuidIdEntity.class.getName() + ".id"));
      assertTrue(failure.getMessage().contains(UUID.class.getName()));
    }

    @Test
    void shouldThrowWhenIdInheritedFromMappedSuperclassHasForbiddenType() {
      Taikai taikai = Taikai.builder()
          .classes(UuidBaseEntity.class, InheritingUuidEntity.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .idsShouldNotBeOfType(ClassCriteria.type(UUID.class))))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(UuidBaseEntity.class.getName() + ".id"));
    }

    @Test
    void shouldThrowWhenEmbeddedIdHasForbiddenType() {
      Taikai taikai = Taikai.builder()
          .classes(EmbeddedIdEntity.class, OrderLineId.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .idsShouldNotBeOfType(ClassCriteria.type(OrderLineId.class))))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(EmbeddedIdEntity.class.getName() + ".id"));
    }

    @Test
    void shouldIgnoreIdsInClassesThatAreNotEntities() {
      Taikai taikai = Taikai.builder()
          .classes(UuidIdHolder.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .idsShouldNotBeOfType(ClassCriteria.type(UUID.class))))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldHonorConfigurationExclusions() {
      Taikai taikai = Taikai.builder()
          .jpa(jpa -> jpa.entities(entities -> entities
              .idsShouldNotBeOfType(ClassCriteria.type(UUID.class),
                  Configuration.of(
                      new ClassFileImporter().importClasses(LongIdEntity.class,
                          UuidIdEntity.class, UuidBaseEntity.class, InheritingUuidEntity.class),
                      List.of(UuidIdEntity.class.getName(), UuidBaseEntity.class.getName())))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class ShouldHaveFieldAnnotatedWithVersion {

    @Test
    void shouldNotThrowWhenEntityDeclaresVersionField() {
      Taikai taikai = Taikai.builder()
          .classes(VersionedEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::shouldHaveFieldAnnotatedWithVersion))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldNotThrowWhenVersionFieldIsInheritedFromMappedSuperclass() {
      Taikai taikai = Taikai.builder()
          .classes(InheritingVersionedEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::shouldHaveFieldAnnotatedWithVersion))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenEntityHasNoVersionField() {
      Taikai taikai = Taikai.builder()
          .classes(LongIdEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::shouldHaveFieldAnnotatedWithVersion))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(LongIdEntity.class.getName()));
      assertTrue(failure.getMessage().contains(Version.class.getName()));
    }

    @Test
    void shouldIgnoreClassesThatAreNotEntities() {
      Taikai taikai = Taikai.builder()
          .classes(PublicNonEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::shouldHaveFieldAnnotatedWithVersion))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class FieldsShouldNotBeOfType {

    @Test
    void shouldNotThrowWhenEntityUsesAllowedTypes() {
      Taikai taikai = Taikai.builder()
          .classes(ModernDateEntity.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .fieldsShouldNotBeOfType(legacyDateTypes())))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowForEachFieldWithForbiddenType() {
      Taikai taikai = Taikai.builder()
          .classes(LegacyDateEntity.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .fieldsShouldNotBeOfType(legacyDateTypes())))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains("createdAt"));
      assertTrue(failure.getMessage().contains("updatedAt"));
      assertTrue(failure.getMessage().contains("history"));
      assertFalse(failure.getMessage().contains("deletedAt"));
    }

    @Test
    void shouldThrowWhenMappedSuperclassFieldHasForbiddenType() {
      Taikai taikai = Taikai.builder()
          .classes(LegacyDateBase.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .fieldsShouldNotBeOfType(legacyDateTypes())))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(LegacyDateBase.class.getName() + ".createdAt"));
    }

    @Test
    void shouldIgnoreClassesThatAreNotEntities() {
      Taikai taikai = Taikai.builder()
          .classes(LegacyDateHolder.class)
          .jpa(jpa -> jpa.entities(entities -> entities
              .fieldsShouldNotBeOfType(legacyDateTypes())))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldHonorConfigurationExclusions() {
      Taikai taikai = Taikai.builder()
          .jpa(jpa -> jpa.entities(entities -> entities
              .fieldsShouldNotBeOfType(legacyDateTypes(),
                  Configuration.of(
                      new ClassFileImporter().importClasses(ModernDateEntity.class,
                          LegacyDateEntity.class, LegacyDateBase.class),
                      List.of(LegacyDateEntity.class.getName(),
                          LegacyDateBase.class.getName())))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class EnumsShouldBeMappedAsString {

    @Test
    void shouldNotThrowWhenEnumIsMappedAsString() {
      Taikai taikai = Taikai.builder()
          .classes(StringEnumEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::enumsShouldBeMappedAsString))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowForEachEnumMappedAsOrdinal() {
      Taikai taikai = Taikai.builder()
          .classes(OrdinalEnumEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::enumsShouldBeMappedAsString))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(OrdinalEnumEntity.class.getName() + ".implicit"));
      assertTrue(failure.getMessage().contains(OrdinalEnumEntity.class.getName() + ".defaulted"));
      assertTrue(failure.getMessage().contains(OrdinalEnumEntity.class.getName() + ".ordinal"));
      assertFalse(failure.getMessage().contains(OrdinalEnumEntity.class.getName() + ".string"));
    }

    @Test
    void shouldThrowWhenMappedSuperclassEnumIsMappedAsOrdinal() {
      Taikai taikai = Taikai.builder()
          .classes(OrdinalEnumBase.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::enumsShouldBeMappedAsString))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(OrdinalEnumBase.class.getName() + ".status"));
    }

    @Test
    void shouldNotThrowWhenEmbeddableEnumIsMappedAsString() {
      Taikai taikai = Taikai.builder()
          .classes(StringEnumEmbeddable.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::enumsShouldBeMappedAsString))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenEmbeddableEnumIsMappedAsOrdinal() {
      Taikai taikai = Taikai.builder()
          .classes(OrdinalEnumEmbeddable.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::enumsShouldBeMappedAsString))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(OrdinalEnumEmbeddable.class.getName() + ".status"));
    }

    @Test
    void shouldIgnoreEnumsThatAreNotMappedByOrdinal() {
      Taikai taikai = Taikai.builder()
          .classes(UnmappedEnumEntity.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::enumsShouldBeMappedAsString))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldIgnoreClassesThatAreNotEntities() {
      Taikai taikai = Taikai.builder()
          .classes(StatusHolder.class)
          .jpa(jpa -> jpa.entities(EntitiesConfigurer::enumsShouldBeMappedAsString))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldHonorConfigurationExclusions() {
      Taikai taikai = Taikai.builder()
          .jpa(jpa -> jpa.entities(entities -> entities
              .enumsShouldBeMappedAsString(
                  Configuration.of(
                      new ClassFileImporter().importClasses(StringEnumEntity.class,
                          OrdinalEnumEntity.class),
                      List.of(OrdinalEnumEntity.class.getName())))))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  @Nested
  class NamesShouldMatch {

    @Test
    void shouldNotThrowWhenEntityNameMatchesRegex() {
      Taikai taikai = Taikai.builder()
          .classes(PackagePrivateEntity.class)
          .jpa(jpa -> jpa.entities(entities -> entities.namesShouldMatch(".+Entity")))
          .build();

      assertDoesNotThrow(taikai::check);
    }

    @Test
    void shouldThrowWhenEntityNameDoesNotMatchRegex() {
      Taikai taikai = Taikai.builder()
          .classes(Customer.class)
          .jpa(jpa -> jpa.entities(entities -> entities.namesShouldMatch(".+Entity")))
          .build();

      AssertionError failure = assertThrows(AssertionError.class, taikai::check);
      assertTrue(failure.getMessage().contains(Customer.class.getName()));
    }
  }

  @Nested
  class Disable {

    @Test
    void shouldDisableEntitiesConfigurer() {
      Taikai taikai = Taikai.builder()
          .classes(PublicEntity.class)
          .jpa(jpa -> jpa.entities(entities -> {
            entities.shouldBePackagePrivate();
            entities.disable();
          }))
          .build();

      assertDoesNotThrow(taikai::check);
    }
  }

  private static DescribedPredicate<JavaClass> legacyDateTypes() {
    return ClassCriteria.type(Date.class).or(ClassCriteria.assignableTo(Date.class));
  }

  @Entity
  static class PackagePrivateEntity {
    @Id
    private Long id;
  }

  @Entity
  public static class PublicEntity {
    @Id
    private Long id;
  }

  public static class PublicNonEntity {
    private Date createdAt;
  }

  @Entity
  static class LongIdEntity {
    @Id
    private Long id;

    private UUID externalId;
  }

  @Entity
  static class UuidIdEntity {
    @Id
    private UUID id;
  }

  static class UuidIdHolder {
    @Id
    private UUID id;
  }

  @Embeddable
  static class OrderLineId {
    private Long orderId;
    private Integer line;
  }

  @Entity
  static class EmbeddedIdEntity {
    @EmbeddedId
    private OrderLineId id;
  }

  @MappedSuperclass
  abstract static class UuidBaseEntity {
    @Id
    private UUID id;
  }

  @Entity
  static class InheritingUuidEntity extends UuidBaseEntity {
    private String name;
  }

  @Entity
  static class VersionedEntity {
    @Id
    private Long id;

    @Version
    private Long version;
  }

  @MappedSuperclass
  abstract static class VersionedBase {
    @Version
    private Long version;
  }

  @Entity
  static class InheritingVersionedEntity extends VersionedBase {
    @Id
    private Long id;
  }

  @Entity
  static class LegacyDateEntity {
    @Id
    private Long id;

    private Date createdAt;
    private Timestamp updatedAt;
    private List<Date> history;
    private Instant deletedAt;
  }

  @MappedSuperclass
  abstract static class LegacyDateBase {
    private Date createdAt;
  }

  static class LegacyDateHolder {
    private Date createdAt;
  }

  @Entity
  static class ModernDateEntity {
    @Id
    private Long id;

    private Instant createdAt;
    private List<Instant> history;
  }

  @Entity
  static class Customer {
    @Id
    private Long id;
  }

  enum Status {
    ACTIVE, INACTIVE
  }

  enum Rating {
    GOOD(1), BAD(2);

    @EnumeratedValue
    private final int code;

    Rating(int code) {
      this.code = code;
    }
  }

  static class StatusConverter implements AttributeConverter<Status, String> {

    @Override
    public String convertToDatabaseColumn(Status status) {
      return status.name();
    }

    @Override
    public Status convertToEntityAttribute(String value) {
      return Status.valueOf(value);
    }
  }

  @Entity
  static class StringEnumEntity {
    @Id
    private Long id;

    @Enumerated(EnumType.STRING)
    private Status status;
  }

  @Entity
  static class OrdinalEnumEntity {
    @Id
    private Long id;

    private Status implicit;

    @Enumerated
    private Status defaulted;

    @Enumerated(EnumType.ORDINAL)
    private Status ordinal;

    @Enumerated(EnumType.STRING)
    private Status string;
  }

  @MappedSuperclass
  abstract static class OrdinalEnumBase {
    private Status status;
  }

  @Embeddable
  static class StringEnumEmbeddable {
    @Enumerated(EnumType.STRING)
    private Status status;
  }

  @Embeddable
  static class OrdinalEnumEmbeddable {
    private Status status;
  }

  @Entity
  static class UnmappedEnumEntity {
    private static final Status DEFAULT_STATUS = Status.ACTIVE;

    @Id
    private Long id;

    private transient Status cached;

    @Transient
    private Status computed;

    @Convert(converter = StatusConverter.class)
    private Status converted;

    private Rating rating;
  }

  static class StatusHolder {
    private Status status;
  }
}
