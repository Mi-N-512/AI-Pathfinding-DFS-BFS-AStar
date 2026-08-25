package org.example;

import java.util.Random;

/*
  Randomly places obstacle blocks on the grid to simulate noise.
  Uses a seed so the exact same pattern is generated every run.
  15% of cells will be turned into obstacles (density = 0.15).
  Start and goal cells are never blocked.
 */
public class RandomNoiseGenerator {

    /*
      grid    — the grid to place obstacles on
      seed    — a number that locks in a fixed random pattern
      density — the chance each cell becomes an obstacle (0.15 = 15%)
     */
    public static void apply(Grid grid, long seed, double density) {

        // Create a random number generator locked to this seed.
        // Same seed always produces the same sequence of random numbers.
        Random rand = new Random(seed);

        // Visit every cell in the grid one by one
        for (int x = 0; x < Grid.WIDTH; x++) {
            for (int y = 0; y < Grid.HEIGHT; y++) {

                // Get the cell object at this position
                Node node = grid.get(x, y);

                // Never block the start or goal cell — skip them
                if (node == grid.start || node == grid.goal) {
                    continue;
                }
                // roll = 0.08 → 0.08 < 0.15 → block this cell
                // roll = 0.73 → 0.73 < 0.15 → leave empty
                if (!node.obstacle && rand.nextDouble() < density) {
                    node.obstacle = true;
                }
            }
        }
    }
}