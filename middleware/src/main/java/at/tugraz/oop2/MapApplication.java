package at.tugraz.oop2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.List;

@SpringBootApplication
public class MapApplication {

    public static Integer checkAndParasePort()
    {
        Integer port_number;
        Integer default_port = 8010;
        List<Integer> reserved_ports = List.of(
                20, 21, 22, 23, 25, 53, 80, 110, 143,
                443,4444, 6667, 8080, 9000, 9300, 10000, 50000
        );
        String port = System.getenv().getOrDefault("JMAP_MIDDLEWARE_PORT", "8010");

        try
        {
            port_number = Integer.parseInt(port);
            if (port_number < 1 || port_number > 65535 || reserved_ports.contains(port_number)) {
                port_number = default_port;
            }
        }
        catch ( Exception e ) {
            port_number = default_port;
        }
        return port_number;

    }


    public static void main(String[] args) {

        int port_number = checkAndParasePort();

//        String port_address = System.getenv().getOrDefault("JMAP_BACKEND_TARGET", "8020");
        MapLogger.middlewareStartup(port_number, String.valueOf(port_number));

//        try {
//            String[] parts = port_address.split(":");
//
//            if (parts.length != 1) {
//                throw new IllegalArgumentException("Invalid target format" + port_address);
//            }
//
//        } catch (Exception ignored) {
//
//        }

        SpringApplication app = new SpringApplication(MapApplication.class);
        app.setDefaultProperties(java.util.Map.of("server.port", port_number));
        app.run(args);

    }


}