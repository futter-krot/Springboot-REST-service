package at.tugraz.oop2;

import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class DOM_data_storage {
    //private static String PATH = "data/file.osm";
    @Getter
    private List<cls_node> nodes = new ArrayList<>();
    @Getter
    private List<Relation> relations = new ArrayList<>();
    @Getter
    private List<Way> ways = new ArrayList<>();


    private final Map<Long, RoadData> idRoadData = new HashMap<>();
    private final Map<Long, AmenityData> idAmenityData = new HashMap<>();

    public DOM_data_storage()
    {
        DOM_parser dom_parser = new DOM_parser();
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

    public AmenityData[] getAmenities()
    {
        //MapLogger.backendLogAmenitiesRequest();
        return idAmenityData.values().toArray(new AmenityData[0]);
    }

    public RoadData[] getRoads()
    {
        //MapLogger.backendLogRoadsRequest();
        return idRoadData.values().toArray(new RoadData[0]);
    }

    public AmenityData getAmenityById(Long id)
    {
        MapLogger.backendLogAmenityRequest((int)(Object)id);
        for (Map.Entry<Long, AmenityData> entry : idAmenityData.entrySet()) {
            if (entry.getKey().equals(id)) {
                return entry.getValue();
            }
        }
        return null;
    }

    public RoadData getRoadById(Long id)
    {
        MapLogger.backendLogRoadRequest((int)(Object)id);
        for (Map.Entry<Long, RoadData> entry : idRoadData.entrySet()) {
            if (entry.getKey().equals(id)) {
                return entry.getValue();
            }
        }
        return null;
    }
}

