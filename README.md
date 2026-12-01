# Supermarket Distribution and Stock Optimisation System

**CPS5001 — Data Structures and Algorithms**  
St Mary's University

## Overview

A Java-based supermarket distribution and stock optimisation system designed to manage inventory, process replenishment requests, analyse historical demand and optimise stock allocation across distribution centres and supermarkets.

The system provides an interactive console interface and an independent benchmarking framework for evaluating algorithm performance.

## Features

- Inventory, product, supplier and stock location management.
- Indexed product category and stock availability searches.
- Replenishment request registration, cancellation and prioritisation.
- First-come-first-served, static priority and adaptive allocation strategies.
- Historical demand tracking and moving average forecasting.
- Demand ranking, periodic pattern analysis and demand spike detection.
- Predictive stock shortage identification.
- Dynamic stock updates and request reprioritisation.
- Automated testing and reproducible performance benchmarking.

## Requirements

- Java Development Kit (JDK) 21 or later.
- Apache Maven.
- Git (optional, for cloning the repository).

The application uses standard Java libraries. JUnit 5 is used for automated testing.

## Installation

Clone the repository:

```bash
git clone https://github.com/viniciodanielem-arg/supermarket-stock-optimisation.git

cd supermarket-stock-optimisation
```

Compile and package the application:

```bash
mvn clean package
```

## Running the application

From the project root, execute:

```bash
java -cp target/classes uk.ac.stmarys.cps5001.supermarket.App
```

The application automatically loads a demonstration dataset containing products, supermarkets, distribution centres, historical demand and replenishment requests.

The main menu provides access to:

1. Inventory management
2. Replenishment requests
3. Stock allocation
4. Demand analysis
5. Shortage predictions
6. System overview
0. Exit

All data is maintained in memory during execution. Restarting the application restores the demonstration dataset.

## Project structure

| Package | Responsibility |
|---|---|
| `model` | Domain entities, records and enumerations |
| `service` | Inventory, request, allocation and demand management |
| `algorithm` | Searching support, sorting, ranking and adaptive scoring |
| `simulation` | Demonstration dataset generation |
| `ui` | Console interaction and input validation |
| `benchmark` | Reproducible experimental workloads and performance evaluation |

## Data structures and algorithms

| Data structure or algorithm | Application |
|---|---|
| HashMap | Entity lookup and secondary indexing |
| HashSet | Category membership and stock availability indexing |
| PriorityQueue | Request prioritisation and adaptive scheduling |
| TreeMap | Chronological demand history and date-range queries |
| ArrayList | Allocation history and result collections |
| Merge sort | Custom ranking of requests, centres and analytical results |
| Greedy allocation | Distribution of available stock |
| Weighted scoring | Multi-criteria adaptive request prioritisation |
| Moving average | Historical demand forecasting |

## Allocation strategies

### First-come-first-served

Processes requests chronologically according to their registration time.

### Static priority

Ranks requests by priority, deadline and registration time.

### Adaptive priority

Calculates a weighted score incorporating request priority, current stock shortages, expected and historical demand, deadline proximity and outstanding quantities.

Scores are recalculated for affected requests following successful allocations.

## Automated testing

Execute the complete JUnit test suite:

```bash
mvn clean test
```

Tests cover inventory operations, request management, allocation strategies, demand analysis, forecasting, sorting and benchmarking infrastructure.

## Performance benchmarking

Compile the project before running the benchmarks.

### Search benchmarking

```bash
java -cp target/classes uk.ac.stmarys.cps5001.supermarket.benchmark.SearchBenchmark
```

### Allocation benchmarking

```bash
java -cp target/classes uk.ac.stmarys.cps5001.supermarket.benchmark.AllocationBenchmark
```

Benchmark results are exported to CSV files within `docs/benchmarks/`. Running the benchmarks again overwrites the corresponding results files.

Experiments use seeded synthetic workloads, JVM warm-up and repeated measurements.

### Experimental findings

- Indexed category searching achieved speedups of 11.28–20.42×.
- Indexed stock availability searching achieved speedups of 2.60–3.21×.
- Adaptive allocation achieved the greatest stock shortage reduction across all tested workload sizes.
- Static priority achieved the highest urgent and priority-weighted fulfilment.
- Adaptive allocation processed 10,000 requests in approximately 35.46 milliseconds on average under the tested conditions.

## Documentation

Additional project documentation is available within the `docs/` directory, including technical diagrams, development records, experimental results and performance graphs.

## Limitations

- Data is stored in memory without persistent database storage.
- Allocation assumes immediate stock transfers and does not model transport routes or delivery costs.
- Greedy allocation does not guarantee a globally optimal solution.
- Moving average forecasts may not capture complex seasonal changes.
- Synthetic benchmark workloads do not fully represent real supermarket operations.
- The application is designed for single-user, single-threaded execution.

## Academic context

Developed as coursework for the CPS5001 Data Structures and Algorithms module at St Mary's University.