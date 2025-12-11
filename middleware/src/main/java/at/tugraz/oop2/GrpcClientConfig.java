package at.tugraz.oop2;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Bean
    public MapServiceGrpc.MapServiceBlockingStub mapServiceBlockingStub() {

        String target = System.getenv().getOrDefault("JMAP_BACKEND_TARGET", "localhost:8020");
        String backendHost = "localhost";
        int backendPort = 8020;

        try {
            String[] parts = target.split(":");

            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid target format" + target);
            }

            backendHost = parts[0].trim();
            backendPort = Integer.parseInt(parts[1].trim());

            if (backendPort < 1 || backendPort > 65535) {
                backendPort = 8020;
//                throw new IllegalArgumentException("Port out of range: " + backendPort);
            }

        } catch (Exception ignored) {

        }

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(backendHost, backendPort)
                .usePlaintext()
                .build();
        return MapServiceGrpc.newBlockingStub(channel);
    }
}
