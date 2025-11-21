package at.tugraz.oop2;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import java.util.Collections;

public class MapServiceImpl extends MapServiceGrpc.MapServiceImplBase {

    private final DOM_data_storage dom_data_storage;

    public MapServiceImpl(DOM_data_storage dom_data_storage) {
        this.dom_data_storage = dom_data_storage;
    }

    @Override
    public void getAmenity(AmenityRequest request, StreamObserver<Amenity> responseObserver) {

        //OsmElement located_amenity = dom_data_storage.getAmenityById(request.getId());
//        Geometry geometry = located_amenity
        RoadData located_amenity = dom_data_storage.getAmenityById(request.getId());

        if (located_amenity == null) {
            responseObserver.onError(Status.NOT_FOUND.asRuntimeException());
            return;
        }

//        Amenity response = Amenity.newBuilder()
//                .setId(located_amenity.getID())
//                .setName(located_amenity.getTags().get())
//                .setType(located_amenity.())
//                .setGeojson() // need only the Geometry getter for this!
//                .putAllTags(located_amenity.getTags())
//                .build();


        System.out.println("Received request for ID: " + request.getId());



        Amenity response = Amenity.newBuilder()
                .setId(request.getId())
                .setName("Example Amenity from Server")
                .setType("labubu")
                .setGeojson("labubu")
                .putAllTags(Collections.emptyMap())
                .build();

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

        System.out.println("Received request for ID: " + request.getId());

        Road response = Road.newBuilder()
                .setId(request.getId())
                .setName("Example Road from Server")
                .setType("labubu")
                .setGeojson("labubu")
                .putAllTags(Collections.emptyMap())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
