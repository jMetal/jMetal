jMetal project Web site
=======================

.. image:: https://github.com/jMetal/jMetal/actions/workflows/build.yml/badge.svg
    :alt: Build Status
    :target: https://github.com/jMetal/jMetal/actions/workflows/build.yml

.. image:: https://github.com/jMetal/jMetal/actions/workflows/test.yml/badge.svg
    :alt: Test Status
    :target: https://github.com/jMetal/jMetal/actions/workflows/test.yml

.. image:: https://github.com/jMetal/jMetal/actions/workflows/integration-test.yml/badge.svg
    :alt: Integration Test Status
    :target: https://github.com/jMetal/jMetal/actions/workflows/integration-test.yml

.. image:: https://app.readthedocs.org/projects/jmetal/badge/?version=latest
   :alt: Documentation Status
   :target: https://jmetal.readthedocs.io/?badge=latest

jMetal is a Java-based framework for multi-objective optimization with metaheuristics.
The last stable version is 8.0.1.
The most recent documentation is hosted in https://jmetal.readthedocs.io.


jMetal 8.0.1 is a Maven project structured in the following sub-projects:

+---------------------+------------------------------------+
| Sub-project         |  Contents                          | 
+=====================+====================================+
| jmetal-core         |  Core classes                      |
+---------------------+------------------------------------+
| jmetal-algorithm    |  Algorithm implementations         |
+---------------------+------------------------------------+
| jmetal-problem      |  Benchmark problems                |
+---------------------+------------------------------------+
| jmetal-lab          |  Experimentation and visualization |
+---------------------+------------------------------------+
| jmetal-parallel     |  Parallel extensions               |
+---------------------+------------------------------------+
| jmetal-auto         |  Auto-design and configuration     |
+---------------------+------------------------------------+
| jmetal-component    |  Component-based algorithms        |
+---------------------+------------------------------------+

.. note::

  jMetal 7.6 is the last version in which ``jmetal-auto`` is updated. From now on this sub-project is
  frozen, as its functionality is covered by the `Evolver <https://github.com/jMetal/Evolver>`_ project, which is under active development.


Related projects
----------------
* `jMetalPy <https://github.com/jMetal/jmetalpy>`_: jMetal in Python
* `SAES <https://github.com/jMetal/SAES>`_: Python library to analyze and compare the performance of multi-objective algorithms
* `Evolver <https://github.com/jMetal/Evolver>`_: Java framework for the automated meta-optimization of multi-objective metaheuristics, which formulates their automatic configuration and design as a multi-objective optimization problem
* `Evolver-Studio <https://github.com/jMetal/Evolver-Studio>`_: graphical interface for Evolver (Python/Streamlit application)

Python scripts (NEW)
--------------------

The ``scripts/`` directory contains Python utilities for visualising Pareto fronts produced by
jMetal algorithms (any ``FUN.csv`` file):

+-------------------------------+--------------------------------------------------------+
| Script                        | Description                                            |
+===============================+========================================================+
| ``plot_front.py``             | Static matplotlib figure (2D/3D scatter, parallel      |
|                               | coordinates for >3 objectives). Saves to PNG/PDF/SVG.  |
+-------------------------------+--------------------------------------------------------+
| ``plot_front_interactive.py`` | Interactive Plotly viewer (rotate 3D fronts, hover for |
|                               | values). Opens in the browser or saves as HTML.        |
+-------------------------------+--------------------------------------------------------+

Install dependencies and run::

    # venv
    python -m venv .venv && source .venv/bin/activate
    pip install -r scripts/requirements.txt

    # conda
    conda create -n jmetal python=3.11 && conda activate jmetal
    pip install -r scripts/requirements.txt

    # Usage examples
    python scripts/plot_front.py FUN.csv
    python scripts/plot_front.py FUN.csv referenceFront.csv --mode side --output fig.png
    python scripts/plot_front_interactive.py FUN.csv referenceFront.csv --mode both




Changelog
---------

* [12/28/2026] Four algorithms for constrained multi-objective problems in ``jmetal-algorithm``: CCMO,
  C-TAEA, ToP and CMOEA-MS. They follow the reference code of PlatEMO. See the `constraints section
  <https://jmetal.readthedocs.io/en/latest/constraints.html>`_ of the documentation.

* [12/27/2026] CF9-CF16 store their constraints in the sign convention of jMetal, one value per
  constrained angle as the paper defines them, and no longer precompute their violation. Their
  feasible regions and violation degrees do not change, but their numbers of constraints and of
  violated constraints do, so results obtained on them in earlier versions with techniques that use
  those numbers or the value of each constraint are not comparable.

* [12/16/2026] PREA (promising-region based EMO algorithm, Yuan et al., IEEE TEVC 25(1), 2021), a
  many-objective algorithm that does not use reference points, in the component-based package
  (``PREABuilder``). ``PREAReplicationStudy``, in the examples, runs it against RVEA and NSGA-III with
  the protocol of the paper, and its hypervolume results on the three-objective instances agree with
  the published ones on most of them.

* [12/15/2026] jMetal 8.1 (in development). Changes that can affect existing code or results:
  ``LZ09F1`` has 30 variables by default instead of 10, as in the original paper, so its results are
  not comparable with those of earlier versions; ``QualityIndicatorSummary.csv`` has the format
  required by `SAES <https://github.com/jMetal/SAES>`_ (``algorithm,instance,metric,run_id,value,maximize``);
  ``OXDCrossover`` recombines the parents, as the order crossover does, instead of returning them
  swapped (`#535 <https://github.com/jMetal/jMetal/issues/535>`_), so the results of the algorithms
  that use it change; the classic ``SMSEMOA`` uses the dominance comparator of its builder, which had
  no effect, so by default it takes the constraints into account and its results on constrained
  problems change. ``GDE3`` no longer stops with an exception on problems with constraints;
  the tables of ``GenerateWilcoxonTestTablesWithR`` take the best algorithm from the test instead of
  from the medians; the LaTeX tables of the experiments escape the special characters of the names
  (``_``, ``%``, ``&``...), so LaTeX code in the name of an algorithm or a problem is printed as is;
  the Friedman tables of the indicators that are better when higher, such as the hypervolume, had the
  ranking reversed, and now the best algorithm has the rank 1 for all the indicators (the right
  ranking of an earlier table is the number of algorithms plus one, minus the ranking in the table);
  ``IntegerSBXCrossover`` and ``IntegerPolynomialMutation`` round instead of truncating, which biased
  the search towards zero, ``IntegerSimpleRandomMutation`` can generate the upper bound, and
  ``InsertMutation`` inserts the element at the selected position, so the results of the algorithms
  that use these operators change; the strength of the non-uniform mutation of the algorithms of
  ``jmetal-auto`` decreases during the run, as it should, so the configurations that use it change;
  ``ABYSSBuilder`` uses the mutation operator that is set, which was ignored;
  ``StochasticUniversalSampling`` shuffles the mating pool, whose solutions were mated with themselves
  or with their neighbors in the ranking; ``TerminationByQualityIndicator`` ignores the infeasible
  solutions, with which a run could stop without having found any feasible one; the reference fronts
  of ZCAT13, ZCAT16 (with three or more objectives), Srinivas and Osyczka2 are exact, so the values
  of the indicators computed with the former files are not comparable.

* [12/03/2026] jMetal 8.0.1 is released. It fixes ``RE41``, whose variables were rounded to integers
  and are now continuous, as in the reference implementation of the RE suite: the results of this
  problem are not comparable with those of earlier versions.

* [12/01/2026] jMetal 8.0 is released. Changes that can affect existing code or results: FDA1, FDA2 and
  FDA3 have changed, ``DynamicNSGAII`` has another constructor and behavior,
  ``CoverageChangeDetector`` and the field ``keyHit`` of ``TerminationByKeyboard`` are removed, and
  ``SPEA2Builder.setK()``, which had no effect, now works. See the changelog section of the
  documentation for the complete list.

* [11/19/2026] New InDM2, the interactive dynamic algorithm of Nebro et al. (2018), without streaming
  frameworks, on a new ``DynamicAlgorithm`` that can be stopped with a stopping condition or a stop
  request and restarts the search when the problem changes. ``DynamicNSGAII`` **is rewritten on
  it**: it no longer runs forever, and ends after 30 changes of the problem by default.

* [11/19/2026] New dynamic problems DF1-DF14 (CEC 2018). **FDA2 now follows the original
  definition of Farina, Deb and Amato**; the former one, FDA2mod of Mehnen et al., is ``FDA2Mod``.
  FDA1, FDA3, FDA4 and FDA5 have the default settings of the paper. See the changelog section of the
  documentation.

* [11/11/2026] New adaptive stopping criterion ``TerminationByMutualDominationRate`` (MGBM), which
  stops when the population no longer improves, as a stopping condition or as a warning of stagnation.
  See the termination components in the documentation for how to use it.

* [11/11/2026] New termination conditions: ``TerminationByUserRequest``, to stop an algorithm that
  runs in a background thread from a user interface, and ``TerminationByAnyOf``, to combine several
  conditions (e.g. a stop requested by the user or a maximum computing time). ``TerminationByKeyboard``
  is built on the first one, which fixes the visibility of its flag and the thread that kept the JVM alive.

* [11/05/2026] jMetal 7.11 is released. It adds ways to start algorithms from given solutions and
  does not change existing code or results: ``SMSEMOABuilder`` and ``MOEADBuilder`` accept a custom
  initial population, ``PAESBuilder`` an initial solution, and the asynchronous genetic algorithm and
  NSGA-II of ``jmetal-parallel`` the initial solutions. See the changelog section of the
  documentation for the details.

* [11/03/2026] jMetal 7.10 is released. Changes that can affect existing code or results: the fixes
  of this release change the results of the asynchronous NSGA-II, SMS-EMOA, NSGA-II-DE, SMS-EMOA-DE,
  the PSO algorithms with a linear inertia weight, MOEA/D with a non-default neighborhood, the
  current-to-rand variants of the DE crossover, CF10 and the LIR-CMOP problems, among others; the
  constructor without arguments of ``EpsilonDominanceComparator`` is removed. See the changelog
  section of the documentation for the complete list.

* [11/03/2026] Fixes in ``jmetal-parallel``: the asynchronous algorithms evaluated their initial
  population twice, and they waited forever if the evaluation of a problem failed in a worker.

* [11/03/2026] Fixes in ``jmetal-component`` that can change results: NSGA-II-DE and SMS-EMOA-DE applied
  differential evolution always to the first solution of the population, the linear inertia weight
  strategies of PSO did not follow the iterations, and the builders of MOEA/D and MOEA/D-DE ignored the
  neighborhood size and the neighborhood selection probability.

* [11/03/2026] Fixes in the ``util`` package of ``jmetal-core`` that can change results:
  ``MergeNonDominatedSortRanking`` (used by SMS-EMOA and the asynchronous NSGA-II) gave wrong ranks to
  populations with ties in the first objective, and the C25, C49, L25 and L41 neighborhoods had wrong
  neighbors at the borders of the mesh.

* [11/03/2026] Fixed the binary tournament of ``AsynchronousMultiThreadedNSGAII``: it ignored the
  ranks, so the parents were chosen by crowding distance only. Results obtained with it in earlier
  versions are not comparable.

* [10/29/2026] Fixes that change results: the ``CURRENT_TO_RAND_1_BIN`` and ``CURRENT_TO_RAND_1_EXP``
  variants of ``DifferentialEvolutionCrossover`` had no mutation (every mutated variable was set to
  0), and CF10 did not count its second constraint in the violation. Results obtained with them in
  earlier versions are not valid.

* [10/26/2026] The LIR-CMOP problems follow the paper (Fan et al., 2019): their definitions change,
  so the results obtained with LIRCMOP5 to LIRCMOP14 in earlier versions are not comparable, and they
  have exact reference fronts.

* [10/26/2026] The constrained problems DC1-DTLZ1 to DC3-DTLZ3 (package ``dcdtlz``) and CF1 to CF10
  of the CEC 2009 competition (package ``cec2009``, classes ``CEC2009CF1`` to ``CEC2009CF10``), with
  their reference fronts.

* [10/23/2026] jMetal 7.9 is released. Changes that can affect existing code or results: the
  problems of the CEC 2021 suite are named ``RCM01`` to ``RCM50``; the random selection of the
  algorithms and the normalization of SMS-EMOA and NSGA-III have changed, so the results for a given
  seed are not the same as in 7.8; the quality indicators and ``NormalizeUtils`` reject invalid
  fronts with an exception. See the changelog section of the documentation for the complete list.

* [10/23/2026] Constraint-handling techniques (package ``org.uma.jmetal.util.constrainthandling``):
  the constrained-domination principle, the epsilon-constrained method, push and pull search,
  stochastic ranking and the self-adaptive penalty, which the component-based NSGA-II, NSGA-III,
  SMS-EMOA, AGE-MOEA, RDSMOEA, PAES, SMPSO and MOEA/D take with ``setConstraintHandlingTechnique``.
  ``Termination`` gives the progress of the run, which the techniques that change during the run
  use. See the `constraints section <https://jmetal.readthedocs.io/en/latest/constraints.html>`_.

* [10/23/2026] Random numbers in parallel threads: ``ThreadLocalRandomGenerator`` gives each thread
  its own generator, ``ExecuteAlgorithms`` installs it with more than one core and runs on as many
  threads as cores, and ``ExperimentBuilder.setSeed`` makes a parallel experiment reproducible.
  The random selection draws only the selected elements, so the results for a given seed change.

* [10/23/2026] Reference fronts of the CRE problems and of the CEC 2021 suite, whose problems are
  now named ``RCM01`` to ``RCM50``, and a page on the constrained benchmarks and their reference
  fronts in the documentation.

* [10/22/2026] Fixes in the normalization of the fronts (``NormalizeUtils``, ``NormalizedHypervolume``,
  the classic and the component-based NSGA-III), the hypervolume with negative reference points, the
  hypervolume contributions of SMS-EMOA with four or more objectives, and the argument checks of the
  quality indicators.

* [10/21/2026] The MW and DAS-CMOP constrained problems, reference fronts of the C-DTLZ, DAS-CMOP and
  MW problems, all the reference fronts in CSV in ``resources/referenceFronts``, and constraint
  handling in RVEA (C-RVEA) and iRVEA.

* [10/13/2026] jMetal 7.8 is released.

* [10/13/2026] Reference fronts of the MaF problems with 3 objectives
  (``resources/referenceFronts/MaFxx.3D.csv``, MaF01 to MaF15), next to the existing ones for 5,
  10 and 15 objectives. They are written with PlatEMO's method for this benchmark (points spread on
  the simplex and mapped to the front of each problem) by ``scripts/maf_reference_fronts.py`` of
  Evolver, whose ``MaFReferenceFrontsIT`` checks them against the problems of jMetal.

* [10/05/2026] ``AngleDensityEstimator.value`` returns 0.0, the worst density, for a solution whose
  density has not been computed, as the crowding, kNN and shifted estimators do, instead of throwing
  an exception. A selection that compares the population by density before the estimator has
  computed it (a tournament, a ranking or a stochastic universal sampling in an algorithm such as
  RDEMOEA or SSMOEA) failed with ``The parameter 'object' is null``, so the estimator could not
  replace the others.

* [10/05/2026] Fixed the multi-objective TSP instances ``KroBC100TSP`` and ``KroBD100TSP``: they read
  ``kroAC100.tsp`` and ``kroAD100.tsp``, files that do not exist, so they could not be created; they
  now read ``kroC100.tsp`` and ``kroD100.tsp``.

The complete list of changes is available in the `changelog section of the documentation
<https://jmetal.readthedocs.io/en/latest/changelog.html>`_.
