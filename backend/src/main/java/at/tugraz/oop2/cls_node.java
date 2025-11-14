package at.tugraz.oop2;

import org.geotools.geometry.jts.JTS;

import java.util.Map;
import java.util.HashMap;

public class cls_node
{
    private Double lon;
    private Double lat;
    private Map<String, String> tags = new HashMap<>();
    private Long id;

    public cls_node(Long id_, Double lon_, Double lat_, Map<String, String> tags_)
    {
        id = id_;
        lon = lon_;
        lat = lat_;
        tags = tags_;
    }

    public cls_node()
    {

    }

    public Long getID()
    {
        return id;
    }

    public Double getLon()
    {
        return lon;
    }

    public Double getLat()
    {
        return lat;
    }

    public Map<String, String> getTags()
    {
        return tags;
    }
}
