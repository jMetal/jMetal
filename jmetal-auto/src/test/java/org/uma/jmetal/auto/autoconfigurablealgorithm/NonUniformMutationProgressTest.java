package org.uma.jmetal.auto.autoconfigurablealgorithm;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.auto.parameter.RealParameter;
import org.uma.jmetal.auto.parameter.catalogue.MutationParameter;
import org.uma.jmetal.auto.parameter.catalogue.RepairDoubleSolutionStrategyParameter;
import org.uma.jmetal.operator.mutation.impl.NonUniformMutation;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.observable.Observable;
import org.uma.jmetal.util.observable.impl.DefaultObservable;

@DisplayName("Unit tests for the progress of the non-uniform mutation")
class NonUniformMutationProgressTest {
  private static final int POPULATION_SIZE = 20;
  private static final int MAX_ITERATIONS = 10;

  @Nested
  @DisplayName("When the algorithm notifies its progress")
  class WhenTheAlgorithmNotifiesItsProgress {
    private MutationParameter mutationParameter;
    private Observable<Map<String, Object>> observable;

    @BeforeEach
    void setUp() {
      mutationParameter = new MutationParameter(List.of("polynomial", "nonUniform"));
      mutationParameter.addGlobalParameter(
          new RealParameter("mutationProbabilityFactor", 0.0, 2.0));
      mutationParameter.addGlobalParameter(
          new RepairDoubleSolutionStrategyParameter("mutationRepairStrategy", List.of("bounds")));
      mutationParameter.addSpecificParameter(
          "polynomial", new RealParameter("polynomialMutationDistributionIndex", 5.0, 400.0));
      mutationParameter.addSpecificParameter(
          "nonUniform", new RealParameter("nonUniformMutationPerturbation", 0.0, 1.0));
      mutationParameter.addNonConfigurableParameter("numberOfProblemVariables", 30);
      mutationParameter.addNonConfigurableParameter("maxIterations", MAX_ITERATIONS);
      observable = new DefaultObservable<>("algorithm");
    }

    @Test
    @DisplayName("given a non-uniform mutation, when notified, then its iteration is updated")
    void givenANonUniformMutation_whenNotified_thenItsIterationIsUpdated() {
      // Arrange
      NonUniformMutation mutation = nonUniformMutation();
      mutationParameter.updateIterationsWith(() -> observable, POPULATION_SIZE);

      // Act and assert
      assertThat(mutation.getCurrentIteration()).isZero();
      notifyEvaluations(2 * POPULATION_SIZE);
      assertThat(mutation.getCurrentIteration()).isEqualTo(1);
      notifyEvaluations(MAX_ITERATIONS * POPULATION_SIZE);
      assertThat(mutation.getCurrentIteration()).isEqualTo(MAX_ITERATIONS - 1);
    }

    @Test
    @DisplayName("given less evaluations than an iteration, when notified, then the iteration is 0")
    void givenLessEvaluationsThanAnIteration_whenNotified_thenTheIterationIsZero() {
      // Arrange
      NonUniformMutation mutation = nonUniformMutation();
      mutationParameter.updateIterationsWith(() -> observable, POPULATION_SIZE);

      // Act
      notifyEvaluations(POPULATION_SIZE - 1);

      // Assert
      assertThat(mutation.getCurrentIteration()).isZero();
    }

    @Test
    @DisplayName("given two algorithms, when one notifies, then only its mutation is updated")
    void givenTwoAlgorithms_whenOneNotifies_thenOnlyItsMutationIsUpdated() {
      // Arrange
      NonUniformMutation first = nonUniformMutation();
      mutationParameter.updateIterationsWith(() -> observable, POPULATION_SIZE);
      NonUniformMutation second = nonUniformMutation();
      Observable<Map<String, Object>> other = new DefaultObservable<>("other");
      mutationParameter.updateIterationsWith(() -> other, POPULATION_SIZE);

      // Act
      notifyEvaluations(5 * POPULATION_SIZE);

      // Assert
      assertThat(first.getCurrentIteration()).isEqualTo(4);
      assertThat(second.getCurrentIteration()).isZero();
    }

    private NonUniformMutation nonUniformMutation() {
      mutationParameter.parse(
          ("--mutation nonUniform --mutationProbabilityFactor 1.0 --mutationRepairStrategy bounds"
                  + " --nonUniformMutationPerturbation 0.5")
              .split(" "));
      return (NonUniformMutation) mutationParameter.getDoubleSolutionParameter();
    }

    private void notifyEvaluations(int evaluations) {
      observable.setChanged();
      observable.notifyObservers(Map.of("EVALUATIONS", evaluations));
    }
  }

  @Nested
  @DisplayName("When running an auto-configurable algorithm")
  class WhenRunningAnAutoConfigurableAlgorithm {
    private static final String COMMON =
        "--problemName org.uma.jmetal.problem.multiobjective.zdt.ZDT1"
            + " --referenceFrontFileName ZDT1.csv --randomGeneratorSeed 1"
            + " --maximumNumberOfEvaluations 1000 --mutation nonUniform"
            + " --mutationProbabilityFactor 1.0 --mutationRepairStrategy bounds";
    private static final String EVOLUTIONARY =
        " --createInitialSolutions random --variation crossoverAndMutationVariation"
            + " --crossover SBX --crossoverProbability 0.9 --crossoverRepairStrategy bounds"
            + " --sbxDistributionIndex 20.0";
    private static final String TOURNAMENT = " --selection tournament --selectionTournamentSize 2";

    static Stream<Arguments> algorithms() {
      return Stream.of(
          Arguments.of(
              "NSGA-II",
              EVOLUTIONARY
                  + TOURNAMENT
                  + " --algorithmResult population --populationSize 20"
                  + " --offspringPopulationSize 20 --rankingForSelection dominanceRanking"
                  + " --densityEstimatorForSelection crowdingDistance"),
          Arguments.of(
              "SMS-EMOA",
              EVOLUTIONARY
                  + TOURNAMENT
                  + " --algorithmResult population --populationSize 20"
                  + " --offspringPopulationSize 1"),
          Arguments.of(
              "AGE-MOEA",
              EVOLUTIONARY
                  + TOURNAMENT
                  + " --populationSize 20 --offspringPopulationSize 20 --algorithmVariant agemoea"
                  + " --environmentalSelection agemoea --replacement agemoeaReplacement"),
          Arguments.of(
              "RVEA",
              EVOLUTIONARY
                  + " --algorithmResult population --offspringPopulationSize 20"
                  + " --selection random --replacement rvea --alpha 2.0 --fr 0.1"),
          Arguments.of(
              "MOEA/D",
              EVOLUTIONARY
                  + " --algorithmResult population --populationSize 20"
                  + " --sequenceGenerator integerSequence --normalizeObjectives FALSE"
                  + " --neighborhoodSize 5 --maximumNumberOfReplacedSolutions 2"
                  + " --aggregationFunction penaltyBoundaryIntersection --pbiTheta 5.0"
                  + " --neighborhoodSelectionProbability 0.9"
                  + " --selection populationAndNeighborhoodMatingPoolSelection"),
          Arguments.of(
              "MOPSO",
              " --algorithmResult leaderArchive --swarmSize 20 --archiveSize 20"
                  + " --swarmInitialization random"
                  + " --velocityInitialization defaultVelocityInitialization"
                  + " --leaderArchive crowdingDistanceArchive"
                  + " --localBestInitialization defaultLocalBestInitialization"
                  + " --globalBestInitialization defaultGlobalBestInitialization"
                  + " --globalBestSelection tournament --selectionTournamentSize 2"
                  + " --perturbation frequencySelectionMutationBasedPerturbation"
                  + " --frequencyOfApplicationOfMutationOperator 2"
                  + " --positionUpdate defaultPositionUpdate"
                  + " --velocityChangeWhenLowerLimitIsReached -1.0"
                  + " --velocityChangeWhenUpperLimitIsReached -1.0"
                  + " --globalBestUpdate defaultGlobalBestUpdate"
                  + " --localBestUpdate defaultLocalBestUpdate"
                  + " --velocityUpdate constrainedVelocityUpdate"
                  + " --inertiaWeightComputingStrategy randomSelectedValue"
                  + " --c1Min 1.5 --c1Max 2.5 --c2Min 1.5 --c2Max 2.5"
                  + " --weightMin 0.1 --weightMax 0.5"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("algorithms")
    @DisplayName("given two perturbations, when running with a seed, then the results differ")
    void givenTwoPerturbations_whenRunning_thenTheResultsDiffer(String name, String parameters) {
      // Act: the perturbation has no effect if the mutation stays in the iteration 0
      List<List<Double>> low = run(name, parameters, 0.1);
      List<List<Double>> lowAgain = run(name, parameters, 0.1);
      List<List<Double>> high = run(name, parameters, 0.9);

      // Assert
      assertThat(lowAgain).isEqualTo(low);
      assertThat(high).isNotEqualTo(low);
    }

    private List<List<Double>> run(String name, String parameters, double perturbation) {
      String[] arguments =
          (COMMON + " --nonUniformMutationPerturbation " + perturbation + parameters).split(" +");
      List<DoubleSolution> result =
          switch (name) {
            case "NSGA-II" -> {
              var auto = new AutoNSGAII();
              auto.parse(arguments);
              yield resultOf(auto.create());
            }
            case "SMS-EMOA" -> {
              var auto = new AutoSMSEMOA();
              auto.parse(arguments);
              yield resultOf(auto.create());
            }
            case "AGE-MOEA" -> {
              var auto = new AutoAGEMOEA();
              auto.parse(arguments);
              yield resultOf(auto.create());
            }
            case "RVEA" -> {
              var auto = new AutoRVEA();
              auto.parse(arguments);
              yield resultOf(auto.create());
            }
            case "MOEA/D" -> {
              var auto = new AutoMOEAD();
              auto.parse(arguments);
              yield resultOf(auto.create());
            }
            case "MOPSO" -> {
              var auto = new AutoMOPSO();
              auto.parse(arguments);
              yield resultOf(auto.create());
            }
            default -> throw new IllegalArgumentException(name);
          };
      return result.stream().map(solution -> List.copyOf(solution.variables())).toList();
    }

    private static List<DoubleSolution> resultOf(Algorithm<List<DoubleSolution>> algorithm) {
      algorithm.run();
      return algorithm.result();
    }
  }
}
