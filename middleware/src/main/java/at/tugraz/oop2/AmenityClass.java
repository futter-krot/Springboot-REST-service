package at.tugraz.oop2;

import lombok.Value;
import org.locationtech.jts.geom.Geometry;

import java.util.Map;

@Value
public class AmenityClass {
    String name;
    long id;
    Map<String,Object> geom;
    Map<String, String> tags;
    String type;
    // No constructor or getters needed here - Lombok's @Value handles everything!
}


