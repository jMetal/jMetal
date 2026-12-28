package org.uma.jmetal.component.catalogue.common.termination.impl;

import java.util.List;
import java.util.Map;
import org.uma.jmetal.component.catalogue.common.termination.Termination;
import org.uma.jmetal.qualityindicator.QualityIndicator;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.util.ConstraintHandling;
import org.uma.jmetal.util.NormalizeUtils;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.errorchecking.Check;

/**
 * Class that allows to check the termination condition when current front is above a given
 * percentage of the value of a quality indicator applied to a reference front. An evaluations limit
 * is used to avoid an infinite loop if the value is never achieved. Only the feasible solutions of
 * the population are taken into account.
 *
 * @author Antonio J. Nebro
 */
public class TerminationByQualityIndicator implements Termination {
  private final QualityIndicator qualityIndicator;
  private final double[][] referenceFront;
  private final double percentage;
  private final double referenceFrontIndicatorValue;
  private final int evaluationsLimit;
  private int evaluations;
  private boolean evaluationsLimitReached;
  private double computedIndicatorValue;

  public TerminationByQualityIndicator(
      QualityIndicator qualityIndicator, double[][] referenceFront, double percentage,
      int evaluationsLimit) {
    Check.notNull(qualityIndicator);
    Check.notNull(referenceFront);
    // The run stops when the indicator reaches a percentage of the value that it has on the
    // reference front, which is a bound only for the indicators that grow when they improve. For
    // the others, such as IGD+, the value of the reference front is zero and the run would stop
    // at the first check
    Check.that(
        !qualityIndicator.isTheLowerTheIndicatorValueTheBetter(),
        () ->
            "The termination by quality indicator needs an indicator whose value grows when it"
                + " improves, such as the hypervolume: "
                + qualityIndicator.name());
    Check.valueIsNotNegative(percentage);
    Check.valueIsNotNegative(evaluationsLimit);
    Check.that(referenceFront.length > 1,
        "The reference front must have at least two points instead of " + referenceFront.length);

    this.qualityIndicator = qualityIndicator;
    this.percentage = percentage;
    this.referenceFront = referenceFront;
    this.evaluationsLimit = evaluationsLimit;
    evaluationsLimitReached = false;

    double[][] normalizedReferenceFront = NormalizeUtils.normalize(referenceFront);
    qualityIndicator.referenceFront(normalizedReferenceFront);
    referenceFrontIndicatorValue = qualityIndicator.compute(normalizedReferenceFront);
  }

  @Override
  public boolean isMet(Map<String, Object> algorithmStatusData) {
    Check.notNull(algorithmStatusData.get("POPULATION"));
    Check.notNull(algorithmStatusData.get("EVALUATIONS"));

    List<Solution<?>> population = (List<Solution<?>>) algorithmStatusData.get("POPULATION");
    evaluations = (int) algorithmStatusData.get("EVALUATIONS");
    Check.notNull(population);
    Check.collectionIsNotEmpty(population);

    boolean stoppingCondition = false;
    boolean unsuccessfulStopCondition = evaluationsLimit <= evaluations;
    if (unsuccessfulStopCondition) {
      evaluationsLimitReached = true;
      stoppingCondition = true ;
    } else {
      List<Solution<?>> feasibleSolutions =
          population.stream().filter(ConstraintHandling::isFeasible).toList();
      if (feasibleSolutions.isEmpty()) {
        computedIndicatorValue = 0.0;
        return false;
      }

      double[][] front = SolutionListUtils.getMatrixWithObjectiveValues(feasibleSolutions);
      double[][] normalizedFront =
          NormalizeUtils.normalize(
              front,
              NormalizeUtils.getMinValuesOfTheColumnsOfAMatrix(referenceFront),
              NormalizeUtils.getMaxValuesOfTheColumnsOfAMatrix(referenceFront));

      computedIndicatorValue = qualityIndicator.compute(normalizedFront);

      boolean successfulStopCondition =
          computedIndicatorValue >= percentage * referenceFrontIndicatorValue;
      if (successfulStopCondition) {
        stoppingCondition = true ;
      }
    }
    return stoppingCondition;
  }

  public double getComputedIndicatorValue() {
    return computedIndicatorValue;
  }

  public double getReferenceFrontIndicatorValue() {
    return referenceFrontIndicatorValue;
  }

  public double getEvaluations() {
    return evaluations;
  }

  public boolean evaluationsLimitReached() {
    return evaluationsLimitReached;
  }

  public QualityIndicator getQualityIndicator() {
    return qualityIndicator;
  }

  public int getEvaluationsLimit() {
    return evaluationsLimit ;
  }
}
