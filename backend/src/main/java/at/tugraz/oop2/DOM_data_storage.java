package at.tugraz.oop2;

import lombok.Getter;



import org.geotools.graph.build.basic.BasicGraphBuilder;
import org.geotools.graph.path.DijkstraShortestPathFinder;
import org.geotools.graph.path.Path;
import org.geotools.graph.structure.Edge;
import org.geotools.graph.structure.Graph;
import org.geotools.graph.structure.Node;
import org.geotools.graph.traverse.standard.DijkstraIterator;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.*;

import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.*;
import java.util.List;

import org.geotools.geometry.jts.JTS;
import org.opengis.referencing.operation.TransformException;

import javax.imageio.ImageIO;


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
    private static  Graph graph;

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

    public RoadData getRoadById(Long id, Integer print)
    {
        if(print == 0) MapLogger.backendLogRoadRequest(id.intValue());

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

    private BoundingBox tileToBbox(int z, double x, double y) {
        double n = Math.pow(2, z);
        return BoundingBox.newBuilder()
                .setTlX(x / n * 360.0 - 180.0)
                .setTlY(Math.atan(Math.sinh(Math.PI * (1 - 2*y/n))) * 180/Math.PI)
                .setBrX((x + 1) / n * 360.0 - 180.0)
                .setBrY(Math.atan(Math.sinh(Math.PI * (1 - 2*(y+1)/n))) * 180/Math.PI)
                .build();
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

    public byte[] getHeatmap(int z, double x, double y, int grid, String filter, int maxScale) {
        if (z < 0 || z > 19) {
            throw new IllegalArgumentException("Bad Request: invalid z bounds");
        }

        if (x < 0 || y < 0 || x >= Math.pow(2, z) ||  y >= Math.pow(2, z)) {
            throw new IllegalArgumentException("Bad Request: invalid x or y bounds");
        }

        if (grid <= 0 || maxScale <= 0) {
            throw new IllegalArgumentException("Bad Request: invalid grid");
        }
        BoundingBox bbox = tileToBbox(z, x, y);
//        System.out.println(bbox.toString());
        Geometry pol = bboxToLocalPolygon(bbox.getTlX(), bbox.getTlY(), bbox.getBrX(), bbox.getBrY());
        Envelope env = pol != null ? pol.getEnvelopeInternal() : null;
        if (env == null) {
            throw  new IllegalArgumentException("Bad Request: invalid pol envelope");
        }

        double nx = env.getMinY();
        double ny = env.getMinX();
        double mx = env.getMaxY();
        double my = env.getMaxX();

//        double exactTileWidth = (mx - nx) / grid;
//        double exactTileHeight = (my - ny) / grid;

        List<Tile> tiles = new ArrayList<>();
        for (int i = 0; i < grid; i++) {
            for (int j = 0; j < grid; j++) {
                double tlx = nx + (mx - nx) * ((double) j / grid);
                double brx = nx + (mx - nx) * ((double) (j + 1) / grid);

                double tly = my - (my - ny) * ((double) i / grid);
                double bry = my - (my - ny) * ((double) (i + 1) / grid);
                tiles.add(new Tile(i, j, BoundingBox.newBuilder()
                        .setTlX(tlx)
                        .setBrX(brx)
                        .setTlY(tly)
                        .setBrY(bry)
                        .build()));
            }
        }

//        Tile first = tiles.get(0);
//        Tile last = tiles.get(tiles.size() - 1);
//        System.out.println("First Tile: " + first.bounds.getTlX() + ", " + first.bounds.getTlY());
//        System.out.println("Last Tile: " + last.bounds.getTlX() + ", " + last.bounds.getTlY());

        List<AmenityData> amenity_data = getAmenities(filter, bbox.getTlX(), bbox.getTlY(), bbox.getBrX(),
                bbox.getBrY(), null, null, null);

        List<Geometry> metricAmenities = new ArrayList<>();
        try {
            CoordinateReferenceSystem srcCRS = CRS.decode("EPSG:4326", true);
            CoordinateReferenceSystem dstCRS = CRS.decode("EPSG:31256", true);
            MathTransform transform = CRS.findMathTransform(srcCRS, dstCRS, true);

            for (AmenityData am : amenity_data) {
                Geometry g = am.getGeometry();
                if (g != null) {
                    try {
                        Geometry metricGeometry = JTS.transform(g, transform);
                        if (!metricGeometry.isValid()) {
                            metricGeometry = metricGeometry.buffer(0);
                        }
                        metricAmenities.add(metricGeometry);
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("CRS Init failed", e);
        }

//        System.out.println("amenity data size: " + amenity_data.size());

        HeatmapService service = new HeatmapService(
                Runtime.getRuntime().availableProcessors()
        );

        BufferedImage image = new BufferedImage(512, 512, BufferedImage.TYPE_INT_RGB);

        try {
            List<PaintedTile> paintedTiles = service.generate(tiles, metricAmenities, maxScale);

            double pixelXInc = 512.0 / grid;
            double pixelYInc = 512.0 / grid;

            for (PaintedTile ptile: paintedTiles) {
                Color c = ptile.color;
                Tile tile = ptile.tile;

                int x0 = (int) (tile.col * pixelXInc);
                int y0 = (int) (tile.row * pixelYInc);
                int x1 = (int) ((tile.col + 1) * pixelXInc);
                int y1 = (int) ((tile.row + 1) * pixelYInc);

                int rgb = c.getRGB();
                for (int i = x0; i < x1; i++) {
                    for (int j =  y0; j < y1; j++) {
                        image.setRGB(i, j, rgb);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        service.shutdown();

        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public List<LanduseData> getLanduseGeom(String landuseType,
                                            Double bboxtlx, Double bboxtly,
                                            Double bboxbrx, Double bboxbry)
    {
        boolean has_bbox = (bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null);

        if (has_bbox && !valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
        {
            throw new IllegalArgumentException("Bad Request: Missing/invalid BBOX parameters");
        }

        Geometry local_bbox = null;
        if (has_bbox) {
            local_bbox = bboxToLocalPolygon(bboxtlx, bboxtly, bboxbrx, bboxbry);
            if (local_bbox == null) {
                throw new IllegalArgumentException("Bad Request: Invalid bbox");
            }
        }

        boolean filterByType = (landuseType != null && !landuseType.isBlank());

        List<LanduseData> result = new ArrayList<>();


        for (Relation relation : relations) {
            if (relation == null)
            {
                continue;
            };

            Map<String, String> tags = relation.getTags();
            String type = extractLanduseType(tags);
            if (type == null)
            {
                continue;
            };

            if (filterByType && !type.equals(landuseType))
            {
                continue;
            };

            Geometry geom = relation.getGeometry();
            if (geom == null || geom.isEmpty())
            {
                continue;
            };

            Geometry localGeom = toLocal(geom);
            if (localGeom == null)
            {
                continue;
            };

            if (has_bbox && !localGeom.intersects(local_bbox))
            {
                continue;
            };
            result.add(new LanduseData(relation.getId(), type, null, null, null, geom, tags));
        }

        for (Way way : ways)
        {
            if (way == null)
            {
                continue;
            };

            Map<String, String> tags = way.getTags();
            String type = extractLanduseType(tags);
            if (type == null)
            {
                continue;
            };

            if (filterByType && !type.equals(landuseType))
            {
                continue;
            };

            Geometry geom = way.getJTS();
            if (geom == null || geom.isEmpty())
            {
                continue;
            };

            Geometry localGeom = toLocal(geom);
            if (localGeom == null)
            {
                continue;
            };

            if (has_bbox && !localGeom.intersects(local_bbox))
            {
                continue;
            }

            result.add(new LanduseData(way.getId(), type, null, null, null, geom, tags));
        }

        result.sort(Comparator.comparingLong(LanduseData::getId));
        return result;
    }


    public List<LanduseData> getLanduses(Double bboxtlx, Double bboxtly, Double bboxbrx, Double bboxbry) {
        boolean has_bbox = (bboxtlx != null || bboxtly != null || bboxbrx != null || bboxbry != null);
        if (has_bbox && !valid_bbox(bboxtlx, bboxtly, bboxbrx, bboxbry))
        {
            throw new IllegalArgumentException("Bad Request: Missing/invalid BBOX parameters");
        }

        List<LanduseData> usage = new ArrayList<>();
        Polygon new_bbox = null;
        GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);
        try {
            Coordinate[] coords = new Coordinate[]
                    {
                            new Coordinate(bboxtlx, bboxtly),
                            new Coordinate(bboxtlx, bboxbry),
                            new Coordinate(bboxbrx, bboxbry),
                            new Coordinate(bboxbrx, bboxtly),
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
                Geometry polygon = null;
                try {
                     polygon = JTS.transform(relation.getGeometry(), TRANSFORM_TO_LOCAL);
                }
                catch (TransformException e) {
                    throw new RuntimeException("Error creating Polygon" + e.getMessage());
                }
                Geometry temp =null;
                    Geometry polygon_intersect = polygon;
                    if (!polygon.isValid()) {
                        temp = polygon.buffer(0);
                        polygon_intersect = temp;
                    }
                    try {
                        intersection = bbox.intersection(polygon);
                    } catch (Exception e) {
                        intersection = bbox.intersection(polygon_intersect);
                    }

                      area = intersection.getArea();

                if (new_bbox.intersects(relation.getGeometry()) && area > 0 && area != totalArea) {
                    String type = relation.getTags().get("landuse");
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
                            found = 1;
                            break;
                        }
                    }
                    if(found == 0) {
                        landuse = new LanduseData(type, area, share, totalArea, null);
                        usage.add(landuse);
                    }
                }
            }
        }
        for (Way way : ways) {
            if (way.getTags().containsKey("landuse")) {
                if (new_bbox.intersects(way.getJTS())) {
                    Geometry intersection = null;
                    Geometry polygon = null;
                    try {
                         polygon = JTS.transform(way.getJTS(), TRANSFORM_TO_LOCAL);

                    } catch (TransformException e) {
                        throw new RuntimeException(e);
                    }
                    intersection = bbox.intersection(polygon);
                    area = intersection.getArea();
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
                                found = 1;
                                break;
                            }
                        }
                        if(found == 0) {
                            landuse = new LanduseData(type, area, share, totalArea, null);
                            usage.add(landuse);
                        }
                    }
                }
            }
        }
        if(!usage.isEmpty()) {
            Comparator<LanduseData> comparator = Comparator.comparingDouble(LanduseData::getShare);
            usage.sort(comparator);}
        else {
            usage.add( new LanduseData(null, null, null, totalArea, null));}
        return usage;
    }

    public  List<Coordinate> getCoordsBetween(Way way, long start, long next)
    {
        Coordinate[] wayCoords = way.getJTS().getCoordinates();
        long[] wayNodeIds = way.getNode_refs();
        List<Coordinate> segment = new ArrayList<>();
        int id1 = -1;
        int id2 = -1;
        for (int i = 0; i < wayNodeIds.length; i++) {
            if (wayNodeIds[i] == start) id1 = i;
            if (wayNodeIds[i] == next) id2 = i;
        }

        if (id1 > id2) {
            for (int i = id1; i >= id2;i--){
                segment.add(wayCoords[i]);}
        } else {
            for (int i= id1; i <= id2; i++) {
                segment.add(wayCoords[i]);
            }
        }

        return segment;
    }
    public Graph makeGraph()
    {

        BasicGraphBuilder builder = new BasicGraphBuilder();
        Map<Long, Node> nodeMap = new HashMap<>();

        Map<Long, Coordinate> nodeCoordinates = new HashMap<>();
        for (cls_node node : nodes) {
            long id = node.getId();
            Coordinate c = node.getGeometry().getCoordinate();
            nodeCoordinates.put(id, c);
        }

        for (Way way : ways) {
            if (!way.getTags().containsKey("highway")) continue;
            long[] ids = way.getNode_refs();
            long start = ids[0];
            long next = ids[ids.length - 1];
            if(ids.length < 2) continue;
            Node start_node = nodeMap.get(start);
            if (start_node == null) {
                start_node = builder.buildNode();

                DataNode data1 = new DataNode(start, way.getId());
                start_node.setObject(data1);

                builder.addNode(start_node);
                nodeMap.put(start, start_node);
            }

            Node next_node = nodeMap.get(next);
            if (next_node == null) {
                next_node = builder.buildNode();

                DataNode data2 = new DataNode(next, way.getId());
                next_node.setObject(data2);
                builder.addNode(next_node);
                nodeMap.put(next, next_node);
            }
            double weight;

            try {
                Coordinate cor1 = nodeCoordinates.get(start);
                Coordinate cor2 = nodeCoordinates.get(next);
                if (cor1 == null || cor2 == null) continue;
                GeometryFactory gf = new GeometryFactory();
                List<Coordinate> segmentCoords = getCoordsBetween(way,start, next);
                if ( segmentCoords.size() < 2) continue;

                LineString segment = gf.createLineString(segmentCoords.toArray(new Coordinate[0]));
                Geometry local = JTS.transform(segment, TRANSFORM_TO_LOCAL);
                weight = local.getLength();

            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }

            double speed = 30.0;
            if (way.getTags().containsKey("maxspeed")) {
                String speed_tag = way.getTags().get("maxspeed");
                try {
                        if(speed_tag.equals("30;50")) {
                            speed = 50.0;}
                        else {
                            speed = Double.parseDouble(speed_tag);
                        }

                } catch (NumberFormatException e) {
                    speed = 30.0;
                }
            }
            Edge edge = builder.buildEdge(start_node, next_node);
            DataEdge edge_data = new DataEdge(weight, speed, way.getId());
            edge.setObject(edge_data);
            builder.addEdge(edge);
        }
        return graph = builder.getGraph();
    }


    public Node findNodebyId(Graph graph,Long id)
    {
        Node found = null;
        for (Node node : graph.getNodes()) {
            Object data = node.getObject();
            if (data instanceof DataNode ) {
                DataNode data_node = (DataNode) data;
                if(data_node.getId().longValue() == id) {
                    found = node;
                }
            }
        }
        return found;
    }

    public double calculateTime(Edge e)
    {
        Object data = e.getObject();
        DataEdge data_edge = (DataEdge) data;
        double meters =  data_edge.getWeigth();
        double speed = data_edge.getMaxspeed();
        double time =  1000.0* speed;
        double v = time/3600.0;
        double time_result = (meters/v)/60.0;
        return time_result;
    }

    private String extractLanduseType(Map<String, String> tags)
    {
        if (tags == null)
        {
            return null;
        }

        String lu = tags.get("landuse");

        if (lu != null && !lu.isBlank())
        {
            return lu;
        };

        String natural = tags.get("natural");
        if ("water".equals(natural))
        {
            return "water";
        };

        if (tags.containsKey("water"))
        {
            return "water";
        };

        return null;
    }



    public Routes getRoutes(Long from, Long to, String weighting) {

        Graph graph_test = graph;
        if (graph_test == null) {
            graph_test = makeGraph();
            graph = graph_test;
        }

        if (from == null || to == null) {
            throw new IllegalArgumentException("Bad Request: Missing/invalid parameters");
        }

        int valid_start = 0, valid_end = 0;
        int check_childId_s = 0,check_childId_e =0;

        for (Way way : ways) {
            if(valid_start == 1 && valid_end == 1 && check_childId_s == 1 && check_childId_e ==1) break;
            long[] ids = way.getNode_refs();
            if(way.getId().longValue() == from ||  way.getId().longValue()== to) {
                valid_start = 0;
                check_childId_s = 1;
                check_childId_e=1;
                break;}
            if(!way.getTags().containsKey("highway"))
            {
                for(int i = 0; i<ids.length; i++) {
                    if(from == ids[i])check_childId_s = 1;
                    if(to == ids[i]) check_childId_e = 1;
                }
            }
            if (way.getTags().containsKey("highway")) {
                long start_id = ids[0], end_id = ids[ids.length - 1];
                if (from == start_id || from == end_id) {
                    check_childId_s = 1;
                    valid_start = 1;
                }
                if (to == start_id || to == end_id) {
                    valid_end = 1;
                    check_childId_e = 1;
                }
                for (int i = 0; i < ids.length; i++) {
                    if (from == ids[i]) check_childId_s = 1;
                    if (to == ids[i]) check_childId_e = 1;
                }
                if (from == start_id || from == end_id || to == start_id || to == end_id) {
                    RoadData roadData = getRoadById(way.getId(), 1);
                    if (roadData.getTags().get("highway").equals("crossing") ||
                            roadData.getTags().get("highway").equals("traffic_signals")
                            || roadData.getTags().get("highway").equals("bus_stop")) {
                        throw new IllegalArgumentException("Bad Request: invalid Nodes!");
                    }
                }
            }
        }

        if(check_childId_e == 0 || check_childId_s == 0) throw new java.util.NoSuchElementException("Not Found: ID does not exist");
        if(valid_end== 0 || valid_start == 0) throw new IllegalArgumentException("Bad Request: invalid Nodes!");

        Node start = findNodebyId(graph,from);
        Node end = findNodebyId(graph,to);

        DijkstraIterator.EdgeWeighter weighter = new DijkstraIterator.EdgeWeighter() {
            public double getWeight(Edge e) {
                Object data = e.getObject();
                DataEdge nd = (DataEdge) data;
                double meters =  nd.getWeigth();
                double speed = nd.getMaxspeed();
                if (weighting.equals("time")) {
                    double time =  1000.0* speed;
                    double v = time/3600.0;
                    double time_result = (meters/v)/60.0;
                    return time_result;
                }
                return meters;
            }
        };

        DijkstraShortestPathFinder pf = new DijkstraShortestPathFinder(graph, start, weighter);
        pf.calculate();
        Path path_to = pf.getPath(end);
        if(path_to == null) throw new IllegalArgumentException("Bad Request: No Route found");
        List<Node> path = pf.getPath(end);

        double totalDist = pf.getCost(end);

        Map<Long, Double> edges_dest= new HashMap<>();
        double length = 0;
        double time = 0;
        Set<Long> edges_doubles = new HashSet<>();
        List<RoadData> id_roads = new ArrayList<>();

        for (int i = 0; i < path.size() - 1; i++) {
            Node from_temp = path.get(i);
            Node to_temp = path.get(i + 1);
            for(Edge e: from_temp.getEdges())
            {
                Object data = e.getObject();
                if(e.getOtherNode(from_temp) == to_temp)
                {
                    DataEdge edge_data = (DataEdge) data;
                    if(weighting.equals("time"))length += edge_data.getWeigth();
                    if(!weighting.equals("time"))time +=calculateTime(e);
                    if(!edges_dest.containsKey(edge_data.getId()))
                        edges_dest.put(edge_data.getId(), totalDist);
                    RoadData road = getRoadById(edge_data.getId(),1);
                    if(!edges_doubles.contains(road.getId()))
                    {
                        id_roads.add(road);
                        edges_doubles.add(road.getId());
                    }
                }
            }
        }


        if(weighting.equals("time")) {
            time = totalDist;
        }
        else {
            length = totalDist;
        }
        return new Routes(length,time, id_roads);
    }

}




