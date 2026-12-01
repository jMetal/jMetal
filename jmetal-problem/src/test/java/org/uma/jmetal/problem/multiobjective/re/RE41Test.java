package org.uma.jmetal.problem.multiobjective.re;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.problem.doubleproblem.DoubleProblem;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Class RE41")
class RE41Test {

  @Test
  public void shouldConstructorCreateAProblemWithTheRightProperties() {
    DoubleProblem problem = new RE41();

    assertEquals(7, problem.numberOfVariables());
    assertEquals(4, problem.numberOfObjectives());
    assertEquals(0, problem.numberOfConstraints());
    assertEquals("RE41", problem.name());
  }

  @Test
  public void shouldEvaluateWorkProperly() {
    DoubleProblem problem = new RE41();
    DoubleSolution solution = problem.createSolution();
    problem.evaluate(solution);

    assertEquals(7, solution.variables().size());
    assertEquals(4, solution.objectives().length);
    assertEquals(0, solution.constraints().length);
  }

  /**
   * The expected objectives were computed with the formulas of the reference implementation of the
   * suite (reproblem.py, https://github.com/ryojitanabe/reproblems), whose variables are continuous.
   */
  @Nested
  @DisplayName("The objectives match the reference implementation")
  class ObjectivesOfTheReferenceImplementation {

    private static final double TOLERANCE = 1e-9;

    private double[] objectivesOf(List<Double> variables) {
      DoubleProblem problem = new RE41();
      DoubleSolution solution = problem.createSolution();
      for (int i = 0; i < variables.size(); i++) {
        solution.variables().set(i, variables.get(i));
      }
      problem.evaluate(solution);
      return solution.objectives();
    }

    @Test
    @DisplayName("at the lower bounds")
    void givenTheLowerBoundsWhenEvaluatingThenTheObjectivesMatch() {
      // Arrange
      List<Double> variables = List.of(0.5, 0.45, 0.5, 0.5, 0.875, 0.4, 0.4);

      // Act
      double[] objectives = objectivesOf(variables);

      // Assert
      assertArrayEquals(
          new double[] {15.576004, 4.42725, 13.09138125, 9.4940193}, objectives, TOLERANCE);
    }

    @Test
    @DisplayName("at the upper bounds")
    void givenTheUpperBoundsWhenEvaluatingThenTheObjectivesMatch() {
      // Arrange
      List<Double> variables = List.of(1.5, 1.35, 1.5, 1.5, 2.625, 1.2, 1.2);

      // Act
      double[] objectives = objectivesOf(variables);

      // Assert
      assertArrayEquals(
          new double[] {42.768012, 3.58525, 10.61064375, 0.0}, objectives, TOLERANCE);
    }

    @Test
    @DisplayName("at the middle of the bounds, where the variables are not integers")
    void givenTheMiddleOfTheBoundsWhenEvaluatingThenTheObjectivesMatch() {
      // Arrange
      List<Double> variables = List.of(1.0, 0.9, 1.0, 1.0, 1.75, 0.8, 0.8);

      // Act
      double[] objectives = objectivesOf(variables);

      // Assert
      assertArrayEquals(
          new double[] {29.172008, 4.049, 12.1232625, 1.0485}, objectives, TOLERANCE);
    }

    @Test
    @DisplayName("at another point inside the bounds")
    void givenAnInnerPointWhenEvaluatingThenTheObjectivesMatch() {
      // Arrange
      List<Double> variables = List.of(0.7, 1.2, 0.6, 1.3, 2.0, 0.5, 1.1);

      // Act
      double[] objectives = objectivesOf(variables);

      // Assert
      assertArrayEquals(
          new double[] {29.378005, 3.9332, 12.2454, 0.0}, objectives, TOLERANCE);
    }
  }
}
