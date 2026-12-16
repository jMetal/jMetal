package org.uma.jmetal.component.catalogue.ea.variation.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.operator.crossover.CrossoverOperator;
import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Unit tests for class PREAVariation")
class PREAVariationTest {
  private CrossoverOperator<DoubleSolution> crossover;
  private MutationOperator<DoubleSolution> mutation;
  private DoubleSolution firstChild;
  private DoubleSolution secondChild;

  @BeforeEach
  @SuppressWarnings("unchecked")
  void setUp() {
    crossover = mock(CrossoverOperator.class);
    mutation = mock(MutationOperator.class);
    firstChild = mock(DoubleSolution.class);
    secondChild = mock(DoubleSolution.class);
    when(crossover.numberOfRequiredParents()).thenReturn(2);
    when(crossover.execute(any())).thenReturn(List.of(firstChild, secondChild));
  }

  @Test
  @DisplayName("given a mating pool of pairs, when varying, then the second child of each pair is mutated and returned")
  void givenMatingPoolOfPairs_whenVarying_thenSecondChildOfEachPairIsMutatedAndReturned() {
    // Arrange
    var variation = new PREAVariation<>(3, crossover, mutation);
    var parents = Stream.generate(() -> mock(DoubleSolution.class)).limit(6).toList();

    // Act
    var offspring = variation.variate(List.of(), parents);

    // Assert
    assertThat(variation.matingPoolSize()).isEqualTo(6);
    assertThat(offspring).hasSize(3).containsOnly(secondChild);
    verify(crossover, times(3)).execute(any());
    verify(mutation, times(3)).execute(secondChild);
  }

  @Test
  @DisplayName("given a short mating pool, when varying, then it fails")
  void givenShortMatingPool_whenVarying_thenItFails() {
    var variation = new PREAVariation<>(3, crossover, mutation);

    assertThatThrownBy(() -> variation.variate(List.of(), List.of(mock(DoubleSolution.class))))
        .isInstanceOf(RuntimeException.class);
  }

  @Test
  @DisplayName("given a crossover with three parents, when creating the variation, then it fails")
  void givenCrossoverWithThreeParents_whenCreatingVariation_thenItFails() {
    when(crossover.numberOfRequiredParents()).thenReturn(3);

    assertThatThrownBy(() -> new PREAVariation<>(3, crossover, mutation))
        .isInstanceOf(RuntimeException.class);
  }
}
