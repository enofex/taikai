package com.enofex.taikai.checks;

import com.enofex.taikai.checks.spi.CheckContext;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

final class ProjectFiles {

  private ProjectFiles() {
  }

  /**
   * Returns the given files that are missing or empty in each of the configured directories,
   * relative to the project directory, or in the project directory if none are configured.
   */
  static List<String> missingOrEmpty(CheckContext context, Optional<List<String>> directories,
      Collection<String> files) {
    return directories
        .map(configured -> configured.stream()
            .map(directory -> context.projectDirectory().resolve(directory).normalize())
            .toList())
        .orElse(List.of(context.projectDirectory()))
        .stream()
        .flatMap(directory -> missingOrEmpty(directory, files).stream())
        .toList();
  }

  static List<String> missingOrEmpty(Path projectDirectory, Collection<String> files) {
    List<String> violations = new ArrayList<>();

    for (String file : files) {
      Path path = projectDirectory.resolve(file).normalize();

      if (!Files.isRegularFile(path)) {
        violations.add(missing(projectDirectory, file));
      } else if (isBlank(path)) {
        violations.add("%s is empty".formatted(path));
      }
    }

    return violations;
  }

  static String missing(Path projectDirectory, String file) {
    Path path = projectDirectory.resolve(file).normalize();

    // a file outside of the project directory, such as ../README.md, is named by its path
    return path.startsWith(projectDirectory.normalize())
        ? "%s is missing in %s".formatted(file, projectDirectory)
        : "%s is missing".formatted(path);
  }

  private static boolean isBlank(Path file) {
    try {
      String text = Files.readString(file, StandardCharsets.UTF_8);
      if (text.startsWith(FileContentCheck.BYTE_ORDER_MARK)) {
        text = text.substring(1);
      }
      return text.isBlank();
    } catch (CharacterCodingException e) {
      // not UTF-8 text, such as the Gradle Wrapper JAR, so the file has content
      return false;
    } catch (IOException e) {
      throw new UncheckedIOException("Could not read " + file, e);
    }
  }
}
