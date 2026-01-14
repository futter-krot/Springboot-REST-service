package at.tugraz.oop2;

import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.io.geojson.GeoJsonReader;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TilesRenderer {

    private final MapServiceGrpc.MapServiceBlockingStub grpcClient;

    public TilesRenderer(MapServiceGrpc.MapServiceBlockingStub grpcClient)
    {
        this.grpcClient = grpcClient;
    }

    public ResponseEntity<byte[]> draw(int x, int y, int z, List<String> safe_layers){

        List<Long> drawn_ids = new ArrayList<>();
        BufferedImage image = new BufferedImage(512,512,BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();

        g2d.setRenderingHints(Map.of(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON,
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON,
                RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY
        ));
        // Ensure drawing stays within 512 x 512 tile
        g2d.setClip(0, 0, 512, 512);

        //Background
        int width = 0;
        g2d.setColor(Color.WHITE);


        double lon_left   = get_lon_slippy(x, z);
        double lon_right  = get_lon_slippy(x + 1, z);
        double lat_top    = get_lat_slippy(y, z);
        double lat_bottom = get_lat_slippy(y + 1, z);

        double lon_span = lon_right - lon_left;
        double lat_span = lat_top - lat_bottom;

        lon_left   -= lon_span * 0.10;
        lon_right  += lon_span * 0.10;
        lat_top    += lat_span * 0.10;
        lat_bottom -= lat_span * 0.10;

        g2d.fillRect(0, 0, 512, 512);

        g2d.setStroke(new BasicStroke(
                width,
                BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_ROUND
        ));

        for(String layer : safe_layers)
        {
            if(LayerIsARoad(layer))
            {
                g2d.setColor(colorByType(layer));
                g2d.setStroke(
                        new BasicStroke((float) getWidthFromType(layer),
                        BasicStroke.CAP_BUTT,
                        BasicStroke.JOIN_ROUND
                ));

                BoundingBox bbox = BoundingBox.newBuilder()
                        .setTlX(lon_left).setTlY(lat_top)
                        .setBrX(lon_right).setBrY(lat_bottom)
                        .build();

                GetRoadsRequest road_request = GetRoadsRequest.newBuilder()
                        .setBbox(bbox)
                        .setRoadType(layer.equals("road") ? "" : layer)
                        .setTake(5000)
                        .setSkip(0)
                        .build();

                GetRoadsResponse road_response;
                try {
                    road_response = grpcClient.getRoads(road_request);
                    //throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "getRoads survived!");
                } catch (io.grpc.StatusRuntimeException e) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "getRoads failed: " + e.getStatus().getCode() + " / " + e.getStatus().getDescription(),
                            e
                    );
                }

                GeoJsonReader reader = new GeoJsonReader();
                for (Road single_road : road_response.getRoadsList())
                {
                    drawn_ids.add(single_road.getId());
                    if (single_road.getGeojson() == null || single_road.getGeojson().isEmpty())
                    {
                        continue;
                    }

                    try
                    {
                        Geometry geom = reader.read(single_road.getGeojson());
                        drawShape(g2d, geom, lon_left, lon_right, lat_top, lat_bottom, false);
                    }
                    catch (org.locationtech.jts.io.ParseException e)
                    {
                        continue;
                    }
                }
            }
            else if (layerIsLanduse(layer) || layerIsWater(layer))
            {

                g2d.setColor(colorByType(layer));

                BoundingBox bbox = BoundingBox.newBuilder()
                        .setTlX(lon_left).setTlY(lat_top)
                        .setBrX(lon_right).setBrY(lat_bottom)
                        .build();

                GetLandusesRequest landuse_request = GetLandusesRequest.newBuilder()
                        .setBbox(bbox)
                        .build();

                GetLandusesResponse resp = grpcClient.getLanduses(landuse_request);

                GeoJsonReader reader = new GeoJsonReader();
                for (Landuse lu : resp.getLandusesList())
                {
                    drawn_ids.add(lu.getId());
                    if (lu.getGeojson() == null || lu.getGeojson().isEmpty())
                    {
                        continue;
                    }

                    try {
                        Geometry geom = reader.read(lu.getGeojson());
                         drawShape(g2d, geom, lon_left, lon_right, lat_top, lat_bottom, true); // FILL!
                    } catch (org.locationtech.jts.io.ParseException ignored) { }
                }
            }
            else{
                continue;
            }
        }

        MapLogger.backendLogMapEntities(drawn_ids);
        g2d.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "png", out);
        } catch (java.io.IOException e) {
            //TODO!!! I have to lookup, what error to throw here!
            throw new RuntimeException("Error");
        }

        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(out.toByteArray());
    }

    private boolean LayerIsARoad(String layer) {
        return layer.equals("motorway") || layer.equals("trunk") || layer.equals("primary")
                || layer.equals("secondary") || layer.equals("road");
    }

    private boolean layerIsLanduse(String layer) {
        return layer.equals("forest") || layer.equals("residential") || layer.equals("vineyard")
                || layer.equals("grass") || layer.equals("railway");
    }

    private boolean layerIsWater(String layer) {
        return layer.equals("water");
    }

    // I don't know if those two functions will be needed
    private Double tile_x_formula(Double lamda, Double phi, Integer z){
        Double x = 0.0;
        x = Math.floor(((lamda + 180.0)/360.0) * Math.pow(2,z));
        return x;
    };

    private int tile_y_formula(Double lamda, Double phi, Integer z){
        int y = 0;
        Double phi_rad = phi * (Math.PI/180);
        Double sec_phi_rad = 1/Math.cos(phi_rad);
        y = (int) Math.floor((1.0 - (Math.log(Math.tan(phi_rad) + 1.0/Math.cos(phi_rad)) / Math.PI)) / 2.0 * (1 << z));
        return y;
    };

    private Double get_lon_slippy(int x, int z)
    {
        return (((x/Math.pow(2,z))*360)-180);
    }

    private Double get_lat_slippy(int y, int z)
    {
        double tempurary_result = Math.PI - (2.0 * Math.PI * y) / Math.pow(2.0, z);
        return Math.toDegrees(Math.atan(Math.sinh(tempurary_result)));
    }

    private static double lonToXPixelPosition(double lon, double lonLeft, double lonRight)
    {
        return (lon - lonLeft) / (lonRight - lonLeft) * 512.0;
    }
    private static double latToYPixelPosition(double lat, double latTop, double latBottom)
    {
        return (latTop - lat) / (latTop - latBottom) * 512.0;
    }



    private int getWidthFromType(String type)
    {
        if("motorway".equalsIgnoreCase(type))
        {
            return 3;
        }

        if("trunk".equalsIgnoreCase(type) || "primary".equalsIgnoreCase(type)
                || "secondary".equalsIgnoreCase(type) || "road".equalsIgnoreCase(type))
        {
            return 2;
        }

        return 0;
    }

    private Color colorByType(String type)
    {
        switch (type){
            case "motorway": return new Color(255, 0, 0);
            case "trunk": return new Color(255, 140, 0);
            case "primary": return new Color(255, 165, 0);
            case "secondary": return new Color(255, 255, 0);
            case "road": return new Color(128, 128, 128);
            case "forest": return new Color(173, 209, 158);
            case "residential": return new Color(223, 233, 233);
            case "vineyard": return new Color(172, 224, 161);
            case "grass": return new Color(205, 235, 176);
            case "railway": return new Color(235, 219, 233);
            default: return new Color(0, 128, 255); //water
        }
    }

    private void drawShape(Graphics2D g2d, Geometry geom, double lon_left,
                           double lon_rigth, double lat_top, double lat_bottom, boolean should_be_filled) {

        for (int geom_counter = 0; geom_counter < geom.getNumGeometries(); geom_counter++)
        {
            Geometry single_geometry = geom.getGeometryN(geom_counter);
            var coordinates = single_geometry.getCoordinates();
            if (coordinates.length == 0)
            {
                continue;
            }

            Path2D path = new Path2D.Double();
            path.moveTo(lonToXPixelPosition(coordinates[0].x, lon_left, lon_rigth),
                    latToYPixelPosition(coordinates[0].y, lat_top, lat_bottom));

            for (int coordinate_counter = 1; coordinate_counter < coordinates.length; coordinate_counter++) {
                path.lineTo(lonToXPixelPosition(coordinates[coordinate_counter].x,
                        lon_left, lon_rigth), latToYPixelPosition(coordinates[coordinate_counter].y,
                        lat_top, lat_bottom));
            }

            path.closePath();

            if (should_be_filled)
            {
                g2d.fill(path);
            }
            else
            {
                g2d.draw(path);
            }
        }
    }

}
