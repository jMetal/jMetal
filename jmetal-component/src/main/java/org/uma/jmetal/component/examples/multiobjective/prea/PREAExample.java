package org.uma.jmetal.component.examples.multiobjective.prea;

import java.io.IOException;
import org.uma.jmetal.component.algorithm.multiobjective.PREABuilder;
import org.uma.jmetal.component.catalogue.common.termination.impl.TerminationByEvaluations;
import org.uma.jmetal.operator.crossover.impl.SBXCrossover;
import org.uma.jmetal.operator.mutation.impl.PolynomialMutation;
import org.uma.jmetal.problem.ProblemFactory;
import org.uma.jmetal.qualityindicator.QualityIndicatorUtils;
import org.uma.jmetal.solution.doublesolution.DoubleSolution;
import org.uma.jmetal.util.JMetalLogger;
import org.uma.jmetal.util.SolutionListUtils;
import org.uma.jmetal.util.VectorUtils;
import org.uma.jmetal.util.fileoutput.SolutionListOutput;
import org.uma.jmetal.util.fileoutput.impl.DefaultFileOutputContext;
import org.uma.jmetal.util.pseudorandom.JMetalRandom;

/**
 * Example of configuration and execution of PREA (Promising-Region based EMO Algorithm) on the
 * three-objective DTLZ3 problem, using the component-based architecture.
 */
public class PREAExample {
  public static void main(String[] args) throws IOException {
    var problem =
        ProblemFactory.<DoubleSolution>loadProblem(
            "org.uma.jmetal.problem.multiobjective.dtlz.DTLZ3");
    var referenceParetoFront = "resources/referenceFronts/DTLZ3.3D.csv";

    var crossover = new SBXCrossover(1.0, 20.0);
    var mutation = new PolynomialMutation(1.0 / problem.numberOfVariables(), 20.0);

    var prea =
        new PREABuilder<>(problem, 100, crossover, mutation)
            .setTermination(new TerminationByEvaluations(40000))
            .build();

    prea.run();

    var population = prea.result();
    JMetalLogger.logger.info("Total execution time : " + prea.totalComputingTime() + "ms");
    JMetalLogger.logger.info("Number of evaluations: " + prea.numberOfEvaluations());

    new SolutionListOutput(population)
        .setVarFileOutputContext(new DefaultFileOutputContext("VAR.csv", ","))
        .setFunFileOutputContext(new DefaultFileOutputContext("FUN.csv", ","))
        .print();

    JMetalLogger.logger.info("Random seed: " + JMetalRandom.getInstance().getSeed());
    QualityIndicatorUtils.printQualityIndicators(
        SolutionListUtils.getMatrixWithObjectiveValues(population),
        VectorUtils.readVectors(referenceParetoFront, ","));
  }
}
