package org.example;

/*
 Represents a single cell in the grid.
 Each cell stores:

 - its x coordinate
 - its y coordinate
 - whether it is an obstacle
 - whether it has been visited by a search algorithm

 This is the location on the grid
 Stores the permanent map
*/
public class Cell {

    // Co-ordinates
    public int x;
    public int y;

    // True if this cell is an obstacle
    public boolean obstacle;

    // True if an algorithm has visited this cell
    public boolean visited;

     // Constructor for a cell.
    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
        this.obstacle = false;
        this.visited = false;
    }
}