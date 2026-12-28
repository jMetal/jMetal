package org.uma.jmetal.algorithm.multiobjective.spea2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.uma.jmetal.operator.crossover.impl.SBXCrossover;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.multiobjective.zdt.ZDT1;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.errorchecking.JMetalException;

@DisplayName("Unit tests for class SPEA2Builder")
class SPEA2BuilderTest {
  private ZDT1 problem;
  private SPEA2Builder<DoubleSolution> builder;

  @BeforeEach
  void setUp() {
    problem = new ZDT1();
    builder =
        new SPEA2Builder<>(
            problem, new SBXCrossover(0.9, 20.0), new PolynomialMutation(0.1, 20.0));
  }

  private DoubleSolution solution(double firstObjective, double secondObjective) {
    DoubleSolution solution = problem.createSolution();
    solution.objectives()[0] = firstObjective;
    solution.objectives()[1] = secondObjective;
    return solution;
  }

  @Nested
  @DisplayName("When k is set")
  class WhenKIsSet {
    @ParameterizedTest(name = "k = {0}")
    @CsvSource({"1, 1", "2, 3"})
    @DisplayName("given a value of k, when selecting, then the density uses the k-th neighbor")
    void givenK_whenSelecting_thenTheDensityUsesTheKthNeighbor(int k, int steps) {
      // Arrange
      SPEA2<DoubleSolution> algorithm = builder.setPopulationSize(3).setK(k).build();
      DoubleSolution first = solution(0.0, 10.0);

      // Act
      algorithm.selection(List.of(first, solution(1.0, 9.0), solution(3.0, 7.0)));

      // Assert
      assertThat(algorithm.densityEstimator.value(first))
          .isCloseTo(1.0 / (steps * Math.sqrt(2.0) + 2.0), within(1e-12));
    }
  }

  @Nested
  @DisplayName("When k is not valid")
  class WhenKIsNotValid {
    @ParameterizedTest(name = "k = {0}")
    @ValueSource(ints = {0, -1})
    @DisplayName("given a non positive k, when setting it, then an exception is thrown")
    void givenNonPositiveK_whenSettingIt_thenAnExceptionIsThrown(int k) {
      assertThatThrownBy(() -> builder.setK(k)).isInstanceOf(JMetalException.class);
    }

    @Test
    @DisplayName("given k equal to the population size, when building, then an exception is thrown")
    void givenKEqualToThePopulationSize_whenBuilding_thenAnExceptionIsThrown() {
      // Arrange
      builder.setK(10).setPopulationSize(10);

      // Act and assert
      assertThatThrownBy(() -> builder.build()).isInstanceOf(JMetalException.class);
    }
  }
}
