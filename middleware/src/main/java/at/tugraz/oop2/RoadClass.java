package at.tugraz.oop2;

import java.util.List;
import java.util.Map;
import lombok.Value;
import org.locationtech.jts.geom.Geometry;

@Value
public class RoadClass {
    String name;
    long id;
    Map<String,Object> geom;
    Map<String, String> tags;
    String type;
    List<Long> child_ids;
    // No constructor or getters needed - Lombok's @Value handles everything!
}
