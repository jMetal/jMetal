package org.uma.jmetal.algorithm.multiobjective.gde3;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.problem.doubleproblem.DoubleProblem;
import org.uma.jmetal.problem.multiobjective.cdtlz.C2_DTLZ2;
import org.uma.jmetal.problem.multiobjective.zdt.ZDT1;
import org.uma.jmetal.qualityindicator.QualityIndicator;
import org.uma.jmetal.qualityindicator.impl.hypervolume.impl.PISAHypervolume;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.ConstraintHandling;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.VectorUtils;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

/** Created by ajnebro on 3/11/15. */
public class GDE3TestIT {
  Algorithm<List<DoubleSolution>> algorithm;

  @Test
  public void shouldTheAlgorithmReturnANumberOfSolutionsWhenSolvingASimpleProblem()
      throws Exception {
    DoubleProblem problem = new ZDT1();
    JMetalRandom.getInstance().setSeed(1446505566148L);
    algorithm = new GDE3Builder(problem).setMaxEvaluations(25000).setPopulationSize(100).build();

    algorithm.run();

    List<DoubleSolution> population = algorithm.result();

    /*
    Rationale: the default problem is ZDT4, and GDE3, configured with standard settings, should
    return 100 solutions
    */
    assertTrue(population.size() >= 99);
  }

  @Test
  public void shouldTheHypervolumeHaveAMininumValue() throws Exception {
    DoubleProblem problem = new ZDT1();

    JMetalRandom.getInstance().setSeed(1446505566148L);
    algorithm = new GDE3Builder(problem).setMaxEvaluations(25000).setPopulationSize(100).build();

    algorithm.run();

    List<DoubleSolution> population = algorithm.result();

    QualityIndicator hypervolume =
            new PISAHypervolume(
                    VectorUtils.readVectors("../resources/referenceFronts/ZDT1.csv", ","));

    // Rationale: the default problem is ZDT1, and AbYSS, configured with standard settings,
    // should return find a front with a hypervolume value higher than 0.22

    double hv = hypervolume.compute(SolutionListUtils.getMatrixWithObjectiveValues(population));

    assertTrue(hv > 0.65);
  }

  @Test
  @DisplayName("given a constrained problem, when running, then the result is feasible")
  void givenAConstrainedProblem_whenRunning_thenTheResultIsFeasible() {
    // Between two infeasible solutions, or a feasible and an infeasible one, only one survives, so
    // a generation can end with exactly as many solutions as the population has
    JMetalRandom.getInstance().setSeed(1L);
    algorithm =
        new GDE3Builder(new C2_DTLZ2()).setMaxEvaluations(10000).setPopulationSize(100).build();

    algorithm.run();

    List<DoubleSolution> population = algorithm.result();
    assertFalse(population.isEmpty());
    assertTrue(population.stream().allMatch(ConstraintHandling::isFeasible));
  }
}
