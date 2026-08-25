# AI - Pathfinding: DFS vs BFS vs A* on a 100x100 Grid

This Java project compares Depth-First Search (DFS), Breadth-First Search (BFS), and A* pathfinding on the same 100x100 grid.

The grid contains a fixed U-shaped obstacle, 15% reproducible random obstacle noise, a start cell, and a goal cell. After a seed is entered, the program runs all three algorithms and prints each algorithm's visited cells, final path, path cost, number of visited nodes, and execution time.

## Algorithms

- **DFS** explores one branch deeply before backtracking. It can find a path, but does not guarantee the shortest one.
- **BFS** explores the grid level by level and guarantees the shortest path on this unweighted grid.
- **A\*** uses a heuristic to guide its search toward the goal while still finding an optimal path.

## Requirements

- Java Development Kit (JDK) 21 or newer
- Maven is optional

## Run

With Maven:

```bash
mvn compile
java -cp target/classes org.example.Main
```

Without Maven:

```bash
javac -d build/classes src/main/java/org/example/*.java
java -cp build/classes org.example.Main
```

Enter any number or text when prompted for a seed. Reusing the same seed produces the same random obstacles and makes comparisons reproducible.

## Output

The console uses symbols to distinguish the start, goal, obstacles, visited cells, and final path. A summary table compares:

- path cost in steps;
- nodes visited;
- execution time; and
- whether the path is optimal.

## Project structure

```text
src/main/java/org/example/
|-- Main.java
|-- Grid.java
|-- Cell.java
|-- Node.java
|-- SearchAlgorithm.java
|-- DFS.java
|-- BFS.java
|-- AStar.java
|-- GridPrinter.java
`-- RandomNoiseGenerator.java
```

---

Artificial Intelligence (AI) — Pathfinding and search algorithms
