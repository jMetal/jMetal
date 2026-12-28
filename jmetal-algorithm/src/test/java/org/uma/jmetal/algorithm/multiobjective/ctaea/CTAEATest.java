package org.uma.jmetal.algorithm.multiobjective.ctaea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.algorithm.multiobjective.ctaea.util.MatingProportions;
import org.uma.jmetal.operator.crossover.CrossoverOperator;
import org.uma.jmetal.operator.crossover.impl.SBXCrossover;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.doubleproblem.impl.AbstractDoubleProblem;
import org.uma.jmetal.problem.multiobjective.Srinivas;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

@DisplayName("Unit tests for class CTAEA")
class CTAEATest {
  private static final int POPULATION_SIZE = 10;

  private Srinivas problem;
  private CTAEABuilder<DoubleSolution> builder;

  /**
   * A problem where the feasible solutions, those with x_1 <= 0.5, are dominated by all the
   * infeasible ones.
   */
  @SuppressWarnings("serial")
  private static class DominatedFeasibleRegion extends AbstractDoubleProblem {
    private DominatedFeasibleRegion() {
      numberOfObjectives(2);
      numberOfConstraints(1);
      variableBounds(List.of(0.0, 0.0), List.of(1.0, 1.0));
    }

    @Override
    public DoubleSolution evaluate(DoubleSolution solution) {
      double offset = solution.variables().get(0) <= 0.5 ? 10.0 : 0.0;
      double x = solution.variables().get(1);
      solution.objectives()[0] = x + offset;
      solution.objectives()[1] = 1.0 - x + offset;
      solution.constraints()[0] = 0.5 - solution.variables().get(0);
      return solution;
    }
  }

  /** An SBX crossover that lets a test look at the parents. */
  @SuppressWarnings("serial")
  private abstract static class ObservedCrossover implements CrossoverOperator<DoubleSolution> {
    private final SBXCrossover crossover = new SBXCrossover(1.0, 20.0);

    abstract void observe(List<DoubleSolution> parents);

    @Override
    public List<DoubleSolution> execute(List<DoubleSolution> parents) {
      observe(parents);
      return crossover.execute(parents);
    }

    @Override
    public double crossoverProbability() {
      return crossover.crossoverProbability();
    }

    @Override
    public int numberOfRequiredParents() {
      return crossover.numberOfRequiredParents();
    }

    @Override
    public int numberOfGeneratedChildren() {
      return crossover.numberOfGeneratedChildren();
    }
  }

  private static boolean contains(List<DoubleSolution> archive, DoubleSolution solution) {
    return archive.stream().anyMatch(member -> member == solution);
  }

  @BeforeEach
  void setUp() {
    JMetalRandom.getInstance().setSeed(12);
    problem = new Srinivas();
    builder =
        new CTAEABuilder<>(
                problem,
                new SBXCrossover(1.0, 20.0),
                new PolynomialMutation(1.0 / problem.numberOfVariables(), 20.0))
            .setPopulationSize(POPULATION_SIZE);
  }

  @Nested
  @DisplayName("When running the algorithm")
  class WhenRunningTheAlgorithm {

    @Test
    @DisplayName("given a budget, when running, then both archives have N solutions")
    void givenABudget_whenRunning_thenBothArchivesHaveNSolutions() {
      // Arrange
      CTAEA<DoubleSolution> algorithm = builder.setMaxEvaluations(500).build();

      // Act
      algorithm.run();

      // Assert
      assertEquals(POPULATION_SIZE, algorithm.result().size());
      assertEquals(POPULATION_SIZE, algorithm.diversityArchive().size());
      assertEquals(500, algorithm.evaluations());
    }

    @Test
    @DisplayName("given a budget not multiple of N, when running, then the last generation is full")
    void givenABudgetNotMultipleOfN_whenRunning_thenTheLastGenerationIsComplete() {
      // Arrange: 10 initial evaluations and 10 per generation, as in PlatEMO
      CTAEA<DoubleSolution> algorithm = builder.setMaxEvaluations(105).build();

      // Act
      algorithm.run();

      // Assert
      assertEquals(110, algorithm.evaluations());
    }

    @Test
    @DisplayName("given a budget of N, when running, then only the initial population is evaluated")
    void givenABudgetOfN_whenRunning_thenOnlyTheInitialPopulationIsEvaluated() {
      // Arrange
      CTAEA<DoubleSolution> algorithm = builder.setMaxEvaluations(POPULATION_SIZE).build();

      // Act
      algorithm.run();

      // Assert
      assertEquals(POPULATION_SIZE, algorithm.evaluations());
      assertEquals(POPULATION_SIZE, algorithm.result().size());
    }

    @Test
    @DisplayName("given a CA dominated by the DA, when mating, then both parents are of the DA")
    void givenAConvergenceArchiveDominatedByTheDA_whenMating_thenBothParentsAreOfTheDA() {
      // Arrange: when no solution of the CA is non-dominated in the union of both archives, the
      // probability of taking the second parent from the CA is zero, although its solutions are
      // non-dominated in the CA alone
      List<CTAEA<DoubleSolution>> algorithm = new ArrayList<>();
      List<Boolean> parentsAreOfTheDA = new ArrayList<>();
      CrossoverOperator<DoubleSolution> crossover =
          new ObservedCrossover() {
            @Override
            void observe(List<DoubleSolution> parents) {
              List<DoubleSolution> diversityArchive = algorithm.get(0).diversityArchive();
              if (MatingProportions.of(algorithm.get(0).result(), diversityArchive)
                      .convergenceShare()
                  == 0.0) {
                parentsAreOfTheDA.add(
                    contains(diversityArchive, parents.get(0))
                        && contains(diversityArchive, parents.get(1)));
              }
            }
          };
      algorithm.add(
          new CTAEABuilder<>(
                  new DominatedFeasibleRegion(), crossover, new PolynomialMutation(0.5, 20.0))
              .setPopulationSize(POPULATION_SIZE)
              .setMaxEvaluations(500)
              .build());

      // Act
      algorithm.get(0).run();

      // Assert
      assertFalse(parentsAreOfTheDA.isEmpty());
      assertFalse(parentsAreOfTheDA.contains(false));
    }

    @Test
    @DisplayName("given a run, when reading the result, then it is a copy of the CA")
    void givenARun_whenReadingTheResult_thenItIsACopyOfTheConvergenceArchive() {
      // Arrange
      CTAEA<DoubleSolution> algorithm = builder.setMaxEvaluations(200).build();
      algorithm.run();

      // Act
      List<DoubleSolution> first = algorithm.result();
      first.clear();
      List<DoubleSolution> second = algorithm.result();

      // Assert
      assertNotSame(first, second);
      assertFalse(second.isEmpty());
    }
  }

  @Nested
  @DisplayName("When the algorithm has not run")
  class WhenTheAlgorithmHasNotRun {

    @Test
    @DisplayName("given a new algorithm, when reading the result, then it is empty")
    void givenANewAlgorithm_whenReadingTheResult_thenItIsEmpty() {
      // Arrange
      CTAEA<DoubleSolution> algorithm = builder.build();

      // Act & Assert
      assertTrue(algorithm.result().isEmpty());
      assertTrue(algorithm.diversityArchive().isEmpty());
      assertEquals(0, algorithm.evaluations());
    }
  }
}
