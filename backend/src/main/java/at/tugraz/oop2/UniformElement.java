package at.tugraz.oop2;

import org.locationtech.jts.geom.Geometry;

import java.util.Map;

public class UniformElement implements RoadData, AmenityData {

    private final OsmElement osmElement;

    public UniformElement(OsmElement osmElement) {
        this.osmElement = osmElement;
    }
    @Override public long getId() { return osmElement.getId(); }
    @Override public String getName() { return osmElement.getName(); }
    @Override public Geometry getGeometry() { return osmElement.getGeometry(); }
    @Override public Map<String, String> getTags() { return osmElement.getTags(); }

    @Override
    public String getAmenityType() {
        return osmElement.getTags().get("amenity");
    }

    @Override
    public String getHighwayType() {
        return osmElement.getTags().get("highway");
    }
    @Override
    public long[] getChildIds() { return osmElement.getNodeRefs(); }

//    @Override
//    public String getLanduseType()
//    {
//        return osmElement.getTags().get("landuse");
//    }
//
//    @Override
//    public boolean isWater()
//    {
//        Map<String,String> t = osmElement.getTags();
//        return t.containsKey("water") || "water".equals(t.get("natural"));
//    }
}
