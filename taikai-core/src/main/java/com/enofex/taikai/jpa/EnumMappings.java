package com.enofex.taikai.jpa;

import static com.enofex.taikai.internal.JakartaAnnotations.ANNOTATION_CONVERT;
import static com.enofex.taikai.internal.JakartaAnnotations.ANNOTATION_ENUMERATED;
import static com.enofex.taikai.internal.JakartaAnnotations.ANNOTATION_ENUMERATED_VALUE;
import static com.enofex.taikai.internal.JakartaAnnotations.ANNOTATION_TRANSIENT;
import static com.enofex.taikai.internal.Modifiers.isStatic;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaEnumConstant;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

final class EnumMappings {

  private static final String STRING = "STRING";

  private EnumMappings() {
  }

  static DescribedPredicate<JavaField> persistentEnumFields() {
    return new DescribedPredicate<>("persistent fields of enum types") {
      @Override
      public boolean test(JavaField javaField) {
        return javaField.getRawType().isEnum()
            && !isStatic(javaField)
            && !javaField.getModifiers().contains(JavaModifier.TRANSIENT)
            && !javaField.isAnnotatedWith(ANNOTATION_TRANSIENT)
            && !javaField.isAnnotatedWith(ANNOTATION_CONVERT)
            && javaField.getRawType().getFields().stream()
                .noneMatch(field -> field.isAnnotatedWith(ANNOTATION_ENUMERATED_VALUE));
      }
    };
  }

  static ArchCondition<JavaField> beMappedAsString() {
    return new ArchCondition<>("be annotated with @Enumerated(EnumType.STRING)") {
      @Override
      public void check(JavaField javaField, ConditionEvents events) {
        boolean mappedAsString = javaField.tryGetAnnotationOfType(ANNOTATION_ENUMERATED)
            .flatMap(enumerated -> enumerated.get("value"))
            .filter(JavaEnumConstant.class::isInstance)
            .map(value -> STRING.equals(((JavaEnumConstant) value).name()))
            .orElse(false);

        if (!mappedAsString) {
          events.add(SimpleConditionEvent.violated(javaField,
              "Field %s of enum type %s is not annotated with @Enumerated(EnumType.STRING) %s"
                  .formatted(javaField.getFullName(), javaField.getRawType().getName(),
                      javaField.getSourceCodeLocation())));
        }
      }
    };
  }
}
