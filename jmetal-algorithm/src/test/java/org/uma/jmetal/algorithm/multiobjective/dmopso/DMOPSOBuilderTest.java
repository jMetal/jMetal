package org.uma.jmetal.algorithm.multiobjective.dmopso;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.problem.Problem;
import org.uma.jmetal.problem.multiobjective.zdt.ZDT1;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.evaluator.impl.SequentialSolutionListEvaluator;

@DisplayName("Unit tests for class DMOPSOBuilder")
class DMOPSOBuilderTest {

  /** An evaluator that counts the solutions that it evaluates */
  private static class CountingEvaluator extends SequentialSolutionListEvaluator<DoubleSolution> {
    private int evaluations = 0;

    @Override
    public List<DoubleSolution> evaluate(
        List<DoubleSolution> solutions, Problem<DoubleSolution> problem) {
      evaluations += solutions.size();
      return super.evaluate(solutions, problem);
    }
  }

  @Nested
  @DisplayName("When setting the solution list evaluator")
  class WhenSettingTheSolutionListEvaluator {

    @Test
    @DisplayName("given an evaluator, when run, then it evaluates the swarm in every iteration")
    void givenAnEvaluator_whenRun_thenItEvaluatesTheSwarmInEveryIteration() {
      // Arrange
      var evaluator = new CountingEvaluator();
      int swarmSize = 20;
      int iterations = 5;
      DMOPSO algorithm =
          new DMOPSOBuilder(new ZDT1())
              .setSwarmSize(swarmSize)
              .setMaxIterations(iterations)
              .setSolutionListEvaluator(evaluator)
              .build();

      // Act
      algorithm.run();

      // Assert
      assertThat(evaluator.evaluations).isEqualTo(swarmSize * iterations);
    }
  }
}
