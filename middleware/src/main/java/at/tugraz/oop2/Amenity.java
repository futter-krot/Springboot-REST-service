package at.tugraz.oop2;

import java.util.List;
import java.util.Map;

public class Amenity {
    private String name;
    private Integer id;
    private Geom geom;
    Map<String, String> tags;
    private String type;



    public Amenity( String name,Integer id, Double x, Double y,String type, Map<String, String> tags) {
        this.name = name;
        this.id = id;
        this.geom = new Geom("Point",List.of( List.of(x, y)),new Geom.Crs("name", new Geom.Crs.Properties("EPSG:0")));
        this.tags = tags;
        this.type = type;
    }

    public String getName() { return name; }
    public Integer getId() { return id; }
    public Geom getGeom() { return geom; }
    public Map<String, String> getTags() { return tags; }
    public String getType() { return type; }




}


