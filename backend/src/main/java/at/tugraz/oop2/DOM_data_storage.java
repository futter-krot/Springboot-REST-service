package at.tugraz.oop2;

import org.apache.commons.lang3.ObjectUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DOM_data_storage {
    //private static String PATH = "data/file.osm";
    private List<cls_node> nodes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();
    private List<Way> ways = new ArrayList<>();
    private final DOM_parser dom_parser = new DOM_parser();

    private Map<Long, RoadData> idRoadData = new HashMap<>();
    private Map<Long, AmenityData> idAmenityData = new HashMap<>();

    public DOM_data_storage()
    {
        dom_parser.loadData();
        nodes = dom_parser.getNodes();
        relations = dom_parser.getRelations();
        ways = dom_parser.getWays();

        processNodes(nodes);
        processWays(ways);
        // processRelations(relations);
    }

    public void checkIfContains(UniformElement uniformElement) {
        if (uniformElement.getTags().containsKey("amenity")) {
            idAmenityData.put(uniformElement.getId(), uniformElement);
        }

        if (uniformElement.getTags().containsKey("road")) {
            idRoadData.put(uniformElement.getId(), uniformElement);
        }
    }

    public void  processNodes(List<cls_node> nodes)
    {
        for (cls_node node : nodes) {
            OsmElement OSMElement = new OsmElement(
                    node.getId(),
                    node.getTags().get("name"),
                    node.getGeometry(),
                    node.getTags(),
                    ELEMENT_TYPE.NODE
            );

            UniformElement uniformElement = new UniformElement(OSMElement);

            checkIfContains(uniformElement);
        }
    }

    public void processWays(List<Way> ways)
    {
        for (Way way : ways) {
            OsmElement OSMElement = new OsmElement(
                    way.getId(),
                    way.getTags().get("name"),
                    way.getJTS(),
                    way.getTags(),
                    ELEMENT_TYPE.WAY
            );

            UniformElement uniformElement = new UniformElement(OSMElement);

            checkIfContains(uniformElement);
        }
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

    public RoadData getAmenityById(Long id)
    {
        for (Map.Entry<Long, RoadData> entry : idRoadData.entrySet()) {
            if (entry.getKey().equals(id)) {
                return entry.getValue();
            }
        }
        return null;
    }

    public RoadData getRoadById(Long id)
    {
        for (Map.Entry<Long, RoadData> entry : idRoadData.entrySet()) {
            if (entry.getKey().equals(id)) {
                return entry.getValue();
            }
        }
        return null;
    }
}

