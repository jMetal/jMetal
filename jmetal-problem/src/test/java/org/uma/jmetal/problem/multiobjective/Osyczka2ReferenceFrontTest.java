package org.uma.jmetal.problem.multiobjective;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

/**
 * The reference front of Osyczka2. Its Pareto set has five parts, described by Deb (2001), all of
 * them with x4 = x6 = 0:
 *
 * <ul>
 *   <li>x1 = 5, x2 = 1, x5 = 5, with x3 in [1, 5];
 *   <li>x1 = 5, x2 = 1, x5 = 1, with x3 in [1, 5];
 *   <li>x2 = (x1 - 2) / 3, x3 = x5 = 1, with x1 in [4.0565, 5];
 *   <li>x1 = 0, x2 = 2, x5 = 1, with x3 in [1, 3.7317];
 *   <li>x2 = 2 - x1, x3 = x5 = 1, with x1 in [0, 1].
 * </ul>
 */
@DisplayName("Reference front of Osyczka2")
class Osyczka2ReferenceFrontTest {

  private static final Path FRONT = Path.of("../resources/referenceFronts/Osyczka2.csv");
  private static final Path COPY =
      Path.of(
          "../jmetal-auto/src/main/resources/irace/resources/referenceFrontsCSV/Osyczka2.csv");
  private static final int SAMPLES = 1000;

  /** The third and the fourth parts end where they have the same objectives */
  private static final double LAST_X1 = 4.05654301243128;

  private static final double LAST_X3 = 3.73168475605747;

  private static final double RANGE_OF_F1 = 232.0;
  private static final double RANGE_OF_F2 = 72.0;

  private Osyczka2 problem;
  private List<double[]> front;

  @BeforeEach
  void setUp() throws IOException {
    problem = new Osyczka2();
    front =
        Files.readAllLines(FRONT).stream()
            .map(line -> Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray())
            .toList();
  }

  /** The objectives of a solution, or null if it is not feasible. */
  private double[] evaluate(double... x) {
    DoubleSolution solution = problem.createSolution();
    for (int i = 0; i < x.length; i++) {
      solution.variables().set(i, x[i]);
    }
    problem.evaluate(solution);
    boolean feasible = Arrays.stream(solution.constraints()).allMatch(value -> value >= -1e-12);
    return feasible ? solution.objectives().clone() : null;
  }

  private static List<double[]> paretoSetSample() {
    List<double[]> solutions = new ArrayList<>();
    for (int i = 0; i <= SAMPLES; i++) {
      double t = (double) i / SAMPLES;
      solutions.add(new double[] {5, 1, 1 + 4 * t, 0, 5, 0});
      solutions.add(new double[] {5, 1, 1 + 4 * t, 0, 1, 0});
      double x1 = LAST_X1 + (5 - LAST_X1) * t;
      solutions.add(new double[] {x1, (x1 - 2) / 3, 1, 0, 1, 0});
      solutions.add(new double[] {0, 2, 1 + (LAST_X3 - 1) * t, 0, 1, 0});
      solutions.add(new double[] {t, 2 - t, 1, 0, 1, 0});
    }
    return solutions;
  }

  /** A copy of a solution with a small change in each variable, within the bounds. */
  private double[] perturb(double[] solution, Random random) {
    double[] result = solution.clone();
    for (int i = 0; i < result.length; i++) {
      var bounds = problem.variableBounds().get(i);
      result[i] =
          Math.clamp(
              result[i] + 0.1 * random.nextGaussian(),
              bounds.getLowerBound(),
              bounds.getUpperBound());
    }
    return result;
  }

  private static boolean dominates(double[] a, double[] b, double tolerance) {
    return a[0] <= b[0] && a[1] <= b[1] && (a[0] < b[0] - tolerance || a[1] < b[1] - tolerance);
  }

  private static double normalizedDistance(double[] a, double[] b) {
    return Math.hypot((a[0] - b[0]) / RANGE_OF_F1, (a[1] - b[1]) / RANGE_OF_F2);
  }

  @Nested
  @DisplayName("When comparing the front with the solutions of the problem")
  class WhenComparingTheFrontWithTheSolutions {

    @Test
    @DisplayName("given the front, when its points are compared, then none dominates another")
    void givenTheFront_whenItsPointsAreCompared_thenNoneDominatesAnother() {
      assertThat(front)
          .noneMatch(point -> front.stream().anyMatch(other -> dominates(other, point, 0.0)));
    }

    @Test
    @DisplayName("given feasible solutions, when compared, then none dominates the front")
    void givenFeasibleSolutions_whenCompared_thenNoneDominatesTheFront() {
      // Arrange: the Pareto set, solutions near it and solutions from the whole search space
      Random random = new Random(1);
      List<double[]> paretoSet = paretoSetSample();
      List<double[]> objectives = new ArrayList<>();
      paretoSet.forEach(solution -> objectives.add(evaluate(solution)));
      assertThat(objectives).doesNotContainNull();
      for (double[] solution : paretoSet) {
        for (int i = 0; i < 10; i++) {
          objectives.add(evaluate(perturb(solution, random)));
          objectives.add(
              evaluate(
                  problem.variableBounds().stream()
                      .mapToDouble(
                          bounds ->
                              bounds.getLowerBound()
                                  + random.nextDouble()
                                      * (bounds.getUpperBound() - bounds.getLowerBound()))
                      .toArray()));
        }
      }
      objectives.removeIf(value -> value == null);

      // Assert
      assertThat(objectives)
          .hasSizeGreaterThan(paretoSet.size())
          .noneMatch(point -> front.stream().anyMatch(other -> dominates(point, other, 1e-6)));
    }

    @Test
    @DisplayName("given the Pareto set, when compared, then the front is its image")
    void givenTheParetoSet_whenCompared_thenTheFrontIsItsImage() {
      // Arrange
      List<double[]> image =
          paretoSetSample().stream().map(solution -> evaluate(solution)).toList();

      // Assert
      assertThat(front)
          .allMatch(
              point -> image.stream().anyMatch(other -> normalizedDistance(point, other) < 1e-3));
      assertThat(image)
          .allMatch(
              point -> front.stream().anyMatch(other -> normalizedDistance(point, other) < 1e-3));
    }

    @Test
    @DisplayName("given the copy of jmetal-auto, when compared, then it is the same file")
    void givenTheCopyOfJMetalAuto_whenCompared_thenItIsTheSameFile() throws IOException {
      assertThat(Files.mismatch(FRONT, COPY)).isEqualTo(-1L);
    }
  }
}
