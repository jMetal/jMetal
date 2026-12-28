package org.uma.jmetal.auto.parameter.catalogue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.uma.jmetal.auto.parameter.CategoricalParameter;
import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.operator.mutation.impl.*;
import org.uma.jmetal.solution.binarysolution.BinarySolution;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.solution.permutationsolution.PermutationSolution;
import org.uma.jmetal.util.errorchecking.JMetalException;
import org.uma.jmetal.util.observable.ObservableEntity;

public class MutationParameter extends CategoricalParameter {
  private final List<NonUniformMutation> nonUniformMutations = new ArrayList<>();

  public MutationParameter(List<String> mutationOperators) {
    super("mutation", mutationOperators);
  }

  public MutationOperator<DoubleSolution> getDoubleSolutionParameter() {
    MutationOperator<DoubleSolution> result;
    int numberOfProblemVariables = (int) getNonConfigurableParameter("numberOfProblemVariables");
    double mutationProbability =
        (double) findGlobalParameter("mutationProbabilityFactor").value()
            / numberOfProblemVariables;
    RepairDoubleSolutionStrategyParameter repairDoubleSolution =
        (RepairDoubleSolutionStrategyParameter) findGlobalParameter("mutationRepairStrategy");

    switch (value()) {
      case "polynomial":
        Double distributionIndex =
            (Double) findSpecificParameter("polynomialMutationDistributionIndex").value();
        result =
            new PolynomialMutation(
                mutationProbability, distributionIndex, repairDoubleSolution.getParameter());
        break;
      case "linkedPolynomial":
        distributionIndex =
            (Double) findSpecificParameter("linkedPolynomialMutationDistributionIndex").value();
        result =
            new LinkedPolynomialMutation(
                mutationProbability, distributionIndex, repairDoubleSolution.getParameter());
        break;
      case "uniform":
        Double perturbation = (Double) findSpecificParameter("uniformMutationPerturbation").value();
        result =
            new UniformMutation(
                mutationProbability, perturbation, repairDoubleSolution.getParameter());
        break;
      case "nonUniform":
        perturbation = (Double) findSpecificParameter("nonUniformMutationPerturbation").value();
        int maxIterations = (Integer) getNonConfigurableParameter("maxIterations");
        NonUniformMutation nonUniformMutation =
            new NonUniformMutation(
                mutationProbability,
                perturbation,
                maxIterations,
                repairDoubleSolution.getParameter());
        nonUniformMutations.add(nonUniformMutation);
        result = nonUniformMutation;
        break;
      default:
        throw new JMetalException("Mutation operator does not exist: " + name());
    }
    return result;
  }

  /**
   * Makes the non-uniform mutations created since the last call to this method follow the progress
   * of the algorithm that uses them, as their strength decreases with the number of iterations. It
   * has no effect with the other mutation operators.
   *
   * @param algorithm the algorithm that uses the mutation
   * @param evaluationsPerIteration number of evaluations that count as an iteration, i.e., those
   *     used to compute the maximum number of iterations of the mutation
   */
  public void updateIterationsWith(
      ObservableEntity<Map<String, Object>> algorithm, int evaluationsPerIteration) {
    List<NonUniformMutation> mutations = List.copyOf(nonUniformMutations);
    nonUniformMutations.clear();
    if (!mutations.isEmpty()) {
      algorithm
          .observable()
          .register(
              (observable, data) -> {
                // The evaluation of the initial population is not an iteration
                int iteration = (int) data.get("EVALUATIONS") / evaluationsPerIteration - 1;
                mutations.forEach(mutation -> mutation.setCurrentIteration(Math.max(0, iteration)));
              });
    }
  }

  public MutationOperator<BinarySolution> getBinarySolutionParameter() {
    MutationOperator<BinarySolution> result;
    int numberOfBitsInASolution = (int) getNonConfigurableParameter("numberOfBitsInASolution");
    double mutationProbability =
        (double) findGlobalParameter("mutationProbabilityFactor").value() / numberOfBitsInASolution;

    if ("bitFlip".equals(value())) {
      result = new BitFlipMutation<>(mutationProbability);
    } else {
      throw new JMetalException("Mutation operator does not exist: " + name());
    }
    return result;
  }

  public MutationOperator<PermutationSolution<Integer>> getPermutationParameter() {
    MutationOperator<PermutationSolution<Integer>> result;

    double mutationProbability =
        (double) findGlobalParameter("mutationProbability").value() ;

    switch (value()) {
      case "swap":
        result = new PermutationSwapMutation<>(mutationProbability);
        break;
      case "displacement":
        result = new DisplacementMutation<>(mutationProbability);
        break;
      case "insert":
        result = new InsertMutation<>(mutationProbability);
        break;
      case "scramble":
        result = new ScrambleMutation<>(mutationProbability);
        break;
      case "inversion":
        result = new InversionMutation<>(mutationProbability);
        break;
      case "simpleInversion":
        result = new SimpleInversionMutation<>(mutationProbability);
        break;
      default:
        throw new JMetalException("Mutation operator does not exist: " + name());
    }

    return result;
  }

  @Override
  public String name() {
    return "mutation";
  }
}
