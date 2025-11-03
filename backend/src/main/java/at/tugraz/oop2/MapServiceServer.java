package at.tugraz.oop2;
import java.io.File;
import java.util.logging.Logger;


public class MapServiceServer {
    private static final Logger logger = Logger.getLogger(MapServiceServer.class.getName());

    public static void main(String[] args) {

        logger.info("Starting backend...");

        String port_string = System.getenv().getOrDefault("JMAP_BACKEND_PORT", "8020");

        int port_backend;
        int default_port = 8020;
        try {

            port_backend = Integer.parseInt(port_string);
            if (port_backend < 1 || port_backend > 65535) {
                port_backend = default_port;
            }

        } catch (Exception e) {
            port_backend = default_port;
        }

        String default_path = "data/styria_reduced.osm";
        String port_path =  System.getenv().getOrDefault("JMAP_BACKEND_OSMFILE", default_path);

        File osm_file = new File(port_path);
        if (!osm_file.exists()) {
            port_path = default_path;
        }
        MapLogger.backendStartup(port_backend,port_path);
    }
}