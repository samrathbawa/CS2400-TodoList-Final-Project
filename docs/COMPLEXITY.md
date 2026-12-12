# Complexity

**n** = number of tasks, **k** = number of next tasks shown (3). Titles and notes are treated as having bounded length, so comparing or searching one is O(1).

| Operation | Time | Extra space | Why |
|---|---|---|---|
| Add | O(1) expected | O(1) | append at the tail, put in the hash index |
| Find by ID | O(1) expected | O(1) | hash index |
| Find by ID without the index | O(n) | O(1) | walks the list |
| Update, complete, reopen | O(1) expected | O(1) | index lookup, replace the node's value |
| Delete | O(1) expected | O(1) | index lookup, unlink the node |
| Title search | O(n) | O(n) | checks every title; result list |
| Filter | O(n) | O(n) | checks every task; result list |
| Sort | O(n log n) | O(n) | copy of the list, plus O(log n) recursion |
| Next tasks | O(n + k log n) | O(n) | build the heap, remove k times |
| Save, load | O(n) | O(n) | one row per task |

"Expected" assumes the hash codes spread out well. Because the program saves after each change, an add, update or delete from the menu takes O(n) in total: the data structure work is O(1) and the file write is O(n).

**Why sort is O(n log n).** Each call splits the list in half and does linear work to split and merge: T(n) = 2T(n/2) + O(n). There are about log₂ n levels with O(n) work in each.

**Why building the heap is O(n).** Half the elements are leaves and do not move, a quarter move at most one level, an eighth at most two, and so on: n(1/4 + 2/8 + 3/16 + ...) ≤ n.

## Doubling experiment

```text
java -cp target/classes Benchmark
```

Random tasks with a fixed seed, so the comparison counts are the same every run. Times are the best of 9 runs, and lookups are the average over 500 random IDs. Measured on a Ryzen AI 9 HX 370, Windows 11, Java 25.

| n | Sort comparisons | Ratio | Sort ms | Heap comparisons | Ratio | Linear find ns | Indexed find ns |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 1,000 | 8,750 | | 0.1 | 1,892 | | 1,367 | 71 |
| 2,000 | 19,414 | 2.22 | 2.1 | 3,767 | 1.99 | 2,820 | 52 |
| 4,000 | 42,865 | 2.21 | 1.6 | 7,512 | 1.99 | 5,394 | 9 |
| 8,000 | 93,635 | 2.18 | 4.2 | 15,106 | 2.01 | 12,149 | 10 |
| 16,000 | 203,211 | 2.17 | 5.2 | 30,165 | 2.00 | 23,129 | 9 |
| 32,000 | 438,413 | 2.16 | 12.8 | 60,293 | 2.00 | 65,205 | 16 |
| 64,000 | 940,957 | 2.15 | 32.7 | 120,457 | 2.00 | 107,258 | 10 |

- **Sort:** the ratio is a little over 2 and shrinks toward 2, as n log n predicts.
- **Heap:** the ratio is 2, so it is linear. At 64,000 tasks it uses about 1/8 of the comparisons that sorting does.
- **Find by ID:** linear search time roughly doubles with n. Indexed search does not grow; the slow first rows are Java still compiling the code.

The times vary between runs, so the comparison counts are the better evidence.
