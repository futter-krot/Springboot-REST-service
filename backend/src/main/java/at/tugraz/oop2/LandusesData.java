package at.tugraz.oop2;

import org.locationtech.jts.geom.Geometry;

import java.util.Map;

public class LandusesData {

    private final long id;
    private final Geometry geometry;
    private final String name;
    private final String type;                 // forest, residential, water, ...
    private final Map<String, String> tags;

    public LandusesData(long id_,
                       Geometry geometry_,
                       String name_,
                       String type_,
                       Map<String, String> tags_) {
        this.id = id_;
        this.geometry = geometry_;
        this.name = name_;
        this.type = type_;
        this.tags = tags_;
    }

    public long getId() {
        return id;
    }

    public Geometry getGeometry() {
        return geometry;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public Map<String, String> getTags() {
        return tags;
    }
}

