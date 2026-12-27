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
import org.uma.jmetal.qualityindicator.QualityIndicator;
import org.uma.jmetal.qualityindicator.impl.Epsilon;
import org.uma.jmetal.qualityindicator.impl.NormalizedHypervolume;
import org.uma.jmetal.qualityindicator.impl.hypervolume.impl.PISAHypervolume;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Unit tests for class GenerateFriedmanTestTables")
class GenerateFriedmanTestTablesTest {
  private static final String PROBLEM = "PROB";
  private static final String EXPERIMENT = "test";
  private static final List<String> ALGORITHMS = List.of("A", "B", "C");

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

  /** The LaTeX file of an experiment where each algorithm has one value of the indicator. */
  private String latex(QualityIndicator indicator, double... values) throws IOException {
    var problem = new ExperimentProblem<DoubleSolution>(new ZDT1(), PROBLEM);
    List<ExperimentAlgorithm<DoubleSolution, List<DoubleSolution>>> algorithms = new ArrayList<>();
    for (int i = 0; i < values.length; i++) {
      String tag = ALGORITHMS.get(i);
      algorithms.add(new ExperimentAlgorithm<>(algorithm(tag), tag, problem, 0));
      Path path = directory.resolve(EXPERIMENT).resolve("data").resolve(tag).resolve(PROBLEM);
      Files.createDirectories(path);
      Files.writeString(path.resolve(indicator.name()), values[i] + "\n");
    }

    var experiment =
        new ExperimentBuilder<DoubleSolution, List<DoubleSolution>>(EXPERIMENT)
            .setAlgorithmList(algorithms)
            .setProblemList(new ArrayList<>(List.of(problem)))
            .setExperimentBaseDirectory(directory.toString())
            .setIndicatorList(List.of(indicator))
            .setIndependentRuns(1)
            .build();
    new GenerateFriedmanTestTables<>(experiment).run();

    return Files.readString(
        directory
            .resolve(EXPERIMENT)
            .resolve("latex")
            .resolve("FriedmanTest" + indicator.name() + ".tex"));
  }

  @Nested
  @DisplayName("When computing the ranking")
  class WhenComputingTheRanking {
    @Test
    @DisplayName("given an indicator that is better when lower, then the lowest has the rank 1")
    void givenAnIndicatorBetterWhenLower_whenRanking_thenTheLowestIsTheFirst() throws IOException {
      String latex = latex(new Epsilon(), 0.3, 0.1, 0.2);

      assertTrue(latex.contains("\nA&3.0\\\\\nB&1.0\\\\\nC&2.0\\\\"));
    }

    @Test
    @DisplayName("given an indicator that is better when higher, then the highest has the rank 1")
    void givenAnIndicatorBetterWhenHigher_whenRanking_thenTheHighestIsTheFirst()
        throws IOException {
      String latex = latex(new PISAHypervolume(), 0.5, 0.7, 0.6);

      assertTrue(latex.contains("\nA&3.0\\\\\nB&1.0\\\\\nC&2.0\\\\"));
    }

    @Test
    @DisplayName("given a negative value of the normalized hypervolume, then it is the first")
    void givenANegativeValue_whenRanking_thenItIsTheFirst() throws IOException {
      String latex = latex(new NormalizedHypervolume(), 0.02, -0.03, 0.01);

      assertTrue(latex.contains("\nA&3.0\\\\\nB&1.0\\\\\nC&2.0\\\\"));
    }

    @Test
    @DisplayName("given two algorithms with the same value, then they share the rank")
    void givenTwoAlgorithmsWithTheSameValue_whenRanking_thenTheyShareTheRank() throws IOException {
      String latex = latex(new PISAHypervolume(), 0.5, 0.7, 0.7);

      assertTrue(latex.contains("\nA&3.0\\\\\nB&1.5\\\\\nC&1.5\\\\"));
    }
  }
}
