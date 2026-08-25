package org.example;

/*
Represents the 100x100 maze grid.

Responsibilities:
- create nodes
- store start and goal
- place the U trap obstacle
- track visited cells
*/
public class Grid {

    // Static constants so algorithms can reference Grid.WIDTH / Grid.HEIGHT
    public static final int WIDTH  = 100;
    public static final int HEIGHT = 100;

    // 2D node storage (accessible by algorithms)
    public Node[][] cells;

    // Direct Node references for start and goal
    public Node start;
    public Node goal;

    /*
      Constructor
      Creates the full grid of nodes and sets start/goal references.
     */
    public Grid() {

        cells = new Node[WIDTH][HEIGHT];

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                cells[x][y] = new Node(x, y);
            }
        }

        // Assign start and goal from the spec
        start = cells[50][20];
        goal  = cells[50][80];
    }

    /*
      Safely retrieve a node.
      Returns null if outside grid bounds.
     */
    public Node get(int x, int y) {

        if (x < 0 || y < 0 || x >= WIDTH || y >= HEIGHT) {
            return null;
        }

        return cells[x][y];
    }

    /*
      Marks a cell as visited.
      Used by search algorithms for visualisation.
     */
    public void visitCell(int x, int y) {

        Node n = get(x, y);

        if (n != null) {
            n.visited = true;
        }
    }

    /*
      Hard-coded U-shaped trap.

      Back wall:  x = 50, y = 30 to 70
      Side arms:  (50,30)→(30,30)  and  (50,70)→(30,70)
     */
    public void placeUTrap() {

        // Vertical back wall
        for (int y = 30; y <= 70; y++) {
            cells[50][y].obstacle = true;
        }

        // Top arm  (y = 30)
        for (int x = 30; x <= 50; x++) {
            cells[x][30].obstacle = true;
        }

        // Bottom arm (y = 70)
        for (int x = 30; x <= 50; x++) {
            cells[x][70].obstacle = true;
        }
    }
}