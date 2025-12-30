package at.tugraz.oop2;

import org.locationtech.jts.geom.Geometry;

import java.util.Map;

public interface LanduseData {
    long getId();
    String getName();
    Geometry getGeometry();
    Map<String, String> getTags();
    String getLanduseType();  // forest, residential, vineyard, grass, railway, ...
    boolean isWater();        // für "key water" / natural=water
}


