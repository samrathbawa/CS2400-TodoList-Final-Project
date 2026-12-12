# Design

## Architecture

```text
+--------+            +-------+                               +-------------+
|  Main  | starts --> |  Cli  | add, find, change, delete --> | TaskManager |
+--------+            +-------+                               +-------------+
    |                     |                                          |
    |                     |                                          |
    | loads at start      | saves after each change                  | uses
    |                     |                                          |
    v                     v                                          v
+-----------------------------+                     +--------------------------------+
| TaskStore                   | <--> tasks.csv      | DoublyLinkedList  stores tasks |
+-----------------------------+                     | HashMap           ID -> task   |
                                                    | MergeSort         sorting      |
                                                    | MinHeap           next tasks   |
                                                    +--------------------------------+
```

`Cli` handles input and output only, and `TaskManager` knows nothing about the screen or files. That lets the tests run each part alone.

## Data model

| `Task` field | Type | Rule |
|---|---|---|
| `id` | int | positive, unique, assigned in sequence, never changes |
| `title` | String | not blank |
| `notes` | String | may be empty |
| `status` | `OPEN` or `DONE` | new tasks are `OPEN` |
| `priority` | `URGENT`, `HIGH`, `MEDIUM`, `LOW` | required |
| `dueDate` | `LocalDate` | null means no due date |

`Task` is an immutable record whose constructor enforces these rules, except unique IDs, which `TaskManager` checks. An update builds a new `Task` before replacing the old one, so an invalid update leaves the old one in place.

## Data structures

```text
index (HashMap):   1 ------.      2 ------.      5 ------.
                           v              v              v
list:      head -> [Task 1] <-> [Task 2] <-> [Task 5] <- tail
```

**Doubly linked list (`DoublyLinkedList`, ours).** The primary collection, in the order tasks were added. Adding at the tail and unlinking a known node are O(1). An array list would shift elements on every delete.
*Invariants:* `head`, `tail` are null exactly when `size` is 0; `head.prev` and `tail.next` are null; `n.next.prev == n` for every node with a next node.

**Hash index (`java.util.HashMap`).** Maps an ID to its list node. Without it, every find, update and delete by ID would walk the list. It costs O(n) extra memory.
*Invariant:* exactly one entry per list node, under that task's ID.

**Binary min-heap (`MinHeap`, ours).** The priority queue for the next-task view. Only the first three tasks are shown, so building a heap in O(n) and removing three is cheaper than sorting everything. It is rebuilt each time, so it cannot become out of date when a task is edited.
*Invariant:* no element is smaller than its parent.

## Algorithms

### Merge sort (`MergeSort`)

```text
sort(head):
    if the chain has 0 or 1 nodes: return head
    split: slow moves 1 node while fast moves 2; cut after slow
    left  = sort(first half)
    right = sort(second half)
    merge: repeatedly take the smaller front node; on a tie take from left
```

It sorts a copy, so the stored order does not change. Merge sort suits a linked list because merging only relinks nodes and needs no random access. We considered quicksort, but it is O(n²) in the worst case and is not normally stable.

Ordering and tie rules:

| View | Order | Ties |
|---|---|---|
| Priority | `URGENT` to `LOW` | earlier due date, then stored order |
| Due date | earliest first, no date last | stored order |
| Title | alphabetical, ignoring case | stored order |

Stored order ties work because the sort is stable.

### Next tasks (greedy)

Repeatedly choose the best remaining open task:

1. overdue or due today
2. higher priority
3. earlier due date
4. lower ID

The ID comes last because a heap is not stable, and it guarantees one fixed answer. The rule does not consider how long tasks take, so it is a sensible choice rather than an optimal schedule.

### Search

Search by ID uses the hash index. Title search is linear, because a keyword can appear anywhere in a title and an index by title would not help.

## File format

A UTF-8 CSV file, one task per line, after a header:

```text
id,title,notes,status,priority,dueDate
2,"Buy groceries","Milk, eggs, ""good"" coffee",OPEN,LOW,
```

- Title and notes are quoted, and a quote inside them is doubled.
- A backslash is written `\\`, and line breaks `\n` and `\r`, so a task is always one line.
- Dates are `YYYY-MM-DD`; blank means no due date.

If the file is missing, the list starts empty. A bad row is skipped with a message giving its line number, and the original file is copied to `.bak`. Saving writes a temporary file and then replaces the old one.
