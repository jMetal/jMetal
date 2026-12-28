package org.uma.jmetal.component.algorithm.multiobjective;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.uma.jmetal.component.examples.multiobjective.prea.PREAReplicationStudy;

@DisplayName("Integration test replicating a published result of PREA")
class PREAReplicationIT {
  /** Median HV of PREA on WFG4 with three objectives reported in Table II of the paper. */
  private static final double PUBLISHED_MEDIAN_HV = 0.558;

  private static final double TOLERANCE = 0.01;
  private static final int RUNS = 5;

  @Test
  @DisplayName(
      "given WFG4 with three objectives, when running PREA, then the median hypervolume is the"
          + " published one")
  void givenWFG4WithThreeObjectives_whenRunningPREA_thenMedianHypervolumeIsThePublishedOne() {
    // Arrange
    var setting = PREAReplicationStudy.wfg4ThreeObjectives();

    // Act
    var median =
        PREAReplicationStudy.median(PREAReplicationStudy.hypervolumes("PREA", setting, RUNS));

    // Assert
    assertThat(median).isCloseTo(PUBLISHED_MEDIAN_HV, offset(TOLERANCE));
  }
}
