package at.tugraz.oop2;

public class Tile {
    public final int row;
    public final int col;
    public final BoundingBox bounds;

    public Tile(int row, int col, BoundingBox bounds) {
        this.row = row;
        this.col = col;
        this.bounds = bounds;
    }
}
