package org.uma.jmetal.component.catalogue.ea.variation.impl;

import java.util.ArrayList;
import java.util.List;
import org.uma.jmetal.component.catalogue.ea.variation.Variation;
import org.uma.jmetal.operator.crossover.CrossoverOperator;
import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.util.errorchecking.Check;

/**
 * Variation of PREA: each consecutive pair of the mating pool yields exactly one offspring, which
 * is then mutated. Unlike {@link CrossoverAndMutationVariation}, which keeps both children, this
 * reproduces the "half" genetic operator of the reference implementation, where N pairs produce N
 * offspring.
 *
 * <p>The offspring is the second child of the crossover. In the SBX of the reference
 * implementation the first parent (the solution being evolved) keeps its value in the variables
 * that are not crossed, and the partner only contributes through the crossed ones. In jMetal's
 * {@link org.uma.jmetal.operator.crossover.impl.SBXCrossover} those variables are exchanged
 * between the children, so the child that keeps the genes of the first parent is the second one.
 * Using the first child makes the offspring resemble the partner instead, which changes the
 * behaviour of the algorithm noticeably (e.g. on WFG2 most runs lose part of the disconnected
 * Pareto front). A crossover operator used with this variation should follow the same convention.
 *
 * @param <S> solution type
 */
public class PREAVariation<S extends Solution<?>> implements Variation<S> {
  private final CrossoverOperator<S> crossover;
  private final MutationOperator<S> mutation;
  private final int offspringPopulationSize;

  public PREAVariation(
      int offspringPopulationSize, CrossoverOperator<S> crossover, MutationOperator<S> mutation) {
    Check.that(offspringPopulationSize > 0, "The offspring population size must be positive");
    Check.that(
        crossover.numberOfRequiredParents() == 2, "PREA requires a crossover with two parents");
    this.offspringPopulationSize = offspringPopulationSize;
    this.crossover = crossover;
    this.mutation = mutation;
  }

  @Override
  public List<S> variate(List<S> population, List<S> matingPool) {
    Check.that(
        matingPool.size() >= matingPoolSize(),
        "The mating pool has " + matingPool.size() + " solutions instead of " + matingPoolSize());

    var offspring = new ArrayList<S>(offspringPopulationSize);
    for (int i = 0; i < offspringPopulationSize; i++) {
      var children = crossover.execute(List.of(matingPool.get(2 * i), matingPool.get(2 * i + 1)));
      var child = children.get(children.size() > 1 ? 1 : 0);
      mutation.execute(child);
      offspring.add(child);
    }
    return offspring;
  }

  @Override
  public int matingPoolSize() {
    return 2 * offspringPopulationSize;
  }

  @Override
  public int offspringPopulationSize() {
    return offspringPopulationSize;
  }
}
