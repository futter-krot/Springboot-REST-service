package at.tugraz.oop2;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Relation
{
    private String type;
    private Map<String, String> tags = new HashMap<>();
    private List<Member> members = new ArrayList<>();

    public Relation(String type_, Map<String, String> tags_, List<Member> members_)
    {
        this.type = type_;
        this.tags = tags_;
        this.members = members_;
    }

    public Relation()
    {}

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
