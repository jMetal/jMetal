package org.uma.jmetal.operator.selection;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.operator.selection.impl.RankingAndCrowdingSelection;
import org.uma.jmetal.problem.doubleproblem.impl.FakeDoubleProblem;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.errorchecking.exception.EmptyCollectionException;
import org.uma.jmetal.util.errorchecking.exception.InvalidConditionException;
import org.uma.jmetal.util.errorchecking.exception.NullParameterException;

/**
 * @author Antonio J. Nebro
 * @version 1.0
 */
class RankingAndCrowdingSelectionTest {

  @Test
  void shouldExecuteRaiseAnExceptionIfTheSolutionListIsNull() {
    RankingAndCrowdingSelection<Solution<?>> selection = new RankingAndCrowdingSelection<Solution<?>>(4) ;
    assertThrows(NullParameterException.class, () -> selection.execute(null)) ;
  }

  @Test
  void shouldExecuteRaiseAnExceptionIfTheSolutionListIsEmpty() {
    RankingAndCrowdingSelection<DoubleSolution> selection = new RankingAndCrowdingSelection<DoubleSolution>(4) ;
    List<DoubleSolution> list = new ArrayList<>() ;
    assertThrows(EmptyCollectionException.class, () -> selection.execute(list)) ;
  }

  @Test
  void shouldDefaultConstructorReturnASingleSolution() {
    RankingAndCrowdingSelection<Solution<?>> selection = new RankingAndCrowdingSelection<Solution<?>>(1) ;

    int result = selection.numberOfSolutionsToSelect() ;
    int expectedResult = 1 ;
    assertEquals(expectedResult, result) ;
  }

  @Test
  void shouldNonDefaultConstructorReturnTheCorrectNumberOfSolutions() {
    int solutionsToSelect = 4 ;
    RankingAndCrowdingSelection<Solution<?>> selection = new RankingAndCrowdingSelection<Solution<?>>(solutionsToSelect) ;

    int result = selection.numberOfSolutionsToSelect() ;
    assertEquals(solutionsToSelect, result) ;
  }

  @Test
  @DisplayName("given exactly the solutions to select, when executing, then all are returned")
  void givenAsManySolutionsAsToSelect_whenExecuting_thenAllAreReturned() {
    List<DoubleSolution> solutions = solutions(new double[][] {{0, 3}, {1, 1}, {3, 0}, {4, 4}});

    List<DoubleSolution> result =
        new RankingAndCrowdingSelection<DoubleSolution>(4).execute(solutions);

    assertEquals(4, result.size());
    assertEquals(new HashSet<>(solutions), new HashSet<>(result));
  }

  @Test
  @DisplayName("given fewer solutions than the ones to select, when executing, then it throws")
  void givenFewerSolutionsThanToSelect_whenExecuting_thenItThrows() {
    List<DoubleSolution> solutions = solutions(new double[][] {{0, 3}, {1, 1}, {3, 0}});
    RankingAndCrowdingSelection<DoubleSolution> selection = new RankingAndCrowdingSelection<>(4);

    assertThrows(InvalidConditionException.class, () -> selection.execute(solutions));
  }

  private static List<DoubleSolution> solutions(double[][] objectives) {
    FakeDoubleProblem problem = new FakeDoubleProblem(1, 2, 0);
    List<DoubleSolution> solutions = new ArrayList<>();
    for (double[] values : objectives) {
      DoubleSolution solution = problem.createSolution();
      System.arraycopy(values, 0, solution.objectives(), 0, values.length);
      solutions.add(solution);
    }
    return solutions;
  }
}
