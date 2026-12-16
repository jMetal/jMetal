package org.uma.jmetal.component.examples.multiobjective.prea;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import org.uma.jmetal.component.algorithm.EvolutionaryAlgorithm;
import org.uma.jmetal.component.algorithm.multiobjective.NSGAIIIBuilder;
import org.uma.jmetal.component.algorithm.multiobjective.PREABuilder;
import org.uma.jmetal.component.algorithm.multiobjective.RVEABuilder;
import org.uma.jmetal.component.catalogue.common.termination.impl.TerminationByEvaluations;
import org.uma.jmetal.operator.crossover.impl.SBXCrossover;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.Problem;
import org.uma.jmetal.problem.multiobjective.dtlz.DTLZ1;
import org.uma.jmetal.problem.multiobjective.dtlz.DTLZ2;
import org.uma.jmetal.problem.multiobjective.dtlz.DTLZ3;
import org.uma.jmetal.problem.multiobjective.dtlz.DTLZ4;
import org.uma.jmetal.problem.multiobjective.maf.MaF01;
import org.uma.jmetal.problem.multiobjective.maf.MaF03;
import org.uma.jmetal.problem.multiobjective.maf.MaF04;
import org.uma.jmetal.problem.multiobjective.maf.MaF06;
import org.uma.jmetal.problem.multiobjective.maf.MaF07;
import org.uma.jmetal.problem.multiobjective.wfg.WFG1;
import org.uma.jmetal.problem.multiobjective.wfg.WFG2;
import org.uma.jmetal.problem.multiobjective.wfg.WFG3;
import org.uma.jmetal.problem.multiobjective.wfg.WFG4;
import org.uma.jmetal.problem.multiobjective.wfg.WFG5;
import org.uma.jmetal.problem.multiobjective.wfg.WFG6;
import org.uma.jmetal.problem.multiobjective.wfg.WFG7;
import org.uma.jmetal.problem.multiobjective.wfg.WFG8;
import org.uma.jmetal.problem.multiobjective.wfg.WFG9;
import org.uma.jmetal.qualityindicator.impl.hypervolume.impl.WFGHypervolume;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.VectorUtils;
import org.uma.jmetal.util.errorchecking.Check;
import org.uma.jmetal.util.referencepoint.ReferencePointGenerator;

/**
 * Replication of the experimental protocol of Yuan et al., "Investigating the properties of
 * indicators and an evolutionary many-objective algorithm using promising regions", IEEE TEVC
 * 25(1), 2021 (Tables I to III), to check the PREA implementation against the published results.
 *
 * <p>It runs PREA, RVEA and NSGA-III several times on the three-objective instances of the paper
 * and reports the median hypervolume, computed as in PlatEMO (objectives normalised with the
 * ideal and nadir points of the Pareto front, reference point 1.1 in the normalised space, value
 * scaled by 1.1^m). The medians published in Tables II and III are shown for comparison; those of
 * DTLZ3, DTLZ4 and WFG7-9 are in the supplementary document of the paper and are not available.
 *
 * <p>Usage: {@code PREAReplicationStudy [numberOfRuns [populationSize [problem ...]]]}, with 20
 * runs (the paper), N = 105 (the paper) and all the problems by default. N = 100 is the only other
 * population size available, and uses 100 weight vectors generated with the Riesz s-Energy method.
 */
public class PREAReplicationStudy {
  private static final List<String> ALGORITHMS = List.of("PREA", "RVEA", "NSGA-III");

  /**
   * Setting of a problem in the paper.
   *
   * @param name problem name
   * @param problem factory of the problem instance
   * @param populationSize population size of PREA and RVEA
   * @param referenceDivisions divisions of the Das-Dennis reference points of RVEA and NSGA-III,
   *     used when no weight vector file is given
   * @param weightVectorFile file with the weight vectors of RVEA and NSGA-III, or {@code null}
   * @param maxGenerations number of generations
   * @param nadir nadir point of the Pareto front (the ideal point is the origin)
   * @param publishedMedianHV published median HV of PREA, RVEA and NSGA-III, in this order, or
   *     {@code null} if they are not available
   */
  public record ProblemSetting(
      String name,
      Supplier<Problem<DoubleSolution>> problem,
      int populationSize,
      int referenceDivisions,
      String weightVectorFile,
      int maxGenerations,
      double[] nadir,
      double[] publishedMedianHV) {}

  /** Names of the three-objective problems of the paper that are configured. */
  public static final List<String> PROBLEMS =
      List.of(
          "DTLZ1", "DTLZ2", "DTLZ3", "DTLZ4", "WFG1", "WFG2", "WFG3", "WFG4", "WFG5", "WFG6",
          "WFG7", "WFG8", "WFG9", "MaF1", "MaF3", "MaF4", "MaF6", "MaF7");

  /**
   * Setting of a three-objective problem of the paper (Table I), with N = 105 or N = 100.
   *
   * @param name one of {@link #PROBLEMS}
   * @param populationSize 105 (as in the paper) or 100
   */
  public static ProblemSetting setting(String name, int populationSize) {
    Check.that(PROBLEMS.contains(name), "Unknown problem: " + name);
    Check.that(populationSize == 105 || populationSize == 100, "The population size must be 105 or 100");
    boolean paperSize = populationSize == 105;
    String file = paperSize ? null : "resources/weightVectorFiles/moead/W3D_100.dat";
    String label = name + (paperSize ? " (m=3)" : " (m=3, N=100)");

    Supplier<Problem<DoubleSolution>> problem;
    int generations;
    double[] nadir;
    switch (name) {
      case "DTLZ1" -> {
        problem = () -> new DTLZ1(7, 3);
        generations = 500;
        nadir = new double[] {0.5, 0.5, 0.5};
      }
      case "DTLZ2" -> {
        problem = () -> new DTLZ2(12, 3);
        generations = 200;
        nadir = new double[] {1, 1, 1};
      }
      case "DTLZ3" -> {
        problem = () -> new DTLZ3(12, 3);
        generations = 500;
        nadir = new double[] {1, 1, 1};
      }
      case "DTLZ4" -> {
        problem = () -> new DTLZ4(12, 3);
        generations = 200;
        nadir = new double[] {1, 1, 1};
      }
      case "MaF1" -> {
        problem = () -> new MaF01(12, 3);
        generations = 300;
        nadir = new double[] {1, 1, 1};
      }
      case "MaF3" -> {
        problem = () -> new MaF03(12, 3);
        generations = 600;
        nadir = new double[] {1, 1, 1};
      }
      case "MaF4" -> {
        problem = () -> new MaF04(12, 3);
        generations = 300;
        nadir = new double[] {2, 4, 8};
      }
      case "MaF6" -> {
        problem = () -> new MaF06(12, 3);
        generations = 200;
        nadir = new double[] {0.7071067811861939, 0.7071067811861939, 1};
      }
      case "MaF7" -> {
        problem = () -> new MaF07(22, 3);
        generations = 400;
        nadir = new double[] {0.859401, 0.859401, 6};
      }
      default -> {
        // WFG1-9: n = m - 1 + 10 = 12 variables (k = 4, l = 8); the PF is [0, 2i]
        problem = wfg(name);
        generations = switch (name) {
          case "WFG1" -> 400;
          case "WFG2", "WFG3" -> 300;
          default -> 200;
        };
        nadir = new double[] {2, 4, 6};
      }
    }
    return new ProblemSetting(
        label, problem, populationSize, 13, file, generations, nadir,
        paperSize ? PUBLISHED_MEDIAN_HV.get(name) : null);
  }

  /** Median HV published for N = 105 and m = 3 (PREA, RVEA, NSGA-III), Tables II and III. */
  private static final Map<String, double[]> PUBLISHED_MEDIAN_HV =
      Map.ofEntries(
          Map.entry("DTLZ1", new double[] {8.41e-1, 8.44e-1, 8.44e-1}),
          Map.entry("DTLZ2", new double[] {5.60e-1, 5.62e-1, 5.62e-1}),
          Map.entry("WFG1", new double[] {9.17e-1, 7.89e-1, 8.43e-1}),
          Map.entry("WFG2", new double[] {9.36e-1, 9.21e-1, 9.29e-1}),
          Map.entry("WFG3", new double[] {6.34e-1, 5.91e-1, 6.25e-1}),
          Map.entry("WFG4", new double[] {5.58e-1, 5.37e-1, 5.47e-1}),
          Map.entry("WFG5", new double[] {5.20e-1, 5.12e-1, 5.18e-1}),
          Map.entry("WFG6", new double[] {5.08e-1, 4.80e-1, 4.92e-1}),
          Map.entry("MaF1", new double[] {2.21e-1, 1.84e-1, 2.10e-1}),
          Map.entry("MaF3", new double[] {9.61e-1, 9.10e-1, 9.56e-1}),
          Map.entry("MaF4", new double[] {1.67e-1, 2.26e-1, 3.78e-1}),
          Map.entry("MaF6", new double[] {1.99e-1, 1.60e-1, 1.94e-1}),
          Map.entry("MaF7", new double[] {2.65e-1, 2.61e-1, 2.72e-1}));

  private static Supplier<Problem<DoubleSolution>> wfg(String name) {
    return switch (name) {
      case "WFG1" -> () -> new WFG1(4, 8, 3);
      case "WFG2" -> () -> new WFG2(4, 8, 3);
      case "WFG3" -> () -> new WFG3(4, 8, 3);
      case "WFG4" -> () -> new WFG4(4, 8, 3);
      case "WFG5" -> () -> new WFG5(4, 8, 3);
      case "WFG6" -> () -> new WFG6(4, 8, 3);
      case "WFG7" -> () -> new WFG7(4, 8, 3);
      case "WFG8" -> () -> new WFG8(4, 8, 3);
      case "WFG9" -> () -> new WFG9(4, 8, 3);
      default -> throw new IllegalArgumentException("Unknown WFG problem: " + name);
    };
  }

  /** WFG4 with three objectives: n = 12 variables (k = 4, l = 8), N = 105, 200 generations. */
  public static ProblemSetting wfg4ThreeObjectives() {
    return setting("WFG4", 105);
  }

  public static void main(String[] args) {
    int runs = args.length > 0 ? Integer.parseInt(args[0]) : 20;
    int populationSize = args.length > 1 ? Integer.parseInt(args[1]) : 105;
    var problems = args.length > 2 ? Arrays.asList(args).subList(2, args.length) : PROBLEMS;

    System.out.printf("%d runs, N = %d. Median HV: jMetal [paper]%n", runs, populationSize);
    System.out.printf("%-8s %-18s %-18s %-18s%n", "Problem", "PREA", "RVEA", "NSGA-III");
    for (var name : problems) {
      var setting = setting(name, populationSize);
      var cells = new ArrayList<String>();
      for (int i = 0; i < ALGORITHMS.size(); i++) {
        double median = median(hypervolumes(ALGORITHMS.get(i), setting, runs));
        cells.add(
            setting.publishedMedianHV() == null
                ? String.format("%.4f [  -   ]", median)
                : String.format("%.4f [%.4f]", median, setting.publishedMedianHV()[i]));
      }
      System.out.printf("%-8s %-18s %-18s %-18s%n", name, cells.get(0), cells.get(1), cells.get(2));
    }
  }

  /** Hypervolume of the final nondominated solutions of each of the runs of an algorithm. */
  public static double[] hypervolumes(String algorithm, ProblemSetting setting, int runs) {
    var values = new double[runs];
    for (int run = 0; run < runs; run++) {
      var population = SolutionListUtils.getNonDominatedSolutions(runAlgorithm(algorithm, setting));
      var objectives = SolutionListUtils.getMatrixWithObjectiveValues(population);
      values[run] = normalizedHypervolume(objectives, setting.nadir());
    }
    return values;
  }

  private static List<DoubleSolution> runAlgorithm(String algorithm, ProblemSetting setting) {
    var problem = setting.problem().get();
    var vectors = referenceVectors(setting, problem.numberOfObjectives());
    var crossover = new SBXCrossover(1.0, 20.0);
    var mutation = new PolynomialMutation(1.0 / problem.numberOfVariables(), 20.0);
    int populationSize = setting.populationSize();
    int evaluations = populationSize * setting.maxGenerations();

    EvolutionaryAlgorithm<DoubleSolution> ea =
        switch (algorithm) {
          case "PREA" ->
              new PREABuilder<>(problem, populationSize, crossover, mutation)
                  .setTermination(new TerminationByEvaluations(evaluations))
                  .build();
          case "RVEA" ->
              new RVEABuilder<>(
                      problem,
                      populationSize,
                      evaluations,
                      crossover,
                      mutation,
                      2.0,
                      0.1,
                      vectors)
                  .build();
          case "NSGA-III" -> {
            // The population size of NSGA-III is the number of reference points rounded up to a
            // multiple of four, so the number of evaluations is adjusted to keep the generations.
            var builder = new NSGAIIIBuilder<>(problem, vectors, crossover, mutation);
            int nsgaiiiPopulationSize = (vectors.size() + 3) / 4 * 4;
            yield builder
                .setTermination(
                    new TerminationByEvaluations(nsgaiiiPopulationSize * setting.maxGenerations()))
                .build();
          }
          default -> throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
        };
    ea.run();
    return new ArrayList<>(ea.result());
  }

  private static List<double[]> referenceVectors(ProblemSetting setting, int numberOfObjectives) {
    if (setting.weightVectorFile() == null) {
      return ReferencePointGenerator.generateSingleLayer(
          numberOfObjectives, setting.referenceDivisions());
    }
    try {
      return Arrays.asList(VectorUtils.readVectors(setting.weightVectorFile()));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /**
   * Hypervolume as computed by PlatEMO: objectives are normalised with the ideal point (the origin
   * or the minimum of the solutions, if lower) and the nadir point of the Pareto front scaled by
   * 1.1, solutions outside the unit reference point are discarded, and the exact hypervolume with
   * reference point (1, ..., 1) is returned.
   */
  public static double normalizedHypervolume(double[][] objectives, double[] nadir) {
    int m = nadir.length;
    var ideal = new double[m];
    for (var point : objectives) {
      for (int q = 0; q < m; q++) {
        ideal[q] = Math.min(ideal[q], point[q]);
      }
    }
    var inside = new ArrayList<double[]>();
    for (var point : objectives) {
      var normalized = new double[m];
      boolean dominatedByReference = true;
      for (int q = 0; q < m; q++) {
        normalized[q] = (point[q] - ideal[q]) / ((nadir[q] - ideal[q]) * 1.1);
        dominatedByReference &= normalized[q] <= 1.0;
      }
      if (dominatedByReference) {
        inside.add(normalized);
      }
    }
    if (inside.isEmpty()) {
      return 0.0;
    }
    var referencePoint = new double[m];
    Arrays.fill(referencePoint, 1.0);
    return new WFGHypervolume(referencePoint).compute(inside.toArray(double[][]::new));
  }

  public static double median(double[] values) {
    var sorted = values.clone();
    Arrays.sort(sorted);
    int n = sorted.length;
    return n % 2 == 1 ? sorted[n / 2] : (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0;
  }
}
