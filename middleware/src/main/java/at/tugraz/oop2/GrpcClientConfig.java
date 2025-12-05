package at.tugraz.oop2;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Bean
    public MapServiceGrpc.MapServiceBlockingStub mapServiceBlockingStub() {

        //String backendHost = System.getenv().getOrDefault("JMAP_BACKEND_HOST", "localhost");
       // int backendPort = Integer.parseInt(System.getenv().getOrDefault("JMAP_BACKEND_PORT", "8020"));
        String port_address = System.getenv().getOrDefault("JMAP_BACKEND_TARGET", "localhost:8020");
        String[] parts = port_address.split(":");
        String backendHost = parts[0];
        int backendPort = Integer.parseInt(parts[1]);

        ManagedChannel channel = ManagedChannelBuilder.forAddress(backendHost, backendPort)
                .usePlaintext()
                .build();
        return MapServiceGrpc.newBlockingStub(channel);
    }
}
