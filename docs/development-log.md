## 25/11/2026 — Domain models

Implemented Product, Supplier, StockLocation, Store and DistributionCentre. Used an abstract StockLocation class to avoid duplicating stock management methods across stores and distribution centres.

Decided to use HashMaps for storing stock quantities against product codes, as stock lookups and updates will be frequent operations and can be performed in O(1) on average.

All classes compiled successfully. Next step is to implement the inventory service.

## 25/11/2026 — Inventory management

Implemented InventoryService to manage products, stores and distribution centres. Added functionality for registering and removing products and locations, updating stock quantities and identifying stock shortages.

Used secondary HashMap indexes containing HashSets to make category and product availability searches more efficient. The availability index is updated whenever stock levels change, avoiding the need to search every distribution centre.

Also implemented linear search alternatives for later performance comparisons.

Had a minor compilation issue caused by placing some methods in the wrong class, which has now been resolved. Everything compiles successfully. Next step is to implement stock transfers and deliveries before testing the inventory system.

## 25/11/2026 — Stock transfers, validation and testing

Added stock transfers between distribution centres and stores, along with functionality for receiving deliveries.

Improved validation across the domain models and location registration methods to prevent invalid data from entering the system and keep the availability index consistent.

Created 24 JUnit tests covering inventory operations, search accuracy, index consistency and edge cases such as insufficient stock and integer overflow.

All 25 tests passed, including the original smoke test, with no failures or errors. The inventory subsystem is now ready to be merged into the main branch.

## 26/11/2026 — Replenishment request management

Implemented replenishment requests using a HashMap for request lookup and a PriorityQueue for processing order. Created a custom comparator based on priority, deadline and request time, with request ID as a final tie-breaker.

Added cancellation, partial fulfilment and dynamic priority updates. Discovered that changing an object's priority does not automatically update its position in a PriorityQueue, so requests are removed and reinserted when their priority changes. This currently takes O(n), which could be improved using an indexed heap.

Added 20 JUnit tests covering request registration, ordering, reprioritisation, fulfilment and cancellation.

## 26/11/2026 — Stock allocation and optimisation

Implemented a generic merge sort and greedy allocation algorithm which ranks distribution centres by available stock and supports fulfilment across multiple centres.

Developed three allocation strategies: FCFS, static priority and adaptive priority. The adaptive algorithm uses weighted scores based on urgency, stock shortages, expected demand, deadlines and outstanding quantities.

Used a HashMap with composite store-product keys to identify affected requests and lazy invalidation to update priority queue entries without expensive arbitrary removals.

Added 36 unit tests covering sorting, scoring, stock conservation, allocation strategies and dynamic reprioritisation. The adaptive allocation test demonstrates how updating scores during allocation can improve stock distribution between competing stores.

## 27/11/2026 — Historical demand analysis and ranking

Implemented historical demand tracking using a HashMap with composite store-product keys and TreeMaps to store daily demand in chronological order. This allows efficient retrieval of demand records within specific date ranges without scanning the entire history.

Developed algorithms for calculating demand statistics, moving averages and percentage growth between consecutive periods. Missing observations are excluded from averages rather than treated as zero demand.

Reused the custom merge sort algorithm to rank products and stores by total demand. Added frequency analysis to identify stores experiencing consistently high demand.

Implemented weekly and monthly demand analysis using EnumMaps to group observations by weekday and month. Also developed a spike detection algorithm that compares daily demand against a historical average using a configurable threshold.

The forecasting methods are intentionally simple and computationally efficient, although their accuracy depends on the quantity and quality of historical data.

Next steps: implement emerging stock shortage predictions, rank stores by replenishment requirements, integrate historical demand into adaptive allocation and test the demand analysis subsystem.

## 28/11/2026 — Shortage prediction and historical demand integration

Implemented emerging stock shortage predictions using moving average forecasts and current stock levels. Predictions are ranked by estimated stock coverage and shortage severity. Also added store rankings based on total outstanding stock requirements.

Integrated historical demand into adaptive allocation using a seven-day moving average with a minimum of three observations. Used method overloading to preserve compatibility with the existing allocation and scoring methods without modifying the original expected demand.

Added 26 unit tests covering historical demand storage, forecasting, ranking, periodic patterns, spike detection, shortage prediction and integration with adaptive allocation.

## 29/11/2026 — Console application and demonstration data

Started developing a menu-driven console interface to provide access to the existing inventory, replenishment, allocation and demand analysis services.

Implemented a reusable input validation class to handle invalid numerical inputs, empty strings and incorrect date formats.

Created a synthetic demonstration dataset containing two distribution centres, three supermarkets, five products and 28 days of historical demand. Deliberately introduced limited stock availability, increased weekend demand and an unusual demand spike to demonstrate the optimisation algorithms under different conditions.

Implemented the main menu and system overview, and connected the existing services through the application entry point.

Next steps: complete the functional submenus, manually test the application and begin performance benchmarking.

## 01/12/2026 — Completion of console application functionality

Completed the inventory management, replenishment request and stock allocation interfaces. Added interactive stock updates, indexed searching, delivery processing, request cancellation and dynamic priority changes.

Integrated all three allocation strategies into the console application, including allocation history and batch fulfilment statistics.

Implemented interfaces for historical demand analysis, forecasting, demand rankings, periodic patterns, unusual demand detection and emerging stock shortage predictions.

Maintained separation between the presentation layer and existing service and algorithm classes, allowing the core functionality to remain independently testable.

Next steps: complete application verification and conduct performance comparisons using reproducible simulations.

### 01/12/2026 — Input validation improvements

During manual acceptance testing, identified that the application accepted incorrectly formatted identifiers and supplier email addresses.

Introduced reusable regular expression and minimum-length validation methods within the console input class. Applied these to product, supplier, supermarket, distribution centre and replenishment request registration to improve data integrity and prevent accidental invalid entries.

## 01/12/2026 — Final application verification

Completed end-to-end verification of the console application, testing the interaction between inventory management, replenishment requests, stock allocation and historical demand analysis.

Verified stock conservation during allocation, partial request fulfilment under limited stock availability and the processing of outstanding requests following additional deliveries.

Tested dynamic priority changes, request cancellation, predictive shortage detection and input validation. Captured screenshots demonstrating key system functionality and successful automated testing.

The main software implementation is now complete. The next stage will focus on empirical performance evaluation, scalability and comparison of alternative allocation and searching algorithms.

## 01/12/2026 — Benchmark infrastructure and workload generation

Created a separate benchmarking package to support empirical evaluation of searching and allocation algorithms.

Implemented a configurable synthetic workload generator using seeded random number generation and a fixed evaluation time. Generated products, distribution centres, supermarkets, sparse inventories, replenishment requests and historical demand observations.

Used a HashSet of composite store-product keys to prevent duplicate inventory and demand initialisation.

Added automated tests to verify workload sizes, reproducibility, scenario independence and input validation.

The benchmarking infrastructure allows competing algorithms to be evaluated using equivalent starting conditions without interference from previous allocation operations.

Next steps: measure indexed and linear searching performance across increasing inventory sizes.

## 01/12/2026 — Indexed and linear search performance evaluation

Implemented automated benchmarks comparing indexed category and stock availability searches against their linear alternatives across increasing dataset sizes.

Used seeded search queries, JVM warm-up rounds, repeated measurements and alternating execution order to improve experimental consistency. Verified that both algorithms returned equivalent results before measuring performance.

Implemented reusable statistical calculations for mean, median, minimum, maximum and standard deviation. Calculated relative speedup and exported experimental results to CSV for subsequent analysis and visualisation.

Added eight automated tests covering statistical accuracy and preservation of original measurement data.

Next steps: evaluate the effectiveness and scalability of the three stock allocation strategies under equivalent workload conditions.

## 01/12/2026 — Allocation effectiveness and scalability evaluation

Implemented comparative benchmarks for FCFS, static priority and adaptive allocation across workloads containing 500, 2,500 and 10,000 replenishment requests.

Used three random seeds, repeated measurements, JVM warm-up and rotating execution order to improve experimental reliability.

Measured execution time, overall fulfilment, priority-weighted fulfilment, urgent request fulfilment and stock shortage reduction. Verified stock conservation and allocation quantity consistency during each experimental run.

Exported individual experimental measurements to CSV for statistical analysis and visualisation. Added five automated tests covering allocation metric calculations.

Next steps: analyse experimental results and complete technical documentation.

## 01/12/2026 — Benchmark results and comparative evaluation

Completed performance experiments for indexed searching and all three allocation strategies.

Indexed category searching achieved speedups of 11.28–20.42×, while indexed availability searching achieved speedups of 2.60–3.21×.

Adaptive allocation consistently achieved the greatest stock shortage reduction, although static priority performed better for urgent and priority-weighted fulfilment. Identified the computational overhead and operational trade-offs associated with adaptive scoring.

Completed the main software implementation and empirical evaluation. Remaining work focuses on technical documentation, visualisation and final submission preparation.

## 01/12/2026 — Technical documentation

Completed the project README, including installation instructions, application usage, benchmarking procedures, implemented algorithms and system limitations.

Prepared system architecture, class relationship and adaptive allocation diagrams to document the software structure and algorithm design.

Completed the main repository documentation in preparation for the technical report and final submission.