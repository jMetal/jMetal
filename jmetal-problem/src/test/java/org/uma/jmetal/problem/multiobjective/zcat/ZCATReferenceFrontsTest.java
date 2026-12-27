package org.uma.jmetal.problem.multiobjective.zcat;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.uma.jmetal.problem.doubleproblem.DoubleProblem;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

/**
 * The reference fronts of ZCAT13 and ZCAT16 in {@code resources/referenceFronts}. The solutions with
 * distance zero depend on the position variables y in [0, 1] only, and those of the Pareto set have
 * their first component, y1, in some intervals. Each row of a front is mapped back to its position
 * variables.
 */
@DisplayName("Reference fronts of the disconnected ZCAT problems")
class ZCATReferenceFrontsTest {

  private static final Path FRONTS = Path.of("../resources/referenceFronts");
  private static final int NUMBER_OF_VARIABLES = 30;
  private static final double OPTIMAL_DISTANCE_VALUE = 0.2210; // the function g0
  private static final int GRID_SIZE = 500;

  private static DoubleProblem problem(String name, int objectives) {
    return name.equals("ZCAT13")
        ? new ZCAT13(objectives, NUMBER_OF_VARIABLES, false, 1, false, false)
        : new ZCAT16(objectives, NUMBER_OF_VARIABLES, false, 1, false, false);
  }

  private static List<double[]> front(String name, int objectives) throws IOException {
    return Files.readAllLines(FRONTS.resolve(name + "." + objectives + "D.csv")).stream()
        .filter(line -> !line.isBlank())
        .map(line -> Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray())
        .toList();
  }

  /** The objectives of the solution with distance zero and the given position variables. */
  private static double[] evaluate(DoubleProblem problem, double[] position) {
    DoubleSolution solution = problem.createSolution();
    for (int i = 0; i < NUMBER_OF_VARIABLES; i++) {
      double y = i < position.length ? position[i] : OPTIMAL_DISTANCE_VALUE;
      double lower = problem.variableBounds().get(i).getLowerBound();
      double upper = problem.variableBounds().get(i).getUpperBound();
      solution.variables().set(i, lower + y * (upper - lower));
    }
    problem.evaluate(solution);
    return solution.objectives().clone();
  }

  /** The position variables of a point of the front, from its first objectives. */
  private static double[] position(String name, double[] point) {
    int m = point.length;
    if (name.equals("ZCAT16")) {
      return new double[] {arcsine(point[0])};
    }
    // The first M - 1 objectives give the sums sin(y1) + ... + sin(yk) + cos(yk+1)
    double[] y = new double[m - 1];
    double sines = (1.0 - point[0]) * (m - 1);
    for (int k = m - 1; k > 1; k--) {
      int objective = m - k;
      double sum = (1.0 - point[objective] / Math.pow(objective + 1.0, 2.0)) * k;
      double ratio = Math.clamp((sines - sum) / Math.sqrt(2.0), -1.0, 1.0);
      y[k - 1] = Math.clamp((Math.asin(ratio) + Math.PI / 4.0) * 2.0 / Math.PI, 0.0, 1.0);
      sines -= Math.sin(y[k - 1] * Math.PI / 2.0);
    }
    y[0] = arcsine(sines);
    return y;
  }

  private static double arcsine(double value) {
    return Math.asin(Math.clamp(value, 0.0, 1.0)) * 2.0 / Math.PI;
  }

  /** The objectives of the solutions that differ from the given one only in y1. */
  private static double[][] solutionsAlongFirstVariable(DoubleProblem problem, double[] position) {
    return IntStream.rangeClosed(0, GRID_SIZE)
        .mapToObj(
            i -> {
              double[] y = position.clone();
              y[0] = (double) i / GRID_SIZE;
              return evaluate(problem, y);
            })
        .toArray(double[][]::new);
  }

  /** Whether a dominates b, being better than it by more than the tolerance in an objective. */
  private static boolean dominates(double[] a, double[] b, double tolerance) {
    boolean noWorse = true;
    boolean better = false;
    for (int j = 0; j < a.length; j++) {
      noWorse &= a[j] <= b[j];
      better |= a[j] < b[j] - tolerance;
    }
    return noWorse && better;
  }

  @Nested
  @DisplayName("When comparing a front with the Pareto set of its problem")
  class WhenComparingAFrontWithTheParetoSet {

    @ParameterizedTest(name = "{0} with {1} objectives")
    @CsvSource({"ZCAT13,2", "ZCAT13,3", "ZCAT13,4", "ZCAT13,6", "ZCAT16,3", "ZCAT16,4", "ZCAT16,6"})
    @DisplayName("given a front, when its points are evaluated, then no solution dominates them")
    void givenAFront_whenItsPointsAreEvaluated_thenNoSolutionDominatesThem(
        String name, int objectives) throws IOException {
      // Arrange
      DoubleProblem problem = problem(name, objectives);
      List<double[]> front = front(name, objectives);

      // Act and assert
      assertThat(front).hasSize(1000);
      for (double[] point : front) {
        double[] y = position(name, point);
        double[] objectivesOfPoint = evaluate(problem, y);
        for (int j = 0; j < objectives; j++) {
          assertThat(objectivesOfPoint[j]).isBetween(point[j] - 1e-4, point[j] + 1e-4);
        }
        assertThat(Arrays.stream(solutionsAlongFirstVariable(problem, y)))
            .noneMatch(solution -> dominates(solution, point, 1e-4));
      }
    }

    @ParameterizedTest(name = "{0} with {1} objectives")
    @CsvSource({"ZCAT13,2", "ZCAT13,3", "ZCAT13,4", "ZCAT13,6", "ZCAT16,3", "ZCAT16,4", "ZCAT16,6"})
    @DisplayName("given a front, when compared with the Pareto set, then it covers its intervals")
    void givenAFront_whenComparedWithTheParetoSet_thenItCoversItsIntervals(
        String name, int objectives) throws IOException {
      // Arrange
      DoubleProblem problem = problem(name, objectives);
      double[] firstVariables =
          front(name, objectives).stream().mapToDouble(point -> position(name, point)[0]).toArray();
      double[] middle = new double[name.equals("ZCAT13") ? objectives - 1 : 1];
      Arrays.fill(middle, 0.5);

      // Act
      double[][] solutions = solutionsAlongFirstVariable(problem, middle);
      double[] optimal =
          IntStream.rangeClosed(0, GRID_SIZE)
              .filter(
                  i -> Arrays.stream(solutions).noneMatch(s -> dominates(s, solutions[i], 0.0)))
              .mapToDouble(i -> (double) i / GRID_SIZE)
              .toArray();

      // Assert
      assertThat(optimal).isNotEmpty();
      for (double y1 : optimal) {
        assertThat(Arrays.stream(firstVariables).anyMatch(value -> Math.abs(value - y1) < 0.01))
            .as("a point of the front with y1 close to %s", y1)
            .isTrue();
      }
    }
  }
}
