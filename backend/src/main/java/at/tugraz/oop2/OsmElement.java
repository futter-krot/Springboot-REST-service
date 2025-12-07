package at.tugraz.oop2;

import lombok.Value;
import org.locationtech.jts.geom.Geometry;

import java.util.Map;

enum ELEMENT_TYPE {
    NODE,
    WAY,
    RELATION
}

@Value
public class OsmElement {
    long id;
    String name;
    Geometry geometry;
    Map<String, String> tags;
    ELEMENT_TYPE elementType;
//    long[] nodeRefs;
}