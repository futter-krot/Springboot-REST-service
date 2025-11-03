package at.tugraz.oop2;

import java.util.List;
import java.util.Map;

public class Road {
    private String name;
    private Integer id;
    private Geom geom;
    private List<List<Double>> coordinates;
    Map<String, String> tags;
    private String type;
    private List<Long> child_id;



    public Road(Integer id, String name, List<List<Double>> coordinates, String type, Map<String, String> tags, List<Long> child_id ) {
        this.name = name;
        this.id = id;
        this.geom = new Geom("LineString", coordinates ,new Geom.Crs("name", new Geom.Crs.Properties("EPSG:0")));
        this.tags = tags;
        this.type = type;
        this.child_id = child_id;
    }


    public String getName() { return name; }
    public Integer getId() { return id; }
    public Geom getGeom() { return geom; }
    public Map<String, String> getTags() { return tags; }
    public String getType() { return type; }
    public List<Long> getChild_ids() { return child_id; }



}
