package at.tugraz.oop2;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.locationtech.jts.io.geojson.GeoJsonWriter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.RouteMatcher;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


import java.util.*;

@RestController

public class EventController {

    public EventController(MapServiceGrpc.MapServiceBlockingStub grpcClient) {

        this.grpcClient = grpcClient;
    }

    private final MapServiceGrpc.MapServiceBlockingStub grpcClient;

    private static final List<String> SUSTENANCE_TYPES = List.of(
            "bar", "biergarten", "cafe", "fast_food", "food_court", "ice_cream", "pub", "restaurant"
    );

    public boolean validationRules(Amenity amenity) {
        Map<String, String> tags = amenity.getTagsMap();

        if (tags.containsKey("amenity")) {
            String value = tags.get("amenity");
            return SUSTENANCE_TYPES.contains(value);
        }

        return false;
    }

    @GetMapping("/amenities/{id}")
    public ResponseEntity<AmenityClass> getAmenity(@PathVariable long id) {
        AmenityClass amenity = null;
        Road grpc_test = null;
        try {
            AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
            Amenity grpc_amenity = grpcClient.getAmenity(request);
            GeoJsonReader geom_reader = new GeoJsonReader();
            Geometry grpc_geom = geom_reader.read(grpc_amenity.getGeojson());
            GeoJsonWriter geom_writer = new GeoJsonWriter();
            String geoJson = geom_writer.write(grpc_geom);
            ObjectMapper mapper = new ObjectMapper();
            TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {};
            Map<String, Object> geom_map = mapper.readValue(geoJson, ref_geom);

            amenity = new AmenityClass(grpc_amenity.getName(),
                    grpc_amenity.getId(),
                    geom_map,
                    grpc_amenity.getTagsMap(),
                    grpc_amenity.getType());

        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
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
            TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {};
            Map<String, Object> geom_map = mapper.readValue(geoJson, ref_geom);
            road = new RoadClass(grpc_road.getName(),
                    grpc_road.getId(),
                    geom_map,
                    grpc_road.getTagsMap(),
                    grpc_road.getType(),
                    grpc_road.getChildIdsList());
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }
        return ResponseEntity.ok(road);
    }

    @GetMapping("/roads")
    public  ResponseEntity<Response> getRoads(@RequestParam(name = "road", required = false) String type,
                                              @RequestParam(name = "bbox.tl.x", required = false) Double tlx,
                                              @RequestParam(name = "bbox.tl.y", required = false) Double tly,
                                              @RequestParam(name = "bbox.br.x", required = false) Double brx,
                                              @RequestParam(name = "bbox.br.y", required = false) Double bry,
                                              @RequestParam(name = "take", required = false) Integer take,
                                              @RequestParam(name = "skip", required = false, defaultValue = "0") Integer skip)
    {
        String safeType = (type == null) ? "" : type;
        int safeTake = (take == null) ? 50 : take;
        BoundingBox boundingBox = null;
        GetRoadsRequest request;
        int total_results = 0;
        List<RoadClass> roads = new ArrayList<>();
        if (tlx != null && tly != null && brx != null && bry != null) {
            boundingBox = BoundingBox.newBuilder().
                    setTlX(tlx).setTlY(tly).setBrX(brx).setBrY(bry).build();
            request = GetRoadsRequest.newBuilder().setRoadType(safeType).setTake(safeTake).setSkip(skip)
                    .setBbox(boundingBox).build();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid endpoints");
        }

        try {
            GetRoadsResponse grpc_roads = grpcClient.getRoads(request);
            total_results = Math.toIntExact(grpc_roads.getTotalResults());
            ObjectMapper mapper = new ObjectMapper();
            for (Road r : grpc_roads.getRoadsList()) {
                if (r != null) {


                    TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {};
                    String geostring = r.getGeojson();
                    Map<String, Object> geom_map;

                    if (geostring == null || geostring.isEmpty()) {
                        geom_map = new HashMap<>();
                    } else {
                        geom_map = mapper.readValue(geostring, ref_geom);
                    }

                    RoadClass road = new RoadClass(r.getName(),
                            r.getId(),
                            geom_map,
                            r.getTagsMap(),
                            r.getType(),
                            r.getChildIdsList());
                    roads.add(road);
                } else {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid !");
                }
            }
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }
        Map<String, Integer> paging = Map.of(
                "skip", skip,
                "take", safeTake,
                "total", total_results
        );
        Response response = new Response(roads, paging);
        return ResponseEntity.ok(response);

    }


    public void checkPoints(Double tlx, Double tly, Double brx, Double bry) {

        if (tly < bry && tlx > brx) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid bounding box");
        }
        if (tlx < -180 || tlx > 180 || tly < -90 || tly > 90 || brx < -180 || brx > 180
                || bry < -90 || bry > 90) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid bounding box");

        }

    }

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

        String safeType = (type == null) ? "" : type;
        int safeTake = (take == null) ? 50 : take;

        if ((tlx != null && tly != null && brx != null && bry != null && px == null && py == null && pd == null)) {
            checkPoints(tlx, tly, brx, bry);
            boundingBox = BoundingBox.newBuilder().setTlX(tlx).setTlY(tly).setBrX(brx).setBrY(bry).build();
            request = GetAmenitiesRequest.newBuilder().setAmenityType(safeType).setTake(safeTake).setSkip(skip).setBbox(boundingBox).build();

        } else if (tlx == null && tly == null && brx == null && bry == null && px != null && py != null && pd != null) {
            if(pd < 0)
            {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid Radius");
            }

            if(px > 180 || px < -180 || py > 90 || py < -90)
            {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid Radius");
            }
            radiusPoint = RadiusPoint.newBuilder().setPointX(px).setPointY(py).setPointD(pd).build();
            request = GetAmenitiesRequest.newBuilder().setAmenityType(safeType).setTake(safeTake).setSkip(skip).setPoint(radiusPoint).build();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid endpoints");
        }

        List<AmenityClass> amenities = new ArrayList<>();
        long totalResults = 0;

        try {
            GetAmenitiesResponse grpc_amenities = grpcClient.getAmenities(request);
            totalResults = grpc_amenities.getTotalResults();

            ObjectMapper mapper = new ObjectMapper();

            for (Amenity a : grpc_amenities.getAmenitiesList()) {
                if (a != null) {
                    TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {};
                    Map<String, Object> geom_map = mapper.readValue(a.getGeojson(), ref_geom);
                    Map<String, Object> converted_geom_json = new HashMap<>();
                    converted_geom_json.put("geom", geom_map);

                    AmenityClass amenity = new AmenityClass(a.getName(),
                            a.getId(),
                            converted_geom_json,
                            a.getTagsMap(),
                            a.getType());
                    amenities.add(amenity);
                }
            }
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

        Map<String, Integer> paging = Map.of(
                "take", safeTake,
                "total", (int) totalResults,
                "skip", skip
        );
        Response response = new Response(amenities, paging);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/amenities/{id}/reviews")
    public ResponseEntity<LoadReview> createReview(@PathVariable long id, @RequestBody LoadReview review) {
        if(id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid id");}

        if(review.getStars() < 1 || review.getStars() > 5 || review.getUserName().equals("") ||
                review.getComment().equals("") || review.getComment() == null || review.getUserName() == null
                || review.getStars() == null)
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid review");
        }
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request);
           if(!validationRules(grpc_amenity))
           {
               throw new StatusRuntimeException(Status.INVALID_ARGUMENT.withDescription("missing sustence"));}
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }else {
            checkAmenityValid(id);}
        }

        CreateReviewRequest request_rev = CreateReviewRequest.newBuilder().
                setAmenityId(id).
                setUserName(review.getUserName()).
                setComment(review.getComment()).
                setStars(review.getStars()).
                build();

        Review review_grpc = null;
        try {
            review_grpc = grpcClient.createReview(request_rev);
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

        review.setId(review_grpc.getReviewId());
        return ResponseEntity.status(201).body(review);
    }

    public void checkAmenityValid(long id) {
        Road grpc_test = null;
        try {
            RoadRequest request_test = RoadRequest.newBuilder().setId(id).build();
            grpc_test = grpcClient.getRoad(request_test);
            if (grpc_test != null) {
                throw new StatusRuntimeException( Status.INVALID_ARGUMENT.withDescription("Wrong entity"));
            }
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }
    }

    @GetMapping("/amenities/{id}/reviews/{reviewId}")
    public ResponseEntity<LoadReview> getReview(@PathVariable long id, @PathVariable long reviewId) {
        Review review = null;
        if(id <= 0 || reviewId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid id");}
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        try {

            Amenity grpc_amenity = grpcClient.getAmenity(request);
            if(!validationRules(grpc_amenity))
            {
                throw new StatusRuntimeException(Status.INVALID_ARGUMENT.withDescription("missing sustence"));}
        } catch (io.grpc.StatusRuntimeException e) {
            try {
                Road grpc_test = null;
                RoadRequest request_test = RoadRequest.newBuilder().setId(id).build();
                grpc_test = grpcClient.getRoad(request_test);
                if (grpc_test != null) {

                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
                }
            }catch(io.grpc.StatusRuntimeException ex)
            {
                if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
                }
                if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
                }
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
            }
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

        try {
            ReviewRequest request_rev = ReviewRequest.newBuilder().
                    setAmenityId(id).
                    setReviewId(reviewId).
                    build();
            review = grpcClient.getReview(request_rev);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "review not found");
        }
        LoadReview loadreview = new LoadReview(review.getReviewId(),
                review.getUserName(),
                review.getComment(),
                review.getStars(),
                review.getDate());
        return ResponseEntity.status(200).body(loadreview);
    }

    @GetMapping("/amenities/{id}/reviews")
    public ResponseEntity<List<LoadReview>> getReviews(@PathVariable long id) {
        if(id <= 0 ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid id");}
        List<LoadReview> reviews = new ArrayList<>();
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        GetReviewsResponse grpc_reviews = null;
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request);
            if(validationRules(grpc_amenity) == false)
            {
                throw new StatusRuntimeException(Status.INVALID_ARGUMENT.withDescription("missing sustence"));}
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }else {
                checkAmenityValid(id);}
        }

        try {
            ReviewsRequest request_rev = ReviewsRequest.newBuilder().setAmenityId(id).build();
            grpc_reviews = grpcClient.getReviews(request_rev);

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no reviews");
        }

        List<Review> reviews_list = grpc_reviews.getReviewsList();
        for (Review rev : reviews_list) {
            if (rev != null) {

                LoadReview review = new LoadReview(rev.getReviewId(),
                        rev.getUserName(),
                        rev.getComment(),
                        rev.getStars(),
                        rev.getDate());
                reviews.add(review);
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid !");
            }
        }
        return ResponseEntity.status(200).body(reviews);
    }


    @PutMapping("/amenities/{id}/reviews/{reviewId}")
    public ResponseEntity<LoadReview> putReview(@PathVariable long id, @PathVariable long reviewId,
                                                @RequestBody LoadReview review) {
        if (id <= 0 || reviewId <= 0 ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID");
        }

        if (review.getUserName() == null || review.getUserName().equals("") ||
                review.getComment() == null ||review.getComment().equals("") ||
                review.getStars() == null || review.getStars() < 1 || review.getStars() > 5) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Review Data: Missing fields");
        }

        AmenityRequest request_test = AmenityRequest.newBuilder().setId(id).build();
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request_test);
            if(!validationRules(grpc_amenity))
            {
                throw new StatusRuntimeException(Status.INVALID_ARGUMENT.withDescription("missing sustence"));}
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }else {
                checkAmenityValid(id);}
        }

        int return_value = 0;
        try {
           ReviewRequest request_rev = ReviewRequest.newBuilder().
                    setAmenityId(id).
                    setReviewId(reviewId).
                    build();
            Review grpc_review = grpcClient.getReview(request_rev);
          return_value = 200;

        } catch (Exception e) {
            return_value = 201;
        }

        UpdateReviewRequest request = UpdateReviewRequest.newBuilder()
                .setAmenityId(id)
                .setReviewId(reviewId)
                .setUserName(review.getUserName())
                .setComment(review.getComment())
                .setStars(review.getStars())
                .build();


        try {
            Review grpcResponse = grpcClient.putReview(request);

            LoadReview responseDto = new LoadReview(
                    grpcResponse.getReviewId(),
                    grpcResponse.getUserName(),
                    grpcResponse.getComment(),
                    grpcResponse.getStars(),
                    grpcResponse.getDate()
            );

            return ResponseEntity.status(return_value).body(responseDto);

        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

    }

    @DeleteMapping("/amenities/{id}/reviews")
    public ResponseEntity<LoadReview> deleteReviews(@PathVariable long id) {
        {
            if(id <= 0 ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid id");}
            AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
            GetReviewsResponse grpc_reviews = null;
            try {
                Amenity grpc_amenity = grpcClient.getAmenity(request);
              if(!validationRules(grpc_amenity))
            {
                throw new StatusRuntimeException(Status.INVALID_ARGUMENT.withDescription("missing sustence"));}
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }else {
                checkAmenityValid(id);}
        }

            GetReviewsResponse grpc_review = null;
            try {
                ReviewsRequest request_rev = ReviewsRequest.newBuilder().setAmenityId(id).build();
                 grpc_review = grpcClient.getReviews(request_rev);
               if(grpc_review != null|| !grpc_review.getReviewsList().isEmpty()) {
                   grpcClient.deleteReviews(request_rev);
               }

            } catch (io.grpc.StatusRuntimeException e) {

                if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
                }
                if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                    throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
                }
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
            } catch (Exception ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
            }
        }
        return ResponseEntity.status(200).body(null);
    }

    @DeleteMapping("/amenities/{id}/reviews/{reviewId}")
    public ResponseEntity<Empty> deleteReview(@PathVariable long id, @PathVariable long reviewId) {
        ReviewRequest request_rev = null;
        if(id <= 0 || reviewId <= 0 ) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid id");}
        AmenityRequest request = AmenityRequest.newBuilder().setId(id).build();
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request);
            if(!validationRules(grpc_amenity))
            {
                throw new StatusRuntimeException(Status.INVALID_ARGUMENT.withDescription("missing sustence"));}
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }else {
                checkAmenityValid(id);}
        }

        Review grpc_review = null;
        try {
            request_rev = ReviewRequest.newBuilder().
                    setAmenityId(id).
                    setReviewId(reviewId).
                    build();
            grpc_review = grpcClient.getReview(request_rev);

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "no reviews");
        }

        try {
            grpcClient.deleteReview(request_rev);
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

        return ResponseEntity.status(200).body(null);
    }


    @PatchMapping("/amenities/{id}/reviews/{reviewId}")
    public ResponseEntity<LoadReview> patchReview(@PathVariable long id, @PathVariable long reviewId, @RequestBody LoadReview review) {
        if (id <= 0 || reviewId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ID");
        }
        Review grpc_review = null;
        AmenityRequest request_test = AmenityRequest.newBuilder().setId(id).build();
        try {
            Amenity grpc_amenity = grpcClient.getAmenity(request_test);
            if(!validationRules(grpc_amenity))
            {
                throw new StatusRuntimeException(Status.INVALID_ARGUMENT.withDescription("missing sustence"));}
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }else {
                checkAmenityValid(id);}
        }

        try {
            ReviewRequest  request_rev = ReviewRequest.newBuilder().
                    setAmenityId(id).
                    setReviewId(reviewId).
                    build();
                grpc_review = grpcClient.getReview(request_rev);
        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

        String userName = grpc_review.getUserName();
        String reviewComment = grpc_review.getComment();
        Integer stars = grpc_review.getStars();

        if (review.getUserName() != null) {
            userName = review.getUserName();
        }
        if (review.getComment() != null) {
            reviewComment = review.getComment();
        }
        if (review.getStars() != null) {
            stars = review.getStars();
        }
        if ((review.getStars()  != null && (review.getStars() < 1 || review.getStars() > 5))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Review Data: Missing fields");
        }
        UpdateReviewRequest request = UpdateReviewRequest.newBuilder()
                .setAmenityId(id)
                .setReviewId(reviewId)
                .setUserName(userName)
                .setComment(reviewComment)
                .setStars(stars)
                .build();
        try {
            Review grpcResponse = grpcClient.patchReview(request);
            LoadReview responseDto = new LoadReview(
                    grpcResponse.getReviewId(),
                    grpcResponse.getUserName(),
                    grpcResponse.getComment(),
                    grpcResponse.getStars(),
                    grpcResponse.getDate()
            );

            return ResponseEntity.ok(responseDto);

        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }
    }


    @GetMapping("/amenities/ranking")
    public ResponseEntity<Map<String, List<RankingClass>>> getRanking( @RequestParam(name = "type", required = true) String type,
                                                          @RequestParam(name = "x", required = true) Double x,
                                                          @RequestParam(name = "y", required = true ) Double y,
                                                          @RequestParam(name = "rankingOrder", required = false) String rankingOrder) {
        String safeOrder = (rankingOrder == null) ? "desc" : rankingOrder;

        List<RankingClass> rankings = new ArrayList<>();
        RankingRequest request = RankingRequest.newBuilder()
                .setAmenityType(type)
                .setRankingOrder(safeOrder)
                .setPointX(x)
                .setPointY(y).build();
        try {
            RankingResponse ranking = grpcClient.getRanking(request);
            for (RankedAmenity r : ranking.getRankedAmenitiesList()) {
                if (r != null) {
                    RankingClass ranking_list = new RankingClass(
                            r.getOverallScore(),
                            r.getAverageStars(),
                            r.getReviewCount(),
                            r.getDistance(),
                            r.getAmenityId());
                    rankings.add(ranking_list);
                }
            }
        }
        catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT ) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

        Map<String, List<RankingClass>> responseBody = new HashMap<>();
        responseBody.put("rankings", rankings);

        return ResponseEntity.ok(responseBody);
    }

    @GetMapping(value="/tile/{z}/{x}/{y}.png", produces = org.springframework.http.MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte []> getTile(
            @PathVariable int z,
            @PathVariable int x,
            @PathVariable int y,
            @RequestParam(name="layers", required=false) String layers
    ){
        List<String> safe_layers = (layers == null || layers.isBlank())
                ? List.of("motorway")
                : Arrays.stream(layers.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();

        MapLogger.backendLogMapRequest(x, y, z, safe_layers);

        TilesRenderer tr = new TilesRenderer(grpcClient);
        return tr.draw(x,y,z, safe_layers);
    }


    @GetMapping("/usage")
    public  ResponseEntity <Map<String, Object>> getLanduse(@RequestParam(name = "bbox.tl.x", required = false) Double tlx,
                                                          @RequestParam(name = "bbox.tl.y", required = false) Double tly,
                                                          @RequestParam(name = "bbox.br.x", required = false) Double brx,
                                                          @RequestParam(name = "bbox.br.y", required = false) Double bry) {


        if(tlx == null || tly == null || brx == null || bry == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid endpoints");
        }
        BoundingBox boundingBox = null;
        GetLandusesRequest request;
        GetLandusesResponse grcp_usage = null;
        List <LanduseClass> usage_list = new ArrayList<>();
        List<LanduseClass> usage = new ArrayList<>();

        try {
                boundingBox = BoundingBox.newBuilder().
                        setTlX(tlx).
                        setTlY(tly).
                        setBrX(brx).
                        setBrY(bry).
                        build();
                request = GetLandusesRequest.newBuilder().setBbox(boundingBox).build();
            grcp_usage = grpcClient.getLanduses(request);
            for (Landuse r : grcp_usage.getLandusesList()) {
                if (r != null) {
                    LanduseClass list = new LanduseClass(
                            r.getType(),
                            r.getShare(),
                            r.getArea());
                    usage_list.add(list);
                }
            }

        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }

        Map<String, Object> response = new HashMap<>();
        response.put("area", grcp_usage.getTotalArea());
        response.put("usages", usage_list);
        return ResponseEntity.ok(response);

    }

    @GetMapping(value = "/heatmap/{z}/{x}/{y}.png", produces = org.springframework.http.MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<byte[]> getHeatmap(
            @PathVariable int z,
            @PathVariable int x,
            @PathVariable int y,
            @RequestParam(name = "grid", required = false) Integer grid,
            @RequestParam(name = "filter", required = false) String filter,
            @RequestParam(name = "maxScaling", required = false) Integer maxScale
    ) {
        int safeGrid = (grid == null) ? 5 : grid;
        int safeMaxScale = (maxScale == null) ? 5 : maxScale;
        String safeFilter = (filter == null) ? "" : filter;

        HeatmapRequest request = HeatmapRequest.newBuilder()
                .setZ(z)
                .setY(y)
                .setX(x)
                .setGrid(safeGrid)
                .setFilter(safeFilter)
                .setMaxScaling(safeMaxScale)
                .build();

        try {
            ImageResponse response = grpcClient.getHeatmap(request);

            byte[] imageBytes = response.getImagePng().toByteArray();

            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.IMAGE_PNG)
                    .body(imageBytes);

        } catch (io.grpc.StatusRuntimeException e) {
            if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            }
            if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            }
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
        }
    }



    @GetMapping("/route")
    public  ResponseEntity <Map<String, Object>> getRoutes(@RequestParam(name = "from", required = false) Long from,
                                                        @RequestParam(name = "to", required = false) Long to,
                                                        @RequestParam(name = "weighting", required = false, defaultValue = "length") String weighting) {
        if(from == null || to == null || from < 0 || to < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid endpoints");
        }
    GetRoutesRequest request = null;
    List <RoadClass> roads = new ArrayList<>();
    GetRoutesResponse grcp_usage = null;
    try {

        request = GetRoutesRequest.newBuilder().setFrom(from)
            .setTo(to)
            .setWeighting(weighting)
            .build();

        grcp_usage = grpcClient.getRoutes(request);

        for (Road r : grcp_usage.getRoadsList()) {
            if (r != null) {
                GeoJsonReader geom_reader = new GeoJsonReader();
                Geometry grpc_geom = geom_reader.read(r.getGeojson());
                GeoJsonWriter geom_writer = new GeoJsonWriter();
                String geoJson = geom_writer.write(grpc_geom);

                ObjectMapper mapper = new ObjectMapper();
                TypeReference<Map<String, Object>> ref_geom = new TypeReference<Map<String, Object>>() {};
                Map<String, Object> geom_map = mapper.readValue(geoJson, ref_geom);
                RoadClass road = new RoadClass(r.getName(),
                        r.getId(),
                        geom_map,
                        r.getTagsMap(),
                        r.getType(),
                        r.getChildIdsList());
                roads.add(road);
            } else {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid !");
            }
        }
        RoutesClass route = new RoutesClass(grcp_usage.getLength(), grcp_usage.getTime(), roads);
    } catch (io.grpc.StatusRuntimeException e) {
        if (e.getStatus().getCode() == io.grpc.Status.Code.INVALID_ARGUMENT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
        }
        if (e.getStatus().getCode() == io.grpc.Status.Code.NOT_FOUND) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
        }
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Backend error: " + e.getMessage());
    } catch (Exception ex) {
        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error parsing data: " + ex.getMessage());
    }
    Map<String, Object> response = new LinkedHashMap<>();
    response.put("length", grcp_usage.getLength());
    response.put("time", grcp_usage.getTime());
    response.put("roads", roads);
    return ResponseEntity.ok(response);
    }
}



