# Readme

# Optimizer Service

AI-assisted fleet charging optimization service.

## Responsibilities

- Construct charging optimization problems.
- Enforce vehicle, station, depot, grid and pricing constraints.
- Optimize charging schedules.
- Support rolling-horizon optimization.
- Expose deterministic validation and solver interfaces.
- Provide explainable optimization results.

## Solver strategy

The optimizer supports:

- OR-Tools CP-SAT for discrete scheduling.
- PuLP/CBC-compatible MILP modeling for linear optimization.
- A rolling-horizon strategy for continuously changing fleet state.

## Design principles

- Hard constraints are never silently violated.
- Infeasible problems are explicitly reported.
- Objective weights are configuration-driven.
- Solver execution has bounded time.
- Inputs are validated before solver invocation.
- Results include constraint/feasibility information.
