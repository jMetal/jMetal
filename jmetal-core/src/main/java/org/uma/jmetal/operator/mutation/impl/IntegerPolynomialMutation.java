package org.uma.jmetal.operator.mutation.impl;

import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.problem.integerproblem.IntegerProblem;
import org.uma.jmetal.solution.doublesolution.repairsolution.RepairDoubleSolution;
import org.uma.jmetal.solution.doublesolution.repairsolution.impl.RepairDoubleSolutionWithBoundValue;
import org.uma.jmetal.solution.integersolution.IntegerSolution;
import org.uma.jmetal.util.bounds.Bounds;
import org.uma.jmetal.util.errorchecking.JMetalException;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;
import org.uma.jmetal.util.pseudorandom.RandomGenerator;

/**
 * This class implements a polynomial mutation operator to be applied to Integer solutions
 *
 * If the lower and upper bounds of a variable are the same, no mutation is carried out and the
 * bound value is returned.
 *
 * Otherwise, the result is rounded to the nearest integer and a mutated variable always changes its
 * value: if the rounding leaves it as it was, the variable moves by 1 in the direction of the
 * mutation, or in the opposite one if it is at that bound.
 *
 * A {@link RepairDoubleSolution} object is used to decide the strategy to apply when a value is out
 * of range.
 *
 * @author Antonio J. Nebro
 */
@SuppressWarnings("serial")
public class IntegerPolynomialMutation implements MutationOperator<IntegerSolution> {
  private static final double DEFAULT_PROBABILITY = 0.01 ;
  private static final double DEFAULT_DISTRIBUTION_INDEX = 20.0 ;

  private double distributionIndex ;
  private double mutationProbability ;
  private RepairDoubleSolution solutionRepair ;

  private RandomGenerator<Double> randomGenerator ;

  /**
   * Constructor
   * @param mutationProbability
   */
  public IntegerPolynomialMutation(double mutationProbability) {
    this(mutationProbability, DEFAULT_DISTRIBUTION_INDEX) ;
}

  /** Constructor */
  public IntegerPolynomialMutation() {
    this(DEFAULT_PROBABILITY, DEFAULT_DISTRIBUTION_INDEX) ;
  }

  /** Constructor */
  public IntegerPolynomialMutation(IntegerProblem problem, double distributionIndex) {
    this(1.0/problem.numberOfVariables(), distributionIndex) ;
  }

  /** Constructor */
  public IntegerPolynomialMutation(double mutationProbability, double distributionIndex) {
    this(mutationProbability, distributionIndex, new RepairDoubleSolutionWithBoundValue()) ;
  }

  /** Constructor */
  public IntegerPolynomialMutation(double mutationProbability, double distributionIndex,
      RepairDoubleSolution solutionRepair) {
	  this(mutationProbability, distributionIndex, solutionRepair, () -> JMetalRandom.getInstance().nextDouble());
  }

  /** Constructor */
  public IntegerPolynomialMutation(double mutationProbability, double distributionIndex,
      RepairDoubleSolution solutionRepair, RandomGenerator<Double> randomGenerator) {
    if (!(mutationProbability >= 0 && mutationProbability <= 1)) {
      throw new JMetalException("Mutation probability is not in [0, 1]: " + mutationProbability) ;
    } else if (!(distributionIndex >= 0)) {
      throw new JMetalException("Distribution index is negative or NaN: " + distributionIndex);
    }
    this.mutationProbability = mutationProbability;
    this.distributionIndex = distributionIndex;
    this.solutionRepair  = solutionRepair ;

    this.randomGenerator = randomGenerator ;
  }

  /* Getters */
  @Override
  public double mutationProbability() {
    return mutationProbability;
  }

  public double getDistributionIndex() {
    return distributionIndex;
  }

  /* Setters */
  public void setDistributionIndex(double distributionIndex) {
    this.distributionIndex = distributionIndex;
  }

  public void setMutationProbability(double mutationProbability) {
    this.mutationProbability = mutationProbability;
  }

  /** Execute() method */
  public IntegerSolution execute(IntegerSolution solution) throws JMetalException {
    if (null == solution) {
      throw new JMetalException("Null parameter") ;
    }

    doMutation(mutationProbability, solution);
    return solution;
  }

  /** Perform the mutation operation */
  private void doMutation(double probability, IntegerSolution solution) {
    Double rnd, delta1, delta2, mutPow, deltaq;
    double y, yl, yu, val, xy;

    for (int i = 0; i < solution.variables().size(); i++) {
      if (randomGenerator.getRandomValue() <= probability) {
        y = (double)solution.variables().get(i);
        Bounds<Integer> bounds = solution.getBounds(i);
        yl = (double)bounds.getLowerBound() ;
        yu = (double)bounds.getUpperBound() ;
        if (yl == yu) {
          y = yl ;
        } else {
          delta1 = (y - yl) / (yu - yl);
          delta2 = (yu - y) / (yu - yl);
          rnd = randomGenerator.getRandomValue();
          mutPow = 1.0 / (distributionIndex + 1.0);
          if (rnd <= 0.5) {
            xy = 1.0 - delta1;
            val = 2.0 * rnd + (1.0 - 2.0 * rnd) * (Math.pow(xy, distributionIndex + 1.0));
            deltaq = Math.pow(val, mutPow) - 1.0;
          } else {
            xy = 1.0 - delta2;
            val = 2.0 * (1.0 - rnd) + 2.0 * (rnd - 0.5) * (Math.pow(xy, distributionIndex + 1.0));
            deltaq = 1.0 - Math.pow(val, mutPow);
          }
          y = y + deltaq * (yu - yl);
          y = solutionRepair.repairSolutionVariableValue(y, yl, yu);
          if (Math.round(y) == solution.variables().get(i)) {
            y = neighbor(solution.variables().get(i), rnd <= 0.5, bounds);
          }
        }
        solution.variables().set(i, (int) Math.round(y));
      }
    }
  }

  /**
   * Returns the value at distance 1 in the given direction, or in the opposite one if the value is
   * at that bound. The bounds must be different.
   */
  private static int neighbor(int value, boolean decrease, Bounds<Integer> bounds) {
    if (decrease) {
      return value > bounds.getLowerBound() ? value - 1 : value + 1;
    }
    return value < bounds.getUpperBound() ? value + 1 : value - 1;
  }
}
