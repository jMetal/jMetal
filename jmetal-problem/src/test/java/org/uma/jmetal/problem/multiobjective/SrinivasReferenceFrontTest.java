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
 * The reference front of Srinivas. Its Pareto set has three parts: the boundary of the second
 * constraint, x2 = (x1 + 10) / 3, with x1 in [-2.5, 1.1]; the segment x1 = -2.5 between both
 * constraints; and the boundary of the first constraint, x1^2 + x2^2 = 225, from x1 = -2.5 to the
 * minimum of the second objective, at x1 = -4.841.
 */
@DisplayName("Reference front of Srinivas")
class SrinivasReferenceFrontTest {

  private static final Path FRONT = Path.of("../resources/referenceFronts/Srinivas.csv");
  private static final Path COPY =
      Path.of(
          "../jmetal-auto/src/main/resources/irace/resources/referenceFrontsCSV/Srinivas.csv");
  private static final int SAMPLES = 2000;
  private static final double LAST_X1 = -4.840977370874672;

  private Srinivas problem;
  private List<double[]> front;

  @BeforeEach
  void setUp() throws IOException {
    problem = new Srinivas();
    front =
        Files.readAllLines(FRONT).stream()
            .map(line -> Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray())
            .toList();
  }

  /** The objectives of a solution, or null if it is not feasible. */
  private double[] evaluate(double x1, double x2) {
    DoubleSolution solution = problem.createSolution();
    solution.variables().set(0, x1);
    solution.variables().set(1, x2);
    problem.evaluate(solution);
    boolean feasible = Arrays.stream(solution.constraints()).allMatch(value -> value >= -1e-12);
    return feasible ? solution.objectives().clone() : null;
  }

  private List<double[]> paretoSetSample() {
    List<double[]> points = new ArrayList<>();
    double circle = Math.sqrt(225.0 - 2.5 * 2.5);
    for (int i = 0; i <= SAMPLES; i++) {
      double t = (double) i / SAMPLES;
      double x1 = 1.1 - 3.6 * t;
      points.add(evaluate(x1, (x1 + 10.0) / 3.0));
      points.add(evaluate(-2.5, 2.5 + (circle - 2.5) * t));
      x1 = -2.5 + (LAST_X1 + 2.5) * t;
      points.add(evaluate(x1, Math.sqrt(225.0 - x1 * x1)));
    }
    return points;
  }

  private static boolean dominates(double[] a, double[] b, double tolerance) {
    return a[0] <= b[0] && a[1] <= b[1] && (a[0] < b[0] - tolerance || a[1] < b[1] - tolerance);
  }

  private static double distance(double[] a, double[] b) {
    return Math.hypot(a[0] - b[0], a[1] - b[1]);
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
      // Arrange
      Random random = new Random(1);
      List<double[]> solutions = paretoSetSample();
      while (solutions.size() < 50000) {
        double[] objectives =
            evaluate(-20.0 + 40.0 * random.nextDouble(), -20.0 + 40.0 * random.nextDouble());
        if (objectives != null) {
          solutions.add(objectives);
        }
      }

      // Assert
      assertThat(solutions)
          .doesNotContainNull()
          .noneMatch(solution -> front.stream().anyMatch(p -> dominates(solution, p, 1e-6)));
    }

    @Test
    @DisplayName("given the Pareto set, when compared, then the front is its image")
    void givenTheParetoSet_whenCompared_thenTheFrontIsItsImage() {
      // Arrange
      List<double[]> image = paretoSetSample();

      // Assert: the objectives have ranges of 213 and 220
      assertThat(front)
          .allMatch(point -> image.stream().anyMatch(other -> distance(point, other) < 0.2));
      assertThat(image)
          .allMatch(point -> front.stream().anyMatch(other -> distance(point, other) < 0.2));
    }

    @Test
    @DisplayName("given the copy of jmetal-auto, when compared, then it is the same file")
    void givenTheCopyOfJMetalAuto_whenCompared_thenItIsTheSameFile() throws IOException {
      assertThat(Files.mismatch(FRONT, COPY)).isEqualTo(-1L);
    }
  }
}
