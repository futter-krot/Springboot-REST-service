package at.tugraz.oop2;

import lombok.Getter;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.*;

import org.geotools.geometry.jts.JTS;
import org.opengis.referencing.operation.TransformException;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Polygon;
import org.locationtech.jts.geom.PrecisionModel;


public class DOM_data_storage {
    @Getter
    private List<cls_node> nodes = new ArrayList<>();
    @Getter
    private List<Relation> relations = new ArrayList<>();
    @Getter
    private List<Way> ways = new ArrayList<>();



    private Map<Long, List<Long>> deletelastId = new HashMap<>();
    private final Map<Long, RoadData> idRoadData = new HashMap<>();
    private final Map<Long, AmenityData> idAmenityData = new HashMap<>();
    @Getter
    private final Map<Long, List<Review_>>   idReview = new HashMap<>();
    @Getter
    private final Map<Long, LanduseData> idLanduseData = new HashMap<>();
    private final Map<Long, Ranking> idRanking = new HashMap<>();

    private static final CoordinateReferenceSystem SOURCE_CRS;
    private static final CoordinateReferenceSystem TARGET_CRS;
    private static final MathTransform TRANSFORM_TO_LOCAL;

    private static final List<String> types = Arrays.asList(
            "bar",
            "biergarten",
            "cafe",
            "fast_food",
            "food_court",
            "ice_cream",
            "pub",
            "restaurant"
    );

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

        Map<String, String> tags = uniformElement.getTags();
//        if (tags.containsKey("landuse")
//                || tags.containsKey("water")
//                || "water".equals(tags.get("natural"))) {
//            idLanduseData.put(uniformElement.getId(), uniformElement);
//        }
    }


    public void  processNodes(List<cls_node> nodes)
    {
        for (cls_node node : nodes) {
            OsmElement OSMElement = new OsmElement(
                    node.getId(),
                    node.getTags().get("name"),
                    node.getGeometry(),
                    node.getTags(),
                    ELEMENT_TYPE.NODE,
                    null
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
                    ELEMENT_TYPE.WAY,
                    way.getNode_refs()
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
                    ELEMENT_TYPE.RELATION,
                    null
            );

            UniformElement uniformElement = new UniformElement(osmElement);

            checkIfContains(uniformElement);
        }
    }

    public List<AmenityData> getAmenities(String amenity_type, Double bboxtlx, Double bboxtly,
                                          Double bboxbrx, Double bboxbry, Double pointx, Double pointy,
                                          Double pointd)
    {
        MapLogger.backendLogAmenitiesRequest();

        boolean has_box_parameters   = (bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null);
        boolean has_point_parameters = (pointx   != null || pointy   != null || pointd   != null);
        boolean is_box_valid   = (bboxtlx != null && bboxtly != null && bboxbrx != null && bboxbry != null);
        boolean is_point_valid = (pointx  != null && pointy  != null && pointd  != null);

        if(!has_box_parameters && !has_point_parameters)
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

        if(has_box_parameters && !valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
        {
            throw new IllegalArgumentException("Bad Request: Not a valid BBOX");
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
            if (bboxLocal == null) {
                throw new IllegalArgumentException("Bad Request: Invalid bbox");
            }
        }
        if (is_point_valid) {
            pointLocal = pointToLocal(pointx, pointy);
            if (pointLocal == null) {
                throw new IllegalArgumentException("Bad Request: Point not found");
            }
        }

        boolean filterByType = (amenity_type != null && !amenity_type.isEmpty());

        List<AmenityData> filtered = new ArrayList<>();

        for (AmenityData amenity : idAmenityData.values()) {
            if (filterByType) {
                String typeTag = amenity.getTags().get("amenity");
                if (typeTag == null || !typeTag.equals(amenity_type)) {
                    continue;
                }
            }

            Geometry geom = amenity.getGeometry();
            if (geom == null) continue;

            Geometry localGeom = toLocal(geom);
            if (localGeom == null) continue;

            if (is_box_valid) {
                if (!localGeom.intersects(bboxLocal)) {
                    continue;
                }
            } else if (is_point_valid) {
                if (localGeom.distance(pointLocal) > pointd) {
                    continue;
                }
            }
            filtered.add(amenity);
        }

        return filtered;
    }

    public List<RoadData> getRoads(String roadType, Double bboxtlx, Double bboxtly,
                                   Double bboxbrx, Double bboxbry)
    {
        MapLogger.backendLogRoadsRequest();

        boolean has_bbox = (bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null);

        if (has_bbox && !valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
        {
            throw new IllegalArgumentException("Bad Request: Missing/invalid BBOX parameters");
        }

        Geometry local_bbox = null;
        try {
            if (has_bbox)
            {
                local_bbox = bboxToLocalPolygon(bboxtlx, bboxtly, bboxbrx, bboxbry);
                if (local_bbox == null) {
                    throw new IllegalArgumentException("Bad Request: Invalid bbox");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error creating BBOX: " + e.getMessage());
        }


        List<RoadData> filtered_roads = new ArrayList<>();

        for (RoadData road : idRoadData.values())
        {
            if (roadType != null && !roadType.isEmpty())
            {
                String rt = road.getTags().get("highway");
                if (rt == null || !rt.equals(roadType)) continue;
            }
            try {
                Geometry g = road.getGeometry();
                if (g == null) continue;
                Geometry localG = toLocal(g);
                if (localG == null) continue;

                if (has_bbox && !localG.intersects(local_bbox)) {
                    continue;
                }

                filtered_roads.add(road);
            } catch (Exception e) {
                continue;
            }
        }
        return filtered_roads;
    }

    public AmenityData getAmenityById(Long id)
    {
        MapLogger.backendLogAmenityRequest(id.intValue());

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
        MapLogger.backendLogRoadRequest(id.intValue());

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

    public boolean valid_bbox(Double bboxtlx, Double bboxtly, Double bboxbrx, Double bboxbry) {
        if (bboxbrx == null && bboxbry == null && bboxtlx == null && bboxtly == null) {
            return true;
        }

        if (bboxbrx == null || bboxbry == null || bboxtlx == null || bboxtly == null) {
            return false;
        }

        if (bboxtlx < -180 || bboxtlx > 180 || bboxbrx < -180 || bboxbrx > 180) {
            return false;
        }
        if (bboxtly < -90 || bboxtly > 90 || bboxbry < -90 || bboxbry > 90) {
            return false;
        }

        if (bboxtlx >= bboxbrx) {
            return false;
        }

        if (bboxtly <= bboxbry) {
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
        catch (Exception e)
        {
            return null;
        }
    }

    private Geometry bboxToLocalPolygon(double bboxtlx, double bboxtly,
                                        double bboxbrx, double bboxbry)
    {
        try {
            GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
            Coordinate[] coords = new Coordinate[]
                    {
                            new Coordinate(bboxtlx, bboxtly),
                            new Coordinate(bboxbrx, bboxtly),
                            new Coordinate(bboxbrx, bboxbry),
                            new Coordinate(bboxtlx, bboxbry),
                            new Coordinate(bboxtlx, bboxtly)
                    };
            Polygon new_bbox = gf.createPolygon(coords);
            return toLocal(new_bbox);
        } catch (Exception e) {
            return null;
        }
    }


    private Geometry pointToLocal(double x, double y) {
        try {
            if (TRANSFORM_TO_LOCAL == null) return null;
            GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
            Point p = gf.createPoint(new Coordinate(x, y));
            return JTS.transform(p, TRANSFORM_TO_LOCAL);
        } catch (Exception e) {
            return null;
        }
    }

    private void validateAmenityId(Long amenityID)
    {
        if (idRoadData.containsKey(amenityID)) {
            throw new IllegalArgumentException("Bad Request: Amenity with ID " + amenityID + " belongs to a Road");
        }

        AmenityData amenity = idAmenityData.get(amenityID);

        if (amenity == null) {
            throw new java.util.NoSuchElementException("Bad Request: Amenity with ID " + amenityID + " does not exist");
        }

        if (!types.contains(amenity.getTags().get("amenity")))  {
            throw new IllegalArgumentException("Bad Request: Amenity with ID " + amenityID + " has invalid type");
        }
    }

    private Review_ findReviewInternal(long amenityID, long reviewID) {
        List<Review_> reviews = idReview.get(amenityID);
        if (reviews == null) return null;
        for (Review_ r : reviews) {
            if (r.getReview_id() == reviewID) return r;
        }
        return null;
    }

    private List<Review_> getReviewsSafe(long amenityID) {
        return idReview.getOrDefault(amenityID, new ArrayList<>());
    }

    public Review_ createReview(long amenityID, String userName, String comment, int stars) {
        validateAmenityId(amenityID);

        List<Review_> reviews = idReview.computeIfAbsent(amenityID, k -> new ArrayList<>());

        long nextId = 1;
        for(Review_ r : reviews) {
            if (r.getReview_id() >= nextId) {
                nextId = r.getReview_id() + 1;
            }
        }
        long temp = nextId;
        if(deletelastId.containsKey(amenityID) && deletelastId != null )
        {
            List<Long> values = deletelastId.get(amenityID);
            if( values.stream().anyMatch(v -> v >= temp))
            {
                nextId = values.stream().max(Long::compare).get() + 1;
            }
        }

        LocalDate today = LocalDate.now();
        String formatted = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

        Review_ new_review = new Review_(amenityID, nextId, userName, comment, stars, formatted);
        reviews.add(new_review);
        return new_review;
    }

    public List<Review_> getReviews(long amenityID)
    {
        return getReviewsSafe(amenityID);
    }

    public Review_ getReview(long amenityID, long reviewID)
    {
        validateAmenityId(amenityID);
        Review_ r = findReviewInternal(amenityID, reviewID);
        if (r == null) {
            throw new java.util.NoSuchElementException("Bad Request: Review not found");
        }
        return r;
    }

    public void deleteReview(long amenityID, long reviewID) {
        List<Review_> reviews = getReviews(amenityID);
        long nextId = 0;
        for (Review_ r : reviews) {
            if (r.getReview_id() > nextId) {
                nextId = r.getReview_id();
            }
        }

        if (reviewID == nextId) {
            deletelastId.computeIfAbsent(amenityID, k -> new ArrayList<>()).add(nextId);
        }

        Iterator<Review_> it = reviews.iterator();
        while (it.hasNext()) {
            Review_ review = it.next();
            if (review.getReview_id() == reviewID) {
                it.remove();
                return;
            }
        }
    }

    public void deleteReviews(long amenityID)
    {
        List<Review_> reviews = getReviews(amenityID);

        long nextId = 0;
        for (Review_ r : reviews) {
            if (r.getReview_id() > nextId) {
                nextId = r.getReview_id();
            }
        }

        deletelastId.computeIfAbsent(amenityID, k -> new ArrayList<>()).add(nextId);
        if (idReview.containsKey(amenityID)) {
            idReview.get(amenityID).clear();
        }
    }

    public Review_ patchReview(long amenityID, long reviewID, String userName, String comment, Integer stars)
    {
        validateAmenityId(amenityID);
        Review_ review = findReviewInternal(amenityID, reviewID);
        if (review == null) throw new java.util.NoSuchElementException("Bad Request: Review not found");

        if (userName != null && !userName.isEmpty()) review.setUsername(userName);
        if (comment != null && !comment.isEmpty()) review.setComment(comment);
        if (stars != null && stars > 0) review.setStars(stars);

        return review;
    }

    public Review_ putReview(long amenityID, long reviewID, String userName, String comment, int stars)
    {
        validateAmenityId(amenityID);
        List<Review_> reviews = getReviewsSafe(amenityID);

        for (Review_ review : reviews) {
            if (review.getReview_id() == reviewID) {
                review.setUsername(userName);
                review.setComment(comment);
                review.setStars(stars);
                return review;
            }
        }

        long nextId = 1;
        for (Review_ r : reviews) {

            long check = r.getReview_id() + 1;
            if (r.getReview_id() > reviewID || (r.getReview_id() + 1) == reviewID) {

                throw new IllegalArgumentException("Bad Request: Cannot create Review ID " + reviewID +
                        " because larger ID " + r.getReview_id() + " exists.");
            }
            if (r.getReview_id() >= nextId) {
                nextId = r.getReview_id() + 1;
            }
        }


        long temp = nextId;
        if(deletelastId.containsKey(amenityID) && deletelastId != null)
        {
            List<Long> values = deletelastId.get(amenityID);
            if((values.stream().anyMatch(v -> v == reviewID) || values.stream().anyMatch(v -> v == reviewID-1)))
            {
                throw new IllegalArgumentException("Bad Request: Cannot create Review ID " + reviewID +
                        " because larger ID exists.");

            }
        }

        LocalDate today = LocalDate.now();
        String formatted = today.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Review_ new_review = new Review_(amenityID, reviewID, userName, comment, stars, formatted);

        idReview.computeIfAbsent(amenityID, k -> new ArrayList<>()).add(new_review);

        return new_review;
    }

    private Collection<AmenityData> getAllAmenities() {
        return idAmenityData.values();
    }

    private double getAverageStars(long amenityId) {
        List<Review_> reviews = idReview.get(amenityId);
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }

        double sum = 0;
        for (Review_ r : reviews) {
            sum += r.getStars();
        }
        return sum / reviews.size();
    }


    public List<RankingScore> getRanking(String type, String order, double px, double py)
    {
        if (!types.contains(type)) {
            throw new IllegalArgumentException("Bad Request: type not found");
        }

        if (px < -180 || px > 180 || py < -90 || py > 90)
        {
            throw new IllegalArgumentException("Bad Request: Missing/invalid point parameters");
        }

        Geometry userLoc = pointToLocal(px, py);
        if (userLoc == null) {
            throw new RuntimeException("Could not transform user location. Check CRS configuration.");
        }
        List<RankingScore> candidates = new ArrayList<>();
        Collection<AmenityData> allAmenities = getAllAmenities();
        for (AmenityData amenity : allAmenities) {
            String amType = amenity.getTags().get("amenity");
            if (amType == null || !amType.equals(type)) {
                continue;
            }
            double avgStars = getAverageStars(amenity.getId());
            if (avgStars == 0.0) continue;
            double distanceMeters = Double.MAX_VALUE;
            try {
                Geometry amGeomLoc = JTS.transform(amenity.getGeometry(), TRANSFORM_TO_LOCAL);
                if (amGeomLoc != null) {
                    distanceMeters = userLoc.distance(amGeomLoc);
                } else {
                    continue;
                }
            } catch (TransformException e) {
                continue;
            }

            double normStars = Math.max(0, Math.min(1, (avgStars - 1) / 4.0));
            double maxDist = 20000.0;
            double normDist = Math.max(0, 1 - (distanceMeters / maxDist));
            if(20000 <= distanceMeters)
            {
                normDist = 0;
            }
            double score = (normStars * 0.7) + (normDist * 0.3);
            candidates.add(new RankingScore(score, distanceMeters, amenity.getId(), avgStars,
                    getReviewsSafe(amenity.getId()).size()));
        }

        Comparator<RankingScore> comparator = Comparator.comparingDouble(RankingScore::getScore);
        if (!"asc".equalsIgnoreCase(order)) {
            comparator = comparator.reversed();
        }
        candidates.sort(comparator);
        return candidates;
    }

    public List<LanduseData> getLanduses(Double bboxtlx, Double bboxtly, Double bboxbrx, Double bboxbry) {
        boolean has_bbox = (bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null);

        if (has_bbox && !valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry)) {
            throw new IllegalArgumentException("Bad Request: Missing/invalid BBOX parameters");
        }

        List<LanduseData> usage = new ArrayList<>();
        LanduseData landusage = null;
        Polygon new_bbox = null;
        try {
            GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
            Coordinate[] coords = new Coordinate[]
                    {
                            new Coordinate(bboxtlx, bboxtly),
                            new Coordinate(bboxbrx, bboxtly),
                            new Coordinate(bboxbrx, bboxbry),
                            new Coordinate(bboxtlx, bboxbry),
                            new Coordinate(bboxtlx, bboxtly)
                    };
            new_bbox = gf.createPolygon(coords);
        }
        catch (Exception e) {
            throw new RuntimeException("Error creating BBOX: " + e.getMessage());
        }

        double totalArea = 0;
        Geometry bbox = null;
        try {
            bbox = JTS.transform(new_bbox, TRANSFORM_TO_LOCAL);
            totalArea = bbox.getArea();
        }
        catch (TransformException e) {
            throw new RuntimeException("Error creating BBOX: " + e.getMessage());
        }


        double area ;
        for (Relation relation : relations) {
            if (relation.getTags().containsKey("landuse")) {
                Geometry intersection = null;
                try {
                    Geometry polygon = JTS.transform(relation.getGeometry(), TRANSFORM_TO_LOCAL);
                    if (!polygon.isValid()) polygon = polygon.buffer(0);
                    intersection = bbox.intersection(polygon);
                    area = intersection.getArea();
                } catch (TransformException e) {
                    throw new RuntimeException(e);
                }
                if (new_bbox.intersects(relation.getGeometry()) && area > 0 && area != totalArea) {
                    String type = relation.getTags().get("landuse");
                    double share = area / totalArea;
                    LanduseData landuse = new LanduseData(type, area, share, totalArea);
                    usage.add(landuse);
                }
            }
        }

        for (Way way : ways) {
            if (way.getTags().containsKey("landuse")) {
                if (new_bbox.intersects(way.getJTS())) {
                    Geometry intersection = null;
                    try {
                        Geometry polygon = JTS.transform(way.getJTS(), TRANSFORM_TO_LOCAL);
                        if (!polygon.isValid()) polygon = polygon.buffer(0);
                        intersection = bbox.intersection(polygon);
                        area = intersection.getArea();

                    } catch (TransformException e) {
                        throw new RuntimeException(e);
                    }

                    if (new_bbox.intersects(way.getJTS()) && area > 0 && area != totalArea) {
                        String type = way.getTags().get("landuse");
                        double share = area / totalArea;
                        LanduseData landuse = null;
                        Integer found = 0;
                        for (LanduseData existing : usage) {
                            if (existing != null && existing.getType().equals(type)) {
                                double new_area = existing.getArea()+area;
                                double new_share = new_area / totalArea;
                                existing.setArea(new_area);
                                existing.setShare(new_share);
                                existing.setType(type);
                                 //landuse = new LanduseData(type, existing.getArea()+area, new_share, totalArea);
                                found = 1;
                                break;
                                }
                            }
                        if(found == 0) {
                            landuse = new LanduseData(type, area, share, totalArea);
                            usage.add(landuse);
                        }
                    }
                }
            }
        }

        Comparator<LanduseData> comparator = Comparator.comparingDouble(LanduseData::getShare);
        usage.sort(comparator);
        return usage;
    }


}

