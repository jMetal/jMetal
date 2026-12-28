package org.uma.jmetal.operator.crossover;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayDeque;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.uma.jmetal.operator.crossover.impl.OXDCrossover;
import org.uma.jmetal.solution.permutationsolution.PermutationSolution;
import org.uma.jmetal.solution.permutationsolution.impl.IntegerPermutationSolution;
import org.uma.jmetal.util.errorchecking.exception.InvalidProbabilityValueException;
import org.uma.jmetal.util.pseudorandom.BoundedRandomGenerator;

@DisplayName("Unit tests for class OXDCrossover")
class OXDCrossoverTest {
  private static final List<Integer> GENES_1 = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9);
  private static final List<Integer> GENES_2 = List.of(9, 3, 7, 8, 2, 6, 5, 1, 4);

  @Nested
  @DisplayName("When the crossover is applied")
  class WhenTheCrossoverIsApplied {
    @Test
    @DisplayName("given the parents of the order crossover example, when crossing, then the"
        + " offspring are the expected ones")
    void givenParentsOfTheOrderCrossoverExample_whenCrossing_thenOffspringAreTheExpectedOnes() {
      // Arrange
      var crossover = crossoverWithCuttingPoints(1.0, 3, 6);

      // Act
      var offspring = crossover.execute(List.of(parent(GENES_1), parent(GENES_2)));

      // Assert
      assertThat(offspring.get(0).variables()).containsExactly(3, 4, 7, 8, 2, 6, 5, 9, 1);
      assertThat(offspring.get(1).variables()).containsExactly(3, 8, 2, 4, 5, 6, 7, 1, 9);
    }

    @ParameterizedTest(name = "cutting points {0} and {1}")
    @CsvSource({"0,1", "0,8", "2,5", "3,6", "7,8", "4,4"})
    @DisplayName("given any cutting points, when crossing, then the offspring are permutations "
        + "that keep the segment of the other parent")
    void givenAnyCuttingPoints_whenCrossing_thenOffspringArePermutationsKeepingTheSegment(
        int cuttingPoint1, int cuttingPoint2) {
      // Arrange
      var crossover = crossoverWithCuttingPoints(1.0, cuttingPoint1, cuttingPoint2);

      // Act
      var offspring = crossover.execute(List.of(parent(GENES_1), parent(GENES_2)));

      // Assert
      for (var child : offspring) {
        assertThat(child.variables()).containsExactlyInAnyOrderElementsOf(GENES_1);
      }
      for (int i = cuttingPoint1; i <= cuttingPoint2; i++) {
        assertThat(offspring.get(0).variables().get(i)).isEqualTo(GENES_2.get(i));
        assertThat(offspring.get(1).variables().get(i)).isEqualTo(GENES_1.get(i));
      }
    }

    @Test
    @DisplayName("given every possible segment, when crossing, then the offspring are those of the"
        + " order crossover")
    void givenEveryPossibleSegment_whenCrossing_thenOffspringAreThoseOfTheOrderCrossover() {
      for (int first = 0; first < GENES_1.size() - 1; first++) {
        for (int last = first + 1; last < GENES_1.size(); last++) {
          // Arrange
          var crossover = crossoverWithCuttingPoints(1.0, first, last);

          // Act
          var offspring = crossover.execute(List.of(parent(GENES_1), parent(GENES_2)));

          // Assert
          assertThat(offspring.get(0).variables())
              .as("first offspring, segment %d-%d", first, last)
              .isEqualTo(orderCrossover(GENES_2, GENES_1, first, last));
          assertThat(offspring.get(1).variables())
              .as("second offspring, segment %d-%d", first, last)
              .isEqualTo(orderCrossover(GENES_1, GENES_2, first, last));
        }
      }
    }

    @Test
    @DisplayName("given two different parents, when crossing, then the offspring are not copies of"
        + " the parents")
    void givenTwoDifferentParents_whenCrossing_thenOffspringAreNotCopiesOfTheParents() {
      // Arrange
      var crossover = crossoverWithCuttingPoints(1.0, 3, 6);

      // Act
      var offspring = crossover.execute(List.of(parent(GENES_1), parent(GENES_2)));

      // Assert
      assertThat(offspring.get(0).variables()).isNotEqualTo(GENES_1).isNotEqualTo(GENES_2);
      assertThat(offspring.get(1).variables()).isNotEqualTo(GENES_1).isNotEqualTo(GENES_2);
    }
  }

  @Nested
  @DisplayName("When the crossover is not applied")
  class WhenTheCrossoverIsNotApplied {
    @Test
    @DisplayName("given a probability of zero, when crossing, then the offspring copy the parents")
    void givenProbabilityOfZero_whenCrossing_thenOffspringCopyTheParents() {
      // Arrange
      var crossover = crossoverWithCuttingPoints(0.0, 3, 6);
      var parent1 = parent(GENES_1);
      var parent2 = parent(GENES_2);

      // Act
      var offspring = crossover.execute(List.of(parent1, parent2));

      // Assert
      assertThat(offspring.get(0).variables()).containsExactlyElementsOf(GENES_1);
      assertThat(offspring.get(1).variables()).containsExactlyElementsOf(GENES_2);
      assertThat(offspring.get(0)).isNotSameAs(parent1);
    }

    @Test
    @DisplayName("given permutations of one gene, when crossing, then they are copied without"
        + " drawing cutting points")
    void givenPermutationsOfOneGene_whenCrossing_thenTheyAreCopiedWithoutDrawingCuttingPoints() {
      // Arrange
      BoundedRandomGenerator<Integer> failingGenerator =
          (lower, upper) -> {
            throw new AssertionError("The cutting points must not be drawn");
          };
      var crossover = new OXDCrossover(1.0, () -> 0.0, failingGenerator);

      // Act
      var offspring = crossover.execute(List.of(parent(List.of(1)), parent(List.of(1))));

      // Assert
      assertThat(offspring).hasSize(2);
      assertThat(offspring.get(0).variables()).containsExactly(1);
    }
  }

  @Nested
  @DisplayName("When the arguments are invalid")
  class WhenTheArgumentsAreInvalid {
    @Test
    @DisplayName("given three parents, when crossing, then it fails")
    void givenThreeParents_whenCrossing_thenItFails() {
      var crossover = new OXDCrossover(1.0);
      List<PermutationSolution<Integer>> parents =
          List.of(parent(GENES_1), parent(GENES_2), parent(GENES_1));

      assertThatThrownBy(() -> crossover.execute(parents)).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("given a probability above one, when creating the operator, then it fails")
    void givenProbabilityAboveOne_whenCreatingOperator_thenItFails() {
      assertThatThrownBy(() -> new OXDCrossover(1.5))
          .isInstanceOf(InvalidProbabilityValueException.class);
    }
  }

  @Nested
  @DisplayName("When the default random generator is used")
  class WhenTheDefaultRandomGeneratorIsUsed {
    @Test
    @DisplayName("given random parents, when crossing many times, then the offspring are valid"
        + " permutations")
    void givenRandomParents_whenCrossingManyTimes_thenOffspringAreValidPermutations() {
      // Arrange
      var crossover = new OXDCrossover(1.0);
      var expected = IntStream.rangeClosed(1, 9).boxed().toList();

      // Act and assert
      for (int i = 0; i < 200; i++) {
        var offspring = crossover.execute(List.of(parent(GENES_1), parent(GENES_2)));
        for (var child : offspring) {
          assertThat(child.variables()).containsExactlyInAnyOrderElementsOf(expected);
        }
      }
    }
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

  private static OXDCrossover crossoverWithCuttingPoints(
      double probability, int cuttingPoint1, int cuttingPoint2) {
    var cuttingPoints = new ArrayDeque<>(List.of(cuttingPoint1, cuttingPoint2));
    return new OXDCrossover(probability, () -> 0.5, (lower, upper) -> cuttingPoints.removeFirst());
  }

  private static PermutationSolution<Integer> parent(List<Integer> genes) {
    var solution = new IntegerPermutationSolution(genes.size(), 1, 0);
    for (int i = 0; i < genes.size(); i++) {
      solution.variables().set(i, genes.get(i));
    }
    return solution;
  }
}
