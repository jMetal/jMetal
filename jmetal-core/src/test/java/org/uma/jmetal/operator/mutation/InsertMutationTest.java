package org.uma.jmetal.operator.mutation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.operator.mutation.impl.InsertMutation;
import org.uma.jmetal.solution.permutationsolution.impl.IntegerPermutationSolution;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

@DisplayName("Unit tests for class InsertMutation")
class InsertMutationTest {

  private static final int NUMBER_OF_MUTATIONS = 2000;
  private static final int LENGTH = 5;

  private InsertMutation<Integer> mutation;

  @BeforeEach
  void setUp() {
    JMetalRandom.getInstance().setSeed(1);
    mutation = new InsertMutation<>(1.0);
  }

  @Nested
  @DisplayName("When mutating a permutation")
  class WhenMutatingAPermutation {

    @Test
    @DisplayName("given a permutation, when mutating, then the result is a different permutation")
    void givenAPermutation_whenMutating_thenTheResultIsADifferentPermutation() {
      for (int i = 0; i < NUMBER_OF_MUTATIONS; i++) {
        // Act
        List<Integer> mutated = mutation.execute(identity()).variables();

        // Assert
        assertThat(mutated)
            .containsExactlyInAnyOrderElementsOf(identity().variables())
            .isNotEqualTo(identity().variables());
      }
    }

    @Test
    @DisplayName(
        "given a permutation, when mutating, then any element can be inserted at any other"
            + " position")
    void givenAPermutation_whenMutating_thenAnyElementCanBeInsertedAtAnyOtherPosition() {
      // Arrange
      Set<List<Integer>> expected = new HashSet<>();
      for (int from = 0; from < LENGTH; from++) {
        for (int to = 0; to < LENGTH; to++) {
          if (from != to) {
            expected.add(moved(from, to));
          }
        }
      }

      // Act
      Set<List<Integer>> mutated = new HashSet<>();
      for (int i = 0; i < NUMBER_OF_MUTATIONS; i++) {
        mutated.add(List.copyOf(mutation.execute(identity()).variables()));
      }

      // Assert
      assertThat(mutated).isEqualTo(expected);
    }
  }

  private static List<Integer> moved(int from, int to) {
    List<Integer> values = identity().variables();
    Collections.rotate(
        values.subList(Math.min(from, to), Math.max(from, to) + 1), from < to ? -1 : 1);
    return values;
  }

  private static IntegerPermutationSolution identity() {
    IntegerPermutationSolution solution = new IntegerPermutationSolution(LENGTH, 1, 0);
    IntStream.range(0, LENGTH).forEach(i -> solution.variables().set(i, i));
    return solution;
  }
}
