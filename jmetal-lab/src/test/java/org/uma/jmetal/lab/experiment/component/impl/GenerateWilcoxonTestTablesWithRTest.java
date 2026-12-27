package org.uma.jmetal.lab.experiment.component.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.lab.experiment.Experiment;
import org.uma.jmetal.lab.experiment.ExperimentBuilder;
import org.uma.jmetal.lab.experiment.util.ExperimentAlgorithm;
import org.uma.jmetal.lab.experiment.util.ExperimentProblem;
import org.uma.jmetal.problem.multiobjective.zdt.ZDT1;
import org.uma.jmetal.qualityindicator.QualityIndicator;
import org.uma.jmetal.qualityindicator.impl.Epsilon;
import org.uma.jmetal.qualityindicator.impl.hypervolume.impl.PISAHypervolume;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Unit tests for class GenerateWilcoxonTestTablesWithR")
class GenerateWilcoxonTestTablesWithRTest {
  private static final String EXPERIMENT = "Study";

  @TempDir Path directory;

  @Nested
  @DisplayName("When generating the script")
  class WhenGeneratingTheScript {
    @Test
    @DisplayName(
        "given an indicator that is better when lower, then the row is better if the test says that"
            + " its values are less")
    void givenAnIndicatorBetterWhenLower_whenGenerating_thenTheRowIsBetterIfItsValuesAreLess()
        throws IOException {
      assertEquals(
          "if (wilcox.test(data1, data2, alternative=\"less\")$p.value < 0.5) {",
          conditionOfTheBlackTriangle(new Epsilon()));
    }

    @Test
    @DisplayName(
        "given an indicator that is better when higher, then the row is better if the test says"
            + " that its values are greater")
    void givenAnIndicatorBetterWhenHigher_whenGenerating_thenTheRowIsBetterIfItsValuesAreGreater()
        throws IOException {
      assertEquals(
          "if (wilcox.test(data1, data2, alternative=\"greater\")$p.value < 0.5) {",
          conditionOfTheBlackTriangle(new PISAHypervolume()));
    }
  }

  /** Generates the script and returns the line before the one that writes the black triangle */
  private String conditionOfTheBlackTriangle(QualityIndicator indicator) throws IOException {
    new GenerateWilcoxonTestTablesWithR<>(experiment(indicator)).run();

    List<String> script =
        Files.readAllLines(
            directory.resolve(EXPERIMENT).resolve("R").resolve(indicator.name() + ".Wilcoxon.R"));
    int line = 0;
    while (!script.get(line).contains("blacktriangle")) {
      line++;
    }
    return script.get(line - 1).strip();
  }

  private Experiment<DoubleSolution, List<DoubleSolution>> experiment(QualityIndicator indicator) {
    ExperimentProblem<DoubleSolution> problem = new ExperimentProblem<>(new ZDT1());
    return new ExperimentBuilder<DoubleSolution, List<DoubleSolution>>(EXPERIMENT)
        .setAlgorithmList(
            List.of(
                new ExperimentAlgorithm<>(algorithm("A"), problem, 0),
                new ExperimentAlgorithm<>(algorithm("B"), problem, 0)))
        .setProblemList(List.of(problem))
        .setExperimentBaseDirectory(directory.toString())
        .setIndicatorList(List.of(indicator))
        .setIndependentRuns(1)
        .build();
  }

  private static Algorithm<List<DoubleSolution>> algorithm(String name) {
    return new Algorithm<>() {
      @Override
      public void run() {}

      @Override
      public List<DoubleSolution> result() {
        return List.of();
      }

      @Override
      public String name() {
        return name;
      }

      @Override
      public String description() {
        return name;
      }
    };
  }
}
