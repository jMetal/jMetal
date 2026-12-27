package org.uma.jmetal.operator;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.function.DoubleFunction;
import java.util.stream.DoubleStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.uma.jmetal.operator.crossover.impl.DifferentialEvolutionCrossover;
import org.uma.jmetal.operator.crossover.impl.DifferentialEvolutionCrossover.DE_VARIANT;
import org.uma.jmetal.operator.crossover.impl.IntegerSBXCrossover;
import org.uma.jmetal.operator.crossover.impl.SDXCrossover;
import org.uma.jmetal.operator.mutation.impl.CDGMutation;
import org.uma.jmetal.operator.mutation.impl.IntegerPolynomialMutation;
import org.uma.jmetal.operator.mutation.impl.IntegerSimpleRandomMutation;
import org.uma.jmetal.operator.mutation.impl.LevyFlightMutation;
import org.uma.jmetal.operator.mutation.impl.NonUniformMutation;
import org.uma.jmetal.operator.mutation.impl.PowerLawMutation;
import org.uma.jmetal.operator.mutation.impl.SimpleRandomMutation;
import org.uma.jmetal.operator.mutation.impl.UniformMutation;

@DisplayName("Checks of the parameters of the operators")
class OperatorParameterChecksTest {

  private static final double NAN = Double.NaN;
  private static final double INFINITY = Double.POSITIVE_INFINITY;

  private static Stream<Arguments> cases(
      String parameter, DoubleFunction<Object> constructor, double... values) {
    return DoubleStream.of(values)
        .mapToObj(value -> Arguments.of(parameter, value, constructor));
  }

  static Stream<Arguments> invalidValues() {
    DE_VARIANT variant = DE_VARIANT.RAND_1_BIN;
    return Stream.of(
            cases("DE cr", v -> new DifferentialEvolutionCrossover(v, 0.5, variant), NAN, -0.1, 1.1),
            cases("DE f", v -> new DifferentialEvolutionCrossover(1.0, v, variant), NAN, INFINITY),
            cases("SDX f", v -> new SDXCrossover(0.9, v), NAN, INFINITY),
            cases("integer SBX index", v -> new IntegerSBXCrossover(0.9, v), NAN, -1.0),
            cases("uniform probability", v -> new UniformMutation(v, 0.5), NAN, -0.1, 1.1),
            cases("uniform perturbation", v -> new UniformMutation(0.1, v), NAN, -0.1, INFINITY),
            cases("non-uniform probability", v -> new NonUniformMutation(v, 0.5, 10), NAN, -0.1, 1.1),
            cases(
                "non-uniform perturbation",
                v -> new NonUniformMutation(0.1, v, 10), NAN, -0.1, INFINITY),
            cases("non-uniform iterations", v -> new NonUniformMutation(0.1, 0.5, (int) v), 0, -1),
            cases("simple random probability", SimpleRandomMutation::new, NAN, -0.1, 1.1),
            cases(
                "integer simple random probability",
                IntegerSimpleRandomMutation::new, NAN, -0.1, 1.1),
            cases(
                "integer polynomial probability",
                v -> new IntegerPolynomialMutation(v, 20.0), NAN, -0.1, 1.1),
            cases(
                "integer polynomial index", v -> new IntegerPolynomialMutation(0.1, v), NAN, -1.0),
            cases("CDG probability", v -> new CDGMutation(v, 20.0), NAN, -0.1, 1.1),
            cases("CDG delta", v -> new CDGMutation(0.1, v), NAN, -1.0),
            cases("power law probability", v -> new PowerLawMutation(v, 1.0), NAN, -0.1, 1.1),
            cases("power law delta", v -> new PowerLawMutation(0.1, v), NAN, 0.0),
            cases("Levy probability", v -> new LevyFlightMutation(v, 1.5, 0.01), NAN, -0.1, 1.1),
            cases("Levy beta", v -> new LevyFlightMutation(0.1, v, 0.01), NAN, 1.0, 2.1),
            cases("Levy step size", v -> new LevyFlightMutation(0.1, 1.5, v), NAN, 0.0))
        .flatMap(stream -> stream);
  }

  static Stream<Arguments> limitValues() {
    DE_VARIANT variant = DE_VARIANT.RAND_1_BIN;
    return Stream.of(
            cases("DE cr", v -> new DifferentialEvolutionCrossover(v, 0.5, variant), 0.0, 1.0),
            cases("DE f", v -> new DifferentialEvolutionCrossover(1.0, v, variant), 0.0, 2.0),
            cases("integer SBX index", v -> new IntegerSBXCrossover(0.9, v), 0.0),
            cases("uniform probability", v -> new UniformMutation(v, 0.5), 0.0, 1.0),
            cases("uniform perturbation", v -> new UniformMutation(0.1, v), 0.0, 5.0),
            cases("non-uniform perturbation", v -> new NonUniformMutation(0.1, v, 1), 0.0, 5.0),
            cases("simple random probability", SimpleRandomMutation::new, 0.0, 1.0),
            cases("CDG delta", v -> new CDGMutation(1.0, v), 0.0),
            cases("integer polynomial index", v -> new IntegerPolynomialMutation(1.0, v), 0.0),
            cases("Levy beta", v -> new LevyFlightMutation(1.0, v, 0.01), 1.1, 2.0))
        .flatMap(stream -> stream);
  }

  @Nested
  @DisplayName("When creating an operator")
  class WhenCreatingAnOperator {

    @ParameterizedTest(name = "{0} = {1}")
    @MethodSource("org.uma.jmetal.operator.OperatorParameterChecksTest#invalidValues")
    @DisplayName("given an invalid value, when constructed, then an exception is thrown")
    void givenAnInvalidValue_whenConstructed_thenAnExceptionIsThrown(
        String parameter, double value, DoubleFunction<Object> constructor) {
      assertThatThrownBy(() -> constructor.apply(value)).isInstanceOf(RuntimeException.class);
    }

    @ParameterizedTest(name = "{0} = {1}")
    @MethodSource("org.uma.jmetal.operator.OperatorParameterChecksTest#limitValues")
    @DisplayName("given a value at the limit of its range, when constructed, then it is accepted")
    void givenAValueAtTheLimit_whenConstructed_thenItIsAccepted(
        String parameter, double value, DoubleFunction<Object> constructor) {
      assertThatCode(() -> constructor.apply(value)).doesNotThrowAnyException();
    }
  }
}
