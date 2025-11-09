package at.tugraz.oop2;

import org.locationtech.jts.geom.LineString;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Way {

    private Integer id;
    private List<cls_node> node_refs;
    private Map<String, String> tags = new HashMap<>();
    private Geom geometry;
    private String type;

    public Way(int id_, List<cls_node> node_refs_, Map<String, String> tags_, Geom geometry_,  String type_)
    {
        id = id_;
        node_refs = node_refs_;
        tags = tags_;
        geometry = geometry_;
        type = type_;
    }

    public Integer getId()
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

    public List<cls_node> getNodeRefs()
    {
        return node_refs;
    }
}
