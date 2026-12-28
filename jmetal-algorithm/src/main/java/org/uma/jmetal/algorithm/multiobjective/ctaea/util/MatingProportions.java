package org.uma.jmetal.algorithm.multiobjective.ctaea.util;

import java.util.ArrayList;
import java.util.List;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.errorchecking.Check;

/**
 * Proportions that the restricted mating selection of C-TAEA uses to choose the archive of each
 * parent (rho_c and rho_d in Algorithm 4 of the paper): how the non-dominated solutions of the
 * union of both archives are distributed between them. They add up to 1. The sorting uses Pareto
 * dominance on the objectives, without constraints.
 *
 * @param convergenceShare the proportion of the non-dominated solutions of the union that belong to
 *     the convergence archive (CA)
 * @param diversityShare the proportion of the non-dominated solutions of the union that belong to
 *     the diversity archive (DA)
 */
public record MatingProportions(double convergenceShare, double diversityShare) {

  /**
   * Computes the proportions of two archives.
   *
   * @param convergenceArchive the convergence archive (CA), not empty
   * @param diversityArchive the diversity archive (DA)
   * @param <S> the type of the solutions
   * @return the proportions
   */
  public static <S extends Solution<?>> MatingProportions of(
      List<S> convergenceArchive, List<S> diversityArchive) {
    Check.collectionIsNotEmpty(convergenceArchive, "convergenceArchive");
    Check.notNull(diversityArchive, "diversityArchive");

    List<S> union = new ArrayList<>(convergenceArchive);
    union.addAll(diversityArchive);
    int[] fronts =
        NonDominatedSorting.frontNumbers(SolutionListUtils.getMatrixWithObjectiveValues(union));
    int ofConvergenceArchive = 0;
    int ofDiversityArchive = 0;
    for (int i = 0; i < fronts.length; i++) {
      if (fronts[i] == 1) {
        if (i < convergenceArchive.size()) {
          ofConvergenceArchive++;
        } else {
          ofDiversityArchive++;
        }
      }
    }

    double nonDominated = ofConvergenceArchive + ofDiversityArchive;
    return new MatingProportions(
        ofConvergenceArchive / nonDominated, ofDiversityArchive / nonDominated);
  }
}
