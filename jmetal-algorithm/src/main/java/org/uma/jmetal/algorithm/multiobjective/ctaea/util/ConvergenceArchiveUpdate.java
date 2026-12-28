package org.uma.jmetal.algorithm.multiobjective.ctaea.util;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.errorchecking.Check;

/**
 * Update of the convergence archive (CA) of C-TAEA (Algorithm 2 of the paper). The candidates are
 * the current CA and the offspring, and the new CA has as many solutions as weight vectors (N):
 *
 * <ul>
 *   <li>If exactly N candidates are feasible, they are the new CA.
 *   <li>If more than N candidates are feasible, the fronts of their non-dominated sorting (on the
 *       objectives) are added until there are at least N solutions, which are associated with the
 *       subregions of the weight vectors. Then one solution is removed at a time until N remain. It
 *       is one of the most crowded subregion (the first one in case of a tie): among the solutions
 *       of the subregion with the smallest Euclidean distance to their nearest neighbour in it, the
 *       one with the largest Tchebycheff value, computed with the weight vector of the subregion
 *       and the ideal point of the accumulated fronts. The distance between two solutions with the
 *       same objectives is zero, so one of them is removed before the solutions that are at a
 *       distance from the others.
 *   <li>If fewer than N candidates are feasible, all of them are kept, and the infeasible ones
 *       are sorted by non-dominated sorting on two values to minimize: the constraint violation
 *       and the Tchebycheff value, computed with the weight vector of its subregion and the ideal
 *       point of the infeasible solutions. The fronts are added until there are at least N
 *       solutions, and the solutions of the last front with the largest constraint violation are
 *       removed (the first ones in case of a tie).
 * </ul>
 *
 * <p>The solutions are associated with the subregions on their objectives without normalization, as
 * in the code of the authors, although the paper normalizes them (Eq. 8). PlatEMO normalizes them
 * in the truncation of the feasible solutions, and ignores the zero distances. {@link
 * org.uma.jmetal.algorithm.multiobjective.ctaea.CTAEA} explains the reasons and the consequences.
 *
 * <p>Solutions are compared by identity, never with {@code equals}, and the order of the candidates
 * is kept; it only matters to break ties.
 *
 * @param <S> the type of the solutions
 */
public class ConvergenceArchiveUpdate<S extends Solution<?>> {
  private final double[][] weights;

  /**
   * Creates the update.
   *
   * @param weights the weight vectors; their number is the size of the archive
   */
  public ConvergenceArchiveUpdate(double[][] weights) {
    Check.notNull(weights, "weights");
    Check.that(weights.length > 0, "There must be at least one weight vector");
    this.weights = weights;
  }

  /**
   * Computes the new convergence archive.
   *
   * @param convergenceArchive the current archive (empty at the beginning)
   * @param offspring the new solutions, already evaluated
   * @return the new archive, with as many solutions as weight vectors if there are enough
   *     candidates (or all of them otherwise)
   */
  public List<S> update(List<S> convergenceArchive, List<S> offspring) {
    Check.notNull(convergenceArchive, "convergenceArchive");
    Check.notNull(offspring, "offspring");

    List<S> feasible = new ArrayList<>();
    List<S> infeasible = new ArrayList<>();
    for (List<S> list : List.of(convergenceArchive, offspring)) {
      for (S solution : list) {
        (ConstraintViolation.isFeasible(solution) ? feasible : infeasible).add(solution);
      }
    }

    int size = weights.length;
    List<S> result;
    if (feasible.size() == size) {
      result = feasible;
    } else if (feasible.size() > size) {
      result = selectAmongFeasible(feasible);
    } else {
      result = completeWithInfeasible(feasible, infeasible);
    }
    return result;
  }

  private List<S> selectAmongFeasible(List<S> feasible) {
    int[] fronts =
        NonDominatedSorting.frontNumbers(SolutionListUtils.getMatrixWithObjectiveValues(feasible));
    List<S> selected = new ArrayList<>();
    addFrontsUntilFull(feasible, fronts, selected);
    return selected.size() > weights.length ? truncate(selected) : selected;
  }

  /**
   * Removes solutions one at a time, always from the most crowded subregion, until there are as
   * many as weight vectors. The solutions do not move between subregions, so they are associated
   * only once.
   */
  private List<S> truncate(List<S> solutions) {
    double[][] objectives = SolutionListUtils.getMatrixWithObjectiveValues(solutions);
    int[] regions = Subregions.associate(objectives, weights);
    double[] tchebycheff = Subregions.tchebycheffInOwnSubregion(objectives, weights);

    List<List<Integer>> subregions = new ArrayList<>(weights.length);
    for (int region = 0; region < weights.length; region++) {
      subregions.add(new ArrayList<>());
    }
    for (int i = 0; i < regions.length; i++) {
      subregions.get(regions[i]).add(i);
    }

    boolean[] removed = new boolean[solutions.size()];
    for (int size = solutions.size(); size > weights.length; size--) {
      List<Integer> mostCrowded = subregions.get(0);
      for (List<Integer> subregion : subregions) {
        if (subregion.size() > mostCrowded.size()) {
          mostCrowded = subregion;
        }
      }
      Integer worst = worstSolution(mostCrowded, objectives, tchebycheff);
      mostCrowded.remove(worst);
      removed[worst] = true;
    }

    List<S> remaining = new ArrayList<>(weights.length);
    for (int i = 0; i < removed.length; i++) {
      if (!removed[i]) {
        remaining.add(solutions.get(i));
      }
    }
    return remaining;
  }

  /**
   * Returns the solution of a subregion that the truncation removes: among those with the smallest
   * distance to their nearest neighbour in the subregion, the one with the largest Tchebycheff
   * value.
   *
   * @param subregion the indexes of the solutions of the subregion (at least two)
   * @param objectives the objectives of all the solutions
   * @param tchebycheff the Tchebycheff values of all the solutions
   */
  private static Integer worstSolution(
      List<Integer> subregion, double[][] objectives, double[] tchebycheff) {
    Integer worst = subregion.get(0);
    double smallestDistance = distanceToNearestNeighbour(worst, subregion, objectives);
    for (Integer candidate : subregion.subList(1, subregion.size())) {
      double distance = distanceToNearestNeighbour(candidate, subregion, objectives);
      if (distance < smallestDistance
          || (distance == smallestDistance && tchebycheff[candidate] > tchebycheff[worst])) {
        worst = candidate;
        smallestDistance = distance;
      }
    }
    return worst;
  }

  /** The distance is zero if another solution of the subregion has the same objectives. */
  private static double distanceToNearestNeighbour(
      int solution, List<Integer> subregion, double[][] objectives) {
    double smallest = Double.POSITIVE_INFINITY;
    for (int other : subregion) {
      if (other != solution) {
        smallest = Math.min(smallest, euclideanDistance(objectives[solution], objectives[other]));
      }
    }
    return smallest;
  }

  private List<S> completeWithInfeasible(List<S> feasible, List<S> infeasible) {
    List<S> selected = new ArrayList<>(feasible);
    if (infeasible.isEmpty()) {
      return selected;
    }

    double[][] objectives = SolutionListUtils.getMatrixWithObjectiveValues(infeasible);
    double[] tchebycheff = Subregions.tchebycheffInOwnSubregion(objectives, weights);
    double[][] criteria = new double[infeasible.size()][];
    for (int i = 0; i < infeasible.size(); i++) {
      criteria[i] = new double[] {ConstraintViolation.of(infeasible.get(i)), tchebycheff[i]};
    }
    int[] fronts = NonDominatedSorting.frontNumbers(criteria);

    int lastFront = addFrontsUntilFull(infeasible, fronts, selected);
    if (selected.size() > weights.length) {
      List<S> last = new ArrayList<>();
      for (int i = 0; i < infeasible.size(); i++) {
        if (fronts[i] == lastFront) {
          last.add(infeasible.get(i));
        }
      }
      // A stable sort, as MATLAB's sort(CV, 'descend'): ties keep their order
      last.sort(Comparator.comparingDouble((S s) -> ConstraintViolation.of(s)).reversed());
      int excess = selected.size() - weights.length;
      for (S solution : last.subList(0, excess)) {
        removeByIdentity(selected, solution);
      }
    }
    return selected;
  }

  /**
   * Adds the solutions of the fronts 1, 2, ... to a list until it has at least as many solutions
   * as weight vectors (or all of them have been added).
   *
   * @return the number of the last front added
   */
  private int addFrontsUntilFull(List<S> solutions, int[] fronts, List<S> selected) {
    int maxFront = 0;
    for (int front : fronts) {
      maxFront = Math.max(maxFront, front);
    }
    int front = 0;
    while (front < maxFront && selected.size() < weights.length) {
      front++;
      for (int i = 0; i < solutions.size(); i++) {
        if (fronts[i] == front) {
          selected.add(solutions.get(i));
        }
      }
    }
    return front;
  }

  private static double euclideanDistance(double[] a, double[] b) {
    double sum = 0.0;
    for (int j = 0; j < a.length; j++) {
      double difference = a[j] - b[j];
      sum += difference * difference;
    }
    return Math.sqrt(sum);
  }

  private static <T> void removeByIdentity(List<T> list, T element) {
    for (int i = 0; i < list.size(); i++) {
      if (list.get(i) == element) {
        list.remove(i);
        return;
      }
    }
  }
}
