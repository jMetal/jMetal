package org.uma.jmetal.component.algorithm.multiobjective;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.component.catalogue.common.termination.impl.TerminationByEvaluations;
import org.uma.jmetal.operator.crossover.impl.SBXCrossover;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.multiobjective.dtlz.DTLZ2;

@DisplayName("Unit tests for class PREABuilder")
class PREABuilderTest {

  @Nested
  @DisplayName("When building the algorithm with its default configuration")
  class WhenBuildingWithDefaultConfiguration {
    @Test
    @DisplayName("given a three-objective problem, when running it, then the population keeps its size")
    void givenThreeObjectiveProblem_whenRunning_thenPopulationKeepsItsSize() {
      // Arrange
      var problem = new DTLZ2(12, 3);
      var algorithm =
          new PREABuilder<>(
                  problem,
                  40,
                  new SBXCrossover(1.0, 20.0),
                  new PolynomialMutation(1.0 / problem.numberOfVariables(), 20.0))
              .setTermination(new TerminationByEvaluations(2000))
              .build();

      // Act
      algorithm.run();

      // Assert
      assertThat(algorithm.name()).isEqualTo("PREA");
      assertThat(algorithm.result()).hasSize(40);
      assertThat(algorithm.numberOfEvaluations()).isGreaterThanOrEqualTo(2000);
    }
  }

  @Nested
  @DisplayName("When the arguments are invalid")
  class WhenArgumentsAreInvalid {
    @Test
    @DisplayName("given a partner probability above 1, when setting it, then it fails")
    void givenPartnerProbabilityAboveOne_whenSettingIt_thenItFails() {
      var problem = new DTLZ2(12, 3);
      var builder =
          new PREABuilder<>(
              problem, 40, new SBXCrossover(1.0, 20.0), new PolynomialMutation(0.1, 20.0));

      assertThatThrownBy(() -> builder.setPartnerProbability(1.2))
          .isInstanceOf(RuntimeException.class);
    }
  }
}
