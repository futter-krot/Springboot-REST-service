package at.tugraz.oop2;

import com.google.protobuf.ByteString;
import com.google.protobuf.Empty;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.locationtech.jts.geom.Geometry;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MapServiceImpl extends MapServiceGrpc.MapServiceImplBase {

    private final DOM_data_storage dom_data_storage;

    public MapServiceImpl(DOM_data_storage dom_data_storage) {
        this.dom_data_storage = dom_data_storage;
    }

    @Override
    public void getAmenity(AmenityRequest request, StreamObserver<Amenity> responseObserver) {

        try {
            AmenityData located_amenity = dom_data_storage.getAmenityById(request.getId());

            if (located_amenity == null) {
                responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
                return;
            }

            Geometry geometry = located_amenity.getGeometry();
            String geojson = GeoJsonConverter.geometryToString(geometry);
            String name;
            if (located_amenity.getName() == null) {
                name = "";
            } else {
                name = located_amenity.getName();
            }
            Amenity response = Amenity.newBuilder()
                    .setId(located_amenity.getId())
                    .setName(name)
                    .setType(located_amenity.getAmenityType())
                    .setGeojson(geojson)
                    .putAllTags(located_amenity.getTags())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getRoad(RoadRequest request, StreamObserver<Road> responseObserver) {
        try {
            RoadData road = dom_data_storage.getRoadById(request.getId(),0);

            if (road == null) {
                responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
                return;
            }

            Geometry geometry = road.getGeometry();
            String geojson = GeoJsonConverter.geometryToString(geometry);
            Road.Builder roadBuilder = Road.newBuilder()
                    .setId(road.getId())
                    .setName(road.getName() != null ? road.getName() : "")
                    .setType(road.getHighwayType())
                    .setGeojson(GeoJsonConverter.geometryToString(road.getGeometry()))
                    .putAllTags(road.getTags());
            long[] childIds = road.getChildIds();
            if (childIds != null) {
                for (long id : childIds) {
                    roadBuilder.addChildIds(id);
                }
            }

            Road response = roadBuilder.build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getRoads(GetRoadsRequest request, StreamObserver<GetRoadsResponse> responseObserver) {
        try {
//            Geometry BBOX = null;
//            Double tlX = null, tlY = null, brX = null, brY = null;
//            if (request.hasBbox()) {
//                BoundingBox b = request.getBbox();
//                tlX = b.getTlX();
//                tlY = b.getTlY();
//                brX = b.getBrX();
//                brY = b.getBrY();
//
//                Coordinate[] coordinates = new Coordinate[]{
//                        new Coordinate(tlX, tlY), // rectangle
//                        new Coordinate(brX, tlY),
//                        new Coordinate(brX, brY),
//                        new Coordinate(tlX, brY),
//                        new Coordinate(tlX, tlY)
//                };
//                BBOX = factory.createPolygon(coordinates);
//            }
//
//            String typeFilter = request.getRoadType();
//            int take = request.getTake() > 0 ? request.getTake() : 50;
//            int skip = request.getSkip();
//
//            RoadData[] located_roads = dom_data_storage.getRoads(tlX, tlY, brX, brY, take, skip);
//            if (located_roads == null) {
//                throw new java.util.NoSuchElementException("No roads found");
//            }
//
//            List<RoadData> filtered_roads = new ArrayList<>();
//
//            for (RoadData road : located_roads) {
//                if (road == null) continue;
//                if (!typeFilter.isEmpty() && !typeFilter.equals(road.getHighwayType())) continue;
//                if (BBOX != null && !BBOX.intersects(road.getGeometry())) continue;
//                filtered_roads.add(road);
//            }
//
//            filtered_roads = filtered_roads.stream().skip(skip).limit(take).collect(Collectors.toList());

            if (!request.hasBbox()) {
                responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("Bbox is required").asRuntimeException());
                return;
            }

            BoundingBox b = request.getBbox();
            List<RoadData> matching_roads = dom_data_storage.getRoads(request.getRoadType(), b.getTlX(), b.getTlY(),
                    b.getBrX(), b.getBrY());

            //if (matching_roads == null) matching_roads = new RoadData[0];
            long totalResults = matching_roads.size();

            int skip = request.getSkip();
            int take = request.getTake();
            if (take <= 0) take = 50;

            List<RoadData> filtered_roads = matching_roads.stream()
                    .sorted(Comparator.comparingLong(RoadData::getId))
                    .skip(skip)
                    .limit(take)
                    .toList();

            List<Road> grpc_roads = new ArrayList<>();

            for (RoadData road : filtered_roads) {
                try {
                    Road.Builder roadBuilder = Road.newBuilder()
                            .setId(road.getId())
                            .setName(road.getName() != null ? road.getName() : "")
                            .setType(road.getHighwayType())
                            .setGeojson(GeoJsonConverter.geometryToString(road.getGeometry()))
                            .putAllTags(road.getTags());

                    long[] childIds = road.getChildIds();
                    if (childIds != null) {
                        for (long id : childIds) {
                            roadBuilder.addChildIds(id);
                        }
                    }

                    Road response = roadBuilder.build();

                    grpc_roads.add(response);
                } catch (Exception e) {
                    continue;
                }
            }

            responseObserver.onNext(GetRoadsResponse.newBuilder()
                    .addAllRoads(grpc_roads)
                    .setTotalResults(totalResults)
                    .setSkip(request.getSkip())
                    .setTake(request.getTake())
                    .build());
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
            return;
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
            return;
        } catch (Exception e) {
            e.printStackTrace();
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
            return;
        }

        System.out.println("GRPC catch blocks survived!");
    }

    @Override
    public void getAmenities(GetAmenitiesRequest request, StreamObserver<GetAmenitiesResponse> responseObserver) {
        try {
//            Geometry BBOX = null;
//            Point point = null;
//            Double tlX = null, tlY = null, brX = null, brY = null;
//            Double pX = null, pY = null, pD = null;
//            CoordinateReferenceSystem sourceCRS, targetCRS;
//            MathTransform transform;
//            Geometry PointTransformed = null;
//            try {
//                sourceCRS = CRS.decode("EPSG:4326", true);
//                targetCRS = CRS.decode("EPSG:31256");
//                transform = CRS.findMathTransform(sourceCRS, targetCRS, true);
//            } catch (FactoryException e) {
//                throw new RuntimeException(e);
//            }
//
//            if (request.hasBbox()) {
//                BoundingBox b = request.getBbox();
//                tlX = b.getTlX();
//                tlY = b.getTlY();
//                brX = b.getBrX();
//                brY = b.getBrY();
//
//                Coordinate[] coordinates = new Coordinate[]{
//                        new Coordinate(tlX, tlY), // rectangle
//                        new Coordinate(brX, tlY),
//                        new Coordinate(brX, brY),
//                        new Coordinate(tlX, brY),
//                        new Coordinate(tlX, tlY)
//                };
//                BBOX = factory.createPolygon(coordinates);
//            } else if (request.hasPoint()) {
//                RadiusPoint p = request.getPoint();
//                pX = p.getPointX();
//                pY = p.getPointY();
//                pD = p.getPointD();
//                point = factory.createPoint(new Coordinate(pX, pY));
//                try {
//                    PointTransformed = JTS.transform(point, transform);
//                } catch (TransformException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//
//            String typeFilter = request.getAmenityType();
//            int take = request.getTake() > 0 ? request.getTake() : 50;
//            int skip = request.getSkip();
//
//            AmenityData[] located_amenities = dom_data_storage.getAmenities(tlX, tlY, brX, brY, pX, pY, pD, take, skip);
//            if (located_amenities == null) {
//                throw new java.util.NoSuchElementException("No amenities found");
//            }
//
//            List<AmenityData> filtered_amenities = new ArrayList<>();
//
//            for (AmenityData amenity : located_amenities) {
//                if (amenity == null) continue;
//                if (!typeFilter.isEmpty() && !typeFilter.equals(amenity.getAmenityType())) continue;
//                if (point != null) {
//                    try {
//                        Geometry geometryLocal = JTS.transform(amenity.getGeometry(), transform);
//                        if (!PointTransformed.isWithinDistance(geometryLocal, pD)) {
//                            continue;
//                        }
//                    } catch (TransformException e) {
//                        throw new RuntimeException(e);
//                        //continue;
//                    }
//                }
//                if (BBOX != null && !BBOX.intersects(amenity.getGeometry())) continue;
//                filtered_amenities.add(amenity);
//            }
//
//            filtered_amenities = filtered_amenities.stream().skip(skip).limit(take).collect(Collectors.toList());

            Double tlx = null, tly = null, brx = null, bry = null;
            Double px = null, py = null, pd = null;

            if (request.hasBbox()) {
                BoundingBox b = request.getBbox();
                tlx = b.getTlX();
                tly = b.getTlY();
                brx = b.getBrX();
                bry = b.getBrY();
            }

            if (request.hasPoint()) {
                RadiusPoint p = request.getPoint();
                px = p.getPointX();
                py = p.getPointY();
                pd = p.getPointD();
            }

            String type = request.getAmenityType();
            List<AmenityData> matching_amenities = dom_data_storage.getAmenities(
                    type,
                    tlx, tly, brx, bry,
                    px, py, pd
            );
            int total = matching_amenities.size();

            int skip = request.getSkip();
            int take = request.getTake();
            if (take <= 0) take = 50;

            List<AmenityData> filtered_amenities = matching_amenities.stream()
                    .sorted(Comparator.comparingLong(AmenityData::getId))
                    .skip(skip)
                    .limit(take)
                    .toList();

            List<Amenity> grpc_amenities = new ArrayList<>();

            for (AmenityData amenity : filtered_amenities) {

                Amenity response = Amenity.newBuilder()
                        .setId(amenity.getId())
                        .setName(amenity.getName() != null ? amenity.getName() : "")
                        .setType(amenity.getAmenityType())
                        .setGeojson(GeoJsonConverter.geometryToString(amenity.getGeometry()))
                        .putAllTags(amenity.getTags())
                        .build();
                grpc_amenities.add(response);
            }
            responseObserver.onNext(GetAmenitiesResponse.newBuilder()
                    .addAllAmenities(grpc_amenities)
                    .setTotalResults(total)
                    .setSkip(skip)
                    .setTake(take)
                    .build());
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void createReview(CreateReviewRequest request, StreamObserver<Review> responseObserver) {
        try {
            long AID = request.getAmenityId();
            String userName = request.getUserName();
            String comment = request.getComment();
            int stars =  request.getStars();
            if (AID < 0 || userName.isEmpty() || comment.isEmpty() || stars <= 0 || stars > 5) {
                responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
                return;
            }
            Review_ review = dom_data_storage.createReview(AID, userName, comment, stars);
            Review response = Review.newBuilder()
                    .setAmenityId(AID)
                    .setReviewId(review.getReview_id())
                    .setUserName(userName)
                    .setComment(comment)
                    .setStars(stars)
                    .setDate(review.getDate())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getReview(ReviewRequest request, StreamObserver<Review> responseObserver) {
        try {
            if (request.getAmenityId() < 1 ||  request.getReviewId() < 1) {
                responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
                return;
            }
            Review_ review = dom_data_storage.getReview(request.getAmenityId(), request.getReviewId());
            Review response = Review.newBuilder()
                    .setAmenityId(review.getAmenity_id())
                    .setReviewId(review.getReview_id())
                    .setUserName(review.getUsername())
                    .setComment(review.getComment())
                    .setStars(review.getStars())
                    .setDate(review.getDate())
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getReviews(ReviewsRequest request, StreamObserver<GetReviewsResponse> responseObserver) {
        try {
            if (request.getAmenityId() < 1) {
                responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
                return;
            }
            List<Review> grpc_reviews = new ArrayList<>();
            List<Review_> storageReviews = dom_data_storage.getReviews(request.getAmenityId());
            if (storageReviews != null) {
                for (Review_ review : storageReviews) {
                    grpc_reviews.add(Review.newBuilder()
                            .setAmenityId(review.getAmenity_id())
                            .setReviewId(review.getReview_id())
                            .setUserName(review.getUsername())
                            .setComment(review.getComment())
                            .setStars(review.getStars())
                            .setDate(review.getDate())
                            .build());
                }
            }

            GetReviewsResponse response = GetReviewsResponse.newBuilder()
                    .addAllReviews(grpc_reviews)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void putReview(UpdateReviewRequest request, StreamObserver<Review> responseObserver) {
        try {
            if (request.getAmenityId() < 1 ||  request.getReviewId() < 1) {
                responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
                return;
            }
            long AID = request.getAmenityId();
            long RID = request.getReviewId();
            String userName = request.getUserName();
            String comment = request.getComment();
            int stars =  request.getStars();
            if (userName.isEmpty() || comment.isEmpty() || stars <= 0 || stars > 5) {
                responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
            }
            Review_ review = dom_data_storage.putReview(AID, RID, userName, comment, stars);
            Review response = Review.newBuilder()
                    .setAmenityId(review.getAmenity_id())
                    .setReviewId(review.getReview_id())
                    .setUserName(review.getUsername())
                    .setComment(review.getComment())
                    .setStars(review.getStars())
                    .setDate(review.getDate())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void patchReview(UpdateReviewRequest request, StreamObserver<Review> responseObserver) {
        try {
            if (request.hasUserName() && request.getUserName().isEmpty()) {
                responseObserver.onError(Status.INVALID_ARGUMENT.
                        withDescription("UserName cannot be empty").asRuntimeException());
                return;
            }

            if (request.hasComment() && request.getComment().isEmpty()) {
                responseObserver.onError(Status.INVALID_ARGUMENT.
                        withDescription("Comment cannot be empty").asRuntimeException());
                return;
            }

            if (request.hasStars()) {
                int stars = request.getStars();
                if (stars <= 0 || stars > 5) {
                    responseObserver.onError(Status.INVALID_ARGUMENT.
                            withDescription("Stars must be 1-5").asRuntimeException());
                    return;
                }
            }

            String user = request.hasUserName() ? request.getUserName() : null;
            String comment = request.hasComment() ? request.getComment() : null;
            Integer stars = request.hasStars() ? request.getStars() : null;

            Review_ review = dom_data_storage.patchReview(
                    request.getAmenityId(),
                    request.getReviewId(),
                    user, comment, stars
            );

            Review response = Review.newBuilder()
                    .setAmenityId(review.getAmenity_id())
                    .setReviewId(review.getReview_id())
                    .setUserName(review.getUsername())
                    .setComment(review.getComment())
                    .setStars(review.getStars())
                    .setDate(review.getDate())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void deleteReview(ReviewRequest request, StreamObserver<Empty> responseObserver) {
        try {
            if (request.getAmenityId() < 1 ||  request.getReviewId() < 1) {
                responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
                return;
            }
            dom_data_storage.deleteReview(request.getAmenityId(), request.getReviewId());

            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void deleteReviews(ReviewsRequest request, StreamObserver<Empty> responseObserver) {
        try {
            if (request.getAmenityId() < 1) {
                responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
                return;
            }
            dom_data_storage.deleteReviews(request.getAmenityId());

            responseObserver.onNext(Empty.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getRanking(RankingRequest request, StreamObserver<RankingResponse> responseObserver) {
        try {
            String order;
            if (request.getRankingOrder().isEmpty()) {
                order = "desc";
            } else {
                order = request.getRankingOrder().toLowerCase();
                if (!(order.equalsIgnoreCase("asc") || order.equalsIgnoreCase("desc"))) {
                    responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(order).asRuntimeException());
                    return;
                }
            }
            List<RankingScore> rankings = dom_data_storage.getRanking(request.getAmenityType(), order,
                    request.getPointX(), request.getPointY());
            List<RankedAmenity> protoResults = new ArrayList<>();

            for (RankingScore c : rankings) {

                protoResults.add(RankedAmenity.newBuilder()
                        .setAmenityId(c.getAmenityId())
                        .setOverallScore(c.getScore())
                        .setDistance(c.getDistance())
                        .setAverageStars(c.getAverage_stars())
                        .setReviewCount(c.getReview_count())
                        .build());
            }

            RankingResponse response = RankingResponse.newBuilder()
                    .addAllRankedAmenities(protoResults)
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getLanduses(GetLandusesRequest request, StreamObserver<GetLandusesResponse> responseObserver) {

        try {
            if (!request.hasBbox()) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("Bbox is required").asRuntimeException());
            return;
        }
        BoundingBox bbox = request.getBbox();
        List<LanduseData> usage = dom_data_storage.getLanduses(bbox.getTlX(), bbox.getTlY(), bbox.getBrX(), bbox.getBrY());

            List<Landuse> protoResults = new ArrayList<>();
            for (LanduseData u : usage) {
                if(u.getArea() != null) {
                    Landuse temp = Landuse.newBuilder()
                            .setType(u.getType())
                            .setArea(u.getArea())
                            .setShare(u.getShare())
                            .build();
                    protoResults.add(temp);
                }
            }

            GetLandusesResponse response = GetLandusesResponse.newBuilder()
                    .addAllLanduses(protoResults)
                    .setTotalArea(usage.get(0).getTotalArea())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getLanduseGeometries(GetLanduseGeometriesRequest request,
                               StreamObserver<GetLanduseGeometriesResponse> responseObserver) {
        try {
            if (!request.hasBbox())
            {
                responseObserver.onError(Status.INVALID_ARGUMENT
                        .withDescription("Bbox is required")
                        .asRuntimeException());
                return;
            }

            BoundingBox bbox = request.getBbox();
            String type = request.getLanduseType();
            if (type != null && type.isBlank())
            {
                type = null;
            }

            List<LanduseData> raw_landuse_data = dom_data_storage.getLanduseGeom(
                    type,
                    bbox.getTlX(), bbox.getTlY(),
                    bbox.getBrX(), bbox.getBrY()
            );

            List<LanduseGeometry> processed_landuse_data = new ArrayList<>();
            for (LanduseData landuse_data : raw_landuse_data) {
                if (landuse_data.getGeom() == null || landuse_data.getGeom().isEmpty())
                {
                    continue;
                }

                processed_landuse_data.add(LanduseGeometry.newBuilder()
                        .setId(landuse_data.getId())
                        .setType(landuse_data.getType())
                        .setGeojson(GeoJsonConverter.geometryToString(landuse_data.getGeom()))
                        .putAllTags(landuse_data.getTags())
                        .build());
            }

            responseObserver.onNext(GetLanduseGeometriesResponse.newBuilder()
                    .addAllLanduses(processed_landuse_data)
                    .setTotalResults(processed_landuse_data.size())
                    .build());
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getHeatmap(HeatmapRequest request, StreamObserver<ImageResponse> responseObserver) {
        try {
            int grid = 5;
            int maxScale = 5;
            String filter = "";
            if (request.hasGrid()) {
                grid = request.getGrid();
            }

            if (request.hasMaxScaling()) {
                maxScale = request.getMaxScaling();
            }

            if (request.hasFilter()) {
                filter = request.getFilter();
            }

            byte[] png_byte = dom_data_storage.getHeatmap(request.getZ(), request.getX(), request.getY(),
                    grid, filter, maxScale);

            ImageResponse response = ImageResponse.newBuilder()
                    .setImagePng(ByteString.copyFrom(png_byte))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }


    @Override
    public void getRoutes(GetRoutesRequest request, StreamObserver<GetRoutesResponse> responseObserver) {
        try {
            Routes route = dom_data_storage.getRoutes(request.getFrom(), request.getTo(), request.getWeighting());
            List<Road> protoResults = new ArrayList<>();
            if(route.getRoads() != null) {
                for (RoadData r : route.getRoads()) {
                    if (r != null) {
                        Road.Builder temp = Road.newBuilder()
                                .setId(r.getId())
                                .setName(r.getName() != null ? r.getName() : "")
                                .setType(r.getHighwayType())
                                .setGeojson(GeoJsonConverter.geometryToString(r.getGeometry()))
                                .putAllTags(r.getTags());

                        long[] childIds = r.getChildIds();
                        if (childIds != null) {
                            for (long id : childIds) {
                                temp.addChildIds(id);
                            }
                        }
                        protoResults.add(temp.build());
                    }
                }
            }
            GetRoutesResponse response= GetRoutesResponse.newBuilder()
                    .setLength(route.getLength())
                    .setTime(route.getTime())
                    .addAllRoads(protoResults)
                    .build();
            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.withDescription(e.getMessage()).asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }
}
