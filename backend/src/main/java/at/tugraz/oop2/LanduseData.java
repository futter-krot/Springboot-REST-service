package at.tugraz.oop2;

import com.bedatadriven.jackson.datatype.jts.GeoJson;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Value;
import org.locationtech.jts.geom.Geometry;

import java.util.Map;
@Data
@AllArgsConstructor
public class LanduseData {
    private long id;
    private String type;
    private Double area;
    private Double share;
    private Double totalArea;
    private Geometry geom;
    private Map<String, String> tags;

    public LanduseData(long id, String type, Geometry geom, Map<String,String> tags) {
        this.id = id;
        this.type = type;
        this.geom = geom;
        this.tags = tags;
    }

    public LanduseData(String type, Double area, Double share, Double totalArea, Geometry geom) {
        this.type = type;
        this.area = area;
        this.share = share;
        this.totalArea = totalArea;
        this.geom = geom;
    }
}


