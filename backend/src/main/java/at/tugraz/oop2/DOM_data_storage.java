package at.tugraz.oop2;

import lombok.Getter;
import org.apache.commons.lang3.ObjectUtils;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.geotools.geometry.jts.JTS;
import org.opengis.referencing.operation.TransformException;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;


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

    private static final CoordinateReferenceSystem SOURCE_CRS;
    private static final CoordinateReferenceSystem TARGET_CRS;
    private static final MathTransform TRANSFORM_TO_LOCAL;

    static {
        try {
            SOURCE_CRS = CRS.decode("EPSG:4326", true);
            TARGET_CRS = CRS.decode("EPSG:31256");
            TRANSFORM_TO_LOCAL = CRS.findMathTransform(SOURCE_CRS, TARGET_CRS, true);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize CRS transform", e);
        }
    }

    public DOM_data_storage(String path)
    {
        DOM_parser dom_parser = new DOM_parser();
        dom_parser.loadData(path);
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
        for (Relation relation : relations)
        {
            Geometry geom = relation.getGeometry();

            if (geom == null || geom.isEmpty())
            {
                continue;
            }

            OsmElement osmElement = new OsmElement(
                    relation.getId(),
                    relation.getTags().get("name"),
                    geom,
                    relation.getTags(),
                    ELEMENT_TYPE.RELATION
            );

            UniformElement uniformElement = new UniformElement(osmElement);

            checkIfContains(uniformElement);
        }
    }

    public AmenityData[] getAmenities(Double bboxtlx, Double bboxtly,
                                      Double bboxbrx, Double bboxbry, Double pointx, Double pointy, Double pointd, Integer take, Integer skip)
    {
        MapLogger.backendLogAmenitiesRequest();

        boolean has_box_parameters   = (bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null);
        boolean has_point_parameters = (pointx   != null || pointy   != null || pointd   != null);
        boolean is_box_valid   = (bboxtlx != null && bboxtly != null && bboxbrx != null && bboxbry != null);
        boolean is_point_valid = (pointx  != null && pointy  != null && pointd  != null);

        if(has_box_parameters || has_point_parameters)
        {
            throw new IllegalArgumentException("Bad Request: No valid parameters were provided");
        }

        if(has_box_parameters && !is_box_valid)
        {
            throw new IllegalArgumentException("Bad Request: Not a valid BBOX");
        }

        if(has_point_parameters && !is_point_valid)
        {
            throw new IllegalArgumentException("Bad Request: Not a valid POINT");
        }

        if(is_box_valid && !valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
        {
            throw new IllegalArgumentException("Bad Request: Not a valid BBOX");
        }

        if(is_point_valid)
        {
            if(pointx < -180 || pointx > 180)
            {
                throw new IllegalArgumentException("Bad Request: Missing/invalid point parameters");
            }
            if(pointy < -90 || pointy > 90)
            {
                throw new IllegalArgumentException("Bad Request: Missing/invalid point parameters");
            }
            if(pointd <= 0)
            {
                throw new IllegalArgumentException("Bad Request: Missing/invalid point parameters");
            }
        }


        Geometry bboxLocal  = null;
        Geometry pointLocal = null;

        if (is_box_valid) {
            bboxLocal = bboxToLocalPolygon(bboxtlx, bboxtly, bboxbrx, bboxbry);
        }
        if (is_point_valid) {
            pointLocal = pointToLocal(pointx, pointy);
        }

        List<AmenityData> filtered = new ArrayList<>();

        for (AmenityData amenity : idAmenityData.values())
        {
            Geometry geom = amenity.getGeometry();
            if (geom == null) continue;

            Geometry localGeom = toLocal(geom);
            if (localGeom == null) continue;

            boolean keep = true;

            if (is_box_valid)
            {
                keep = localGeom.intersects(bboxLocal);
            }
            else if (is_point_valid)
            {
                keep = (localGeom.distance(pointLocal) <= pointd);
            }

            if (keep)
            {
                filtered.add(amenity);
            }
        }

        int from = (skip == null || skip < 0) ? 0 : skip;
        int to   = (take == null || take <= 0) ? filtered.size() : Math.min(filtered.size(), from + take);

        if (from >= filtered.size())
        {
            return new AmenityData[0];
        }

        List<AmenityData> final_amenity_data_list = filtered.subList(from, to);

        return final_amenity_data_list.toArray(new AmenityData[0]);
    }

    public RoadData[] getRoads(Double bboxtlx, Double bboxtly,
                               Double bboxbrx, Double bboxbry,Integer take, Integer skip)
    {
        MapLogger.backendLogRoadsRequest();

        if(bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null)
        {
            if (!valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
            {
                throw new IllegalArgumentException("Bad Request: Missing/invalid BBOX parameters");
            }
        }

        return idRoadData.values().toArray(new RoadData[0]);
    }

    public AmenityData getAmenityById(Long id)
    {
        MapLogger.backendLogAmenityRequest((int)(Object)id);


        if(id < 0)
        {
            throw new IllegalArgumentException("Bad Request: ID can't be negative");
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
            throw new java.util.NoSuchElementException("Not Found: Amenity with ID " + id + " does not exist");
        }
        return ad;
    }

    public RoadData getRoadById(Long id)
    {
        MapLogger.backendLogRoadRequest((int)(Object)id);

        if(id < 0)
        {
            throw new IllegalArgumentException("Bad Request: ID can't be negative");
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
            throw new java.util.NoSuchElementException("Not Found: Road with ID " + id + " does not exist");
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

    private Geometry toLocal(Geometry geometry)
    {
        if (geometry == null)
        {
            return null;
        }


        try
        {
            return JTS.transform(geometry, TRANSFORM_TO_LOCAL);
        }
        catch (TransformException e)
        {
            throw new RuntimeException("Error transforming geometry", e);
        }
    }

    private Geometry bboxToLocalPolygon(double bboxtlx, double bboxtly,
                                        double bboxbrx, double bboxbry)
    {

        Coordinate[] coords = new Coordinate[]
        {
            new Coordinate(bboxtlx, bboxtly),
            new Coordinate(bboxbrx, bboxtly),
            new Coordinate(bboxbrx, bboxbry),
            new Coordinate(bboxtlx, bboxbry),
            new Coordinate(bboxtlx, bboxtly)
        };

        GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
        Polygon new_bbox = gf.createPolygon(coords);

        return toLocal(new_bbox);
    }

    private Geometry pointToLocal(double lon, double lat) {
        GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
        Point new_p = gf.createPoint(new Coordinate(lon, lat));
        return toLocal(new_p);
    }
}

