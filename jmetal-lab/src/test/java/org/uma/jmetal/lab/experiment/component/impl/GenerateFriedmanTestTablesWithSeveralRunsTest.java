package org.uma.jmetal.lab.experiment.component.impl;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.lab.experiment.ExperimentBuilder;
import org.uma.jmetal.lab.experiment.util.ExperimentAlgorithm;
import org.uma.jmetal.lab.experiment.util.ExperimentProblem;
import org.uma.jmetal.problem.multiobjective.zdt.ZDT1;
import org.uma.jmetal.qualityindicator.impl.Epsilon;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Unit tests for class GenerateFriedmanTestTables when it is the first component")
class GenerateFriedmanTestTablesWithSeveralRunsTest {
  private static final String PROBLEM = "PROB";
  private static final String EXPERIMENT = "test";
  private static final int RUNS = 2;

  @TempDir Path directory;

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

  @Nested
  @DisplayName("When the list of algorithms has an element per run")
  class WhenTheListOfAlgorithmsHasAnElementPerRun {
    @Test
    @DisplayName("given an experiment, when generating the table, then each algorithm is one row")
    void givenAnExperiment_whenGeneratingTheTable_thenEachAlgorithmIsOneRow() throws IOException {
      // Arrange
      var problem = new ExperimentProblem<DoubleSolution>(new ZDT1(), PROBLEM);
      List<ExperimentAlgorithm<DoubleSolution, List<DoubleSolution>>> algorithms =
          new ArrayList<>();
      for (String tag : List.of("A", "B")) {
        for (int run = 0; run < RUNS; run++) {
          algorithms.add(new ExperimentAlgorithm<>(algorithm(tag), tag, problem, run));
        }
        Path path = directory.resolve(EXPERIMENT).resolve("data").resolve(tag).resolve(PROBLEM);
        Files.createDirectories(path);
        Files.writeString(path.resolve("EP"), tag.equals("A") ? "0.1\n0.1\n" : "0.2\n0.2\n");
      }
      var experiment =
          new ExperimentBuilder<DoubleSolution, List<DoubleSolution>>(EXPERIMENT)
              .setAlgorithmList(algorithms)
              .setProblemList(new ArrayList<>(List.of(problem)))
              .setExperimentBaseDirectory(directory.toString())
              .setIndicatorList(List.of(new Epsilon()))
              .setIndependentRuns(RUNS)
              .build();

      // Act
      new GenerateFriedmanTestTables<>(experiment).run();

      // Assert
      Path file =
          directory.resolve(EXPERIMENT).resolve("latex").resolve("FriedmanTestEP.tex");
      String latex = Files.readString(file);
      assertTrue(latex.contains("\nA&1.0\\\\\nB&2.0\\\\\n\\end{tabular}"));
      assertTrue(latex.contains("chi-square with 1 degrees of freedom"));
    }
  }
}
