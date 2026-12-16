package org.uma.jmetal.component.algorithm.multiobjective;

import org.uma.jmetal.component.algorithm.EvolutionaryAlgorithm;
import org.uma.jmetal.component.catalogue.common.evaluation.Evaluation;
import org.uma.jmetal.component.catalogue.common.evaluation.impl.SequentialEvaluation;
import org.uma.jmetal.component.catalogue.common.solutionscreation.SolutionsCreation;
import org.uma.jmetal.component.catalogue.common.solutionscreation.impl.RandomSolutionsCreation;
import org.uma.jmetal.component.catalogue.common.termination.Termination;
import org.uma.jmetal.component.catalogue.common.termination.impl.TerminationByEvaluations;
import org.uma.jmetal.component.catalogue.ea.replacement.impl.PREAReplacement;
import org.uma.jmetal.component.catalogue.ea.selection.impl.PREASelection;
import org.uma.jmetal.component.catalogue.ea.variation.impl.PREAVariation;
import org.uma.jmetal.operator.crossover.CrossoverOperator;
import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.problem.Problem;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.util.errorchecking.Check;

/**
 * Builder of PREA (Promising-Region based EMO Algorithm), after J. Yuan, H. Liu, F. Gu, Q. Zhang
 * and Z. He, "Investigating the properties of indicators and an evolutionary many-objective
 * algorithm using promising regions", IEEE Transactions on Evolutionary Computation 25(1), 2021.
 *
 * <p>PREA uses the same number of parents, offspring and survivors ({@code populationSize}). Its
 * replacement and mating selection share state (the indicator matrix), so they are created
 * together by this builder. Constraint handling is not supported.
 *
 * <p>Known limitation: PREA has no mechanism to keep individuals in every region of the Pareto
 * front, so on problems with a strong bias, such as DTLZ4, a run can lose the range of a decision
 * variable needed to reach part of the front and converge to one of its edges (in the reference
 * implementation, 12 of 20 runs on DTLZ4 with three objectives). RVEA and NSGA-III, which keep
 * individuals in every niche defined by their reference vectors, do not show this behaviour.
 *
 * @param <S> solution type
 */
public class PREABuilder<S extends Solution<?>> {
  /** Probability of choosing the mating neighbour as partner, as in the reference code. */
  public static final double DEFAULT_PARTNER_PROBABILITY = 0.7;

  private final Problem<S> problem;
  private final int populationSize;
  private final CrossoverOperator<S> crossover;
  private final MutationOperator<S> mutation;
  private SolutionsCreation<S> createInitialPopulation;
  private Evaluation<S> evaluation;
  private Termination termination;
  private double partnerProbability;

  public PREABuilder(
      Problem<S> problem,
      int populationSize,
      CrossoverOperator<S> crossover,
      MutationOperator<S> mutation) {
    Check.notNull(problem, "problem");
    Check.that(populationSize > 1, "The population size must be greater than 1");
    this.problem = problem;
    this.populationSize = populationSize;
    this.crossover = crossover;
    this.mutation = mutation;
    this.createInitialPopulation = new RandomSolutionsCreation<>(problem, populationSize);
    this.evaluation = new SequentialEvaluation<>(problem);
    this.termination = new TerminationByEvaluations(25000);
    this.partnerProbability = DEFAULT_PARTNER_PROBABILITY;
  }

  public PREABuilder<S> setTermination(Termination termination) {
    Check.notNull(termination, "termination");
    this.termination = termination;
    return this;
  }

  public PREABuilder<S> setEvaluation(Evaluation<S> evaluation) {
    Check.notNull(evaluation, "evaluation");
    this.evaluation = evaluation;
    return this;
  }

  public PREABuilder<S> setCreateInitialPopulation(SolutionsCreation<S> solutionsCreation) {
    Check.notNull(solutionsCreation, "solutionsCreation");
    this.createInitialPopulation = solutionsCreation;
    return this;
  }

  /** Sets the probability of mating a solution with its neighbour instead of a random one. */
  public PREABuilder<S> setPartnerProbability(double partnerProbability) {
    Check.that(
        partnerProbability >= 0.0 && partnerProbability <= 1.0,
        "The partner probability must be in [0, 1]: " + partnerProbability);
    this.partnerProbability = partnerProbability;
    return this;
  }

  public EvolutionaryAlgorithm<S> build() {
    var replacement = new PREAReplacement<S>();
    var selection = new PREASelection<>(replacement, partnerProbability);
    var variation = new PREAVariation<>(populationSize, crossover, mutation);

    return new EvolutionaryAlgorithm<>(
        "PREA", createInitialPopulation, evaluation, termination, selection, variation, replacement);
  }
}
