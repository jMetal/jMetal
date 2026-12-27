package org.uma.jmetal.operator.mutation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.operator.mutation.impl.IntegerSimpleRandomMutation;
import org.uma.jmetal.solution.integersolution.IntegerSolution;
import org.uma.jmetal.solution.integersolution.impl.DefaultIntegerSolution;
import org.uma.jmetal.util.bounds.Bounds;

@DisplayName("Unit tests for class IntegerSimpleRandomMutation")
class IntegerSimpleRandomMutationTest {

  private static final int DRAWS_PER_VALUE = 100;

  @Nested
  @DisplayName("When mutating a variable")
  class WhenMutatingAVariable {

    @Test
    @DisplayName(
        "given evenly spaced random values, when mutating, then every value of the range is equally"
            + " frequent")
    void givenEvenlySpacedRandomValues_whenMutating_thenEveryValueIsEquallyFrequent() {
      // Act
      Map<Integer, Integer> frequencies = frequenciesOfTheMutatedValues(0, 4);

      // Assert
      assertThat(frequencies)
          .isEqualTo(Map.of(0, 100, 1, 100, 2, 100, 3, 100, 4, 100));
    }

    @Test
    @DisplayName(
        "given a range with negative values, when mutating, then every value of the range is"
            + " equally frequent")
    void givenARangeWithNegativeValues_whenMutating_thenEveryValueIsEquallyFrequent() {
      // Act
      Map<Integer, Integer> frequencies = frequenciesOfTheMutatedValues(-2, 1);

      // Assert
      assertThat(frequencies).isEqualTo(Map.of(-2, 100, -1, 100, 0, 100, 1, 100));
    }

    @Test
    @DisplayName(
        "given the extreme random values, when mutating, then the bounds of the range are returned")
    void givenTheExtremeRandomValues_whenMutating_thenTheBoundsAreReturned() {
      // Act & Assert
      assertThat(mutatedValue(0, 4, 0.0)).isZero();
      assertThat(mutatedValue(0, 4, Math.nextDown(1.0))).isEqualTo(4);
      assertThat(mutatedValue(0, 4, 1.0)).isEqualTo(4);
    }
  }

  private static Map<Integer, Integer> frequenciesOfTheMutatedValues(int lower, int upper) {
    int draws = DRAWS_PER_VALUE * (upper - lower + 1);
    Map<Integer, Integer> frequencies = new TreeMap<>();
    for (int i = 0; i < draws; i++) {
      frequencies.merge(mutatedValue(lower, upper, (i + 0.5) / draws), 1, Integer::sum);
    }
    return frequencies;
  }

  private static int mutatedValue(int lower, int upper, double randomValue) {
    IntegerSolution solution =
        new DefaultIntegerSolution(List.of(Bounds.create(lower, upper)), 1, 0);
    return new IntegerSimpleRandomMutation(1.0, () -> randomValue)
        .execute(solution)
        .variables()
        .get(0);
  }
}
