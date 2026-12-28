package org.uma.jmetal.component.catalogue.ea.replacement.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Unit tests for class PREAReplacement")
class PREAReplacementTest {
  private static final Path RESOURCES = Path.of("src/test/resources/prea");

  @ParameterizedTest(name = "case {0}")
  @ValueSource(ints = {1, 2, 3, 4, 5, 6})
  @DisplayName(
      "given a joint population, when replacing, then the survivors match the PlatEMO reference")
  void givenJointPopulation_whenReplacing_thenSurvivorsMatchPlatEMOReference(int caseNumber)
      throws IOException {
    // Arrange
    var lines = Files.readAllLines(RESOURCES.resolve("case" + caseNumber + ".csv"));
    int n = Integer.parseInt(lines.get(0).trim());
    List<DoubleSolution> joint = new ArrayList<>();
    for (var line : lines.subList(1, lines.size())) {
      joint.add(solutionWithObjectives(Arrays.stream(line.split(",")).mapToDouble(Double::parseDouble).toArray()));
    }
    var expected =
        Arrays.stream(Files.readString(RESOURCES.resolve("case" + caseNumber + ".expected")).trim().split(","))
            .mapToInt(Integer::parseInt)
            .mapToObj(joint::get)
            .toList();
    var replacement = new PREAReplacement<DoubleSolution>();

    // Act
    var result = replacement.replace(joint.subList(0, n), joint.subList(n, joint.size()));

    // Assert
    assertThat(result).containsExactlyElementsOf(expected);
  }

  @Test
  @DisplayName("given a replaced population, when asking for mating neighbors, then there is one per solution")
  void givenReplacedPopulation_whenAskingForMatingNeighbors_thenThereIsOnePerSolution() {
    // Arrange
    var population =
        List.of(
            solutionWithObjectives(1, 4),
            solutionWithObjectives(2, 2),
            solutionWithObjectives(4, 1));
    var replacement = new PREAReplacement<DoubleSolution>();
    var survivors = replacement.replace(population, List.of(solutionWithObjectives(3, 3)));

    // Act
    var neighbors = replacement.matingNeighbors(survivors);

    // Assert
    assertThat(neighbors).hasSize(survivors.size());
    assertThat(Arrays.stream(neighbors).allMatch(i -> i >= 0 && i < survivors.size())).isTrue();
  }

  private DoubleSolution solutionWithObjectives(double... objectives) {
    var solution = mock(DoubleSolution.class);
    when(solution.objectives()).thenReturn(objectives);
    when(solution.constraints()).thenReturn(new double[0]);
    return solution;
  }
}
