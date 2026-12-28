Changelog
=========

This page lists the changes of the jMetal project, most recent first. The README of the project
only includes the latest entries.

* [12/28/2026] Four algorithms for constrained multi-objective optimization in ``jmetal-algorithm``,
  which follow the reference code of PlatEMO. See :ref:`constraints`.

  - CCMO (`#521 <https://github.com/jMetal/jMetal/pull/521>`_), the coevolutionary framework of Tian et
    al. (IEEE TEVC 25(1), 2021), in the package ``org.uma.jmetal.algorithm.multiobjective.ccmo``.
  - C-TAEA (`#524 <https://github.com/jMetal/jMetal/pull/524>`_), the two-archive evolutionary algorithm
    of Li et al. (IEEE TEVC 23(2), 2019), in the package ``ctaea``. The ideal point of its Tchebycheff
    functions is the one of the paper instead of the one of PlatEMO.
  - ToP (`#525 <https://github.com/jMetal/jMetal/pull/525>`_), the two-phase framework of Liu and Wang
    (IEEE TEVC 23(5), 2019) with NSGA-II in its second phase, in the package ``top``.
  - CMOEA-MS (`#526 <https://github.com/jMetal/jMetal/pull/526>`_), the algorithm with two stages of
    Tian et al. (IEEE Transactions on Cybernetics, 2022), in the package ``cmoeams``.

* [12/27/2026] CF9-CF16 of the ``cf`` package store their constraints in the sign convention of
  jMetal and as the paper defines them (Zhou, Xiang and He, IEEE TEVC 25(1), 2021): besides the
  radius constraints, ``1 - (S + h)`` and, with a positive radius, ``S + h - r``, one value per
  constrained angle, ``max(1/4 - theta_i, theta_i - 3/4)`` (C type, CF9-CF12) or
  ``min(max(1/10 - theta_i, theta_i - 2/5), max(7/10 - theta_i, theta_i - 4/5))`` (D type,
  CF13-CF16), which is negative when the angle lies in an excluded interval. They stored instead two
  values per excluded interval, positive when violated, of which a single positive one did not mean a
  violation, and precomputed the overall violation degree and the number of violated constraints as
  solution attributes; now they precompute nothing, and their ``constraints()`` can be read as those
  of any other problem. With ``k`` constrained angles (``k = 2`` with three objectives), they have
  ``k + 1`` constraints (CF9 and CF13) or ``k + 2`` (the others) instead of ``2k + 1`` or ``2k + 2``
  (CF9-CF12) and ``4k + 1`` or ``4k + 2`` (CF13-CF16). The feasible region does not change, nor does
  the overall violation degree, up to the last bits of the sum (``ConstraintHandling`` adds the
  negative values with compensated summation). The number of violated constraints counts one per
  angle in an excluded interval, as in the paper, instead of two (C type) or three (D type). **The
  results obtained on CF9-CF16 in earlier versions with techniques that use the number of violated
  constraints or the value of each constraint, such as ``NumberOfViolatedConstraintsComparator``, the
  ``ViolationThresholdCriterion`` of MOEA/D and ``SelfAdaptivePenalty``, are not comparable with those
  of this version.** See :ref:`constrainedBenchmarks`.

* [12/16/2026] PREA (promising-region based EMO algorithm), after Yuan, Liu, Gu, Zhang and He (IEEE
  TEVC 25(1), 2021), in the component-based package: ``PREABuilder`` with ``PREAReplacement``,
  ``PREASelection`` and ``PREAVariation``. It ranks the solutions with a ratio-based binary indicator,
  keeps those inside the promising region delimited by the best ones, and removes the most crowded
  ones with a distance parallel to the hyperplane of the normalized front, so it needs no reference
  points or vectors.

  - The replacement follows the reference implementation in PlatEMO where it differs from the paper:
    the nondominated solutions are those with fitness greater than or equal to zero, and the promising
    region is normalized by dividing by its upper bound. Its survivors match those of the original
    code on the test cases.
  - ``PREAVariation`` keeps the second child of the crossover, because the SBX of jMetal exchanges
    the variables that are not crossed between the children; with the first one the offspring
    resembles the partner instead of the solution that is evolved, and runs lose part of the front
    of problems such as WFG2.
  - ``PREAReplicationStudy`` (``org.uma.jmetal.component.examples.multiobjective.prea``) runs PREA,
    RVEA and NSGA-III on the three-objective problems of the paper with its settings (20 runs, N = 105,
    or N = 100 with weight vectors generated with the Riesz s-Energy method) and shows the median
    hypervolume next to the published one. PREA reproduces the published medians of DTLZ1, DTLZ2,
    WFG2 to WFG6, MaF1, MaF3, MaF6 and MaF7 to within 0.013; WFG1 and MaF4 are not reproduced,
    but neither are the published values of RVEA and NSGA-III, which suggests that those two problems
    differ from the ones in PlatEMO. ``PREAReplicationIT`` checks the median of WFG4.
  - PREA has no mechanism to keep individuals in every region of the front, so in strongly biased
    problems such as DTLZ4 many runs (12 of 20 with three objectives, also in the reference
    implementation) lose the range of a decision variable and converge to an edge of the front.

* [12/15/2026] jMetal 8.1 (in development). Changes that can affect existing code or results:

  - ``LZ09F1`` has 30 variables by default instead of 10, as in Li and Zhang (IEEE TEVC 13(2), 2009);
    its results with the default constructor are not comparable with those of earlier versions.
  - ``QualityIndicatorSummary.csv``, written by ``ComputeQualityIndicators``, now has the tidy format
    required by SAES (https://github.com/jMetal/SAES): the header is
    ``algorithm,instance,metric,run_id,value,maximize`` instead of
    ``Algorithm,Problem,IndicatorName,ExecutionId,IndicatorValue``, and the new column ``maximize``
    is ``True`` for the indicators that are better when higher (e.g., HV) and ``False`` otherwise.
  - ``OXDCrossover`` never recombined the parents (`#535 <https://github.com/jMetal/jMetal/issues/535>`_):
    the offspring were always the parents exchanged, because the genes outside the segment were taken
    from the parent that had given the segment. The first offspring now takes the segment of the second
    parent and the rest of the genes from the first one, in the order in which they appear in it, as
    in the order crossover of Davis (1985), and the second one the other way round. The results of
    the algorithms that use it, such as those configured with ``CrossoverParameter`` for permutation
    problems, change. It also copies the parents when they have fewer than two genes, and has a
    constructor that takes the random generators, as ``PMXCrossover``.
  - The classic ``SMSEMOA`` (``jmetal-algorithm``) uses the dominance comparator of its builder, which
    had no effect (`#556 <https://github.com/jMetal/jMetal/pull/556>`_). The default one,
    ``DominanceWithConstraintsComparator``, takes the constraints into account, so the results on
    constrained problems change: the algorithm no longer keeps infeasible solutions in place of
    feasible ones. The results on problems without constraints are the same. To ignore the
    constraints, as before, set ``new DefaultDominanceComparator<>()``. The component-based
    ``SMSEMOABuilder`` does not change: it still ignores the constraints by default.
  - ``RankingAndCrowdingSelection`` accepts as many solutions as it has to select, instead of throwing
    an exception (`#555 <https://github.com/jMetal/jMetal/pull/555>`_). ``GDE3`` stopped with that
    exception when a generation ended with exactly the population size, which is frequent on
    problems with constraints.
  - The tables of ``GenerateWilcoxonTestTablesWithR`` take the best algorithm from the Wilcoxon test
    (`#554 <https://github.com/jMetal/jMetal/pull/554>`_). They compared the medians, so with equal
    medians the best algorithm was always the one of the row, and in some cases the medians pointed
    in the opposite direction to the test. The significant differences are the same as before, and
    the symbols only change in those cases. The R script no longer stops when a run has ``NaN`` as
    the value of the indicator and the difference is significant.
  - The LaTeX tables of the experiments (``GenerateLatexTablesWithStatistics``,
    ``GenerateFriedmanTestTables`` and ``GenerateWilcoxonTestTablesWithR``) escape the names of the
    algorithms, the problems, the indicators and the experiment
    (`#547 <https://github.com/jMetal/jMetal/pull/547>`_). They did not compile properly if a name had
    an underscore or another special character (``%``, ``&``, ``#``...). The names are now plain text:
    LaTeX code included on purpose in a name, such as ``NSGA-II$_{D}$``, is printed literally instead
    of being interpreted. The Friedman tables are written in UTF-8.
  - The tables of ``GenerateLatexTablesWithStatistics`` compile without errors with ``xcolor`` 3.00 and
    later (`#546 <https://github.com/jMetal/jMetal/pull/546>`_). They loaded the package with an
    option that does not exist. The tables look the same.
  - ``GenerateFriedmanTestTables`` gives the rank 1 to the best algorithm for all the indicators
    (`#548 <https://github.com/jMetal/jMetal/pull/548>`_). The algorithms were always sorted from the
    lowest to the highest absolute value, so **the ranking was reversed for the indicators that are
    better when higher, such as the hypervolume**, and nothing in the table said so. The Friedman
    statistic of those tables is right, and their right ranking can be obtained without generating
    them again: it is the number of algorithms plus one, minus the ranking in the table. The tables of
    an indicator that is better when lower, but can be negative, such as the normalized hypervolume,
    have to be generated again if any of the mean values is negative. The others do not change.
  - ``GenerateFriedmanTestTables`` can be used without other components before it
    (`#549 <https://github.com/jMetal/jMetal/pull/549>`_). It stopped with an exception, because it
    counted each run as an algorithm.
  - ``IntegerSBXCrossover`` and ``IntegerPolynomialMutation`` round to the nearest integer
    (`#543 <https://github.com/jMetal/jMetal/pull/543>`_). They truncated the values, which biased the
    search towards zero, above all in variables with few values: in the range [0, 4], 40% of the
    mutations decreased the value and only 0.1% increased it. In addition, a variable mutated by
    ``IntegerPolynomialMutation`` always changes, by 1 at least, unless its bounds are equal; with the
    rounding only, the mutation would have almost no effect in small ranges. The results of the
    algorithms that use these operators, in integer problems and in mixed ones, change, also with a
    fixed seed.
  - ``InsertMutation`` inserts the element at the selected position
    (`#552 <https://github.com/jMetal/jMetal/pull/552>`_). When the element moved forward it was
    inserted one position before, so no element could be inserted at the last position and one of
    every n mutations, with n the length of the permutation, did not change it. The results of the
    algorithms that use it, such as those configured with the ``insert`` option of ``jmetal-auto``,
    change, also with a fixed seed.
  - ``IntegerSimpleRandomMutation`` generates all the values between the bounds, both included, with the
    same probability (`#542 <https://github.com/jMetal/jMetal/pull/542>`_). It truncated the
    values towards zero, so it never generated a positive upper bound nor a negative lower one, and in
    ranges with both signs zero came up twice as often as the other values. The results of the algorithms that use it change, also with a
    fixed seed.
  - ``NonUniformMutation`` does not change the solution after its maximum number of iterations
    (`#539 <https://github.com/jMetal/jMetal/pull/539>`_). It wrote ``NaN`` into the variables, e.g. in
    OMOPSO with more iterations than those given to the mutation. The results do not change if the
    algorithm does not exceed them.
  - The non-uniform mutation of the auto-configurable algorithms of ``jmetal-auto`` (``AutoNSGAII``,
    ``AutoMOEAD``, ``AutoSMSEMOA``, ``AutoAGEMOEA``, ``AutoRVEA`` and ``AutoMOPSO``) receives the current
    iteration. It always stayed in the first one, so its strength did not decrease during the run and
    the parameter ``nonUniformMutationPerturbation`` had no effect. The results of the configurations
    with ``--mutation nonUniform`` change, and those obtained with earlier versions by an automatic
    configuration tool may not be the best ones any more.
  - ``ABYSSBuilder.setMutationOperator`` had no effect, because the local search was created before
    the call with the default mutation (`#540 <https://github.com/jMetal/jMetal/pull/540>`_). The
    results of AbYSS change if that method is called; those of the default configuration do not. An
    improvement operator set with ``setImprovementOperator`` keeps its own mutation.
  - ``DMOPSOBuilder.setSolutionListEvaluator`` had no effect: dMOPSO always evaluated the particles
    sequentially (`#544 <https://github.com/jMetal/jMetal/pull/544>`_). The whole swarm is now evaluated
    with the evaluator in every iteration, so a multithreaded one can be used. The results do not
    change.
  - The selection ``StochasticUniversalSampling`` shuffles the mating pool
    (`#536 <https://github.com/jMetal/jMetal/pull/536>`_). It returned the solutions in the order of the
    ranking and, as the variation mates consecutive solutions, most of them were mated with themselves
    or with a neighbor in the ranking. The solutions selected are the same, but the results of the
    algorithms that use it change, also with a fixed seed. No builder uses it by default.
  - ``TerminationByQualityIndicator`` takes into account only the feasible solutions
    (`#553 <https://github.com/jMetal/jMetal/pull/553>`_). In problems with constraints, a run could stop
    as if it had succeeded without having found any feasible solution. Nothing changes in the problems
    without constraints.
  - ``CF13`` is named ``CF13`` (`#534 <https://github.com/jMetal/jMetal/pull/534>`_). Its name was
    ``CF12``, so an experiment with both problems mixed their results.
  - The constructors of ``DifferentialEvolutionCrossover``, ``SDXCrossover``, ``IntegerSBXCrossover``,
    ``UniformMutation``, ``NonUniformMutation``, ``SimpleRandomMutation``,
    ``IntegerSimpleRandomMutation``, ``CDGMutation``, ``IntegerPolynomialMutation``,
    ``PowerLawMutation`` and ``LevyFlightMutation`` reject invalid parameters, such as a ``NaN`` or a
    probability above one, which they accepted (`#538 <https://github.com/jMetal/jMetal/pull/538>`_).
    A mutation probability above one, which was equivalent to one, now throws an exception.
  - The reference fronts of ZCAT13 (2, 3, 4 and 6 objectives) and ZCAT16 (3, 4 and 6 objectives) are
    exact (`#537 <https://github.com/jMetal/jMetal/pull/537>`_). Between 12% and 16% of the points of
    those of ZCAT13 were dominated, and the fronts of both problems lacked some parts. **The values of
    the indicators computed with the former files are not comparable.** ``ZCAT16.2D.csv`` and the fronts
    of the other ZCAT problems do not change. ``scripts/zcat_reference_fronts.py`` generates them.
  - The reference fronts of Srinivas (`#541 <https://github.com/jMetal/jMetal/pull/541>`_) and Osyczka2
    (`#545 <https://github.com/jMetal/jMetal/pull/545>`_), and their copies in ``jmetal-auto``, are exact.
    The former ones had dominated points, and that of Osyczka2 had gaps. The values of the indicators
    computed with the former files are not exactly comparable.

* [12/03/2026] jMetal 8.0.1 is released. It fixes ``RE41`` (car side impact), whose results are not
  comparable with those of earlier versions: its seven variables are now continuous, as in the
  reference implementation of the RE suite (https://github.com/ryojitanabe/reproblems). ``RE41``
  rounded them to the nearest integer, so each one could only take two or three values, the
  problem became discrete and its reference front, computed with continuous variables, could not
  be reached: NSGA-II, NSGA-III, MOEA/D, SMS-EMOA and RVEA all ended in the same front of 15 points
  (IGD+ 0.249 with any seed). With the fix, NSGA-II obtains an IGD+ of about 0.07 with 40000
  evaluations. The results of ``RE41`` are not comparable with those of earlier versions.

* [12/01/2026] jMetal 8.0 is released. Changes that can affect existing code or results:

  - The results of FDA1, FDA2 and FDA3 with their default settings are not comparable with those of
    earlier versions: FDA2 implements the original definition (the former one is ``FDA2Mod``), FDA1 has
    20 variables instead of 100, and FDA3 has five variables in x_I instead of one. FDA4 and FDA5 have
    the number of objectives given. The method ``evalH`` of FDA1 is no longer available.
  - ``DynamicNSGAII`` has another constructor and another behavior, it no longer extends ``NSGAII``, and
    its observable is given by ``observable()``; its results are not comparable with those of earlier
    versions.
  - ``CoverageChangeDetector`` and the public field ``keyHit`` of ``TerminationByKeyboard`` are removed.
  - ``SPEA2Builder.setK()`` had no effect, as the fitness was always computed with k = 1
    (`#532 <https://github.com/jMetal/jMetal/issues/532>`_). The results with other values of k change;
    those with the default, k = 1, do not. A k lower than 1, or not lower than the population size,
    is now rejected.

  New in this release: InDM2 and the support for dynamic algorithms, the problems DF1-DF14, the
  adaptive stopping criterion ``TerminationByMutualDominationRate``, and the termination conditions
  ``TerminationByUserRequest`` and ``TerminationByAnyOf``. The entries below give the details.

* [11/19/2026] Dynamic algorithms (see the dynamic optimization page of the documentation):

  - New ``DynamicAlgorithm`` (package ``org.uma.jmetal.algorithm.dynamic``), which runs a metaheuristic
    one iteration at a time on a dynamic problem: it applies the changes of the problem between
    iterations, restarts the search when the problem changes (and, optionally, after each round of
    iterations: ``restartAtTheEndOfEachRound``), publishes the front at the end of each round if it
    differs from the last one published, and ends with a ``DynamicStoppingCondition`` (iterations,
    evaluations including the re-evaluations, rounds, changes of the problem or computing time) or with
    ``requestStop()``. If the run ends with a change of the problem, the search is not restarted, so the
    result is the front found before that change. Stepwise versions of NSGA-II, R-NSGA-II, WASF-GA and SMPSO/RP, and
    ``PeriodicProblemUpdater``, a clock that updates the problem.
  - New InDM2 (Nebro et al., Swarm and Evolutionary Computation, 2018), ported from jMetalSP without
    streaming frameworks, with WASF-GA, R-NSGA-II or SMPSO/RP: the reference points of the decision
    maker can change during the run from any thread (``KeyboardReferencePointReader`` reads them from
    the console). Unlike the version of jMetalSP, it can be stopped and restarts the population once when
    the reference points change. As in jMetalSP, it also restarts it after each round, which
    ``restartAtTheEndOfEachRound(false)`` disables.
  - ``DynamicNSGAII`` **has changed its constructor and its behavior.** It ran forever, advanced the
    time of the problem once per round of evaluations, restarted the population at the end of every
    round whether the problem had changed or not, and compared each front with a list that the restart
    had already modified. It now runs on ``DynamicAlgorithm``, advances the time with the generations,
    restarts only when the problem changes, and ends after 30 changes by default.
  - ``RunTimeForDynamicProblemsChartObserver`` draws the reference points of the observed data, and
    the chart can change the number of reference points. ``ChartForDynamicProblemsContainer`` adds and
    removes its series in the Swing thread once the chart is displayed: XChart is not thread-safe, and
    a series added by the algorithm while Swing painted the chart had no style, which made the legend
    fail with a ``NullPointerException``. The chart no longer shows a blue point at (0, 0) named after
    the algorithm, a placeholder that XChart needs before the first front arrives.
  - ``CoverageChangeDetector`` is removed. ``DynamicNSGAII`` was its only user, and it compared the
    IGD of consecutive fronts instead of the distance between them; ``DynamicAlgorithm`` publishes a
    front when an indicator with the last published front as reference exceeds a threshold
    (``frontChangeThreshold``).

* [11/19/2026] Dynamic problems:

  - New dynamic problems DF1-DF14 of the CEC 2018 Competition on Dynamic Multiobjective Optimisation
    (package ``org.uma.jmetal.problem.multiobjective.df``), following the technical report of Jiang
    et al. (2017). The official MATLAB code and pymoo differ from the report in DF10, DF12 and DF13,
    and the implementation of jMetalSP in several more problems; the Javadoc of ``DF`` lists the
    differences. They are tested against a transcription of the report that agrees with pymoo
    (``scripts/df_reference_values.py``).
  - **FDA2 now implements the original definition of Farina, Deb and Amato (2004), so the results
    obtained with it in earlier versions are not comparable.** It implemented FDA2mod, the redesign
    of Mehnen, Wagner and Rudolph (2006), which is now the class ``FDA2Mod``; it is also the FDA2 of
    jMetalSP, presumably the one of the experiments of InDM2, whose paper describes the original FDA2.
  - FDA1 has 20 variables by default, as suggested in the paper, instead of 100, and its constructor
    with an observable, which ignored it, is deprecated. FDA3 has five variables in x_I by default
    instead of one (``new FDA3(31, 2, 1)`` gives the former setting). FDA4 and FDA5 have the number
    of objectives given, instead of always three.
  - The FDA and DF problems are marked as changed only when their time instant changes, not every
    time the counter is updated, and their frequency and severity of change can be set.

* [11/11/2026] New adaptive stopping criterion ``TerminationByMutualDominationRate``, which
  implements MGBM (Martí et al., Information Sciences, 2016): it stops when the mutual domination
  rate between consecutive populations, filtered with a Kalman filter, falls below a threshold. Its
  defaults follow the implementation of Kitamura and Tanabe (GECCO 2026), and an optional tolerance
  ``epsilon`` ignores the tiny improvements that keep the rate of NSGA-II around 0.1 after it
  converges. It can be a stopping condition, combined with a budget with ``TerminationByAnyOf``, or a
  warning of stagnation in an observer. The component page explains its parameters and gives the
  results of a small study with NSGA-II; examples ``NSGAIIStoppingByMutualDominationRateExample`` and
  ``NSGAIIWithStagnationWarningExample``.

* [11/11/2026] New termination conditions in ``jmetal-component``, and a fix of
  ``TerminationByKeyboard``:

  - ``TerminationByUserRequest`` stops an algorithm when ``requestStop()`` is called from another
    thread, such as the one of a graphical interface or of a web application, so that the user can
    stop an algorithm that runs in a background thread. The algorithm ends at the end of the current
    iteration and returns its population at that point.
  - ``TerminationByAnyOf`` is met when any of several termination conditions is met, e.g. a stop
    requested by the user or a maximum computing time. It checks all the conditions every time, and
    its progress is the largest one of the conditions that know it.
  - ``TerminationByKeyboard`` is built on ``TerminationByUserRequest``. The flag that its reading
    thread set was a plain field, which the thread of the algorithm might never see; that thread kept
    the JVM alive if the algorithm ended by another condition, and it closed the standard input. The
    public field ``keyHit`` is removed.

* [11/05/2026] jMetal 7.11 is released. It does not change existing code or results: every change
  is a new way of starting an algorithm from given solutions, and without it the algorithms behave as
  in 7.10.

  ``SMSEMOABuilder`` and ``MOEADBuilder`` accept a custom initial population
  with ``setCreateInitialPopulation``, as NSGA-II, NSGA-III, AGE-MOEA and RVEA already did, for
  example to start from solutions computed with other algorithms. The creation must return exactly
  the population size (in MOEA/D, one solution per subproblem, in the order of the weight vectors);
  otherwise the run fails with an ``InvalidConditionException``. The population may be returned as an
  unmodifiable list. Without the setter, both algorithms behave as before. ``PAESBuilder`` has a
  constructor that receives the initial solution: PAES is a (1+1) evolution strategy, so it starts
  from one solution rather than a population; every run starts from a copy of it. The asynchronous
  genetic algorithm and NSGA-II of ``jmetal-parallel`` accept the initial solutions with
  ``setInitialSolutionsCreation``; the solutions needed while the population is too small to select
  parents are taken from it too, so the problem never creates random ones.

* [11/03/2026] jMetal 7.10 is released. Changes that can affect existing code or results:

  - The results of these algorithms and problems obtained with earlier versions are not comparable
    with those of this one, because of the fixes listed below: the asynchronous NSGA-II (its
    tournament and the double evaluation of its initial population), SMS-EMOA and every algorithm that
    uses ``MergeNonDominatedSortRanking``, the cellular genetic algorithm with the ``C25``, ``C49``,
    ``L25`` and ``L41`` neighborhoods, NSGA-II-DE and SMS-EMOA-DE, the PSO algorithms with a linear
    inertia weight, MOEA/D and MOEA/D-DE with a neighborhood size or selection probability other than
    the default ones, the ``CURRENT_TO_RAND_1`` variants of the DE crossover, the self-adaptive
    penalty on CF9-CF16, CF10 and the LIR-CMOP problems.
  - The constructor without arguments of ``EpsilonDominanceComparator`` is removed; the selection of
    ``MOEADBuilder`` and ``MOEADDEBuilder`` has to be a ``PopulationAndNeighborhoodSelection``;
    ``TerminationByQualityIndicator`` rejects the indicators that are better when lower;
    ``WeightVectorNeighborhood`` rejects weight files with a wrong number or size of vectors; the
    constructor of ``SMSEMOAReplacement`` that receives a hypervolume is deprecated, and
    ``Worker.failure()`` of ``jmetal-parallel`` returns an ``Optional``.

  New in this release: the constrained problems DC-DTLZ and CF1-CF10 of the CEC 2009 competition, the
  ``ICMOP`` quality indicator for constrained problems, the radius of the constraint of ``C2_DTLZ2``
  as an argument, and the exact reference fronts of the LIR-CMOP problems.

* [11/03/2026] Fixes found in an audit of ``jmetal-parallel``. **The first one changes the number of
  evaluations that the asynchronous algorithms make.**

  - The asynchronous algorithms (``AsynchronousMultiThreadedNSGAII``, and the ones that extend
    ``AsynchronousMultiThreadedGeneticAlgorithm`` and ``Master``) submitted all the initial tasks and
    left them in the list, so the main loop submitted them again: the initial population was evaluated
    twice, the same solution could be computed by two workers at the same time, and the duplicates went to
    the replacement, which wasted as many evaluations as the population size. Now ``Master`` submits one
    initial task per worker, and removes it from the list; the main loop submits the rest.
  - If the evaluation of a problem fails in a worker, the worker ends and the algorithm raises a
    ``JMetalException`` with the cause; before, the algorithm waited forever. The workers are daemon
    threads and they end when they are interrupted, so they do not keep the JVM alive, and the
    identifiers of the tasks are consecutive numbers instead of random ones, which could repeat.

* [11/03/2026] Fixes found in an audit of ``jmetal-component``. **The first three can change the results
  of existing algorithms.**

  - ``NSGAIIDEBuilder`` and ``SMSEMOADEBuilder`` built a selection and a variation that take, as the
    solution to which differential evolution is applied, the one whose index is the current value of a
    cyclic sequence that nothing advanced, so it was always the first solution of the population. The
    sequence now advances once per replacement (new class ``SequenceAdvancingReplacement``). With 25000
    evaluations and populations of 100, the median IGD+ of 15 runs changes little: 3-6% lower on
    ZDT1-3 with a crossover probability of 0.2, and higher with 0.9 (0.0065 to 0.0089 on ZDT2).
  - ``LinearDecreasingStrategy`` and ``LinearIncreasingStrategy`` of the inertia weight used the number
    of the particle, not the iteration, as the position in the schedule: the weight went down and up
    again in every iteration and never reached its last value. Configurations of ``jmetal-auto`` that
    choose a linear inertia weight are affected.
  - ``MOEADBuilder`` and ``MOEADDEBuilder`` ignored ``setNeighborhoodSize``,
    ``setNeighborhoodSelectionProbability`` and, depending on the order of the calls,
    ``setMaximumNumberOfReplacedSolutions``, and the replacement kept the selection that the
    constructor had created even if another one was set. They create the neighborhood, the selection
    and the replacement when the algorithm is built, so the order of the calls does not matter and two
    algorithms built by the same builder do not share state. The selection has to be a
    ``PopulationAndNeighborhoodSelection``.
  - ``BoltzmannSelection`` computed ``exp(fitness / temperature)``, which is infinite when the
    population is larger than 709 times the temperature, and then every probability was NaN and the
    worst solution was always selected. It subtracts the best fitness before the exponential.
  - ``ScatterSearchSolutionsCreation`` chose the sub-range with ``>`` instead of ``>=``, so the first
    sub-ranges had more probability than the reverse frequency gave them.
  - ``SMPSOBuilder`` created the selection of the global best with the comparator of its default
    archive even if ``setArchive`` gave another one, and bound the progress of the run to the
    termination of the builder and not to the one of the algorithm.
  - ``TerminationByQualityIndicator`` stops when the indicator reaches a percentage of the value of the
    reference front, which only makes sense for an indicator that grows when it improves, such as the
    hypervolume; it now rejects the others, with which it stopped at the first check.
  - ``DifferentialEvolutionCrossoverVariation`` with more than one offspring built all of them from the
    same parents and the same solution; ``ImprovedEpsilonCriterion`` failed with a population of one
    solution; the constructor of ``SMSEMOAReplacement`` that receives a hypervolume, which it ignores,
    is deprecated.
  - The constriction coefficient of SMPSO is negative when c1 + c2 is above four, unlike the formula of
    Clerc and Kennedy, as it has always been in jMetal. It is kept: with the absolute value SMPSO is
    much worse (the median IGD+ of 15 runs goes from 0.003 to 6 on ZDT4). It is documented and tested.

* [11/03/2026] Fixes found in an audit of the ``util`` package of ``jmetal-core``. **The first two can
  change the results of existing algorithms.**

  - ``MergeNonDominatedSortRanking`` skipped the merge of lists that were not sorted when the
    first objective had ties, so equal solutions were not adjacent, duplicates got different ranks and
    other ranks were wrong. SMS-EMOA (classic and component-based) and the asynchronous NSGA-II use
    this ranking. A test compares it with an independent ranking on populations with many ties.
  - ``TwoDimensionalMesh`` wrapped around the borders of the mesh only for shifts of one cell, so the
    neighborhoods ``C25``, ``C49``, ``L25`` and ``L41`` (used by the cellular genetic algorithm) had
    wrong neighbors at the borders.
  - ``HypervolumeContributionDensityEstimator.value()`` always returned 0.0, because it read another
    attribute than the one that the hypervolume writes.
  - ``EpsilonDominanceComparator`` throws an exception if epsilon is not positive, and its constructor
    without arguments, which used epsilon 0 and made every comparison return 1, is removed. OMOPSO,
    which passes epsilon, is not affected.
  - ``ListUtils.listAreEquals`` counts the repetitions (``[a, a, b]`` was equal to ``[a, b, b]``); it
    is used by MOCHC to detect that the population does not change.
  - ``AbstractBoundedArchive.join`` returns this archive and not the one that it receives.
  - ``WeightVectorNeighborhood`` rejects a neighborhood larger than the number of weight vectors, and
    a weight file with fewer or more vectors than expected or with a vector of another size, which
    before left the missing weights at zero without any message. It reads values separated by commas:
    the file ``W4D_165.dat``, for 4 objectives, could not be read. (``W10D_275.dat`` and ``W8D_156.dat``
    have each corner vector twice.)
  - ``SolutionUtils.normalizedDistanceBetweenObjectives`` ignores an objective whose values are all
    equal instead of returning NaN, and ``averageDistanceToSolutionList`` rejects an empty list.
  - ``SpatialSpreadDeviationDensityEstimator`` accepts an empty list, and
    ``StrenghtRawFitnessDensityEstimator`` rejects a list with ``k`` solutions or fewer, with a
    message instead of an index error.
  - ``FastNonDominatedSortRanking``, ``StrengthRanking`` and ``SolutionListUtils.findIndexOfBestSolution``
    and ``findIndexOfWorstSolution`` look at the sign of a comparator and not at the values -1 and 1.
  - The cosine similarity of a vector that is the reference point is zero and not NaN, and
    ``GDominanceComparator`` checks the size of its reference point.
  - The ``WFGHypervolume`` of the ``legacy`` package, which ``HypervolumeArchive`` and the external
    archive parameter of ``jmetal-auto`` still use, kept its working state in static fields, as the one of
    the ``qualityindicator`` package did before: computations in different threads corrupted each other
    and failed with an index error.
  - ``RemoveNSolutionsAccordingToTheCrowdingDistance`` and
    ``RemoveNSolutionsAccordingToTheHypervolumeContribution`` returned the number of solutions that they
    kept and not the number that they removed, and the restart strategy creates that many new
    solutions, so the population of a restart (``DynamicNSGAII``) did not keep its size. They now
    return the difference of the sizes, which also counts the dominated solutions that their archive
    discards. ``RemoveNRandomSolutions`` rejects a number of solutions to remove that is higher than the
    size of the list.
  - ``ListLinearGrouping`` and ``ListOrderedGrouping`` kept the groups of the previous list when they
    were computed again, so ``group(i)`` returned the groups of the first list.
  - ``VectorUtils.readVectors`` and ``StoredSolutionsUtils.readSolutionsFromFile`` skip blank lines and
    ignore the spaces at the beginning of a line (they failed with a number format error), and the
    second one closes the file if a line cannot be read.
  - ``AdaptiveGrid`` rejects a grid whose number of hypercubes does not fit in an array, with a message;
    ``changeReferencePoint`` of the archives with a reference point does not fail before the first
    solution is added; ``EqualSolutionsComparator`` takes 0.0 and -0.0 as the same value;
    ``PreferenceDistance`` leaves out an objective whose values are all equal instead of giving NaN.
  - New tests show that the non-dominated sorting rankings agree with an independent ranking on
    populations with many ties, and that the quality indicators do not modify their input.

* [11/03/2026] ``C2_DTLZ2`` takes the radius of the spheres of its constraint as an argument, with a
  new constructor ``C2_DTLZ2(numberOfVariables, numberOfObjectives, r)`` and the method ``radius()``,
  to reproduce other definitions, such as the 0.1 with 2 objectives of the cmo package of the STEP
  benchmark (Cork, Tušar and Filipič, 2026). The existing constructors keep the radius of Jain and Deb
  (0.4 with 3 objectives and 0.5 otherwise), and so do the reference fronts, which are not valid for
  another radius.

* [11/03/2026] Fixed the binary tournament of ``AsynchronousMultiThreadedNSGAII``: it compared the ranks
  of a ranking of its own that nobody computed, so every solution had rank -1 and the parents were
  chosen by crowding distance only. **The results obtained with this algorithm and with**
  ``AsynchronousMultiThreadedNSGAIIWithUnboundedArchive`` **in earlier versions are not comparable with
  those of this version.** The tournament and the replacement now share the ranking, and a new
  constructor takes it, e.g. a ``FastNonDominatedSortRanking`` with a
  ``DominanceWithConstraintsComparator`` to follow the constrained-domination principle.

* [10/29/2026] Fixed ``SelfAdaptivePenalty`` on problems that precompute their constraint violation,
  such as CF9-CF16 of the ``cf`` package, whose constraint values are positive when violated: it read
  the violation of each constraint from ``constraints()``, which inverted the penalty on them, so that
  the most violated solutions were the least penalized. It now takes the precomputed overall violation,
  as a single constraint, when the problem gives it. **The results obtained with this technique on
  CF9-CF16 in earlier versions, including jMetal 7.9, are not valid.**

* [10/29/2026] Fixed the ``CURRENT_TO_RAND_1_BIN`` and ``CURRENT_TO_RAND_1_EXP`` variants of
  ``DifferentialEvolutionCrossover``: they had no mutation, so every mutated variable was set to 0
  (and then repaired into its bounds). **The results obtained with these variants in earlier
  versions, including those of configurations of** ``jmetal-auto`` **that choose them, are not valid.**
  They now apply current-to-rand/1, ``x + F (r3 - x) + F (r1 - r2)``, with the same factor F for both
  terms, and an unknown mutation type throws a ``JMetalException`` instead of yielding 0.

* [10/29/2026] Fixed CF10 of the ``cf`` package: its precomputed constraint violation did not count the
  second constraint (``S + h >= r``), only the first one and the band constraints. **The results
  obtained with CF10 in earlier versions are not comparable with those of this version.** The suite of
  the package is by Zhou, Xiang and He (IEEE TEVC 25(1), 2021), not by Xiang et al. as the
  documentation said, and the Javadoc and the documentation now say that the constraint values of
  CF9-CF16 are positive when violated, so the violation of their solutions must be read with
  ``ConstraintHandling`` and not from ``constraints()``. See :ref:`constrainedBenchmarks`.

* [10/26/2026] New quality indicator for problems with constraints, ``ConstrainedMultiobjectiveIndicator``
  (``ICMOP``), from A. Vodopija, T. Tušar and B. Filipič (IEEE Transactions on Evolutionary Computation
  29(1), 2025). It measures the approximation of the Pareto front and the satisfaction of the constraints at
  once: a front with feasible solutions takes minus the hypervolume of those that dominate the nadir point (or
  their distance to the region of interest), capped at a threshold, and a front without them its least
  violation plus the threshold, so that any feasible front is better than any infeasible one. It takes the
  violations with the front or from the solutions (see the quality indicators page).

* [10/26/2026] Fixed the LIR-CMOP problems against Table 6 of the paper (Fan et al., Soft Computing,
  2019). **The definitions of these problems change, so the results obtained with them in earlier
  versions, including jMetal 7.9, are not comparable with the ones of this version.** LIRCMOP5 to
  LIRCMOP12 index their distance variables from 1, as the paper does, instead of from 0 (the
  functions of the sine and the cosine of LIRCMOP5-8 used ``i`` where the paper has ``i + 1``);
  LIRCMOP9 to LIRCMOP12 use 1.7057 as the factor of f2, not 1.7957; the wave constraint of LIRCMOP9
  is rotated by pi/4, not by -pi/4; the objectives of LIRCMOP13 and LIRCMOP14 are the angles of the
  paper (they had ``0.5 pi + x`` where the paper has ``0.5 pi x``) and their distance sums all the
  variables from the third, not every other one. LIRCMOP2, LIRCMOP3 and LIRCMOP4 take the number of
  variables, as the rest of the suite, and the Javadoc of each class names its own problem. The
  reference fronts of the 14 problems are now exact, computed from Table 6 of the paper, and the
  tests compare the problems with an independent transcription of it. See
  :ref:`constrainedBenchmarks`.

* [10/26/2026] The constrained problems CF1 to CF10 of the CEC 2009 competition (Zhang et al.,
  Technical Report CES-487), in the classes ``CEC2009CF1`` to ``CEC2009CF10`` of the package
  ``org.uma.jmetal.problem.multiobjective.cec2009``, with 2 objectives (CF1-CF7) or 3 (CF8-CF10).
  Their names carry the prefix because ``CF1`` to ``CF16`` already are the problems of Xiang et al.
  Where the code of the competition divides by zero (CF8-CF10 at the point (0, 0, 1) of the front)
  the constraint is satisfied instead of NaN, a value that the evaluators reject. They have exact
  reference fronts, ``CEC2009CF1.csv`` to ``CEC2009CF10.csv``, and tests against an independent
  transcription of the code of the competition. See :ref:`constrainedBenchmarks`.

* [10/26/2026] The constrained problems DC1-DTLZ1, DC1-DTLZ3, DC2-DTLZ1, DC2-DTLZ3, DC3-DTLZ1 and
  DC3-DTLZ3 (Li, Chen, Fu and Yao, IEEE TEVC 23(2), 2019), in the package
  ``org.uma.jmetal.problem.multiobjective.dcdtlz``. The supplementary material of the paper and the
  implementations of the suite (EMOC, PlatEMO, pymoo, cmo) differ in some constants: the default
  constructors follow the supplementary material where it gives a value (a = 3, b = 0.5 and a factor
  of 100 for g), and the constructors with five arguments give the other variants. They accept as few
  variables as position variables (no distance variables), and have exact reference fronts with 2 and
  3 objectives, ``DCn_DTLZm.2D.csv`` and ``DCn_DTLZm.3D.csv``. See :ref:`constrainedBenchmarks`.

* [10/24/2026] The reference front of Srinivas (``resources/referenceFronts/Srinivas.csv`` and its
  copy in ``jmetal-auto``) has no trailing comma in its lines: a reader that splits the lines by
  commas counted three objectives instead of two. The values do not change.

* [10/23/2026] jMetal 7.9 is released. Changes that can affect existing code or results:

  - The problems of the CEC 2021 suite are named ``RCM01`` to ``RCM50`` (classes and names).
  - ``ListUtils.randomSelectionWithoutReplacement`` draws fewer random numbers, and the
    normalization of SMS-EMOA (four or more objectives, negative values) and of the classic and
    component-based NSGA-III has been fixed, so the results of these algorithms for a given seed are
    not the same as in 7.8.
  - ``NormalizeUtils`` and the quality indicators ``Spread``, ``GeneralizedSpread``,
    ``GenerationalDistance``, ``InvertedGenerationalDistancePlus`` and ``AverageHausdorffDistance``
    throw an exception for data that are not valid (a null or empty front, a ragged matrix, or
    values that are not finite).
  - The builders of NSGA-II, NSGA-III, SMS-EMOA, RDSMOEA and their DE variants create their replacement and selection in
    ``build()``, and ``Termination`` has the new default method ``progress``.
  - The fixes of the constrained problems (C-DTLZ, CF, LIR-CMOP, CRE, RWA5 and the CEC 2021 suite)
    change their definitions, as the entries below explain.

  New in this release: the constraint-handling techniques, the generator of random numbers per
  thread for parallel experiments, the MW and DAS-CMOP problems and the reference fronts of the
  constrained problems.

* [10/23/2026] Constraint-handling techniques (issue #517), ported from the prototype of Nicolás
  Rodríguez Uribe in Evolver. The package ``org.uma.jmetal.util.constrainthandling`` contains the
  ``ConstraintHandlingTechnique`` interface, its pairwise subtype
  ``PairwiseConstraintHandlingTechnique`` and five techniques: ``ConstrainedDominance``,
  ``EpsilonConstrained``, ``PushPullSearch``, ``StochasticRanking`` and ``SelfAdaptivePenalty``. The
  builders of NSGA-II, NSGA-II-DE, RDSMOEA, NSGA-III, SMS-EMOA, SMS-EMOA-DE and AGE-MOEA take any
  technique with ``setConstraintHandlingTechnique``, and those of PAES, SMPSO, MOEA/D and MOEA/D-DE
  take the pairwise ones. The techniques that change during the run use its progress, which
  ``Termination`` now gives with the default method ``progress`` (implemented by
  ``TerminationByEvaluations`` and ``TerminationByComputingTime``). Without a technique the
  algorithms behave as before. See :ref:`constraints`.

* [10/23/2026] Fixed ``NSGAIIBuilder`` and ``RDSMOEABuilder``: ``setRanking`` did not change the
  ranking of the binary tournament, which kept reading the ranks of the default ranking (with a
  ranking of another class, every solution had rank -1 in the tournament);
  ``NSGAIIBuilder.setDensityEstimator`` replaced a selection set before; and
  ``RDSMOEABuilder.setRanking`` reset the removal policy of the replacement. These builders, and
  those of NSGA-III and SMS-EMOA, now create their replacement and default selection in ``build()``;
  ``NSGAIIIBuilder`` gets ``setRanking``, and its ``setVariation`` now sizes the mating pool of the
  default selection.

* [10/23/2026] Fixed ``SMPSOBuilder.setLocalBestUpdate``, which ignored the local best update it was
  given.

* [10/23/2026] Random numbers in parallel threads (issue #515). ``ThreadLocalRandomGenerator``
  gives each thread its own generator: ``ThreadLocalRandomGenerator.install()`` makes
  ``JMetalRandom`` use it, the installing thread keeps its generator and sequence, and ``setSeed``
  applies to the calling thread. With the shared default generator, algorithms running in parallel
  threads contended for it (40 runs of NSGA-II on 20 threads took about 17 times as long as with a
  generator per thread). ``ExecuteAlgorithms`` installs it when an experiment has more than one
  core, and ``ExperimentBuilder.setSeed`` sets a base seed from which each run derives its own, so a
  parallel experiment gives the same fronts when it is repeated, with any number of cores. The
  default generator of ``JMetalRandom`` does not change.

* [10/23/2026] Fixed ``ExecuteAlgorithms``: it set the parallelism of the common pool of the parallel
  streams, which has no effect once the pool exists, so the runs of an experiment were parallel even
  with one core; they now run on as many threads as cores the experiment has.

* [10/23/2026] Fixed ``JMetalRandom``: the instance was created lazily without synchronization, so
  two threads could each create one, and a generator set in a thread was not guaranteed to be seen by
  the others; it is now created once and its generator is ``volatile``. ``setRandomGenerator``
  rejects ``null``.

* [10/23/2026] Fixed ``StandardPSO2011`` and ``SPS2011VelocityUpdate``: their constructors replaced
  the generator of ``JMetalRandom``, for all the program, with a new one seeded with the time, so a
  seed set before creating them was lost and their runs could not be reproduced. They now have their
  own ``ExtendedPseudoRandomGenerator`` that draws from ``JMetalRandom`` at each call (a new
  constructor without arguments), as does CMA-ES, which kept the generator that ``JMetalRandom`` had
  when it was created.

* [10/23/2026] The problems of the CEC 2021 suite are named ``RCM01`` to ``RCM50``, as the classes and
  the names of the other families (``CRE21``, ``MW1``, ``RWA1``): the classes were named after the
  number and the description of the problem (``RCM01PressureVesselProblem``) and ``name()`` returned
  the description (``PressureVesselProblem``), so an experiment could not find their reference
  fronts. Code that uses the old class names has to be updated.

* [10/23/2026] Reference fronts for the CRE problems and for RCM01-50 (except RCM17, whose first
  objective has no lower bound in the feasible region). Their Pareto fronts are not known: the fronts
  are the non-dominated feasible solutions of many runs of several algorithms, completed near the
  extremes by SLSQP and by problem-specific searches (see :ref:`constrainedBenchmarks`).

* [10/23/2026] ``ListUtils.randomSelectionWithoutReplacement`` draws only the selected elements (a
  partial Fisher-Yates shuffle) instead of a whole permutation of the list, and
  ``PermutationFactory.createIntegerPermutation`` uses an array list instead of a linked list. The
  selection keeps its distribution, but **the elements selected with a given seed change**, so the
  results of the algorithms whose selection or replacement uses it (``NaryTournamentSelection``,
  used by NSGA-II and others, ``RandomSelection``, ``TournamentReplacement``, ``RandomReplacement``
  and ``SpatialSpreadDeviationSelection``) are not the same as in previous versions for the same
  seed. The integration tests of MOEA/D with constraints, which depended on a single seed, now check
  the median of 15 seeds.

* [10/22/2026] ``NSGAIIIReplacement`` (component-based NSGA-III) normalizes with the intercepts of the
  hyperplane through the extreme points, as in the paper, instead of the diagonal of the extreme points
  (the largest translated value of each objective of the first front is used if the hyperplane is
  singular or has a non-positive intercept). ``RVEAGeometry`` computes the angle between vectors
  without ``acos``, which lost precision (about 4e-8) for nearly parallel vectors.

* [10/22/2026] Fixed ``NormalizedHypervolume``. The constructor with a reference point
  (``new NormalizedHypervolume(double[])``) never worked: ``compute`` always failed because the
  reference front was null. It now takes the box between the origin and the point as its reference,
  so the indicator is the fraction of the box that the front does not dominate (``PISAHypervolume``
  assumes the reference point (1, ..., 1), so the front is scaled by the point). Computing the
  indicator without a reference front, or with a reference front whose hypervolume is zero, now
  throws an ``InvalidConditionException`` instead of a ``NullPointerException`` or returning
  ``-Infinity``, and the hypervolume of the reference front is computed once instead of in every
  call.

* [10/22/2026] Fixed ``AdaptiveGrid``, the grid of PAES, PESA-II and the grid-based archives: it
  initialized the upper limit of each objective with ``Double.MIN_VALUE``, the smallest positive
  double, so for an objective whose values are all negative the grid covered [min, 0] instead of
  [min, max], and the solutions fell in the lower cells. The grid also has unit tests of its
  locations, densities and limits now.

* [10/22/2026] ``NormalizeUtils`` rejects invalid input with an ``InvalidConditionException`` (a
  ``NullParameterException`` for a null argument), as its Javadoc said it did: bounds with the lower
  one greater than the upper one, and matrices without rows or columns, with rows of different
  lengths or with a NaN or infinite value, which were normalized to NaN or silently ignored, and
  bounds that are not finite or whose number is not that of the columns. Callers that normalize a
  front with an infinite objective value, such as the ``ComputeQualityIndicators`` experiment
  component or ``TerminationByQualityIndicator``, now fail with a clear message instead of
  computing indicators that are NaN.

* [10/22/2026] Fixed ``NormalizeUtils.getMaxValuesOfTheColumnsOfAMatrix``, which initialized the
  maximum of each column with ``Double.MIN_VALUE``, the smallest positive double, so the maximum of
  a column whose values are all negative was (almost) zero instead of its largest value. The
  normalizations based on it (``NormalizeUtils.normalize(matrix)``, ``ComputeQualityIndicators``,
  ``QualityIndicatorUtils``, among others) used the range [min, 0] for those objectives instead of
  [min, max], which affects the quality indicators of problems with objectives that are always
  negative, such as RE42 and several problems of the RWA suite. It now uses ``-Double.MAX_VALUE``,
  and new unit tests cover matrices with negative columns.

* [10/22/2026] Fixed the hypervolume contributions of the component-based SMS-EMOA
  (``SMSEMOAReplacement``). With four or more objectives the contributions were wrong whenever the
  reference point was not (1, ..., 1), which is almost always (it is 1.1 times the maximum values):
  the points were normalized to the unit box but the hypervolume was computed with the original
  reference point, so, for example, two points whose contributions are 1.62 got 23.52, and in some
  fronts all of them were zero, so the last solution of the front was always removed. With negative
  objective values the reference point (1.1 times the maximum, which is below it) was dominated by
  the solutions and all the contributions were zero, and the contributions with three objectives
  were wrong too. The coordinates are now translated before computing the contributions, and the
  reference point of a negative maximum is the maximum divided by 1.1.

* [10/22/2026] The quality indicators ``Spread``, ``GeneralizedSpread``, ``GenerationalDistance``,
  ``InvertedGenerationalDistancePlus`` and ``AverageHausdorffDistance`` check their arguments and
  throw a ``NullParameterException`` or an ``InvalidConditionException`` that says what is wrong for
  a null or empty front, a missing reference front, or (``GeneralizedSpread``) a front with another
  number of objectives. They threw an ``ArrayIndexOutOfBoundsException`` or a
  ``NullPointerException`` and, in the case of ``GenerationalDistance``, returned ``NaN`` for an
  empty front. Their values do not change, and they have tests of their values now.

* [10/22/2026] Fixed the hypervolume with a reference point with negative coordinates:
  ``ReferencePointUtils.createReferenceFrontFromReferencePoint`` put zeros out of the axes of the
  front it builds, and ``Hypervolume3D`` started the maximum of the reference front from zero, so
  the negative coordinates of a reference point became zero. With the reference point (-1, -1),
  ``WFGHypervolume`` returned 9 for the point (-3, -3) instead of 4. Positive reference points are
  not affected. The classic NSGA-III also uses the worst values of the first front as intercepts,
  as the paper says, when the extreme points do not define a valid hyperplane (it was NaN, for
  example, with an objective that is constant).

* [10/22/2026] Fixed the normalization of the classic NSGA-III (``EnvironmentalSelection`` of
  ``jmetal-algorithm``). The hyperplane was built with the objectives of the extreme points as they
  are, instead of translated by the ideal point as the paper does, so when the ideal point was not
  the origin the extreme points were normalized to 0.5 (ideal point (1, 1)) or to 0.0099 (ideal
  point (100, 100)) instead of 1, and the solutions selected depended on the position of the front.

* [10/22/2026] Fixed ``CommandLineQualityIndicatorTool``, which compared the indicator name with
  ``"SC"`` using ``!=`` and never printed the set coverage of the fronts; and
  ``GenerateLatexTablesWithStatistics``, which did not mark any algorithm as the best in the tables
  of the indicators that are better when higher if their values were zero or negative.

* [10/22/2026] Fixed ``CRE21``, ``CRE25`` and ``CRE31`` (Tanabe and Ishibuchi, 2020) to match the
  reference code of the suite. ``CRE21`` has the bounds of the reference code (x1 and x2 in
  [0.00001, 100], x3 in [1, 3]) instead of [0.01, 0.45] x [0.01, 0.10]^2, and its second
  constraint no longer has the sign of the second objective reversed; the constraint of ``CRE25``
  bounds the first objective, not the second; and the first constraint of ``CRE31`` is that of the car side
  impact problem.

* [10/22/2026] Fixed ``RCM10``, ``RCM26`` and ``RCM28`` of the CEC 2021 suite against the official
  code. The load of ``RCM10`` is 104, not 10000, and ``RCM26`` and ``RCM28`` store their
  inequality constraints before the equality ones, as the official code does, so the positions of
  their constraint values were swapped.

* [10/21/2026] The environmental selection of AGE-MOEA and AGE-MOEA-II
  (``AGEMOEAEnvironmentalSelection`` and ``AGEMOEA2EnvironmentalSelection``) takes the ``Ranking``
  that sorts the population into fronts as a constructor argument, so that AGE-MOEA can use other
  constraint-handling techniques; by default, the non-dominated sorting with constrained dominance,
  as before. ``SurvivalScoreComparator`` takes the ranking whose ranks it compares, and the default
  tournament of ``AGEMOEABuilder`` uses that of its environmental selection.

* [10/21/2026] The reference fronts are all in ``resources/referenceFronts``, in CSV format. The
  directory ``resources/referenceFronts``, with older ``.pf`` copies of some of them (separated by
  spaces or tabs, and in 27 cases different from their CSV counterparts), has been removed, and
  ``resources/referenceFrontsCSV`` has been renamed to ``resources/referenceFronts``. Code that
  builds paths to ``resources/referenceFrontsCSV`` must use the new name; the
  ``referenceFrontsDirectory`` property of ``jmetal.properties`` has been updated. The fronts of
  Binh2, Fonseca, Viennet2, Viennet3 and Water, which only existed as ``.pf``, have been converted to
  CSV.

* [10/21/2026] AGE-MOEA and AGE-MOEA-II follow the authors' code (PlatEMO) in two places of their
  survival score. The solutions of the fronts after the first are scored with the inverse of their
  distance to the ideal point, not with the distance, so that the closer ones survive the front that
  does not fit and win the tournaments. The extreme points and the hyperplane that normalize the
  first front are computed with the objectives translated to its ideal point, falling back to the
  maxima of the translated front when the extreme points coincide or the hyperplane has no positive
  intercepts; before, a front with a negative objective (e.g. Srinivas) could be normalized to
  infinity. Both changes are in ``jmetal-component`` and in the copy of ``jmetal-algorithm``.

* [10/21/2026] The DAS-CMOP problems (Fan et al., "Difficulty Adjustable and Scalable Constrained
  Multiobjective Test Problem Toolkit", Evolutionary Computation, 2020), ``DASCMOP1`` to
  ``DASCMOP9`` in the package ``org.uma.jmetal.problem.multiobjective.dascmop``, with the
  difficulty triplet (eta, zeta, gamma) as a constructor argument. They follow Table 2 of the
  paper; the default triplet of each problem is that of PlatEMO, whose distance function of
  DAS-CMOP9 differs from the paper's, and whose Type-II constraint with zeta = 1 has its sign
  reversed.

* [10/21/2026] The MW problems (Z. Ma and Y. Wang, "Evolutionary Constrained Multiobjective
  Optimization: Test Suite Construction and Performance Comparisons", IEEE Transactions on
  Evolutionary Computation, 2019), ``MW1`` to ``MW14`` in the package
  ``org.uma.jmetal.problem.multiobjective.mw``, with 15 variables by default and two objectives, or
  three for ``MW4``, ``MW8`` and ``MW14``, which are scalable in the number of objectives. The
  definitions follow the paper for MW1-MW6 and pymoo, which transcribes the authors' code, for
  MW7-MW14. They differ from PlatEMO in the decision
  spaces of MW6 ([0, 1.1]^n), MW11 ([0, sqrt(2)]^n), MW13 and MW14 ([0, 1.5]^n), which PlatEMO
  reduces to [0, 1]^n by scaling some variables (in MW6 by 1.0999, so that the end (1.1, 0) of the
  front is out of reach, and in MW11 without scaling x1 in the distance function); in MW4, whose
  position variables PlatEMO mirrors (with the same front); and in the order of the two constraints
  of MW12 and MW13, which is that of pymoo. Their reference fronts are in
  ``resources/referenceFronts`` (``MWk.csv``, or ``MWk.2D.csv`` and ``MWk.3D.csv`` for ``MW4``,
  ``MW8`` and ``MW14``); every point is the objective vector of a feasible solution.

* [10/21/2026] The environmental selection of RVEA, RVEA* and iRVEA discards the candidates with a
  non-finite objective value instead of failing. Such values appear, for instance, in RE22, whose
  second objective (the sum of the constraint violations) is infinite when a variable is exactly at
  its lower bound of 0, as it often is with the bound repair of some operators. The angles and
  distances of the APD are not defined for these candidates, and they are worse than any finite one
  in that objective. The selection still fails if no candidate is finite.

* [10/21/2026] Reference fronts of the C-DTLZ problems with 3 objectives (``C1_DTLZ1.3D.csv``,
  ``C1_DTLZ3.3D.csv``, ``C2_DTLZ2.3D.csv``, ``ConvexC2_DTLZ2.3D.csv``, ``C3_DTLZ1.3D.csv`` and
  ``C3_DTLZ4.3D.csv``) and of the DAS-CMOP problems with their default difficulty triplets
  (``DASCMOP1.csv`` to ``DASCMOP6.csv``, and ``DASCMOP7.3D.csv`` to ``DASCMOP9.3D.csv``; another
  triplet changes the front) in ``resources/referenceFronts``. They are written from the definitions
  of the problems by ``scripts/cdtlz_reference_fronts.py`` and ``scripts/dascmop_reference_fronts.py``
  of Evolver, every point is the objective vector of a feasible solution, and
  ``CDTLZReferenceFrontsTest`` and ``DASCMOPReferenceFrontsTest`` check them against the problems.

* [10/20/2026] ``RVEABuilder`` and ``IRVEABuilder`` accept problems with constraints, which they
  rejected. RVEA handles them as C-RVEA, the technique of the paper of RVEA (Cheng et al., 2016,
  Section VII) that PlatEMO also implements: in each niche, the feasible solution with the lowest
  APD survives or, if there is none, the least violating one. Its result is the set of feasible
  non-dominated solutions of the final population. iRVEA, which PlatEMO does not include, uses a
  feasibility-first layer of jMetal that is experimental and pending validation: it is not
  published and has only been run on a few classic problems. ``RVEAStarBuilder`` still rejects
  problems with constraints,
  because C-RVEA combined with the non-dominated filter of RVEA* lets infeasible solutions remove
  every feasible one (see the `documentation
  <https://jmetal.readthedocs.io/en/latest/constrained-rvea.html>`__).

* [10/20/2026] Fixed ``LIRCMOP14``: it declared three constraints and computed the third one, the
  ring between radii 1.6 and 1.75, but did not store it, so that constraint was never violated.

* [10/20/2026] The evaluators reject a solution that a problem evaluates to NaN (an objective, a
  constraint or a precomputed overall constraint violation degree) with an
  ``InvalidConditionException`` that names the problem. A NaN has no order: Pareto dominance ignored
  a NaN objective, so such solutions were never dominated, their crowding distance was NaN, and a
  NaN constraint counted as satisfied. Algorithms kept them silently (they filled the population of
  NSGA-II, for instance) or failed later with unrelated exceptions (NSGA-III). The check is in
  ``EvaluationCheck`` and is called by ``SequentialSolutionListEvaluator``,
  ``MultiThreadedSolutionListEvaluator`` and the ``Evaluation`` components of ``jmetal-component``.
  Infinite values are still accepted.

* [10/20/2026] Each C-DTLZ problem has its own name. They inherited that of the DTLZ problem they
  extend (``C1_DTLZ1`` was named ``DTLZ1``), so jMetal's experiments, which name output directories
  and look up reference fronts by problem name, mixed them up with the DTLZ problems.

* [10/20/2026] The CF problems (Zhou, Xiang and He, 2021) default to 13 variables and 3 objectives,
  M + 10 variables as in the code of the paper (``ZXH_CF`` in PlatEMO). With the former default of 3
  variables they had no distance variables: ``CF3``, ``CF8``, ``CF9`` and ``CF14``, whose Ackley
  distance function averages over them, evaluated every solution to NaN, and these four now reject
  instances with no more variables than objectives. ``CF1`` also computed its last objective with
  the number of variables instead of the number of objectives, so it threw an
  ``ArrayIndexOutOfBoundsException`` with more variables than objectives.

* [10/20/2026] Fixed the C-DTLZ problems (Jain and Deb, 2014). Their constraints did not follow the
  definition: ``C1_DTLZ1`` left out a term and the 0.6 factor, ``C1_DTLZ3`` subtracted its radii
  once per objective, ``C2_DTLZ2`` took a maximum instead of minus a minimum (almost every point was
  feasible), and ``C3_DTLZ1`` and ``C3_DTLZ4`` accumulated wrong partial sums. ``ConvexC2_DTLZ2``
  now evaluates the objectives of convex DTLZ2 (f_i^4 for i < M and f_M^2). They all get default
  constructors with 3 objectives.

* [10/20/2026] Bounded archives (``CrowdingDistanceArchive``, ``AngleArchive``,
  ``CosineSimilarityArchive``) and the replacement of the component-based PAES honor constraints.
  They compared solutions with plain Pareto dominance, so on constrained problems an infeasible
  solution could replace a feasible one. They now use Deb's constrained-domination principle
  (``DominanceWithConstraintsComparator``), as ``NonDominatedSolutionListArchive`` already did.
  ``SMSEMOAReplacement`` ranks the whole population instead of updating it incrementally when the
  solutions have constraints, so it honors the comparator of its ranking; the default ranking of
  ``SMSEMOABuilder`` ignores constraints, so a constraint-aware ranking must be set to use it (see
  the `documentation <https://jmetal.readthedocs.io/en/latest/constraints.html>`__). Results on
  problems without constraints do not change.

* [10/15/2026] The Maven build pins ``maven-surefire-plugin`` to 3.5.3 (and upgrades
  ``maven-failsafe-plugin`` from 3.2.5 to 3.5.3). Its version was not set, so Maven used its
  default, 3.0.2, which does not discover JUnit 6 tests: modules such as ``jmetal-problem`` ran no
  tests at all.

* [10/15/2026] Fixed ``RWA5`` (Gao2020) so that it matches the reference C implementation of the RWA
  suite (https://github.com/evo-mx/MO-RWA): the C code writes 18 coefficients of the third objective
  as, e.g., ``9.26 * 10e-3`` (0.0926), and ``RWA5`` had translated them as ``9.26e-3``, ten times
  smaller. The third objective ranged in [-11420, -3530], while the reference front of the suite,
  computed with the C code, covers [-121277, -50247], so no algorithm could reach it.

* [10/15/2026] Fixed the LIR-CMOP problems 5 to 12: ``LIRCMOP5`` and ``LIRCMOP6`` added 7057
  instead of 0.7057 to their second objective, which moved their fronts (and those of
  ``LIRCMOP7`` and ``LIRCMOP8``, which extend them) far from their reference fronts;
  ``LIRCMOP7`` and ``LIRCMOP8`` declared two constraints but evaluated three, so evaluating a
  solution failed. They now have their three constraints, and ``LIRCMOP9`` to ``LIRCMOP12``, which
  extend ``LIRCMOP8``, keep their two.

* [10/13/2026] jMetal 7.8 is released.

* [10/13/2026] Reference fronts of the MaF problems with 3 objectives
  (``resources/referenceFrontsCSV/MaFxx.3D.csv``, MaF01 to MaF15), next to the existing ones for 5,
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

* [10/05/2026] jMetal 7.7 is released.

* [10/05/2026] ``JMetalException(String, Exception)`` and ``JMetalException(Exception)`` keep their
  message and their cause. They used to only log the error, so the exception they created had
  neither, and whoever caught it got ``null`` instead of what went wrong; they no longer log it.

* [10/02/2026] ``Spread`` and ``GeneralizedSpread`` no longer sort the arrays they receive: the front, and
  in ``Spread`` the reference front, are sorted in local copies. The reference front is shared by all the
  calls of an indicator instance, so sorting it in place from several threads at once (e.g., when computing
  the indicators of independent runs in parallel) corrupted it and made ``Arrays.sort`` fail with
  "Comparison method violates its general contract!"; the fronts of the callers also keep their order now.

* [09/30/2026] Fixed the decision space of ``MaF08``: the variables were bounded to ``[0, 1]``, which
  contains only a fifth of the polygon that is its Pareto set, so most of its Pareto front could not be
  reached; the bounds are now ``[-10000, 10000]``, as in the definition of the MaF test suite (Cheng et al.,
  2017). The results of ``MaF08`` obtained with earlier versions are not comparable with those of this one.

* [09/30/2026] ``DifferentialEvolutionCrossover.getVariantFromString`` recognizes ``RAND_2_EXP``,
  which was in the ``DE_VARIANT`` enum but raised an exception when given by name.

* [09/30/2026] jMetal 7.6 is released.

* [09/30/2026] jMetal 7.6 is the last version in which ``jmetal-auto`` is updated. This sub-project is
  frozen from now on, as its functionality is covered by the `Evolver <https://github.com/jMetal/Evolver>`_ project, which is under active
  development.

* [09/30/2026] Added ``AutoRVEA`` to ``jmetal-auto``, an auto-configurable version of RVEA that
  covers RVEA, RVEA* and iRVEA: the variant is the ``replacement`` component of the parameter
  space (``rvea``, ``rveaStar``, ``iRVEA``), together with ``alpha``, ``fr`` and the crossover,
  mutation and selection parameters. The population size is the number of reference vectors, which
  are generated by default from the number of objectives or read from a file of weight vectors
  (``--referenceVectorsFile``). A class to generate the irace parameter file and an example are
  included. The iRVEA late-stage fraction and epsilon-indicator kappa, previously constants, can now
  be passed to ``IRVEAEnvironmentalSelection``.

* [09/29/2026] ``Check.that`` accepts a message supplier, so the messages of the checks in repairs,
  comparators, operators, selections, replacements, variations and PSO components are only built
  when a check fails (contributed by @tachsin).

* [09/28/2026] Fixed CMA-ES (contributed by @tachsin): the inverse square root of the covariance
  matrix was computed with the eigenvalues instead of their square roots for part of the entries, so
  the step size diverged (to NaN and an ``ArrayIndexOutOfBoundsException`` in long runs); the
  ``chi_n`` constant used integer divisions; and ``CMAESUtils.tql2`` now fails with a clear message
  when the matrix contains NaN. CMA-ES, ``CoralReefsOptimization``, ``IntegerPermutationSolution``
  and ``ScrambleMutation`` now draw their random numbers from ``JMetalRandom`` instead of
  clock-seeded generators, so runs follow the configured seed. Also fixed a crash in
  ``CoralReefsOptimization`` when a single broadcast spawner was left.

* [09/26/2026] Fixed ``DTLZ1Minus``-``DTLZ4Minus``: negating the objectives alone (the previous
  implementation) makes solutions with a larger distance-function value ``g(x_m)`` Pareto-dominate
  solutions with ``g(x_m) = 0``, moving the true optimum to the decision-space boundary instead of
  ``x_m = 0.5`` as in plain DTLZ. These problems now apply the ideal/nadir rescaling of Eq. (9) in
  `Ishibuchi, Setoguchi, Masuda, Nojima, "Performance of Decomposition-Based Many-Objective
  Algorithms Strongly Depends on Pareto Front Shapes", IEEE Transactions on Evolutionary
  Computation 21(2), 169-190, 2017 <https://doi.org/10.1109/TEVC.2016.2587749>`_, which keeps
  ``g(x_m) = 0`` Pareto-optimal. Also added the reference fronts for these four problems (2, 3, 4,
  6 and 8 objectives), derived from jMetal's existing DTLZ1-4 reference fronts since the corrected
  front is exactly ``1 - z`` for every point ``z`` of the corresponding plain DTLZ front.

* [09/09/2026] Added RVEA* and iRVEA, two variants of RVEA for problems with irregular Pareto
  fronts, contributed by Nicolás Rodríguez Uribe (@NicolasRodriguezUribe). RVEA* implements the
  reference vector regeneration strategy from `Cheng, Jin, Olhofer, Sendhoff, "A Reference Vector
  Guided Evolutionary Algorithm for Many-objective Optimization", IEEE Transactions on
  Evolutionary Computation 20(5), 773-791, 2016 <https://doi.org/10.1109/TEVC.2016.2519378>`_
  (Section VI); iRVEA implements `Liu, Jin, Heiderich, Rodemann, "Adaptation of Reference Vectors
  for Evolutionary Many-objective Optimization of Problems with Irregular Pareto Fronts", IEEE
  Congress on Evolutionary Computation (CEC), 2019 <https://doi.org/10.1109/CEC.2019.8790214>`_.
  See ``docs/rvea-variants.rst`` for implementation notes.

* [09/09/2026] Fixed ``MultiObjectiveKnapsack.evaluate()`` so that constraint values are reset
  before being recomputed: re-evaluating the same solution instance previously accumulated its
  constraint violation degree across calls. Also added validation for empty objective/constraint
  matrices and for a mismatch between the number of capacities and the number of constraints.

* [07/28/2026] Fixed ``WFGHypervolume`` so that it can be used concurrently from several threads,
  and added ``IterativeSelection`` to the selection catalogue of the component-based algorithms.

* [07/15/2026] Corrected the reference front of RE42 to match its fixed constraint.

* [07/13/2026] Fixed the constraint sign convention of the CRE benchmark suite (CRE21-25, CRE31,
  CRE32, CRE51): constraint values were clamped so that every solution appeared feasible to
  ``ConstraintHandling`` and the constraint comparators, regardless of the actual degree of
  constraint violation. Same class of bug already fixed for the CF suite (see the 06/12/2026
  entry below), missed in that pass.

* [07/13/2026] jMetal 7.5 is released.

* [07/10/2026] Added the full 50-problem CEC2021 real-world constrained multi-objective optimization benchmark suite (RWMOP, RCM01-RCM50), fixing several correctness bugs (wrong bounds, inverted constraint signs, mistranscribed formulas) present in the 3 problems already in the codebase. Reference: Kumar, Wu, Ali, Luo, Mallipeddi, Suganthan, Das, "A Benchmark-Suite of Real-World Constrained Multi-Objective Optimization Problems and some Baseline Results", Swarm and Evolutionary Computation, 67, 100961 (2021).

* [07/10/2026] Added the SDX (Synthetic Differences Crossover) operator for real-coded problems, contributed by Alejandro Santiago (`A synthetic differences crossover operator for real-coded evolutionary algorithms, Evolutionary Intelligence 19(4), 110, 2026 <https://doi.org/10.1007/s12065-026-01220-4>`_).

* [06/25/2026] Added Python scripts for Pareto front visualisation (``scripts/plot_front.py`` and ``scripts/plot_front_interactive.py``).

* [06/12/2026] Added constraint handling components (feasibility rules, adaptive violation threshold, and improved epsilon) for the component-based MOEA/D and MOEA/D-DE algorithms, with examples combining them with unbounded external archives to solve constrained problems with three or more objectives. The `constraint handling documentation <https://jmetal.readthedocs.io/en/latest/constraints.html>`_ has been updated.

* [06/12/2026] Fixed the constraint sign conventions of the CF benchmark suite and the handling of precomputed constraint violation degrees in the ``ConstraintHandling`` utility class.

* [06/12/2026] jMetal 7.4 is released.

* [05/25/2026] jMetal 7.3 is released.

* [04/28/2026] jMetal 7.2 is released.

* [03/20/2026] jMetal 7.1 is released.

* [03/18/2026] Add RVEA (contributed by @NicolasRodriguezUribe)

* [03/02/2026] jMetal 7.0 is released.

* [03/01/2026] Add new solution creations stragegies: SobolSolutionsCreation and CauchySolutionsCreation.

* [02/23/2026] Refactored `Check` utility: added parameter-name-aware overloads and introduced several specific exceptions for clearer errors.

* [02/22/2026] All the unit and integration tests have been updated to jUnit6.

* [02/02/2026] Added the AverageHausdorffDistance quality indicator

* [12/18/2025] jMetal 6.10 is released.

* [12/18/2025] Added new selection (TruncationSelection, RankingSelection, StochasticUniversalSampling, BoltzmannSelection), replacement (RandomReplacement, TournamentReplacement), and solutions creation (OppositionBasedSolutionsCreation) components.

* [07/09/2025] jMetal 6.9 is released.

* [07/07/2025] jMetal 6.8 is released.

* [07/07/2025] Added new crossover (BLX-Alpha-Beta, Laplace, Arithmetic, Fuzzy recombination, UNDX) and mutation (Power Law, Levy Flight, Simple Random) operators for continuous problems.

* [06/18/2025] A new folder *resources/referenceFrontsRSG* have been added. It contains Pareto front approximations produced with the `Reference Set Generator (DOI: https://doi.org/10.3390/math13101626) <https://doi.org/10.3390/math13101626>`_  method. Contribution of Oliver Schütze.

* [05/09/2025] jMetal 6.7 is released.

* [05/09/2025] The jMetal project adopts Java 21.

* [01/17/2025] Added a variant of SMS-EMOA using differential evolution.

* [11/30/2024] Added single and multi-objective versions of the Knapsack problem.

* [11/22/2024] Added new crossover (Cycle, EdgeRecombination, ODX, Population-Based) and mutation (Displacement, Insert, Inversion, Scamble, SimpleInversion) operators for permutations. Contribution of Nicolas R. Uribe (@NicolasRodriguezUribe)

* [06/27/2024] The jMetal project adopts Java 19.

* [11/30/2023] The Zapotecas-Coello-Aguirre-benchmark (ZCAT) (https://doi.org/10.1016/j.swevo.2023.101350) is included in jMetal.

* [09/25/2023] The jMetal project adopts Java 17.

* [09/25/2023] Added a variant of NSGA-II using differential evolution.

* [07/19/2023] jMetal 6.1 is released.

* [07/04/2023]. Added the RWA benchmark, described in "Engineering applications of multi-objective evolutionary algorithms: A test suite of box-constrained real-world problems". DOI: https://doi.org/10.1016/j.engappai.2023.106192

* [12/13/2022] jMetal 6.0 is released.

* [9/12/2022] The master branch has been renamed main.

* [7/5/2022] The jMetal project adopts Java 14.

* [5/23/2022] Algorithm AGE-MOEA-II. Contribution of Annibale Panichella (@apanichella).

* [5/9/2022] Algorithm `AGE-MOEA <https://dl.acm.org/doi/10.1145/3321707.3321839>`_. Contribution of Annibale Panichella (@apanichella).

* [3/28/2022] The CF benchmark of constrained multi-objective problems, defined in `Constrained Multiobjective Optimization: Test Problem Construction and Performance Evaluations <https://doi.org/10.1109/TEVC.2020.3011829>`_, has been included.

* [3/28/2022] The constraint handling code has been refactorized and the `documentation <https://jmetal.readthedocs.io/en/latest/constraints.html>`__ has been updated.
