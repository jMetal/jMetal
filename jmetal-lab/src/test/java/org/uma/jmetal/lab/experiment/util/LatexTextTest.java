package org.uma.jmetal.lab.experiment.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

@DisplayName("Unit tests for class LatexText")
class LatexTextTest {

  @Nested
  @DisplayName("When escaping a text")
  class WhenEscapingAText {

    @Test
    @DisplayName("given a text without special characters, then it does not change")
    void givenATextWithoutSpecialCharacters_whenEscaping_thenItDoesNotChange() {
      assertEquals("NSGA-II (IGD+) búsqueda", LatexText.escape("NSGA-II (IGD+) búsqueda"));
    }

    @Test
    @DisplayName("given the special characters, then all of them are escaped")
    void givenTheSpecialCharacters_whenEscaping_thenAllOfThemAreEscaped() {
      assertEquals("\\_\\%\\&\\#\\$\\{\\}", LatexText.escape("_%&#${}"));
      assertEquals(
          "\\textbackslash{}\\textasciitilde{}\\textasciicircum{}", LatexText.escape("\\~^"));
    }
  }
}
