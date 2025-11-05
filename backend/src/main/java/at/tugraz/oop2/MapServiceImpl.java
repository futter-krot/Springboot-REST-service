package at.tugraz.oop2;

import io.grpc.stub.StreamObserver;

import java.util.Collections;

public class MapServiceImpl extends MapServiceGrpc.MapServiceImplBase {

    @Override
    public void getAmenity(AmenityRequest request, StreamObserver<Amenity> responseObserver) {
        // This is where you would call the real data logic.
        // For now, we'll just return a simple response.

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
}
