package at.tugraz.oop2;

import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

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
        processRelations(relations);
    }

    public void checkIfContains(UniformElement uniformElement) {
        if (uniformElement.getTags().containsKey("amenity")) {
            idAmenityData.put(uniformElement.getId(), uniformElement);
        }

        if (uniformElement.getTags().containsKey("highway")) {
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

    public void processRelations(List<Relation> relations)
    {
        for (Relation relation : relations) {}
    }

    public AmenityData[] getAmenities(Double bboxtlx, Double bboxtly,
                                      Double bboxbrx, Double bboxbry, Double pointx, Double pointy, Double pointd, Integer take, Integer skip)
    {
        MapLogger.backendLogAmenitiesRequest();

        if(bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null)
        {
            if (!valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
            {
                throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
            }

            boolean is_box_complete = (bboxbrx != null && bboxbry != null && bboxtlx != null && bboxtly != null);
            boolean is_point_complete = (pointx != null && pointy != null && pointd != null);

            if (is_box_complete == is_point_complete)
            {
                throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
            }

            if(is_point_complete)
            {
                if(pointx < -180 || pointx > 180)
                {
                    throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
                }
                if(pointy < -90 || pointy > 90)
                {
                    throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
                }
                if(pointd <= 0)
                {
                    throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
                }
            }
        }

        return idAmenityData.values().toArray(new AmenityData[0]);
    }

    public RoadData[] getRoads(Double bboxtlx, Double bboxtly,
                               Double bboxbrx, Double bboxbry,Integer take, Integer skip)
    {
        MapLogger.backendLogRoadsRequest();

        if(bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null)
        {
            if (!valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
            {
                throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
            }
        }

        return idRoadData.values().toArray(new RoadData[0]);
    }

    public AmenityData getAmenityById(Long id)
    {
        MapLogger.backendLogAmenityRequest((int)(Object)id);


        if(id < 0)
        {
            throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
        }

        AmenityData ad = null;

        for (Map.Entry<Long, AmenityData> entry : idAmenityData.entrySet()) {
            if (entry.getKey().equals(id)) {
                ad = entry.getValue();
                break;
            }
        }

        if(ad == null)
        {
            throw new ResponseStatusException(HttpStatusCode.valueOf(404), "Not Found: Entity not found");
        }
        return ad;
    }

    public RoadData getRoadById(Long id)
    {
        MapLogger.backendLogRoadRequest((int)(Object)id);

        if(id < 0)
        {
            throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
        }

        RoadData road = null;

        for (Map.Entry<Long, RoadData> entry : idRoadData.entrySet()) {
            if (entry.getKey().equals(id)) {
                road = entry.getValue();
                break;
            }
        }

        if(road == null)
        {
            throw new ResponseStatusException(HttpStatusCode.valueOf(404), "Not Found: Entity not found");
        }
        return road;
    }

    public boolean valid_bbox(Double bboxtlx, Double bboxtly, Double bboxbrx, Double bboxbry)
    {
        if(bboxbrx == null && bboxbry == null && bboxtlx == null && bboxtly == null)
        {
            return true;
        }

        //since above the case where every thing is null is already handled
        //this if-clause can only be true if there is at least one valid number
        //but something else is still null. This case is invalid --> return false
        if(bboxbrx == null || bboxbry == null || bboxtlx == null || bboxtly == null)
        {
            return false;
        }

        if(bboxbrx > 180 || bboxbrx < -180 || bboxtlx > 180 || bboxtlx < -180)
        {
            return false;
        }

        if(bboxbry > 90 || bboxbry < -90 || bboxtly > 90 || bboxtly < -90)
        {
            return false;
        }

        if(!(bboxtlx < bboxbrx) || !(bboxtly < bboxbry))
        {
            return false;
        }

        return true;
    }
}

