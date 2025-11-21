package at.tugraz.oop2;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.locationtech.jts.geom.Geometry;

import java.util.Collections;

public class MapServiceImpl extends MapServiceGrpc.MapServiceImplBase {

    private final DOM_data_storage dom_data_storage;

    public MapServiceImpl(DOM_data_storage dom_data_storage) {
        this.dom_data_storage = dom_data_storage;
    }

    @Override
    public void getAmenity(AmenityRequest request, StreamObserver<Amenity> responseObserver) {

<<<<<<< HEAD
        //OsmElement located_amenity = dom_data_storage.getAmenityById(request.getId());
//        Geometry geometry = located_amenity
        RoadData located_amenity = dom_data_storage.getAmenityById(request.getId());
=======
        AmenityData located_amenity = dom_data_storage.getAmenityById(request.getId());
        Geometry geometry = located_amenity.getGeometry();
        String geojson = GeoJsonConverter.geometryToString(geometry);
>>>>>>> 25fdc5658f54376aeb0cdaa65064070a1602df54

        if (located_amenity == null) {
            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
            return;
        }

        Amenity response = Amenity.newBuilder()
                .setId(located_amenity.getId())
                .setName(located_amenity.getName())
                .setType(located_amenity.getAmenityType())
                .setGeojson(geojson) // need only the Geometry getter for this!
                .putAllTags(located_amenity.getTags())
                .build();


        System.out.println("Received request for ID: " + request.getId());

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getRoad(RoadRequest request, StreamObserver<Road> responseObserver) {

        RoadData located_road = dom_data_storage.getRoadById(request.getId());

        if (located_road == null) {
            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
            return;
        }

        Geometry geometry = located_road.getGeometry();
        String geojson = GeoJsonConverter.geometryToString(geometry);

        System.out.println("Received request for ID: " + request.getId());

        Road response = Road.newBuilder()
                .setId(located_road.getId())
                .setName(located_road.getName())
                .setType(located_road.getHighwayType())
                .setGeojson(geojson)
                .putAllTags(located_road.getTags())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
