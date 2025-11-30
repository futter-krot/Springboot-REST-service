package at.tugraz.oop2;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.geotools.geometry.jts.JTS;
import org.geotools.referencing.CRS;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.opengis.filter.spatial.BBOX;
import org.opengis.referencing.FactoryException;
import org.opengis.referencing.crs.CoordinateReferenceSystem;
import org.opengis.referencing.operation.MathTransform;
import org.opengis.referencing.operation.TransformException;

import javax.media.jai.RenderableImageAdapter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class MapServiceImpl extends MapServiceGrpc.MapServiceImplBase {

    private final DOM_data_storage dom_data_storage;
    GeometryFactory factory = new GeometryFactory();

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
            String name = null;
            if (located_amenity.getName() == null) {
                name = "";
            } else {
                name = located_amenity.getName();
            }
            Amenity response = Amenity.newBuilder()
                    .setId(located_amenity.getId())
                    .setName(name)
                    .setType(located_amenity.getAmenityType())
                    .setGeojson(geojson) // need only the Geometry getter for this!
                    .putAllTags(located_amenity.getTags())
                    .build();


            //System.out.println("Received request for ID: " + request.getId());
            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void getRoad(RoadRequest request, StreamObserver<Road> responseObserver) {
        try {
            RoadData located_road = dom_data_storage.getRoadById(request.getId());

            if (located_road == null) {
                responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
                return;
            }

            Geometry geometry = located_road.getGeometry();
            String geojson = GeoJsonConverter.geometryToString(geometry);

            Road response = Road.newBuilder()
                    .setId(located_road.getId())
                    .setName(located_road.getName())
                    .setType(located_road.getHighwayType())
                    .setGeojson(geojson)
                    .putAllTags(located_road.getTags())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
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
            BoundingBox b = request.getBbox();
            RoadData[] filtered_roads = dom_data_storage.getRoads(b.getTlX(), b.getTlY(),
                    b.getBrX(), b.getBrY(), request.getTake(), request.getSkip());

            List<Road> grpc_roads = new ArrayList<>();

            for (RoadData road : filtered_roads) {

                Road response = Road.newBuilder()
                        .setId(road.getId())
                        .setName(road.getName())
                        .setType(road.getHighwayType())
                        .setGeojson(GeoJsonConverter.geometryToString(road.getGeometry()))
                        .putAllTags(road.getTags())
                        .build();

                grpc_roads.add(response);
            }

            responseObserver.onNext(GetRoadsResponse.newBuilder()
                    .addAllRoads(grpc_roads)
                    .setTotalResults(filtered_roads.length)
                    .setSkip(request.getSkip())
                    .setTake(request.getTake())
                    .build());
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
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
            BoundingBox b = request.getBbox();
            RadiusPoint p = request.getPoint();
            AmenityData[] filtered_amenities = dom_data_storage.getAmenities(b.getTlX(), b.getTlY(),
                    b.getBrX(), b.getBrY(), p.getPointX(), p.getPointY(), p.getPointD(), request.getTake(), request.getSkip());


            List<Amenity> grpc_amenities = new ArrayList<>();

            for (AmenityData amenity : filtered_amenities) {

                Amenity response = Amenity.newBuilder()
                        .setId(amenity.getId())
                        .setName(amenity.getName())
                        .setType(amenity.getAmenityType())
                        .setGeojson(GeoJsonConverter.geometryToString(amenity.getGeometry()))
                        .putAllTags(amenity.getTags())
                        .build();
                grpc_amenities.add(response);
            }
            responseObserver.onNext(GetAmenitiesResponse.newBuilder()
                    .addAllAmenities(grpc_amenities)
                    .setTotalResults(filtered_amenities.length)
                    .setSkip(request.getSkip())
                    .setTake(request.getTake())
                    .build());
            responseObserver.onCompleted();
        } catch (java.util.NoSuchElementException e) {
            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.asRuntimeException());
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

}
