package at.tugraz.oop2;
import java.io.File;
import java.util.logging.Logger;
import java.io.IOException;

import io.grpc.Server;
import io.grpc.ServerBuilder;

public class MapServiceServer {
    private static final Logger logger = Logger.getLogger(MapServiceServer.class.getName());

    public static void main(String[] args) throws IOException, InterruptedException {


        logger.info("Starting backend...");

        String jmap_backend_port = System.getenv().getOrDefault("JMAP_BACKEND_PORT", "8020");
        String jmap_backend_osmfile = System.getenv().getOrDefault("JMAP_BACKEND_OSMFILE", "data/styria_reduced(1).osm");
        int port = 8020;

        try
        {
            port = Integer.parseInt(jmap_backend_port);
        }
        catch(NumberFormatException e)
        {
            port = 8020;
        }

        if(port < 1 || port > 65535)
        {
            //throw new ResponseStatusException(HttpStatusCode.valueOf(400), "Bad Request: Missing/invalid parameters");
            port = 8020;
        }

        File osm_file = new File(jmap_backend_osmfile);
        if (!osm_file.exists())
        {
            jmap_backend_osmfile = "data/styria_reduced.osm";
        }

        MapLogger.backendStartup(port, jmap_backend_osmfile);

        DOM_data_storage dom_data_storage = new DOM_data_storage(jmap_backend_osmfile);

        MapServiceImpl mapService = new MapServiceImpl(dom_data_storage);

        Server server = ServerBuilder.forPort(port)
                .addService(mapService)
                .build();

        server.start();

        server.awaitTermination();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.shutdown();
        }));
    }
}