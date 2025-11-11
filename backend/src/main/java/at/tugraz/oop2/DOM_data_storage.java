package at.tugraz.oop2;

import org.apache.commons.lang3.ObjectUtils;

import java.util.ArrayList;
import java.util.List;

public class DOM_data_storage {
    //private static String PATH = "data/file.osm";
    private List<cls_node> nodes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();
    private List<Way> ways = new ArrayList<>();
    private final DOM_parser dom_parser = new DOM_parser();

    public DOM_data_storage()
    {
        dom_parser.loadData();
        nodes = dom_parser.getNodes();
        relations = dom_parser.getRelations();
        ways = dom_parser.getWays();
    }

    public List<cls_node> getNodes() {
        return nodes;
    }

    public List<Relation> getRelations() {
        return relations;
    }

    public List<Way> getWays() {
        return ways;
    }

    public List<cls_node> getAmenity()
    {
        List<cls_node> amenities = new ArrayList<>();
        for (cls_node node : nodes) {
            if(node.getTags().containsKey("amenity"))
            {
                amenities.add(node);
            }
        }
        return amenities;
    }

    public List<Way> getRoad()
    {
        List<Way> roads = new ArrayList<>();
        for (Way way : ways) {
            if(way.getTags().containsKey("amenity"))
            {
                roads.add(way);
            }
        }
        return roads;
    }

    public cls_node getAmenityById(Long id)
    {
        cls_node amenity = new cls_node();
        for (cls_node node : nodes) {
            if(node.getTags().containsKey("amenity") && node.getID() == id)
            {
                amenity = node;
            }
        }
        return amenity;
    }

    public Way getRoadById(Long id)
    {
        Way road = ways.get(0); //WE NEED TO CHANGE THIS!!!!
        for (Way way : ways) {
            if(way.getTags().containsKey("amenity") && way.getId() == id)
            {
                road = way;
            }
        }
        return road;
    }
}
