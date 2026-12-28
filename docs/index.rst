
jMetal project documentation
============================

*Author: Antonio J. Nebro* <ajnebro@uma.es>

jMetal is an open source Java-based framework for multi-objective optimization with metaheuristics.
It includes a wide set of resources, including state-of-the-art multi-objective algorithms,
solution encodings, benchmark problems, quality indicators, and utilities for performing experimental
studies.

The current stable version is 8.0.1 (https://github.com/jMetal/jMetal).

jMetal is described in the following papers:

* `jMetal: A Java framework for multi-objective optimization <https://doi.org/10.1016/j.advengsoft.2011.05.014>`_. jMetal 4
* `Redesigning the jMetal Multi-Objective Optimization Framework <https://doi.org/10.1145/2739482.2768462>`_. jMetal 5
* `Automatic configuration of NSGA-II with jMetal and irace <https://dl.acm.org/doi/abs/10.1145/3319619.3326832>`_. jMetal 6
* `Evolving a Multi-objective Optimization Framework <https://doi.org/10.1007/978-981-16-0662-5_9>`_. jMetal 6

Summary of features:

* Multi-objective algorithms: NSGA-II, SPEA2, PAES, PESA-II, OMOPSO, MOCell, AbYSS, MOEA/D, GDE3, IBEA, SMPSO, SMPSOhv, SMS-EMOA, MOEA/D-STM, MOEA/D-DE, MOEA/D-DRA, MOEA/D-D, MOEA/D-IEpsilon, MOCHC, MOMBI, MOMBI-II, NSGA-III, WASF-GA, GWASF-GA, R-NSGA-II, CDG-MOEA, ESPEA, SMPSO/RP, AGEMOEA, AGEMOEA-II, CDG, FAME, MicroFAME, MOSA, DMOPSO, RVEA, RVEA*, iRVEA, RDS-MOEA, CCMO, C-TAEA, ToP, CMOEA-MS, random search.
* Dynamic algorithms: dynamic NSGA-II and InDM2 (interactive, with WASF-GA, R-NSGA-II or SMPSO/RP)
* Single-objective algorithms: genetic algorithm (variants: generational, steady-state), evolution strategy (variants: elitist or mu+lambda, non-elitist or mu, lambda), DE, CMA-ES, PSO (Standard 2007, Standard 2011), Coral reef optimization.
* Parallel models: Synchronous (multi-threaded, Apache Spark), asynchronous
* Variable representations (encodings): binary, real, integer, permutation, mixed
* Problems:

  - Problem families: ZDT, DTLZ (including the DTLZ-Minus variants), WFG, MaF, LSMOP, RE, CRE, RWA, FDA, DF, CEC2009, LZ09, GLT, MOP, LIRCMOP, UF, ZCAT, EBES
  - Real-world constrained problems: the 50 problems of the CEC2021 RWMOP suite (RCM01-RCM50)
  - Classical problems: Kursawe, Fonseca, Schaffer, Viennet2, Viennet3
  - Constrained problems: Srinivas, Tanaka, Osyczka2, Constr_Ex, Golinski, Water, Viennet4, CF1-CF16 (suite of Zhou, Xiang and He), CF1-CF10 of CEC 2009, C-DTLZ, DC-DTLZ, LIR-CMOP1-14, DAS-CMOP1-9, MW1-MW14, RCM01-RCM50
  - Combinatorial problems: multi-objective TSP, multi-objective knapsack
  - Academic problems: OneMax, OneZeroMax

* Quality indicators: hypervolume, normalized hypervolume, spread, generalized spread, generational distance, inverted generational distance, inverted generational distance plus, additive epsilon, R2, set coverage, error ratio, average Hausdorff distance.
* Support for experimental studies
* Support for automatic algorithm configuration and design (the ``jmetal-auto`` sub-project, which is frozen since jMetal 7.6; see `Evolver <https://github.com/jMetal/Evolver>`_)

.. toctree::
    :maxdepth: 2
    :hidden:
    :caption: Introduction

    about.rst
    installation.rst
    quickStart.rst
    changelog.rst

.. toctree::
    :maxdepth: 2
    :hidden:
    :caption: Basics

    structure.rst
    encodings.rst
    algorithms.rst
    problems.rst
    operators.rst
    constraints.rst
    aggregationFunctions.rst
    qualityIndicators.rst

.. toctree::
    :maxdepth: 2
    :hidden:
    :caption: Advanced

    experimentation.rst
    constrainedBenchmarks.rst
    parallel.rst
    component.rst
    dynamic.rst
    rvea-variants.rst
    constrained-rvea.rst
    autoconfiguration.rst
    mnds.rst
    api.rst
