package org.uma.jmetal.algorithm.multiobjective.smsemoa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.operator.crossover.impl.SBXCrossover;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.doubleproblem.DoubleProblem;
import org.uma.jmetal.problem.doubleproblem.impl.FakeDoubleProblem;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.comparator.dominanceComparator.impl.DefaultDominanceComparator;

class SMSEMOATest {
  private final DoubleProblem problem = new FakeDoubleProblem(2, 2, 1);

  @Test
  @DisplayName("given a dominating but infeasible child, when replacing, then it is removed")
  void givenAnInfeasibleChildThatDominatesThePopulation_whenReplacing_thenItIsRemoved() {
    List<DoubleSolution> population =
        List.of(solution(1, 4, 0), solution(2, 2, 0), solution(4, 1, 0));
    DoubleSolution child = solution(0, 0, -1);

    List<DoubleSolution> result = builder().build().replacement(population, List.of(child));

    assertEquals(3, result.size());
    assertFalse(result.contains(child));
  }

  @Test
  @DisplayName("given only infeasible solutions, when replacing, then the most violated is removed")
  void givenOnlyInfeasibleSolutions_whenReplacing_thenTheMostViolatedIsRemoved() {
    DoubleSolution mostViolated = solution(1, 1, -5);
    List<DoubleSolution> population =
        List.of(solution(2, 4, -1), mostViolated, solution(4, 2, -2));

    List<DoubleSolution> result =
        builder().build().replacement(population, List.of(solution(5, 5, -3)));

    assertEquals(3, result.size());
    assertFalse(result.contains(mostViolated));
  }

  @Test
  @DisplayName("given a comparator without constraints, when replacing, then they are ignored")
  void givenAComparatorWithoutConstraints_whenReplacing_thenTheConstraintsAreIgnored() {
    List<DoubleSolution> population =
        List.of(solution(1, 4, 0), solution(2, 2, 0), solution(4, 1, 0));
    DoubleSolution child = solution(0, 0, -1);

    List<DoubleSolution> result =
        builder()
            .setDominanceComparator(new DefaultDominanceComparator<>())
            .build()
            .replacement(population, List.of(child));

    assertEquals(3, result.size());
    assertTrue(result.contains(child));
  }

  @Test
  @DisplayName("given a problem without constraints, when replacing, then the comparator is used")
  void givenAProblemWithoutConstraints_whenReplacing_thenTheComparatorIsUsed() {
    DoubleProblem unconstrained = new FakeDoubleProblem(2, 2, 0);
    List<DoubleSolution> population = new ArrayList<>();
    for (double value : new double[] {1, 2, 3}) {
      DoubleSolution solution = unconstrained.createSolution();
      solution.objectives()[0] = value;
      solution.objectives()[1] = value;
      population.add(solution);
    }
    DoubleSolution best = population.remove(0);
    DefaultDominanceComparator<DoubleSolution> dominance = new DefaultDominanceComparator<>();

    List<DoubleSolution> result =
        builder(unconstrained)
            .setPopulationSize(2)
            .setDominanceComparator((first, second) -> dominance.compare(second, first))
            .build()
            .replacement(population, List.of(best));

    assertEquals(2, result.size());
    assertFalse(result.contains(best));
  }

  @Test
  @DisplayName("given feasible solutions, when replacing, then the least contribution is removed")
  void givenFeasibleSolutions_whenReplacing_thenTheLeastContributionIsRemoved() {
    DoubleSolution leastContribution = solution(2.1, 1.9, 0);
    List<DoubleSolution> population =
        new ArrayList<>(List.of(solution(0, 4, 0), solution(2, 2, 0), solution(4, 0, 0)));

    List<DoubleSolution> result =
        builder().build().replacement(population, List.of(leastContribution));

    assertEquals(3, result.size());
    assertFalse(result.contains(leastContribution));
  }

  private SMSEMOABuilder<DoubleSolution> builder() {
    return builder(problem);
  }

  private static SMSEMOABuilder<DoubleSolution> builder(DoubleProblem problem) {
    return new SMSEMOABuilder<>(
            problem, new SBXCrossover(0.9, 20.0), new PolynomialMutation(0.5, 20.0))
        .setPopulationSize(3);
  }

  private DoubleSolution solution(double f1, double f2, double constraint) {
    DoubleSolution solution = problem.createSolution();
    solution.objectives()[0] = f1;
    solution.objectives()[1] = f2;
    solution.constraints()[0] = constraint;
    return solution;
  }
}
