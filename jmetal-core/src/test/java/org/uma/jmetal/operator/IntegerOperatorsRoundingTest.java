package org.uma.jmetal.operator;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.uma.jmetal.operator.crossover.impl.IntegerSBXCrossover;
import org.uma.jmetal.operator.mutation.impl.IntegerPolynomialMutation;
import org.uma.jmetal.solution.doublesolution.repairsolution.impl.RepairDoubleSolutionWithBoundValue;
import org.uma.jmetal.solution.integersolution.IntegerSolution;
import org.uma.jmetal.solution.integersolution.impl.DefaultIntegerSolution;
import org.uma.jmetal.util.bounds.Bounds;
import org.uma.jmetal.util.pseudorandom.RandomGenerator;

@DisplayName("Unit tests for the rounding of the integer versions of SBX and polynomial mutation")
class IntegerOperatorsRoundingTest {

  private static final int NUMBER_OF_RANDOM_VALUES = 1000;
  private static final double DISTRIBUTION_INDEX = 20.0;

  @Nested
  @DisplayName("When mutating with the integer polynomial mutation")
  class WhenMutatingWithTheIntegerPolynomialMutation {

    @ParameterizedTest(name = "bounds [{0}, {1}], value {2}")
    @DisplayName(
        "given a value and its mirror image in the range, when mutating with mirrored random"
            + " values, then the results are mirrored")
    @CsvSource({"0, 100, 50", "0, 100, 100", "0, 4, 2", "-100, 0, -50"})
    void givenAValueAndItsMirrorImage_whenMutating_thenTheResultsAreMirrored(
        int lower, int upper, int value) {
      for (int i = 0; i < NUMBER_OF_RANDOM_VALUES; i++) {
        // Arrange
        double randomValue = (i + 0.5) / NUMBER_OF_RANDOM_VALUES;

        // Act
        int mutated = mutate(lower, upper, value, randomValue);
        int mirrored = mutate(lower, upper, lower + upper - value, 1.0 - randomValue);

        // Assert
        assertThat(mirrored).as("random value %s", randomValue).isEqualTo(lower + upper - mutated);
      }
    }

    @ParameterizedTest(name = "bounds [{0}, {1}]")
    @DisplayName(
        "given any value of the range, when mutating, then it changes and stays within the bounds")
    @CsvSource({"0, 1", "0, 2", "0, 4", "0, 100", "-3, -1", "-1, 1"})
    void givenAnyValueOfTheRange_whenMutating_thenItChangesAndStaysWithinTheBounds(
        int lower, int upper) {
      for (int value = lower; value <= upper; value++) {
        for (int i = 0; i < NUMBER_OF_RANDOM_VALUES; i++) {
          // Arrange
          double randomValue = (i + 0.5) / NUMBER_OF_RANDOM_VALUES;

          // Act
          int mutated = mutate(lower, upper, value, randomValue);

          // Assert
          assertThat(mutated)
              .as("value %s, random value %s", value, randomValue)
              .isNotEqualTo(value)
              .isBetween(lower, upper);
        }
      }
    }

    @ParameterizedTest(name = "bounds [{0}, {1}], value {2}")
    @DisplayName(
        "given the middle of the range, when mutating, then half of the results are lower and half"
            + " are higher")
    @CsvSource({"0, 2, 1", "0, 4, 2", "0, 100, 50", "-3, -1, -2"})
    void givenTheMiddleOfTheRange_whenMutating_thenHalfOfTheResultsAreLowerAndHalfAreHigher(
        int lower, int upper, int value) {
      // Act
      int numberOfLowerValues = 0;
      int numberOfHigherValues = 0;
      for (int i = 0; i < NUMBER_OF_RANDOM_VALUES; i++) {
        int mutated = mutate(lower, upper, value, (i + 0.5) / NUMBER_OF_RANDOM_VALUES);
        numberOfLowerValues += mutated < value ? 1 : 0;
        numberOfHigherValues += mutated > value ? 1 : 0;
      }

      // Assert
      assertThat(numberOfLowerValues).isEqualTo(NUMBER_OF_RANDOM_VALUES / 2);
      assertThat(numberOfHigherValues).isEqualTo(NUMBER_OF_RANDOM_VALUES / 2);
    }

    @ParameterizedTest(name = "bounds [{0}, {1}]")
    @DisplayName(
        "given a value at a bound, when the step goes out of the range, then the value moves by 1"
            + " into the range")
    @CsvSource({"0, 1", "0, 2", "0, 100", "-3, -1"})
    void givenAValueAtABound_whenTheStepGoesOutOfTheRange_thenTheValueMovesByOneIntoTheRange(
        int lower, int upper) {
      assertThat(mutate(lower, upper, lower, 0.25)).isEqualTo(lower + 1);
      assertThat(mutate(lower, upper, upper, 0.75)).isEqualTo(upper - 1);
    }

    @ParameterizedTest(name = "random value {0}")
    @DisplayName("given equal bounds, when mutating, then the value does not change")
    @ValueSource(doubles = {0.0, 0.25, 0.75, 0.999})
    void givenEqualBounds_whenMutating_thenTheValueDoesNotChange(double randomValue) {
      assertThat(mutate(3, 3, 3, randomValue)).isEqualTo(3);
    }
  }

  @Nested
  @DisplayName("When recombining with the integer SBX crossover")
  class WhenRecombiningWithTheIntegerSbxCrossover {

    @Test
    @DisplayName(
        "given parents centered in the range, when recombining, then the children have the same mean"
            + " as the parents")
    void givenParentsCenteredInTheRange_whenRecombining_thenTheChildrenHaveTheSameMean() {
      for (int i = 0; i < NUMBER_OF_RANDOM_VALUES; i++) {
        // Arrange
        double randomValue = (i + 0.5) / NUMBER_OF_RANDOM_VALUES;
        var crossover =
            new IntegerSBXCrossover(
                1.0, DISTRIBUTION_INDEX, sequence(0.0, 0.0, randomValue, 0.0));

        // Act
        List<IntegerSolution> children =
            crossover.execute(List.of(solution(0, 100, 40), solution(0, 100, 60)));

        // Assert
        int sum = children.get(0).variables().get(0) + children.get(1).variables().get(0);
        assertThat(sum).as("random value %s", randomValue).isEqualTo(100);
      }
    }
  }

  private static int mutate(int lower, int upper, int value, double randomValue) {
    var mutation =
        new IntegerPolynomialMutation(
            1.0,
            DISTRIBUTION_INDEX,
            new RepairDoubleSolutionWithBoundValue(),
            sequence(0.0, randomValue));
    return mutation.execute(solution(lower, upper, value)).variables().get(0);
  }

  private static IntegerSolution solution(int lower, int upper, int value) {
    IntegerSolution solution =
        new DefaultIntegerSolution(List.of(Bounds.create(lower, upper)), 1, 0);
    solution.variables().set(0, value);
    return solution;
  }

  private static RandomGenerator<Double> sequence(Double... values) {
    Iterator<Double> iterator = Arrays.asList(values).iterator();
    return iterator::next;
  }
}
