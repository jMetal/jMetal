package org.uma.jmetal.component.catalogue.ea.replacement.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
import org.uma.jmetal.component.catalogue.ea.replacement.Replacement;
import org.uma.jmetal.component.catalogue.ea.replacement.impl.prea.RatioIndicatorMatrix;
import org.uma.jmetal.solution.Solution;

/**
 * Replacement component of PREA (Promising-Region based EMO Algorithm), after Yuan, Liu, Gu,
 * Zhang and He, IEEE TEVC 25(1), 2021.
 *
 * <p>The implementation follows the reference code in PlatEMO rather than the paper where they
 * differ: nondominated solutions are those with fitness {@code >= 0}, and the promising region is
 * normalised by dividing by its upper bound (no subtraction of the lower bound). The ideal point
 * is accumulated over the whole run.
 *
 * <p>The component is stateful: it keeps the ideal point and the indicator matrix of the last
 * population it returned, which the mating strategy needs to find each solution's neighbour.
 */
public class PREAReplacement<S extends Solution<?>> implements Replacement<S> {
  private double[] zmin;
  private double[][] lastMatrix;
  private List<S> lastPopulation;

  @Override
  public List<S> replace(List<S> population, List<S> offspringPopulation) {
    var joint = new ArrayList<S>(population.size() + offspringPopulation.size());
    joint.addAll(population);
    joint.addAll(offspringPopulation);
    int n = population.size();

    updateIdealPoint(joint);
    var shifted = RatioIndicatorMatrix.shift(objectivesOf(joint), zmin);
    var matrix = RatioIndicatorMatrix.compute(shifted);
    var fitness = RatioIndicatorMatrix.fitness(matrix);

    int[] level1 = IntStream.range(0, joint.size()).filter(i -> fitness[i] >= 0).toArray();

    int[] survivors;
    double[][] survivorsMatrix;
    if (level1.length <= n) {
      survivors = fittestFirst(fitness, n);
      survivorsMatrix = RatioIndicatorMatrix.subMatrix(matrix, survivors);
    } else {
      var level1Matrix = RatioIndicatorMatrix.subMatrix(matrix, level1);
      var level1Objectives = Arrays.stream(level1).mapToObj(i -> shifted[i]).toArray(double[][]::new);

      var zmax = upperBound(level1Objectives, bestIndividuals(level1Matrix, n));
      int[] candidates = insideRegion(level1Objectives, zmax);
      var candidatesMatrix = RatioIndicatorMatrix.subMatrix(level1Matrix, candidates);
      var candidateObjectives =
          Arrays.stream(candidates)
              .mapToObj(i -> divide(level1Objectives[i], zmax))
              .toArray(double[][]::new);

      int[] kept = parallelDistanceTruncation(candidatesMatrix, candidateObjectives, n);
      survivors = Arrays.stream(kept).map(i -> level1[candidates[i]]).toArray();
      survivorsMatrix = RatioIndicatorMatrix.subMatrix(candidatesMatrix, kept);
    }

    var result = Arrays.stream(survivors).mapToObj(joint::get).toList();
    lastPopulation = new ArrayList<>(result);
    lastMatrix = survivorsMatrix;
    return new ArrayList<>(result);
  }

  /**
   * Returns, for each solution of the given population, the index of its mating neighbour (the
   * solution that minimises the indicator row). The population must be the one returned by the
   * last call to {@link #replace}; otherwise, or in the first generation, the matrix is
   * recomputed from the population.
   */
  public int[] matingNeighbors(List<S> population) {
    if (lastPopulation == null || !sameElements(lastPopulation, population)) {
      updateIdealPoint(population);
      lastMatrix =
          RatioIndicatorMatrix.compute(
              RatioIndicatorMatrix.shift(objectivesOf(population), zmin));
      lastPopulation = new ArrayList<>(population);
    }
    return Arrays.stream(lastMatrix).mapToInt(RatioIndicatorMatrix::argMin).toArray();
  }

  /** Upper bound of the promising region: component-wise maximum of the best individuals. */
  private static double[] upperBound(double[][] objectives, int[] best) {
    var zmax = new double[objectives[0].length];
    Arrays.fill(zmax, Double.NEGATIVE_INFINITY);
    for (int i : best) {
      for (int q = 0; q < zmax.length; q++) {
        zmax[q] = Math.max(zmax[q], objectives[i][q]);
      }
    }
    return zmax;
  }

  /** Indices of the solutions that lie inside the promising region. */
  private static int[] insideRegion(double[][] objectives, double[] zmax) {
    return IntStream.range(0, objectives.length)
        .filter(i -> IntStream.range(0, zmax.length).allMatch(q -> zmax[q] >= objectives[i][q]))
        .toArray();
  }

  /** Algorithm 1: the N individuals that remain after deleting the worst one at a time. */
  private int[] bestIndividuals(double[][] matrix, int n) {
    int size = matrix.length;
    var work = new double[size][];
    for (int i = 0; i < size; i++) {
      work[i] = matrix[i].clone();
    }
    var values = new double[size];
    var neighbor = new int[size];
    for (int i = 0; i < size; i++) {
      neighbor[i] = RatioIndicatorMatrix.argMin(work[i]);
      values[i] = work[i][neighbor[i]];
    }
    var deleted = new boolean[size];
    for (int step = 0; step < size - n; step++) {
      int worst = RatioIndicatorMatrix.argMin(values);
      deleted[worst] = true;
      Arrays.fill(work[worst], Double.POSITIVE_INFINITY);
      for (int i = 0; i < size; i++) {
        work[i][worst] = Double.POSITIVE_INFINITY;
      }
      for (int i = 0; i < size; i++) {
        if (neighbor[i] == worst) {
          neighbor[i] = RatioIndicatorMatrix.argMin(work[i]);
          values[i] = work[i][neighbor[i]];
        }
      }
      values[worst] = Double.POSITIVE_INFINITY;
    }
    return IntStream.range(0, size).filter(i -> !deleted[i]).toArray();
  }

  /** Algorithm 2: removes, among the two closest solutions, the one with the lowest fitness. */
  private int[] parallelDistanceTruncation(double[][] matrix, double[][] objectives, int n) {
    int size = matrix.length;
    int m = objectives[0].length;
    var indicator = new double[size][];
    for (int i = 0; i < size; i++) {
      indicator[i] = matrix[i].clone();
    }
    var distance = new double[size][size];
    for (int i = 0; i < size; i++) {
      for (int j = 0; j < size; j++) {
        distance[i][j] = i == j ? Double.POSITIVE_INFINITY : parallelDistance(objectives[i], objectives[j], m);
      }
    }
    var irNeighbor = new int[size];
    var irValues = new double[size];
    var disNeighbor = new int[size];
    var disValues = new double[size];
    for (int i = 0; i < size; i++) {
      irNeighbor[i] = RatioIndicatorMatrix.argMin(indicator[i]);
      irValues[i] = indicator[i][irNeighbor[i]];
      disNeighbor[i] = RatioIndicatorMatrix.argMin(distance[i]);
      disValues[i] = distance[i][disNeighbor[i]];
    }

    var deleted = new boolean[size];
    for (int step = 0; step < size - n; step++) {
      int first = RatioIndicatorMatrix.argMin(disValues);
      int second = disNeighbor[first];
      int k = irValues[first] < irValues[second] ? first : second;
      deleted[k] = true;

      Arrays.fill(distance[k], Double.POSITIVE_INFINITY);
      Arrays.fill(indicator[k], Double.POSITIVE_INFINITY);
      for (int i = 0; i < size; i++) {
        distance[i][k] = Double.POSITIVE_INFINITY;
        indicator[i][k] = Double.POSITIVE_INFINITY;
      }
      for (int i = 0; i < size; i++) {
        if (disNeighbor[i] == k) {
          disNeighbor[i] = RatioIndicatorMatrix.argMin(distance[i]);
          disValues[i] = distance[i][disNeighbor[i]];
        }
        if (irNeighbor[i] == k) {
          irNeighbor[i] = RatioIndicatorMatrix.argMin(indicator[i]);
          irValues[i] = indicator[i][irNeighbor[i]];
        }
      }
      for (int i = 0; i < size; i++) {
        if (deleted[i]) {
          disValues[i] = Double.POSITIVE_INFINITY;
        }
      }
    }
    return IntStream.range(0, size).filter(i -> !deleted[i]).toArray();
  }

  private static double parallelDistance(double[] a, double[] b, int m) {
    double squares = 0.0;
    double sum = 0.0;
    for (int q = 0; q < m; q++) {
      double delta = b[q] - a[q];
      squares += delta * delta;
      sum += delta;
    }
    return Math.sqrt(Math.max(0.0, squares - sum * sum / m));
  }

  /** Indices of the n solutions with the highest fitness (ties broken by index). */
  private static int[] fittestFirst(double[] fitness, int n) {
    return IntStream.range(0, fitness.length)
        .boxed()
        .sorted((a, b) -> Double.compare(fitness[b], fitness[a]))
        .limit(n)
        .mapToInt(Integer::intValue)
        .toArray();
  }

  private void updateIdealPoint(List<S> solutions) {
    for (var solution : solutions) {
      var objectives = solution.objectives();
      if (zmin == null) {
        zmin = objectives.clone();
      }
      for (int q = 0; q < zmin.length; q++) {
        zmin[q] = Math.min(zmin[q], objectives[q]);
      }
    }
  }

  private static double[] divide(double[] values, double[] divisors) {
    var result = new double[values.length];
    for (int q = 0; q < values.length; q++) {
      result[q] = values[q] / divisors[q];
    }
    return result;
  }

  private double[][] objectivesOf(List<S> solutions) {
    return solutions.stream().map(s -> s.objectives().clone()).toArray(double[][]::new);
  }

  private boolean sameElements(List<S> a, List<S> b) {
    if (a.size() != b.size()) {
      return false;
    }
    for (int i = 0; i < a.size(); i++) {
      if (a.get(i) != b.get(i)) {
        return false;
      }
    }
    return true;
  }
}
