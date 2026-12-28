package org.uma.jmetal.algorithm.multiobjective.ctaea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.operator.crossover.impl.SBXCrossover;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.doubleproblem.DoubleProblem;
import org.uma.jmetal.problem.multiobjective.cdtlz.C1_DTLZ1;
import org.uma.jmetal.problem.multiobjective.cdtlz.C1_DTLZ3;
import org.uma.jmetal.problem.multiobjective.cdtlz.C3_DTLZ4;
import org.uma.jmetal.problem.multiobjective.mw.MW3;
import org.uma.jmetal.qualityindicator.impl.InvertedGenerationalDistancePlus;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.ConstraintHandling;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.VectorUtils;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

/**
 * Integration tests of C-TAEA on constrained problems, with the operators of PlatEMO by default
 * (SBX with probability 1.0 and polynomial mutation with probability 1/n, both with distribution
 * index 20) and 100 requested weight vectors.
 *
 * <p>The thresholds of IGD+ are at least 1.5 times the worst value of 31 runs with the seeds 1 to
 * 31 (C1-DTLZ1: 0.0146-0.0209; C1-DTLZ3: 0.0236-0.0995; C3-DTLZ4: 0.0505-0.0577; MW3:
 * 0.0028-0.0044), without a run on C3-DTLZ4 (0.39) whose result covers only an edge of the front.
 */
@DisplayName("Integration tests for class CTAEA")
class CTAEAIT {

  @BeforeEach
  void setUp() {
    // The results of the runs are random: a fixed seed keeps the thresholds from failing by chance
    JMetalRandom.getInstance().setSeed(12);
  }

  private static List<DoubleSolution> run(DoubleProblem problem, int maxEvaluations) {
    CTAEA<DoubleSolution> algorithm =
        new CTAEABuilder<>(
                problem,
                new SBXCrossover(1.0, 20.0),
                new PolynomialMutation(1.0 / problem.numberOfVariables(), 20.0))
            .setPopulationSize(100)
            .setMaxEvaluations(maxEvaluations)
            .build();
    algorithm.run();
    return algorithm.result();
  }

  private static double igdPlus(List<DoubleSolution> result, String referenceFrontFile)
      throws IOException {
    double[][] referenceFront =
        VectorUtils.readVectors("../resources/referenceFronts/" + referenceFrontFile, ",");
    return new InvertedGenerationalDistancePlus(referenceFront)
        .compute(SolutionListUtils.getMatrixWithObjectiveValues(result));
  }

  private static boolean allFeasible(List<DoubleSolution> result) {
    return result.stream().allMatch(ConstraintHandling::isFeasible);
  }

  @Test
  @DisplayName("given C1-DTLZ1 with three objectives, when running, then the front is good")
  void givenC1DTLZ1_whenRunning_thenTheFrontIsFeasibleAndClose() throws IOException {
    // Act: 500 generations of 91 solutions
    List<DoubleSolution> result = run(new C1_DTLZ1(), 91 * 500);

    // Assert
    assertEquals(91, result.size());
    assertTrue(allFeasible(result));
    assertTrue(igdPlus(result, "C1_DTLZ1.3D.csv") < 0.035);
  }

  @Test
  @DisplayName("given C1-DTLZ3 with three objectives, when running, then it crosses the barrier")
  void givenC1DTLZ3_whenRunning_thenTheInfeasibleBarrierIsCrossed() throws IOException {
    // Act: 1000 generations of 91 solutions, as in the paper. The solutions with a norm between 4
    // and 9 are infeasible, and the norm of the solutions of the front is 1
    List<DoubleSolution> result = run(new C1_DTLZ3(), 91 * 1000);

    // Assert
    assertEquals(91, result.size());
    assertTrue(allFeasible(result));
    assertTrue(igdPlus(result, "C1_DTLZ3.3D.csv") < 0.15);
  }

  @Test
  @DisplayName("given C3-DTLZ4 with three objectives, when running, then the front is good")
  void givenC3DTLZ4_whenRunning_thenTheFrontIsFeasibleAndClose() throws IOException {
    // Act: 750 generations of 91 solutions
    List<DoubleSolution> result = run(new C3_DTLZ4(), 91 * 750);

    // Assert
    assertEquals(91, result.size());
    assertTrue(allFeasible(result));
    assertTrue(igdPlus(result, "C3_DTLZ4.3D.csv") < 0.09);
  }

  @Test
  @DisplayName("given MW3 with two objectives, when running, then the front is good")
  void givenMW3_whenRunning_thenTheFrontIsFeasibleAndClose() throws IOException {
    // Act: 300 generations of 100 solutions
    List<DoubleSolution> result = run(new MW3(), 100 * 300);

    // Assert
    assertEquals(100, result.size());
    assertTrue(allFeasible(result));
    assertTrue(igdPlus(result, "MW3.csv") < 0.01);
  }
}
