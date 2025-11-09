package at.tugraz.oop2;

import java.util.Map;
import java.util.HashMap;

public class cls_node
{
    private Double lon;
    private Double lat;
    private Map<String, String> tags = new HashMap<>();
    private Integer id;

    public cls_node(Integer id_, Double lon_, Double lat_, Map<String, String> tags_)
    {
        id = id_;
        lon = lon_;
        lat = lat_;
        tags = tags_;
    }

    public cls_node()
    {

    }

    public Integer getID()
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
