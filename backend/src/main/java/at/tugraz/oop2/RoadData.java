package at.tugraz.oop2;

import org.locationtech.jts.geom.Geometry;

import java.util.Map;

public interface RoadData {
    long getId();
    String getName();
    Geometry getGeometry();
    Map<String, String> getTags();
    String getHighwayType();
    long[] getChildIds();
}
