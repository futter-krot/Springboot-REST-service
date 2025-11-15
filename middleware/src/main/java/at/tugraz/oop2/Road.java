package at.tugraz.oop2;

import java.util.List;
import java.util.Map;
import lombok.Value;
import org.locationtech.jts.geom.Geometry;

@Value
public class Road {
    long id;
    String name;
    Geometry geom;
    Map<String, String> tags;
    String type;
    // No constructor or getters needed - Lombok's @Value handles everything!
}
