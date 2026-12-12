# To-Do List

CS 2400 final project, option 1 (Easy).

**Author:** Sam Bawa (see [docs/CONTRIBUTIONS.md](docs/CONTRIBUTIONS.md))

## Problem

Students juggle tasks with different deadlines and priorities. This command-line program stores them, finds and sorts them, and suggests what to do next. Tasks are kept in a local CSV file, so they are still there the next time it runs.

It is for one person on one computer. Accounts, syncing, reminders and recurring tasks are out of scope.

## Features

- Add, update, complete, reopen and delete tasks
- Filter by status, priority or due-date range
- Search by ID or by title keyword, ignoring case
- Sort by priority, due date or title (our own merge sort on our own linked list)
- Show the next three tasks to do (our own binary heap)
- Save after every change, and skip damaged rows when loading after making a backup

## Requirements

JDK 17 or newer. Maven is optional: the included wrapper downloads it on first use.

## Build, test and run

Run these from this folder. In Windows PowerShell:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
java -jar target/todo-list.jar
```

On macOS or Linux use `sh mvnw` in place of `.\mvnw.cmd`. If Maven is installed, `mvn test` and `mvn package` work too.

Tasks are saved in `data/tasks.csv`. To start with the sample tasks, copy them first:

```powershell
cp data/sample-tasks.csv data/tasks.csv
```

To use another file, give its path: `java -jar target/todo-list.jar my-tasks.csv`.

## Sample output

Sorting the sample tasks by priority (menu option 5, then 1):

```text
[ ]   5  URGENT  due 2026-12-09  Email study group
[ ]   3  URGENT  due 2026-12-11  Submit CS 2400 project
          Check the clean clone first
[ ]   1  HIGH    due 2026-12-10  Midterm exam review
          Chapters 1-6, linked lists and heaps
[x]   4  MEDIUM  due 2026-12-01  Return library books
[ ]   6  LOW     due 2027-01-05  Plan winter trip
[ ]   2  LOW     no due date     Buy groceries
          Milk, eggs, "good" coffee
```

A demo video is in [demo/CS2400_To-Do_List_Demo.mp4](demo/CS2400_To-Do_List_Demo.mp4).

Here is also a link to the [demo video](https://drive.google.com/file/d/1vhQUuG4AgRLiq6yhNrUyDRzH3LD-1qzC/view?usp=sharing)
## Documentation

- [Design](docs/DESIGN.md): diagram, data structures, algorithms, file format
- [Complexity](docs/COMPLEXITY.md): Big-O analysis and measurements
- [Test plan](docs/TEST_PLAN.md)
- [Contributions](docs/CONTRIBUTIONS.md)

## Limitations

- Every change rewrites the whole file, which is O(n).
- Two copies of the program open on the same file overwrite each other's changes.
- If the task with the highest ID is deleted, its ID can be reused after a restart.

## Generative-AI disclosure

Claude Code (Anthropic) was used to help write the code for handling csv files. 