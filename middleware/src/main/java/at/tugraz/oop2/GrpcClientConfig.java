package at.tugraz.oop2;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Bean
    public MapServiceGrpc.MapServiceBlockingStub mapServiceBlockingStub() {
        String backendHost = System.getenv().getOrDefault("JMAP_BACKEND_HOST", "localhost");
        int backendPort = Integer.parseInt(System.getenv().getOrDefault("JMAP_BACKEND_PORT", "8020"));

        ManagedChannel channel = ManagedChannelBuilder.forAddress(backendHost, backendPort)
                .usePlaintext()
                .build();

        return MapServiceGrpc.newBlockingStub(channel);
    }
}
