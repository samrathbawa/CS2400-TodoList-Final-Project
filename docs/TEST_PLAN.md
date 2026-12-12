# Test plan

Run with `.\mvnw.cmd test` (Windows) or `sh mvnw test`. The tests are JUnit 5, use temporary folders, and fix today's date where it matters.

| Test class | Tests | Covers |
|---|---:|---|
| `DataStructureTest` | 8 | linked list, merge sort, heap |
| `TaskManagerTest` | 16 | task operations, search, filter, sort order, next tasks |
| `TaskStoreTest` | 7 | saving and loading |
| `CliTest` | 6 | whole program with scripted input |

## Representative cases

| Category | Case | Expected |
|---|---|---|
| Normal | Add a task | open, next ID, stored |
| Normal | Update; complete then reopen | fields change, ID stays the same |
| Normal | Search `exam` | finds `Midterm exam review` and `EXAM sign-up` |
| Normal | Sort by priority | urgent first; ties by due date, then stored order |
| Normal | Next tasks | due tasks first, done tasks left out |
| Boundary | Empty list in every view | empty result, no crash |
| Boundary | Remove head, middle, tail and only node | links correct in both directions |
| Boundary | Date range | both ends included, undated tasks left out |
| Boundary | Sort 0, 1 and 100,000 elements | sorted, no stack overflow |
| Duplicate | Insert an ID already in use | rejected, original kept |
| Duplicate | Sort equal elements | stable |
| Invalid | Blank title, bad priority, `2026-02-30`, ID `abc` | error message, nothing changes |
| Invalid | Unknown ID | "No task found", nothing changes |
| File | Save then load, with commas, quotes, backslashes, line breaks | equal tasks |
| File | Missing file | empty list |
| File | Ten kinds of bad row | skipped with messages, good rows loaded, backup made |
| Random | Sort and heap on 201 random lists | same result as Java's own sort |

## Execution record

2026-12-07, Windows 11, Java 25.0.4.1, Maven 3.9.11:

```text
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0 -- in CliTest
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0 -- in DataStructureTest
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0 -- in TaskManagerTest
Tests run: 7, Failures: 0, Errors: 0, Skipped: 0 -- in TaskStoreTest
Tests run: 37, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
