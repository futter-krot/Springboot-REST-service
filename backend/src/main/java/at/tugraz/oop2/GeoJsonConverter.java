package at.tugraz.oop2;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.locationtech.jts.geom.Geometry;
import com.bedatadriven.jackson.datatype.jts.JtsModule;
import java.util.logging.Logger;


public class GeoJsonConverter {
    private static final Logger log = Logger.getLogger(GeoJsonConverter.class.getName());
    private static final ObjectMapper objectMapper = createJtsObjectMapper();


    private static ObjectMapper createJtsObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JtsModule());
        return mapper;
    }

    public static String geometryToString(Geometry geometry) {
        if (geometry == null) {
            return "{}";
        }
        try {
            return objectMapper.writeValueAsString(geometry);
        } catch (JsonProcessingException e) {
            log.severe("Error converting geometry to GeoJSON: " + e.getMessage());
            return "{}";
        }
    }
}