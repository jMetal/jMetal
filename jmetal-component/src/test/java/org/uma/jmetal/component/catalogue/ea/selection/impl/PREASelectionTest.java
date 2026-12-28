package org.uma.jmetal.component.catalogue.ea.selection.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.component.catalogue.ea.replacement.impl.PREAReplacement;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Unit tests for class PREASelection")
class PREASelectionTest {
  private PREAReplacement<DoubleSolution> replacement;
  private List<DoubleSolution> population;

  @BeforeEach
  void setUp() {
    replacement = new PREAReplacement<>();
    population =
        List.of(
            solutionWithObjectives(1, 4),
            solutionWithObjectives(2, 2),
            solutionWithObjectives(4, 1));
  }

  @Nested
  @DisplayName("When the partner probability is 1")
  class WhenPartnerProbabilityIsOne {
    @Test
    @DisplayName("given a population, when selecting, then each solution is paired with its neighbor")
    void givenPopulation_whenSelecting_thenEachSolutionIsPairedWithItsNeighbor() {
      // Arrange
      var selection = new PREASelection<>(replacement, 1.0, () -> 0.5, (low, up) -> 0);
      var neighbors = replacement.matingNeighbors(population);

      // Act
      var matingPool = selection.select(population);

      // Assert
      assertThat(matingPool).hasSize(2 * population.size());
      for (int i = 0; i < population.size(); i++) {
        assertThat(matingPool.get(2 * i)).isSameAs(population.get(i));
        assertThat(matingPool.get(2 * i + 1)).isSameAs(population.get(neighbors[i]));
      }
    }
  }

  @Nested
  @DisplayName("When the partner probability is 0")
  class WhenPartnerProbabilityIsZero {
    @Test
    @DisplayName("given a population, when selecting, then partners come from the index generator")
    void givenPopulation_whenSelecting_thenPartnersComeFromTheIndexGenerator() {
      // Arrange
      var selection = new PREASelection<>(replacement, 0.0, () -> 0.5, (low, up) -> up);

      // Act
      var matingPool = selection.select(population);

      // Assert
      for (int i = 0; i < population.size(); i++) {
        assertThat(matingPool.get(2 * i + 1)).isSameAs(population.get(population.size() - 1));
      }
    }
  }

  @Nested
  @DisplayName("When the arguments are invalid")
  class WhenArgumentsAreInvalid {
    @Test
    @DisplayName("given a probability above 1, when creating the selection, then it fails")
    void givenProbabilityAboveOne_whenCreatingSelection_thenItFails() {
      assertThatThrownBy(() -> new PREASelection<>(replacement, 1.5)).isInstanceOf(RuntimeException.class);
    }
  }

  private DoubleSolution solutionWithObjectives(double... objectives) {
    var solution = mock(DoubleSolution.class);
    when(solution.objectives()).thenReturn(objectives);
    return solution;
  }
}
