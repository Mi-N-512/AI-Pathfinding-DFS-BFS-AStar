package org.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 Base abstract class for all search algorithms.

 This class provides shared functionality used by:
 - DFS
 - BFS
 - A*

 It defines:
 - movement directions
 - path reconstruction
 - the abstract run() method
*/
public abstract class SearchAlgorithm {

    /*
     Movement directions for a 4 connected grid.

     Each pair represents (dx, dy)

     Right
     Left
     Down
     Up
    */
    protected static final int[][] DIRS = {
            {1, 0},
            {-1, 0},
            {0, 1},
            {0, -1}
    };

    /*
     Every algorithm must implement this method.

     grid = the maze to search

     Returns a SearchResult containing:
     nodes visited
     time taken
     path cost
     the final path
    */
    public abstract SearchResult run(Grid grid);

    /*
     Reconstructs the path from the goal node back to the start node.

     parentX[x][y] and parentY[x][y] store where we came from.

     Steps:
     1. Start at goal
     2. Follow parent pointers
     3. Continue until start node is reached
     4. Reverse the list so it becomes start → goal
     5. Return the path
    */
    protected List<int[]> reconstructPath(
            int[][] parentX,
            int[][] parentY,
            int goalX,
            int goalY,
            Grid grid
    ) {

        List<int[]> path = new ArrayList<>();

        int x = goalX;
        int y = goalY;

        while (x != -1 && y != -1) {

            path.add(new int[]{x, y});

            int px = parentX[x][y];
            int py = parentY[x][y];

            x = px;
            y = py;
        }

        // Reverse so path becomes start → goal
        Collections.reverse(path);

        return path;
    }

    /*
     Result container returned by every search algorithm.

     Stores all metrics required by the assignment.
    */
    public static class SearchResult {

        public boolean found;

        public long nodesVisited;

        public long timeMs;

        public int pathCost;

        public List<int[]> path = new ArrayList<>();

    }
}