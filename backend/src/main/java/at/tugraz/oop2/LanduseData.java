package at.tugraz.oop2;

import lombok.Data;
import lombok.Value;
import org.locationtech.jts.geom.Geometry;

import java.util.Map;
@Data
@Value
public class LanduseData {
    String type;
    Double area;
    Double share;
    Double totalArea;
    // boolean isWater();        // für "key water" / natural=water ?????
}


