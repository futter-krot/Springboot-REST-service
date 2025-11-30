package at.tugraz.oop2;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.*;
//
/// /DOM Parser
//import java.io.File;
//import java.io.IOException;
//import org.w3c.dom.Document;
//import org.w3c.dom.Element;
//import org.w3c.dom.Node;
//import org.w3c.dom.NodeList;
//
@RestController

public class EventController {
    //
//    // GRPC CONNECTION, UNCOMMENT THIS ONCE YOU START IMPLEMENTING
//
    public EventController(MapServiceGrpc.MapServiceBlockingStub grpcClient) {

        this.grpcClient = grpcClient;
    }

    //private const DOM_parser dom_parser;
//
//    /*public void EventController(){
//        dom_parser.loadData();
//    }*/
//
    private final MapServiceGrpc.MapServiceBlockingStub grpcClient;

    public void validationRules(Amenity amenity) {
        Map<String, String> tags = amenity.getTags();
        if (tags.containsKey("type")) {
            List<String> sustenance = new ArrayList<>();
            sustenance.add("bar");
            sustenance.add("cafe");
            sustenance.add("fast_food");
            sustenance.add("food_court");
            sustenance.add("ice_cream");
            sustenance.add("pub");
            if (!sustenance.contains(tags.get("type"))) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sustenance invalid");
            }
        }

    }

    @GetMapping("/amenities/{id}")
    public ResponseEntity<AmenityClass> getAmenity(@PathVariable long id) {
        AmenityClass amenity = null;
        Road grpc_test = null;
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        Amenity grpc_amenity = grpcClient.getAmenity(request);
        try {
            GeoJsonReader geom_reader = new GeoJsonReader();
            Geometry grpc_geom = geom_reader.read(grpc_amenity.getGeojson());
            GeoJsonWriter geom_writer = new GeoJsonWriter();
            String geoJson = geom_writer.write(grpc_geom);
            ObjectMapper mapper = new ObjectMapper();
            TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {
            };
            Map<String, Object> geom_map = mapper.readValue(geoJson, ref_geom);
            Map<String, Object> converted_geom_json = new HashMap<>();
            converted_geom_json.put("geom", geom_map);

            amenity = new AmenityClass(grpc_amenity.getName(),
                    grpc_amenity.getId(),
                    converted_geom_json,
                    grpc_amenity.getTagsMap(),
                    grpc_amenity.getType());
        } catch (Exception e) {

            try {
                RoadRequest request_test = RoadRequest.newBuilder().setId(id).build();
                grpc_test = grpcClient.getRoad(request_test);
            } catch (Exception e2) {
                if (grpc_test == null) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "not found");
                }
            }
            if (grpc_test != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "is not a amenity!");
            }
        }
        return ResponseEntity.ok(amenity);
    }

    @GetMapping("/roads/{id}")
    public ResponseEntity<RoadClass> getRoad(@PathVariable long id) {
        RoadClass road = null;
        Amenity grpc_test = null;
        try {
            RoadRequest request = RoadRequest.newBuilder().setId(id).build();
            Road grpc_road = grpcClient.getRoad(request);
            GeoJsonReader geom_reader = new GeoJsonReader();
            Geometry grpc_geom = geom_reader.read(grpc_road.getGeojson());
            GeoJsonWriter geom_writer = new GeoJsonWriter();
            String geoJson = geom_writer.write(grpc_geom);

            ObjectMapper mapper = new ObjectMapper();
            TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {
            };
            Map<String, Object> geom_map = mapper.readValue(geoJson, ref_geom);
            Map<String, Object> converted_geom_json = new HashMap<>();
            converted_geom_json.put("geom", geom_map);

            road = new RoadClass(grpc_road.getName(),
                    grpc_road.getId(),
                    converted_geom_json,
                    grpc_road.getTagsMap(),
                    grpc_road.getType());
        } catch (Exception e) {
            try {
                AmenityRequest request_test = AmenityRequest.newBuilder().setId(id).build();
                grpc_test = grpcClient.getAmenity(request_test);
            } catch (Exception e2) {
                if (grpc_test == null) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, "not found");
                }
            }
            if (grpc_test != null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "is not a road!");
            }
        }
        return ResponseEntity.ok(road);
    }

    public void checkPoints(Double tlx, Double tly, Double brx, Double bry) {

        if (tly < bry && tlx > brx) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid bounding box");
        }
        if (tlx < -180 || tlx > 180 || tly < -90 || tly > 90 || brx < -180 || brx > 180
                || bry < 0 || bry > 90) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid bounding box");

        }

    }
/*
    @RequestMapping("/amenities")
    @GetMapping
    public ResponseEntity<Response> getAmenities(@RequestParam(name = "amenity", required = false) String type,
                                                 @RequestParam(name = "bbox.tl.x", required = false) Double tlx,
                                                 @RequestParam(name = "bbox.tl.y", required = false) Double tly,
                                                 @RequestParam(name = "bbox.br.x", required = false) Double brx,
                                                 @RequestParam(name = "bbox.br.y", required = false) Double bry,
                                                 @RequestParam(name = "point.x", required = false) Double px,
                                                 @RequestParam(name = "point.y", required = false) Double py,
                                                 @RequestParam(name = "point.d", required = false) Double pd,
                                                 @RequestParam(name = "take", required = false, defaultValue = "50") Integer take,
                                                 @RequestParam(name = "skip", required = false, defaultValue = "0") Integer skip) {

        BoundingBox boundingBox = null;
        RadiusPoint radiusPoint = null;
        GetAmenitiesRequest request;
        List<AmenityClass> amenities = new ArrayList<>();
        String amenity_type = "restaurant";

        if ((tlx != null && tly != null && brx != null && bry != null && px == null && py == null && pd == null)) {
            checkPoints(px, py, brx, bry);
            boundingBox = BoundingBox.newBuilder().setTlX(tlx).setTlY(tly).setBrX(brx).setBrY(bry).build();
            request = GetAmenitiesRequest.newBuilder().setAmenityType(type).setTake(take).setSkip(skip).setBbox(boundingBox).build();

        } else if (tlx == null && tly == null && brx == null && bry == null && px != null && py != null && pd != null) {

            radiusPoint = RadiusPoint.newBuilder().setPointX(px).setPointY(py).setPointD(pd).build();
            request = GetAmenitiesRequest.newBuilder().setAmenityType(amenity_type).setTake(3).setSkip(0).setPoint(radiusPoint).build();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid endpoints");
        }

        try {
            GetAmenitiesResponse grpc_amenities = grpcClient.getAmenities(request);
            for (Amenity a : grpc_amenities.getAmenitiesList()) {
                if (a != null) {
                    GeoJsonReader geom_reader = new GeoJsonReader();
                    Geometry grpc_geom = geom_reader.read(a.getGeojson());
                    GeoJsonWriter geom_writer = new GeoJsonWriter();
                    String geoJson = geom_writer.write(grpc_geom);

                    ObjectMapper mapper = new ObjectMapper();
                    TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {
                    };
                    Map<String, Object> geom_map = mapper.readValue(geoJson, ref_geom);
                    Map<String, Object> converted_geom_json = new HashMap<>();
                    converted_geom_json.put("geom", geom_map);
                    validationRules(a);

                    AmenityClass amenity = new AmenityClass(a.getName(),
                            a.getId(),
                            converted_geom_json,
                            a.getTagsMap(),
                            a.getType());
                    amenities.add(amenity);
                } else {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid !");
                }
            }
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid endpoints");
        }
        Map<String, Integer> paging = Map.of(
                "take", take,
                "total", amenities.size(),
                "skip", skip
        );
        Response response = new Response(amenities, paging);
        return ResponseEntity.ok(response);

    }

    public void checkAmenityValid(long id) {
        Road grpc_test = null;
        try {
            RoadRequest request_test = RoadRequest.newBuilder().setId(id).build();
            grpc_test = grpcClient.getRoad(request_test);
        } catch (Exception e2) {
            if (grpc_test == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "not found");
            }
        }
        if (grpc_test != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "is not an amenity!");
        }

    }

    @PostMapping("/amenities/{id}/reviews")
    public ResponseEntity<LoadReview> createReview(@PathVariable long id, @RequestBody LoadReview review) {
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request);
            validationRules(grpc_amenity);

        } catch (Exception e) {
            checkAmenityValid(id);
        }
        CreateReviewRequest request_rev = CreateReviewRequest.newBuilder().
                setAmenityId(id).
                setUserName(review.getUserName()).
                setComment(review.getComment()).
                setStars(review.getStars()).
                build();

        grpcClient.createReview(request_rev);
        return ResponseEntity.status(201).body(review);
    }

    @GetMapping("/amenities/{id}/reviews/{reviewId}")
    public ResponseEntity<LoadReview> getReview(@PathVariable long id, @PathVariable long reviewId) {
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request);
            validationRules(grpc_amenity);

        } catch (Exception e) {
            checkAmenityValid(id);
        }
        ReviewRequest request_rev = ReviewRequest.newBuilder().
                setAmenityId(id).
                setReviewId(reviewId).
                build();
        Review review  = grpcClient.getReview(request_rev);
        LocalDate date = LocalDate.parse(review.getDate());
        LoadReview loadreview = new LoadReview(review.getReviewId(),
                review.getUserName(),
                review.getComment(),
                review.getStars(),
                date);
        return ResponseEntity.status(200).body(loadreview);
    }


    @GetMapping ("/amenities/{id}/reviews")
    public ResponseEntity<List<LoadReview>> getReviews(@PathVariable long id)
    {
        List<LoadReview> reviews = new ArrayList<>();
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        GetReviewsResponse grpc_reviews = null;
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request);
            validationRules(grpc_amenity);

        } catch (Exception e) {
            checkAmenityValid(id);
        }
        try {
            ReviewsRequest request_rev = ReviewsRequest.newBuilder().setAmenityId(id).build();
            grpc_reviews = grpcClient.getReviews(request_rev);
        }catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no reviews");
        }

        List<Review> reviews_list = grpc_reviews.getReviewsList();
        for (Review rev : reviews_list) {
            if (rev != null)
            {
                LocalDate date = LocalDate.parse(rev.getDate());
                LoadReview review = new LoadReview(rev.getReviewId(),
                        rev.getUserName(),
                        rev.getComment(),
                        rev.getStars(),
                        date);
                reviews.add(review);
            }
            else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid !");
            }
        }
        return ResponseEntity.status(200).body(reviews);
    }

@PatchMapping ("/amenities/{id}/reviews/{reviewId}")
public ResponseEntity<LoadReview> patchReview(@PathVariable long id,  @PathVariable long reviewId, @RequestBody LoadReview review ) {
    AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
    GetReviewsResponse grpc_reviews = null;
    try {
        Amenity grpc_amenity = grpcClient.getAmenity(request);
        validationRules(grpc_amenity);

    } catch (Exception e) {
        checkAmenityValid(id);
    }
    try {
        ReviewsRequest request_rev = ReviewsRequest.newBuilder().setAmenityId(id).build();
        grpc_reviews = grpcClient.getReviews(request_rev);
    }catch (Exception e) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no reviews");
    }
    UpdateReviewRequest request_rev = UpdateReviewRequest.newBuilder().
            setAmenityId(id).
            setReviewId(reviewId).
            build();
    Review review_grpc = grpcClient.patchReview(request_rev);
    String userName = review_grpc.getUserName();
    String reviewComment = review_grpc.getComment();
    Integer stars =  review_grpc.getStars();
    if (review.getUserName() != null) {
        userName = review.getUserName();
    }
    if (review.getComment() != null) {
        reviewComment = review.getComment();
    }
    if (review.getStars() != 0) {
        stars = review.getStars();
    }
    request_rev = UpdateReviewRequest.newBuilder().
            setAmenityId(id).
            setReviewId(reviewId).
            setUserName(userName).
            setComment(reviewComment).
            setStars(stars).
            build();
    review_grpc = grpcClient.patchReview(request_rev);
    LocalDate date = LocalDate.parse(review_grpc.getDate());
    LoadReview loadreview = new LoadReview(review_grpc.getReviewId(),
            review_grpc.getUserName(),
            review_grpc.getComment(),
            review_grpc.getStars(),
            date);
    return ResponseEntity.status(200).body(review);
    }*/
}


//
//    /**
//     * check if the coordinates are valid
//     *
//     */
//
//
//
//    /**
//     * checks if the coordinates of the object are in the bounding box
//     */
//    public <T> void checkIfCoordInBox(Double tlx, Double tly, Double brx, Double bry, List<T> entries)
//    {
//        if(tlx != null && tly != null && brx != null && bry != null && entries != null ) {
//            checkPoints(tlx, tly, brx, bry);
//
//
//            for (int i = 0; i < entries.size(); i++) {
//                T entry = entries.get(i);
//                if (entry instanceof Amenity amenity) {
//                    for(int j = 0; j < amenity.getGeom().getCoordinates().size(); j++) {
//
//                        if (amenity.getGeom().getCoordinates().get(j).get(0) > tlx ||
//                                amenity.getGeom().getCoordinates().get(j).get(0) > brx ||
//                                amenity.getGeom().getCoordinates().get(j).get(1) < tly ||
//                                amenity.getGeom().getCoordinates().get(j).get(1) < bry) {
//                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "not in bounding box!");
//                        }
//                    }
//                }
//                else if (entry instanceof Road road)
//                {
//                    for(int j = 0; j < road.getGeom().getCoordinates().size(); j++) {
//
//                        if (road.getGeom().getCoordinates().get(j).get(0) > tlx ||
//                                road.getGeom().getCoordinates().get(j).get(0) > brx ||
//                                road.getGeom().getCoordinates().get(j).get(1) < tly ||
//                                road.getGeom().getCoordinates().get(j).get(1) < bry) {
//                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "not in bounding box!");
//                        }
//                    }
//                }
//
//
//            }
//        }
//    }
//
//    /**
//     *checks if the coordinates for amenity are within given radius
//     */
//    public void checkWithinRadius(Double px, Double py, Double pd,  List<Amenity> amenities)
//    {
//        for (int i = 0; i < amenities.size(); i++) {
//            Amenity amenity = amenities.get(i);
//            for(int j = 0; j < amenity.getGeom().getCoordinates().size(); j++) {
//
//                double radius_diff_x = px - amenity.getGeom().getCoordinates().get(0).get(0);
//                double radius_diff_y = py - amenity.getGeom().getCoordinates().get(0).get(1);
//                if(radius_diff_x >pd || radius_diff_y >pd ) {
//                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "not in radius");
//                }
//            }
//        }
//    }
//
//    @RequestMapping("/amenities")
//    @GetMapping
//    public Response getAmenities(@RequestParam(name = "amenity", required = false) String type,
//                                 @RequestParam(name = "bbox.tl.x", required = false) Double tlx,
//                                 @RequestParam(name = "bbox.tl.y", required = false) Double tly,
//                                 @RequestParam(name = "bbox.br.x", required = false) Double brx,
//                                 @RequestParam(name = "bbox.br.y", required = false) Double bry,
//                                 @RequestParam(name = "point.x", required = false) Double px,
//                                 @RequestParam(name = "point.y", required = false) Double py,
//                                 @RequestParam(name = "point.d", required = false) Double pd,
//                                 @RequestParam(name = "take", required = false) Integer take,
//                                 @RequestParam(name = "skip", required = false, defaultValue = "0") Integer skip){
//
//        Map<String, Integer> paging = Map.of(
//                "take", take,
//                "total", amenities.size(),
//                "skip", skip
//        );
//        if((tlx != null && tly != null && brx != null && bry != null  && px == null && py == null && pd == null))
//        {
//            checkIfCoordInBox( tlx,  tly,  brx,  bry,  amenities);
//            return new Response(amenities, paging);
//        }
//        else if(tlx == null && tly == null && brx == null && bry == null && px != null && py != null && pd != null){
//
//            checkWithinRadius(px,py,pd,amenities);
//            return new Response(amenities, paging);
//        }
//        else
//        {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "Invalid endpoints");
//        }
//
//    }
//
//
//    @GetMapping("/amenities/{id}")
//    public Amenity getAmenity(@PathVariable int id)
//    {
//        return amenities.stream()
//                .filter(a -> a.getId().equals(id))
//                .findFirst()
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
//                        "Did not find requested entity!"));
//    }
//
//
//    public static final Map<String, String> road_dummy1 = new LinkedHashMap<>();
//    static {
//        road_dummy1.put("sidewalk", "both");
//        road_dummy1.put("cycleway:both", "no");
//        road_dummy1.put("surface", "asphalt");
//        road_dummy1.put("lit", "yes");
//        road_dummy1.put("oneway:bicycle", "yes");
//        road_dummy1.put("maxspeed", "30");
//        road_dummy1.put("name", "Harrachgasse");
//        road_dummy1.put("highway", "residential");
//        road_dummy1.put("name:etymology:wikidata", "Q689050");
//        road_dummy1.put("wikidata", "Q106635499");
//        road_dummy1.put("oneway", "yes");
//    }
//    public static final Map<String, String> road_dummy2 = new LinkedHashMap<>();
//    static {
//        road_dummy2.put("sidewalk", "both");
//        road_dummy2.put("cycleway:both", "no");
//        road_dummy2.put("surface", "asphalt");
//        road_dummy2.put("lit", "yes");
//        road_dummy2.put("maxspeed", "20");
//        road_dummy2.put("name", "Halbärthgasse");
//        road_dummy2.put("highway", "residential");
//        road_dummy2.put("wikidata", "Q106635496");
//        road_dummy2.put("name:etymology", "Josef Halbärth (1762-1846)");
//        road_dummy2.put("name:start_date", "1844");
//    }
//    public static final Map<String, String> road_dummy3 = new LinkedHashMap<>();
//    static {
//        road_dummy3.put("sidewalk", "both");
//        road_dummy3.put("cycleway:both", "no");
//        road_dummy3.put("surface", "asphalt");
//        road_dummy3.put("lit", "yes");
//        road_dummy3.put("maxspeed", "20");
//        road_dummy3.put("name", "Halbärthgasse");
//        road_dummy3.put("highway", "residential");
//        road_dummy3.put("wikidata", "Q106635496");
//        road_dummy3.put("name:etymology", "Josef Halbärth (1762-1846)");
//        road_dummy3.put("name:start_date", "1844");
//    }
//    public static final Map<String, String> road_dummy4 = new LinkedHashMap<>();
//    static {
//        road_dummy4.put("bicycle", "yes");
//        road_dummy4.put("surface", "asphalt");
//        road_dummy4.put("lit", "yes");
//        road_dummy4.put("name", "Bürgergasse");
//        road_dummy4.put("highway", "pedestrian");
//        road_dummy4.put("wikidata", "Q106635458");
//        road_dummy4.put("name:start_date", "1785");
//    }
//    public static final Map<String, String> road_dummy5 = new LinkedHashMap<>();
//    static {
//        road_dummy5.put("note", "blaue tafel -> cycleway");
//        road_dummy5.put("bicycle", "designated");
//        road_dummy5.put("surface", "cobblestone");
//        road_dummy5.put("name", "Rittergasse");
//        road_dummy5.put("highway", "cycleway");
//        road_dummy5.put("foot", "designated");
//        road_dummy5.put("segregated", "no");
//    }
//
//    private List<Road> roads = List.of(
////            new Road(3997985, "Harrachgasse", List.of(List.of(15.4452531, 47.0758469),List.of(15.4453456,47.0758901)),"residential",road_dummy1, List.of(332085686L, 2921786347L)),
////            new Road(3997987, "Halbärthgasse", List.of(List.of(15.4501904, 47.0761661),List.of(15.449979,47.0763601)),"residential",road_dummy2, List.of(20929609L,1392830660L)),
////            new Road(4014537, "Alberstraße", List.of(List.of(15.4514959, 47.0700555),List.of(15.4524184, 47.0697512), List.of(15.4524811, 47.0697243)),"residential",road_dummy3,  List.of(1253038341L, 9607338715L, 21271819L)),
////            new Road(4014547, "Bürgergasse", List.of(List.of(15.4429019, 47.0699889),List.of(15.4427947,47.0701495)),"pedestrian",road_dummy4, List.of( 21298455L, 449291553L)),
////            new Road(4399899, "Rittergasse", List.of(List.of(15.4464399, 47.0754936),List.of(15.445841, 47.0753454), List.of(15.4458303, 47.0753427), List.of(15.4457195, 47.0753152)),"cycleway",road_dummy5, List.of( 26899084L, 3871899917L, 3871899916L, 20929488L))
//    );
//
//
//    @RequestMapping("/roads")
//    @GetMapping
//    public Response getRoads(@RequestParam(name = "road", required = false) String type,
//                             @RequestParam(name = "bbox.tl.x", required = false) Double tlx,
//                             @RequestParam(name = "bbox.tl.y", required = false) Double tly,
//                             @RequestParam(name = "bbox.br.x", required = false) Double brx,
//                             @RequestParam(name = "bbox.br.y", required = false) Double bry,
//                             @RequestParam(name = "take", required = false) Integer take,
//                             @RequestParam(name = "skip", required = false, defaultValue = "0") Integer skip)
//    {
//        checkIfCoordInBox( tlx,  tly,  brx,  bry,  roads);
//
//        Map<String, Integer> paging = Map.of(
//                "take", take,
//                "total", roads.size(),
//                "skip", skip
//        );
//        return new Response(roads, paging);
//
//    }
//
//
//
//    @GetMapping("/roads/{id}")
//    public Road getRoad(@PathVariable int id) {
//        return roads.stream()
//                .filter(a -> a.getId().equals(id))
//                .findFirst()
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
//                        "Did not find requested entity!"));
//    }
//
//    /*private static String PATH = "data/file.osm";
//    private List<cls_node> nodes = new ArrayList<>();
//    private List<Relation> relations = new ArrayList<>();
//    private List<Way> ways = new ArrayList<>();
//
//    public List<cls_node> getNodes() {
//        return nodes;
//    }
//
//    public List<Relation> getRelations() {
//        return relations;
//    }
//
//    public List<Way> getWays() {
//        return ways;
//    }*/
//}
//
//
//
//
