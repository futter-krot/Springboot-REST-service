package at.tugraz.oop2;

import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.LineString;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Way {

    private Long id;
    private List<Long> node_refs;
    private Map<String, String> tags = new HashMap<>();
    private Geom geometry;
    private String type;

    private Geometry geometry_JTS;

    public Way(Long id_, List<Long> node_refs_, Map<String, String> tags_, Geom geometry_,  String type_, Geometry geom_jts_)
    {
        id = id_;
        node_refs = node_refs_;
        tags = tags_;
        geometry = geometry_;
        type = type_;
        geometry_JTS = geom_jts_;
    }

    public Long getId()
    {
        return id;
    }

    public Geom getGeometry()
    {
        return geometry;
    }

    public Map<String, String> getTags()
    {
        return tags;
    }

    public String getType()
    {
        return type;
    }

    public List<Long> getNodeRefs()
    {
        return node_refs;
    }

    public Geometry getJTS()
    {
        return geometry_JTS;
    }
}
