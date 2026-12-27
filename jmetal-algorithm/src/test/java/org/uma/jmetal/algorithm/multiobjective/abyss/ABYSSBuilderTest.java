package org.uma.jmetal.algorithm.multiobjective.abyss;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.operator.localsearch.LocalSearchOperator;
import org.uma.jmetal.operator.localsearch.impl.BasicLocalSearch;
import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.doubleproblem.DoubleProblem;
import org.uma.jmetal.problem.multiobjective.zdt.ZDT1;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.archive.impl.CrowdingDistanceArchive;
import org.uma.jmetal.util.comparator.dominanceComparator.impl.DefaultDominanceComparator;

@DisplayName("Unit tests for class ABYSSBuilder")
class ABYSSBuilderTest {

  /** A mutation that counts the solutions that it mutates */
  private static class CountingMutation implements MutationOperator<DoubleSolution> {
    private final PolynomialMutation mutation = new PolynomialMutation(0.1, 20.0);
    private int executions = 0;

    @Override
    public DoubleSolution execute(DoubleSolution solution) {
      executions++;
      return mutation.execute(solution);
    }

    @Override
    public double mutationProbability() {
      return mutation.mutationProbability();
    }
  }

  private DoubleProblem problem;
  private ABYSSBuilder builder;
  private CountingMutation mutation;

  @BeforeEach
  void setUp() {
    problem = new ZDT1();
    builder = new ABYSSBuilder(problem, new CrowdingDistanceArchive<>(100)).setMaxEvaluations(200);
    mutation = new CountingMutation();
  }

  @Nested
  @DisplayName("When setting the mutation operator")
  class WhenSettingTheMutationOperator {

    @Test
    @DisplayName("given the default improvement operator, when run, then it uses the mutation")
    void givenTheDefaultImprovementOperator_whenRun_thenItUsesTheMutation() {
      // Act
      builder.setMutationOperator(mutation).build().run();

      // Assert
      assertThat(mutation.executions).isPositive();
    }

    @Test
    @DisplayName("given another improvement operator, when the mutation is set, then it is kept")
    void givenAnotherImprovementOperator_whenTheMutationIsSet_thenItIsKept() {
      // Arrange
      LocalSearchOperator<DoubleSolution> improvement =
          new BasicLocalSearch<>(
              2, new PolynomialMutation(0.1, 20.0), new DefaultDominanceComparator<>(), problem);

      // Act
      builder.setImprovementOperator(improvement).setMutationOperator(mutation);

      // Assert
      assertThat(builder.getImprovementOperator()).isSameAs(improvement);
    }
  }
}
