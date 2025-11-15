package at.tugraz.oop2;

import lombok.Value;
import org.locationtech.jts.geom.Geometry;

import java.util.List;
import java.util.Map;

@Value
public class Amenity {
    long id;
    String name;
    Geometry geom;
    Map<String, String> tags;
    String type;
    // No constructor or getters needed here - Lombok's @Value handles everything!
}


