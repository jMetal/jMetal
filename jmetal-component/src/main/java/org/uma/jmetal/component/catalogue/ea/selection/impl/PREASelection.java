package org.uma.jmetal.component.catalogue.ea.selection.impl;

import java.util.ArrayList;
import java.util.List;
import org.uma.jmetal.component.catalogue.ea.replacement.impl.PREAReplacement;
import org.uma.jmetal.component.catalogue.ea.selection.Selection;
import org.uma.jmetal.solution.Solution;
import org.uma.jmetal.util.errorchecking.Check;
import org.uma.jmetal.util.pseudorandom.BoundedRandomGenerator;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;
import org.uma.jmetal.util.pseudorandom.RandomGenerator;

/**
 * Mating selection of PREA. Every solution is paired with a partner: with probability
 * {@code partnerProbability} its mating neighbour (the solution that minimises its row in the
 * indicator matrix kept by the {@link PREAReplacement}), otherwise a random solution.
 *
 * <p>The result has {@code 2 * population.size()} elements arranged as consecutive pairs
 * {@code [x_0, partner_0, x_1, partner_1, ...]}, to be consumed by a PREA variation.
 *
 * @param <S> solution type
 */
public class PREASelection<S extends Solution<?>> implements Selection<S> {
  private final PREAReplacement<S> replacement;
  private final double partnerProbability;
  private final RandomGenerator<Double> probabilityGenerator;
  private final BoundedRandomGenerator<Integer> indexGenerator;

  public PREASelection(PREAReplacement<S> replacement, double partnerProbability) {
    this(
        replacement,
        partnerProbability,
        JMetalRandom.getInstance()::nextDouble,
        JMetalRandom.getInstance()::nextInt);
  }

  public PREASelection(
      PREAReplacement<S> replacement,
      double partnerProbability,
      RandomGenerator<Double> probabilityGenerator,
      BoundedRandomGenerator<Integer> indexGenerator) {
    Check.notNull(replacement, "replacement");
    Check.that(
        partnerProbability >= 0.0 && partnerProbability <= 1.0,
        "The partner probability must be in [0, 1]: " + partnerProbability);
    this.replacement = replacement;
    this.partnerProbability = partnerProbability;
    this.probabilityGenerator = probabilityGenerator;
    this.indexGenerator = indexGenerator;
  }

  @Override
  public List<S> select(List<S> solutionList) {
    Check.that(!solutionList.isEmpty(), "The solution list is empty");

    var neighbors = replacement.matingNeighbors(solutionList);
    var matingPool = new ArrayList<S>(2 * solutionList.size());
    for (int i = 0; i < solutionList.size(); i++) {
      int partner =
          probabilityGenerator.getRandomValue() < partnerProbability
              ? neighbors[i]
              : indexGenerator.getRandomValue(0, solutionList.size() - 1);
      matingPool.add(solutionList.get(i));
      matingPool.add(solutionList.get(partner));
    }
    return matingPool;
  }
}
