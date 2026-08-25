package org.example;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/*
  A* Search using Manhattan distance heuristic.
  Uses a min-heap ordered by f = g + h.
  Admissible and optimal on a 4-connected unit-cost grid.
  Use manhattan for total cost estimate and not straight line due to no diagonals
 */
public class AStar extends SearchAlgorithm {

    /*
      Manhattan distance = how many steps away the goal is
      if you can only move up/down/left/right (no diagonals).
      Formula: difference in x + difference in y
      Example: (2,3) to (5,7) = |5-2| + |7-3| = 3 + 4 = 7 steps minimum
     */
    private int manhattan(int x1, int y1, int x2, int y2) {
        return Math.abs(x1 - x2) + Math.abs(y1 - y2);
    }

    @Override
    public SearchResult run(Grid grid) {

        // Store grid dimensions in local variables for easy access
        final int width  = Grid.WIDTH;
        final int height = Grid.HEIGHT;

        // This object will hold all the results we return at the end
        SearchResult result = new SearchResult();

        /*
          parentX and parentY track who discovered each cell.
          If parentX[3][5] = 2 and parentY[3][5] = 5,
          it means cell (2,5) discovered cell (3,5).
          We use this to trace the path backwards from goal to start.
         */
        int[][] parentX = new int[width][height];
        int[][] parentY = new int[width][height];

        // Set all parents to MIN_VALUE meaning "not yet discovered"
        // Also reset visited flags from any previous search run
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                parentX[x][y] = Integer.MIN_VALUE;
                parentY[x][y] = Integer.MIN_VALUE;
                grid.cells[x][y].visited = false;
            }
        }

        /*
          gScores[x][y] = the actual number of steps taken
          from the start to reach cell (x,y).
          We start everything at INF (infinity) meaning unreachable,
          and update as we find cheaper routes.
         */
        final int INF = Integer.MAX_VALUE / 4;
        int[][] gScores = new int[width][height];
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                gScores[x][y] = INF;

        // Read start and goal coordinates from the grid
        int sx = grid.start.x;
        int sy = grid.start.y;
        int gx = grid.goal.x;
        int gy = grid.goal.y;

        /*
          The open list is a priority queue (min-heap).
          It always gives us the cell with the LOWEST f cost next.
          Each entry is an array: [x, y, fCost]
          fCost = g (steps taken so far) + h (estimated steps remaining)
         */
        PriorityQueue<int[]> open = new PriorityQueue<>(Comparator.comparingInt(a -> a[2]));

        /*
          closed[x][y] = true means we have already fully processed
          this cell and do not need to visit it again.
         */
        boolean[][] closed = new boolean[width][height];

        // Set up the start cell:
        // g cost is 0 (we haven't moved yet)
        // f cost is just the heuristic from start to goal
        gScores[sx][sy] = 0;
        parentX[sx][sy] = -1; // -1 means "no parent" ,this is the start
        parentY[sx][sy] = -1;
        open.add(new int[]{sx, sy, manhattan(sx, sy, gx, gy)});

        long nodesVisited = 0;
        long t0 = System.nanoTime(); // record start time in nanoseconds

        while (!open.isEmpty()) {

            // Pick the cell with the lowest f cost from the priority queue
            int[] cur = open.poll();
            int cx = cur[0];
            int cy = cur[1];

            // If we already processed this cell via a cheaper route, skip it
            // (stale entries can exist in the priority queue)
            if (closed[cx][cy]) continue;

            // Get this cell's actual g cost (steps from start)
            int gcur = gScores[cx][cy];

            // Mark this cell as fully processed
            closed[cx][cy] = true;
            grid.visitCell(cx, cy);           // updates the visual display
            grid.cells[cx][cy].visited = true;
            nodesVisited++;

            // If we just processed the goal cell, we are done — build the path
            if (cx == gx && cy == gy) {
                long t1 = System.nanoTime();
                result.timeMs       = (t1 - t0) / 1_000_000L; // convert ns to ms
                result.found        = true;
                result.nodesVisited = nodesVisited;

                // Trace backwards from goal to start using parent arrays
                List<int[]> path = reconstructPath(parentX, parentY, gx, gy, grid);
                result.path     = path;
                // Path cost = number of steps = number of cells - 1
                result.pathCost = (path.isEmpty() ? -1 : path.size() - 1);
                return result;
            }

            // Check all 4 neighbours (up, down, left, right)
            for (int[] d : DIRS) {
                int nx = cx + d[0];
                int ny = cy + d[1];

                // Skip if neighbour is outside the grid boundary
                if (nx < 0 || ny < 0 || nx >= width || ny >= height) continue;

                // Skip if neighbour is a wall or already fully processed
                if (grid.cells[nx][ny].obstacle || closed[nx][ny]) continue;

                // Cost to reach this neighbour through the current cell
                // Every step costs 1, so tentativeG = current g + 1
                int tentativeG = gcur + 1;

                /*
                  Only update this neighbour if we found a CHEAPER route to it.
                  If tentativeG is less than the previously recorded g score,
                  this new route is better — update everything.
                 */
                if (tentativeG < gScores[nx][ny]) {
                    gScores[nx][ny] = tentativeG;

                    // Record that (cx, cy) is the best parent for this neighbour
                    parentX[nx][ny] = cx;
                    parentY[nx][ny] = cy;

                    // f = g + h
                    // g = steps taken to reach neighbour
                    // h = manhattan distance from neighbour to goal
                    int f = tentativeG + manhattan(nx, ny, gx, gy);

                    // Add to open list so it gets explored later
                    open.add(new int[]{nx, ny, f});
                }
            }
        }

        // If we exit the loop without finding the goal, no path exists
        long t1 = System.nanoTime();
        result.timeMs       = (t1 - t0) / 1_000_000L;
        result.found        = false;
        result.nodesVisited = nodesVisited;
        result.pathCost     = -1;
        result.path         = new ArrayList<>();
        return result;
    }
}