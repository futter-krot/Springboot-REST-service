package at.tugraz.oop2;

import org.locationtech.jts.geom.*;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;

import java.awt.*;
import java.util.List;
import java.util.concurrent.Callable;

public class AmenityCountTileTask implements Callable<PaintedTile> {

    private final Tile tile;
    private final List<Geometry> amenities;
    private final int max_scale;
    private final GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);

    public AmenityCountTileTask(Tile tile, List<Geometry> amenities, int max_scale) {
        this.tile = tile;
        this.amenities = amenities;
        this.max_scale = max_scale;
    }

    @Override
    public PaintedTile call() {
        BoundingBox bbox = tile.bounds;
        Coordinate[] coords = new Coordinate[]
                {
                        new Coordinate(bbox.getTlX(), bbox.getTlY()),
                        new Coordinate(bbox.getBrX(), bbox.getTlY()),
                        new Coordinate(bbox.getBrX(), bbox.getBrY()),
                        new Coordinate(bbox.getTlX(), bbox.getBrY()),
                        new Coordinate(bbox.getTlX(), bbox.getTlY())
                };
        Polygon metricCell = gf.createPolygon(coords);
        int count = 0;


        for (Geometry amenityGeom : amenities) {
            if (amenityGeom instanceof Point) {
                // 'covers' implies the point is inside or on the boundary.
                // If you still see double counting, you might need a custom check.
                if (metricCell.covers(amenityGeom)) {
                    count++;
                }
            } else {
//            if (metricCell.getEnvelopeInternal().intersects(amenityGeom.getEnvelopeInternal())) {
                if (amenityGeom.intersects(metricCell)) {
                    count++;
                }
            }
        }

        Color color = colorForCount(count);
        return new PaintedTile(tile, count, color);
    }

    private Color colorForCount(int count) {
        if (count >= max_scale) return new Color(255, 0, 0);
        if (count <= 0) return new Color(0, 0, 255);
        float ratio = (float) count / max_scale;

        int red = (int) (ratio * 255);
        int blue = (int) ((1 - ratio) * 255);

        return new Color(red, 0, blue);
    }
}
