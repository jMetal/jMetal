package org.uma.jmetal.algorithm.multiobjective.ctaea.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.errorchecking.Check;

/**
 * Update of the diversity archive (DA) of C-TAEA. It follows the {@code UpdateDA} function of
 * PlatEMO, except in the ideal point, which is the one of the paper. The DA ignores the
 * constraints: it is filled with the solutions of the current DA and the offspring that best
 * complement the (already updated) convergence archive (CA) in the subregions where the CA has few
 * solutions.
 *
 * <p>Both the candidates and the CA are associated with the subregions on their raw objectives.
 * In iteration {@code itr} (starting at 1), every subregion i (in order) with fewer than {@code
 * itr} solutions of the CA receives up to {@code itr} minus that number of candidates of the same
 * subregion: each time, the candidate with the smallest Tchebycheff value among the
 * non-dominated candidates of the subregion is moved to the new DA (the first one in case of a
 * tie), computed with the weight vector of the subregion and the ideal point of the current DA and
 * the offspring. The iterations go on until the DA has as many solutions as weight vectors.
 *
 * <p>Solutions are removed from the candidates by identity, never with {@code equals}.
 *
 * @param <S> the type of the solutions
 */
public class DiversityArchiveUpdate<S extends Solution<?>> {
  private final double[][] weights;

  /**
   * Creates the update.
   *
   * @param weights the weight vectors; their number is the size of the archive
   */
  public DiversityArchiveUpdate(double[][] weights) {
    Check.notNull(weights, "weights");
    Check.that(weights.length > 0, "There must be at least one weight vector");
    this.weights = weights;
  }

  /**
   * Computes the new diversity archive.
   *
   * @param convergenceArchive the convergence archive, already updated
   * @param diversityArchive the current diversity archive (empty at the beginning)
   * @param offspring the new solutions, already evaluated
   * @return the new archive, with as many solutions as weight vectors if there are enough
   *     candidates (or all of them otherwise)
   */
  public List<S> update(List<S> convergenceArchive, List<S> diversityArchive, List<S> offspring) {
    Check.notNull(convergenceArchive, "convergenceArchive");
    Check.notNull(diversityArchive, "diversityArchive");
    Check.notNull(offspring, "offspring");

    List<S> candidates = new ArrayList<>(diversityArchive);
    candidates.addAll(offspring);
    if (candidates.isEmpty()) {
      return candidates;
    }

    int size = weights.length;
    List<Subregion<S>> subregions = classify(candidates);
    int[] solutionsOfTheConvergenceArchive = new int[size];
    for (S solution : convergenceArchive) {
      solutionsOfTheConvergenceArchive[Subregions.associate(solution.objectives(), weights)]++;
    }

    int newSize = Math.min(size, candidates.size());
    List<S> selected = new ArrayList<>(newSize);
    int iteration = 1;
    while (selected.size() < newSize) {
      for (int region = 0; region < size; region++) {
        Subregion<S> subregion = subregions.get(region);
        int missing = iteration - solutionsOfTheConvergenceArchive[region];
        while (missing > 0 && !subregion.isEmpty() && selected.size() < newSize) {
          selected.add(subregion.takeBest());
          missing--;
        }
      }
      iteration++;
    }
    return selected;
  }

  /** Distributes the candidates among the subregions of the weight vectors. */
  private List<Subregion<S>> classify(List<S> candidates) {
    double[] idealPoint =
        Subregions.idealPoint(SolutionListUtils.getMatrixWithObjectiveValues(candidates));
    List<Subregion<S>> subregions = new ArrayList<>(weights.length);
    for (double[] weight : weights) {
      subregions.add(new Subregion<>(weight, idealPoint));
    }
    for (S candidate : candidates) {
      subregions.get(Subregions.associate(candidate.objectives(), weights)).add(candidate);
    }
    return subregions;
  }

  /**
   * The candidates of a subregion that have not been selected yet. The number of them that
   * dominate each one is kept up to date, so the non-dominated ones are known after each selection
   * without sorting the subregion again.
   */
  private static final class Subregion<S extends Solution<?>> {
    // There is always a candidate without dominators, so the first criterion leaves the
    // non-dominated ones
    private static final Comparator<Candidate<?>> BEST_FIRST =
        Comparator.<Candidate<?>>comparingInt(candidate -> candidate.dominators)
            .thenComparingDouble(candidate -> candidate.tchebycheff);

    private final double[] weight;
    private final double[] idealPoint;
    private final List<Candidate<S>> candidates = new ArrayList<>();

    private Subregion(double[] weight, double[] idealPoint) {
      this.weight = weight;
      this.idealPoint = idealPoint;
    }

    private boolean isEmpty() {
      return candidates.isEmpty();
    }

    private void add(S solution) {
      double[] objectives = solution.objectives();
      Candidate<S> added =
          new Candidate<>(solution, Subregions.tchebycheff(objectives, idealPoint, weight));
      for (Candidate<S> candidate : candidates) {
        if (NonDominatedSorting.dominates(candidate.solution.objectives(), objectives)) {
          added.dominators++;
        } else if (NonDominatedSorting.dominates(objectives, candidate.solution.objectives())) {
          candidate.dominators++;
        }
      }
      candidates.add(added);
    }

    /**
     * Removes and returns the non-dominated candidate with the smallest Tchebycheff value (the
     * first one in case of a tie). There must be at least one candidate.
     */
    private S takeBest() {
      Candidate<S> best = Collections.min(candidates, BEST_FIRST);
      candidates.remove(best);
      for (Candidate<S> candidate : candidates) {
        if (NonDominatedSorting.dominates(
            best.solution.objectives(), candidate.solution.objectives())) {
          candidate.dominators--;
        }
      }
      return best.solution;
    }
  }

  /** A candidate, with the number of remaining candidates of its subregion that dominate it. */
  private static final class Candidate<S extends Solution<?>> {
    private final S solution;
    private final double tchebycheff;
    private int dominators;

    private Candidate(S solution, double tchebycheff) {
      this.solution = solution;
      this.tchebycheff = tchebycheff;
    }
  }
}
