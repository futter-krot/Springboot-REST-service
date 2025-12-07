package at.tugraz.oop2;

import lombok.Getter;
import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Way {

    private Geometry geometry;
    private Map<String, String> tags = new HashMap<>();
    private long id;
    private String name;
    private String type;
    @Getter
    private long[] node_refs;


    private Geometry geometry_JTS;

    public Way(Long id_, long[] node_refs_, Map<String, String> tags_, Geometry geometry_,  String type_)
    {
        id = id_;
        node_refs = node_refs_;
        tags = tags_;
        geometry_JTS = geometry_;
        type = type_;
        //geometry_JTS = geom_jts_;
    }

    public Long getId()
    {
        return id;
    }

    public Map<String, String> getTags()
    {
        return tags;
    }

    public String getType()
    {
        return type;
    }

    public Geometry getJTS()
    {
        return geometry_JTS;
    }
}
