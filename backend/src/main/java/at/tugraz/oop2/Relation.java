package at.tugraz.oop2;

import org.locationtech.jts.geom.Geometry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Relation
{
    private String type;
    private Map<String, String> tags = new HashMap<>();
    private List<Member> members = new ArrayList<>();
    private Geometry geometry;

    public Relation(String type_, Map<String, String> tags_, List<Member> members_, Geometry geom_)
    {
        this.type = type_;
        this.tags = tags_;
        this.members = members_;
        this.geometry = geom_;
    }

    public Relation()
    {}

    public Geometry getGeometry() {
        return geometry;
    }

    public String getType()
    {
        return type;
    }

    public Map<String, String> getTags()
    {
        return tags;
    }

    public List<Member> getMembers()
    {
        return members;
    }
}
