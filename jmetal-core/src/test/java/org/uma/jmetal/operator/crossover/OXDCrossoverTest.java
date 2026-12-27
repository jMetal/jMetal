package org.uma.jmetal.operator.crossover;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.uma.jmetal.operator.crossover.impl.OXDCrossover;
import org.uma.jmetal.solution.permutationsolution.PermutationSolution;
import org.uma.jmetal.solution.permutationsolution.impl.IntegerPermutationSolution;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

@DisplayName("Unit tests for class OXDCrossover")
class OXDCrossoverTest {

  private static final int NUMBER_OF_CROSSOVERS = 2000;
  private static final List<Integer> PARENT_1 = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
  private static final List<Integer> PARENT_2 = List.of(9, 3, 7, 8, 2, 6, 5, 1, 4);

  private OXDCrossover crossover;

  @BeforeEach
  void setUp() {
    JMetalRandom.getInstance().setSeed(1);
    crossover = new OXDCrossover(1.0);
  }

  @Nested
  @DisplayName("When recombining two permutations")
  class WhenRecombiningTwoPermutations {

    @Test
    @DisplayName(
        "given two parents, when recombining, then the children are those of the order crossover")
    void givenTwoParents_whenRecombining_thenTheChildrenAreThoseOfTheOrderCrossover() {
      // Arrange
      Set<List<List<Integer>>> expected = new HashSet<>();
      for (int first = 0; first < PARENT_1.size() - 1; first++) {
        for (int last = first + 1; last < PARENT_1.size(); last++) {
          expected.add(
              List.of(
                  orderCrossover(PARENT_2, PARENT_1, first, last),
                  orderCrossover(PARENT_1, PARENT_2, first, last)));
        }
      }

      // Act
      Set<List<List<Integer>>> children = new HashSet<>();
      for (int i = 0; i < NUMBER_OF_CROSSOVERS; i++) {
        children.add(recombine(PARENT_1, PARENT_2));
      }

      // Assert
      assertThat(children)
          .isEqualTo(expected)
          .contains(
              List.of(List.of(3, 4, 7, 8, 2, 6, 5, 9, 1), List.of(3, 8, 2, 4, 5, 6, 7, 1, 9)));
    }

    @ParameterizedTest(name = "length {0}")
    @ValueSource(ints = {0, 1})
    @DisplayName(
        "given permutations with less than two elements, when recombining, then the children are"
            + " copies of the parents")
    void givenPermutationsWithLessThanTwoElements_whenRecombining_thenTheChildrenAreCopies(
        int length) {
      // Arrange
      List<Integer> parent = PARENT_1.subList(0, length);

      // Act
      List<List<Integer>> children = recombine(parent, parent);

      // Assert
      assertThat(children).containsExactly(parent, parent);
    }
  }

  private List<List<Integer>> recombine(List<Integer> parent1, List<Integer> parent2) {
    return crossover.execute(List.of(solution(parent1), solution(parent2))).stream()
        .map(child -> List.copyOf(child.variables()))
        .toList();
  }

  /** The segment comes from a parent and the rest, from the second cutting point, from the other */
  private static List<Integer> orderCrossover(
      List<Integer> segmentParent, List<Integer> otherParent, int first, int last) {
    int length = segmentParent.size();
    Integer[] child = new Integer[length];
    for (int i = first; i <= last; i++) {
      child[i] = segmentParent.get(i);
    }
    List<Integer> segment = segmentParent.subList(first, last + 1);
    int position = last + 1;
    for (int i = 1; i <= length; i++) {
      Integer value = otherParent.get((last + i) % length);
      if (!segment.contains(value)) {
        child[position % length] = value;
        position++;
      }
    }
    return List.of(child);
  }

  private static PermutationSolution<Integer> solution(List<Integer> values) {
    PermutationSolution<Integer> solution = new IntegerPermutationSolution(values.size(), 1, 0);
    for (int i = 0; i < values.size(); i++) {
      solution.variables().set(i, values.get(i));
    }
    return solution;
  }
}
