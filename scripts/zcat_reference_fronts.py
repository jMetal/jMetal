"""Usage: python zcat_reference_fronts.py ../resources/referenceFronts

Reference fronts of ZCAT13 and ZCAT16 (Zapotecas-Martinez et al., Swarm and Evolutionary
Computation 81, 2023), from a transcription of their definitions. The Pareto sets are the
position variables y whose first component is in the intervals below, at distance zero.

- ZCAT13: f1, ..., f(M-1) decrease with y1 and f(M) = M^2 (1 - h(y1)), where h is the last
  function of ZCAT12, so the intervals of y1 are those of ZCAT12 mirrored (1 - y1).
- ZCAT16: with three or more objectives, f(M-1) is not monotonic, so the second and the fourth
  interval are longer than those of the problem with two objectives.
"""
import sys
from pathlib import Path

import numpy as np

POINTS = 1000
GRID = np.linspace(0, 1, 200001)


def h(y1, k):
    return (np.cos((2 * k - 1) * y1 * np.pi) + 2 * y1 + 4 * k * (1 - y1) - 1) / (4 * k)


def zcat13(y):
    m = y.shape[1] + 1
    s, c = np.sin(y * np.pi / 2), np.cos(y * np.pi / 2)
    f = [1 - s.sum(axis=1) / (m - 1)]
    for j in range(2, m):
        f.append(1 - (s[:, : m - j].sum(axis=1) + c[:, m - j]) / (m - j + 1))
    f.append(1 - h(y[:, 0], 3))
    return np.column_stack(f) * np.arange(1, m + 1) ** 2


def zcat16(y1, m):
    s = np.sin(y1 * np.pi / 2)
    f = [s] + [s ** (1 + (j - 1) / (m - 2)) for j in range(2, m - 1)]
    f += [(1 + np.sin(5 * np.pi * y1 - np.pi / 2)) / 2, h(y1, 5)]
    return np.column_stack(f) * np.arange(1, m + 1) ** 2


def optimal_zcat13():
    """y1 is optimal when every larger value has a larger last objective."""
    last = 1 - h(GRID, 3)
    smallest_after = np.minimum.accumulate(last[::-1])[::-1]
    return np.append(last[:-1] < smallest_after[1:], True)


def optimal_zcat16():
    """y1 is optimal when no smaller value is as good in the last two objectives."""
    a, b = (1 + np.sin(5 * np.pi * GRID - np.pi / 2)) / 2, h(GRID, 5)
    optimal = np.empty(GRID.size, dtype=bool)
    for i in range(GRID.size):
        optimal[i] = not np.any((a[:i] <= a[i]) & (b[:i] <= b[i]))
    return optimal


def spread(optimal):
    """POINTS values of y1 evenly spread over the optimal part of the grid."""
    values = GRID[optimal]
    return values[np.linspace(0, values.size - 1, POINTS).round().astype(int)]


def main(folder):
    rng = np.random.default_rng(1)
    y1 = spread(optimal_zcat13())
    fronts = {}
    for m in (2, 3, 4, 6):
        fronts[f"ZCAT13.{m}D"] = zcat13(np.column_stack([y1, rng.random((POINTS, m - 2))]))
    y1 = spread(optimal_zcat16())
    for m in (3, 4, 6):
        fronts[f"ZCAT16.{m}D"] = zcat16(y1, m)
    for name, front in fronts.items():
        np.savetxt(folder / f"{name}.csv", front, delimiter=",", fmt="%.12g", newline="\n")


if __name__ == "__main__":
    main(Path(sys.argv[1]))
