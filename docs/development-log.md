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