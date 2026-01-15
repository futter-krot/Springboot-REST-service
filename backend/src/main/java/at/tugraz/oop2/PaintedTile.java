package at.tugraz.oop2;

import java.awt.*;

public class PaintedTile {
    public final Tile tile;
    public final int amenityCount;
    public final Color color;

    public PaintedTile(Tile tile, int amenityCount, Color color) {
        this.tile = tile;
        this.amenityCount = amenityCount;
        this.color = color;
    }
}

