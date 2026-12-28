package org.uma.jmetal.component.catalogue.ea.replacement.impl.prea;

import java.util.Arrays;

/**
 * Utilities to compute the ratio-based binary indicator I_infinity^r used by PREA.
 *
 * <p>Objectives are assumed to be strictly positive (see {@link #shift(double[][], double[])}).
 * Entry {@code [i][j]} of the matrix is {@code I(x_j | x_i)}; the diagonal is
 * {@link Double#POSITIVE_INFINITY}.
 */
public final class RatioIndicatorMatrix {
  /** Small constant added when shifting the objective space to the positive orthant. */
  public static final double EPSILON = 1e-6;

  private RatioIndicatorMatrix() {}

  /** Shifts the objectives to R+ computing {@code f - zmin + EPSILON}. */
  public static double[][] shift(double[][] objectives, double[] zmin) {
    var shifted = new double[objectives.length][];
    for (int i = 0; i < objectives.length; i++) {
      shifted[i] = new double[zmin.length];
      for (int q = 0; q < zmin.length; q++) {
        shifted[i][q] = objectives[i][q] - zmin[q] + EPSILON;
      }
    }
    return shifted;
  }

  /** Computes the indicator matrix of a set of (already shifted) objective vectors. */
  public static double[][] compute(double[][] shiftedObjectives) {
    int n = shiftedObjectives.length;
    var matrix = new double[n][n];
    for (int i = 0; i < n; i++) {
      var fi = shiftedObjectives[i];
      for (int j = 0; j < n; j++) {
        if (i == j) {
          matrix[i][j] = Double.POSITIVE_INFINITY;
          continue;
        }
        var fj = shiftedObjectives[j];
        double maxRatio = Double.NEGATIVE_INFINITY;
        double maxInverseRatio = Double.NEGATIVE_INFINITY;
        for (int q = 0; q < fi.length; q++) {
          maxRatio = Math.max(maxRatio, fj[q] / fi[q] - 1.0);
          maxInverseRatio = Math.max(maxInverseRatio, fi[q] / fj[q] - 1.0);
        }
        matrix[i][j] = maxRatio <= 0 ? -maxInverseRatio : maxRatio;
      }
    }
    return matrix;
  }

  /** Index of the first minimum of a row (0 if all values are infinite, as in MATLAB). */
  public static int argMin(double[] row) {
    int best = 0;
    for (int j = 1; j < row.length; j++) {
      if (row[j] < row[best]) {
        best = j;
      }
    }
    return best;
  }

  /** Fitness of each solution: the minimum of its row. */
  public static double[] fitness(double[][] matrix) {
    return Arrays.stream(matrix).mapToDouble(row -> row[argMin(row)]).toArray();
  }

  /** Returns the submatrix defined by the given (ordered) indices. */
  public static double[][] subMatrix(double[][] matrix, int[] indices) {
    var result = new double[indices.length][indices.length];
    for (int i = 0; i < indices.length; i++) {
      for (int j = 0; j < indices.length; j++) {
        result[i][j] = matrix[indices[i]][indices[j]];
      }
    }
    return result;
  }
}
