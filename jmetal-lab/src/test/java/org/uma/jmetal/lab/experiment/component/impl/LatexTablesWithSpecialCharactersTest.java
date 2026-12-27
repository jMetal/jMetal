package org.uma.jmetal.lab.experiment.component.impl;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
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
import org.uma.jmetal.qualityindicator.impl.Epsilon;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;

@DisplayName("Unit tests for the names with special characters in the LaTeX tables")
class LatexTablesWithSpecialCharactersTest {
  private static final String EXPERIMENT = "My_Study";
  private static final List<String> ALGORITHMS = List.of("NSGA_II", "SMPSO_50%", "Búsqueda");
  private static final List<String> PROBLEMS = List.of("ZDT_1", "R&D");

  @TempDir Path directory;

  private Experiment<DoubleSolution, List<DoubleSolution>> experiment;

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

  @BeforeEach
  void setUp() throws IOException {
    List<ExperimentProblem<DoubleSolution>> problems = new ArrayList<>();
    List<ExperimentAlgorithm<DoubleSolution, List<DoubleSolution>>> algorithms = new ArrayList<>();
    for (String problem : PROBLEMS) {
      problems.add(new ExperimentProblem<>(new ZDT1(), problem));
    }
    for (String tag : ALGORITHMS) {
      algorithms.add(new ExperimentAlgorithm<>(algorithm(tag), tag, problems.get(0), 0));
      for (String problem : PROBLEMS) {
        Path path = directory.resolve(EXPERIMENT).resolve("data").resolve(tag).resolve(problem);
        Files.createDirectories(path);
        Files.writeString(path.resolve("EP"), "0.1\n0.2\n0.3\n");
      }
    }

    experiment =
        new ExperimentBuilder<DoubleSolution, List<DoubleSolution>>(EXPERIMENT)
            .setAlgorithmList(algorithms)
            .setProblemList(problems)
            .setExperimentBaseDirectory(directory.toString())
            .setIndicatorList(List.of(new Epsilon()))
            .setIndependentRuns(3)
            .build();
  }

  private String contents(String folder, String fileName) throws IOException {
    return Files.readString(directory.resolve(EXPERIMENT).resolve(folder).resolve(fileName));
  }

  @Nested
  @DisplayName("When generating the tables")
  class WhenGeneratingTheTables {
    @Test
    @DisplayName("given the tables with statistics, then the names are escaped")
    void givenTheTablesWithStatistics_whenGenerating_thenTheNamesAreEscaped() throws IOException {
      // Act
      new GenerateLatexTablesWithStatistics(experiment).run();

      // Assert
      String latex = contents("latex", EXPERIMENT + ".tex");
      assertTrue(latex.contains("\\title{My\\_Study}"));
      assertTrue(latex.contains("NSGA\\_II & SMPSO\\_50\\% &  Búsqueda\\\\"));
      assertTrue(latex.contains("\nZDT\\_1 & "));
      assertTrue(latex.contains("\nR\\&D & "));
    }

    @Test
    @DisplayName("given the Friedman test, then the names are escaped and written in UTF-8")
    void givenTheFriedmanTest_whenGenerating_thenTheNamesAreEscaped() throws IOException {
      // Act
      new GenerateFriedmanTestTables<>(experiment).run();

      // Assert
      String latex = contents("latex", "FriedmanTestEP.tex");
      assertTrue(latex.contains("\nNSGA\\_II&"));
      assertTrue(latex.contains("\nSMPSO\\_50\\%&"));
      assertTrue(latex.contains("\nBúsqueda&"));
    }

    @Test
    @DisplayName("given the Wilcoxon test, then the names are escaped, but not the paths")
    void givenTheWilcoxonTest_whenGenerating_thenTheNamesAreEscaped() throws IOException {
      // Act
      new GenerateWilcoxonTestTablesWithR<>(experiment).run();

      // Assert: a backslash in a string of R is written twice
      String script = contents("R", "EP.Wilcoxon.R");
      assertTrue(script.contains("algorithmList <-c(\"NSGA_II\", \"SMPSO_50%\", \"Búsqueda\")"));
      assertTrue(script.contains("problemList <-c(\"ZDT_1\", \"R&D\")"));
      assertTrue(
          script.contains(
              "algorithmNames <-c(\"NSGA\\\\_II\", \"SMPSO\\\\_50\\\\%\", \"Búsqueda\")"));
      assertTrue(script.contains("\\\\multicolumn{2}{c|}{SMPSO\\\\_50\\\\%}"));
      assertTrue(script.contains("latexTableHeader(\"ZDT\\\\_1 R\\\\&D \", \"ZDT_1 R&D \","));
    }
  }
}
