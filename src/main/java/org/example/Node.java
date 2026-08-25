package org.example;

// Represents a single cell in the grid.
// Stores coordinates and search related values.
// Position considered in search , Algorithm current location in search
// Tracks search progress

public class Node {

    // Position
    public int x;
    public int y;

    public boolean obstacle = false;
    public boolean visited = false;

    // A* variables
    // Actual steps taken from start
    public int gCost = Integer.MAX_VALUE;
    //Estimated steps remaining
    public int hCost = 0;
    // Total estimated cost
    public int fCost = 0;

    // Algorithm
    public Node parent = null;

    public Node(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
