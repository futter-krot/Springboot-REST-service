package at.tugraz.oop2;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.util.*;

//DOM Parser
import java.io.File;
import java.io.IOException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@RestController

public class EventController {

    private const DOM_parser dom_parser;

    public void EventController()
    {
        dom_parser.loadData();
    }

    private List<Amenity> amenities = List.of(
            new Amenity( "Casineum",31625435,15.4379613,47.0699068,"theatre", amenity_tag1),
            new Amenity( "Burgring Garage",21261052, 15.4452594, 47.0708341,"parking_entrance",amenity_tag2),
            new Amenity( "Polizeiinspektion Schmiedgasse", 26899640,15.4393231, 47.0686148,"police", amenity_tag3),
            new Amenity( "", 289888353,15.4429001, 47.0686097,"post_box",amenity_tag4),
            new Amenity("", 290161198, 15.4487617,47.071778,"telephone", amenity_tag5));


    public static final Map<String, String> amenity_tag1 = new LinkedHashMap<>();
    static {
        amenity_tag1.put("toilets:wheelchair", "yes");
        amenity_tag1.put("wheelchair", "yes");
        amenity_tag1.put("amenity", "theatre");
        amenity_tag1.put("name", "Casineum");
    }

    public static final Map<String, String> amenity_tag2 = new LinkedHashMap<>();
    static {
        amenity_tag2.put("maxheight", "1.95");
        amenity_tag2.put("amenity", "parking_entrance");
        amenity_tag2.put("name", "Burgring Garage");
        amenity_tag2.put("vehicle", "yes");
    }

    public static final Map<String, String> amenity_tag3 = new LinkedHashMap<>();
    static {
        amenity_tag3.put("wheelchair", "yes");
        amenity_tag3.put("addr:housenumber", "26");
        amenity_tag3.put("phone", "+43 59133 6593 100");
        amenity_tag3.put("amenity", "police");
        amenity_tag3.put("addr:country", "AT");
        amenity_tag3.put("name", "Polizeiinspektion Schmiedgasse");
        amenity_tag3.put("addr:street", "Schmiedgasse");
        amenity_tag3.put("addr:postcode", "8010");
        amenity_tag3.put("addr:city", "Graz");
    }

    private static final Map<String, String> amenity_tag4 = new LinkedHashMap<>();
    static {
        amenity_tag4.put("collection_times", "Mo-Fr 17:00");
        amenity_tag4.put("amenity", "post_box");
        amenity_tag4.put("check_date:collection_times", "2022-04-13");
        amenity_tag4.put("addr:country", "AT");
        amenity_tag4.put("addr:street", "Hamerlinggasse");
        amenity_tag4.put("addr:postcode", "8010");
        amenity_tag4.put("operator", "Post");
        amenity_tag4.put("addr:city", "Graz");
    }

    public static final Map<String, String> amenity_tag5 = new LinkedHashMap<>();
    static {
        amenity_tag5.put("amenity", "telephone");
        amenity_tag5.put("check_date", "2021-07-04");
        amenity_tag5.put("created_by", "Potlatch 0.10f");
    }

    /**
     * check if the coordinates are valid
     *
     */

    public void checkPoints(Double tlx, Double tly, Double brx, Double bry) {

        if (tly < bry && tlx > brx) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid bounding box");
        }
        if (tlx < -180 || tlx > 180 || tly < -90 || tly > 90 || brx < -180 || brx > 180
                || bry < 0 || bry > 90) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "invalid bounding box");

        }

    }

    /**
     * checks if the coordinates of the object are in the bounding box
     */
    public <T> void checkIfCoordInBox(Double tlx, Double tly, Double brx, Double bry, List<T> entries)
    {
        if(tlx != null && tly != null && brx != null && bry != null && entries != null ) {
            checkPoints(tlx, tly, brx, bry);


            for (int i = 0; i < entries.size(); i++) {
                T entry = entries.get(i);
                if (entry instanceof Amenity amenity) {
                    for(int j = 0; j < amenity.getGeom().getCoordinates().size(); j++) {

                        if (amenity.getGeom().getCoordinates().get(j).get(0) > tlx ||
                                amenity.getGeom().getCoordinates().get(j).get(0) > brx ||
                                amenity.getGeom().getCoordinates().get(j).get(1) < tly ||
                                amenity.getGeom().getCoordinates().get(j).get(1) < bry) {
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "not in bounding box!");
                        }
                    }
                }
                else if (entry instanceof Road road)
                {
                    for(int j = 0; j < road.getGeom().getCoordinates().size(); j++) {

                        if (road.getGeom().getCoordinates().get(j).get(0) > tlx ||
                                road.getGeom().getCoordinates().get(j).get(0) > brx ||
                                road.getGeom().getCoordinates().get(j).get(1) < tly ||
                                road.getGeom().getCoordinates().get(j).get(1) < bry) {
                            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "not in bounding box!");
                        }
                    }
                }


            }
        }
    }

    /**
     *checks if the coordinates for amenity are within given radius
     */
    public void checkWithinRadius(Double px, Double py, Double pd,  List<Amenity> amenities)
    {
        for (int i = 0; i < amenities.size(); i++) {
            Amenity amenity = amenities.get(i);
            for(int j = 0; j < amenity.getGeom().getCoordinates().size(); j++) {

                double radius_diff_x = px - amenity.getGeom().getCoordinates().get(0).get(0);
                double radius_diff_y = py - amenity.getGeom().getCoordinates().get(0).get(1);
                if(radius_diff_x >pd || radius_diff_y >pd ) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "not in radius");
                }
            }
        }
    }

    @RequestMapping("/amenities")
    @GetMapping
    public Response getAmenities(@RequestParam(name = "amenity", required = false) String type,
                                 @RequestParam(name = "bbox.tl.x", required = false) Double tlx,
                                 @RequestParam(name = "bbox.tl.y", required = false) Double tly,
                                 @RequestParam(name = "bbox.br.x", required = false) Double brx,
                                 @RequestParam(name = "bbox.br.y", required = false) Double bry,
                                 @RequestParam(name = "point.x", required = false) Double px,
                                 @RequestParam(name = "point.y", required = false) Double py,
                                 @RequestParam(name = "point.d", required = false) Double pd,
                                 @RequestParam(name = "take", required = false) Integer take,
                                 @RequestParam(name = "skip", required = false, defaultValue = "0") Integer skip){

        Map<String, Integer> paging = Map.of(
                "take", take,
                "total", amenities.size(),
                "skip", skip
        );
        if((tlx != null && tly != null && brx != null && bry != null  && px == null && py == null && pd == null))
        {
            checkIfCoordInBox( tlx,  tly,  brx,  bry,  amenities);
            return new Response(amenities, paging);
        }
        else if(tlx == null && tly == null && brx == null && bry == null && px != null && py != null && pd != null){

            checkWithinRadius(px,py,pd,amenities);
            return new Response(amenities, paging);
        }
        else
        {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "Invalid endpoints");
        }

    }


    @GetMapping("/amenities/{id}")
    public Amenity getAmenity(@PathVariable int id)
    {
        return amenities.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Did not find requested entity!"));
    }


    public static final Map<String, String> road_dummy1 = new LinkedHashMap<>();
    static {
        road_dummy1.put("sidewalk", "both");
        road_dummy1.put("cycleway:both", "no");
        road_dummy1.put("surface", "asphalt");
        road_dummy1.put("lit", "yes");
        road_dummy1.put("oneway:bicycle", "yes");
        road_dummy1.put("maxspeed", "30");
        road_dummy1.put("name", "Harrachgasse");
        road_dummy1.put("highway", "residential");
        road_dummy1.put("name:etymology:wikidata", "Q689050");
        road_dummy1.put("wikidata", "Q106635499");
        road_dummy1.put("oneway", "yes");
    }
    public static final Map<String, String> road_dummy2 = new LinkedHashMap<>();
    static {
        road_dummy2.put("sidewalk", "both");
        road_dummy2.put("cycleway:both", "no");
        road_dummy2.put("surface", "asphalt");
        road_dummy2.put("lit", "yes");
        road_dummy2.put("maxspeed", "20");
        road_dummy2.put("name", "Halbärthgasse");
        road_dummy2.put("highway", "residential");
        road_dummy2.put("wikidata", "Q106635496");
        road_dummy2.put("name:etymology", "Josef Halbärth (1762-1846)");
        road_dummy2.put("name:start_date", "1844");
    }
    public static final Map<String, String> road_dummy3 = new LinkedHashMap<>();
    static {
        road_dummy3.put("sidewalk", "both");
        road_dummy3.put("cycleway:both", "no");
        road_dummy3.put("surface", "asphalt");
        road_dummy3.put("lit", "yes");
        road_dummy3.put("maxspeed", "20");
        road_dummy3.put("name", "Halbärthgasse");
        road_dummy3.put("highway", "residential");
        road_dummy3.put("wikidata", "Q106635496");
        road_dummy3.put("name:etymology", "Josef Halbärth (1762-1846)");
        road_dummy3.put("name:start_date", "1844");
    }
    public static final Map<String, String> road_dummy4 = new LinkedHashMap<>();
    static {
        road_dummy4.put("bicycle", "yes");
        road_dummy4.put("surface", "asphalt");
        road_dummy4.put("lit", "yes");
        road_dummy4.put("name", "Bürgergasse");
        road_dummy4.put("highway", "pedestrian");
        road_dummy4.put("wikidata", "Q106635458");
        road_dummy4.put("name:start_date", "1785");
    }
    public static final Map<String, String> road_dummy5 = new LinkedHashMap<>();
    static {
        road_dummy5.put("note", "blaue tafel -> cycleway");
        road_dummy5.put("bicycle", "designated");
        road_dummy5.put("surface", "cobblestone");
        road_dummy5.put("name", "Rittergasse");
        road_dummy5.put("highway", "cycleway");
        road_dummy5.put("foot", "designated");
        road_dummy5.put("segregated", "no");
    }

    private List<Road> roads = List.of(
            new Road(3997985, "Harrachgasse", List.of(List.of(15.4452531, 47.0758469),List.of(15.4453456,47.0758901)),"residential",road_dummy1, List.of(332085686L, 2921786347L)),
            new Road(3997987, "Halbärthgasse", List.of(List.of(15.4501904, 47.0761661),List.of(15.449979,47.0763601)),"residential",road_dummy2, List.of(20929609L,1392830660L)),
            new Road(4014537, "Alberstraße", List.of(List.of(15.4514959, 47.0700555),List.of(15.4524184, 47.0697512), List.of(15.4524811, 47.0697243)),"residential",road_dummy3,  List.of(1253038341L, 9607338715L, 21271819L)),
            new Road(4014547, "Bürgergasse", List.of(List.of(15.4429019, 47.0699889),List.of(15.4427947,47.0701495)),"pedestrian",road_dummy4, List.of( 21298455L, 449291553L)),
            new Road(4399899, "Rittergasse", List.of(List.of(15.4464399, 47.0754936),List.of(15.445841, 47.0753454), List.of(15.4458303, 47.0753427), List.of(15.4457195, 47.0753152)),"cycleway",road_dummy5, List.of( 26899084L, 3871899917L, 3871899916L, 20929488L))
    );


    @RequestMapping("/roads")
    @GetMapping
    public Response getRoads(@RequestParam(name = "road", required = false) String type,
                             @RequestParam(name = "bbox.tl.x", required = false) Double tlx,
                             @RequestParam(name = "bbox.tl.y", required = false) Double tly,
                             @RequestParam(name = "bbox.br.x", required = false) Double brx,
                             @RequestParam(name = "bbox.br.y", required = false) Double bry,
                             @RequestParam(name = "take", required = false) Integer take,
                             @RequestParam(name = "skip", required = false, defaultValue = "0") Integer skip)
    {
        checkIfCoordInBox( tlx,  tly,  brx,  bry,  roads);

        Map<String, Integer> paging = Map.of(
                "take", take,
                "total", roads.size(),
                "skip", skip
        );
        return new Response(roads, paging);

    }



    @GetMapping("/roads/{id}")
    public Road getRoad(@PathVariable int id) {
        return roads.stream()
                .filter(a -> a.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Did not find requested entity!"));
    }

    private static String PATH = "data/file.osm";
    private List<cls_node> nodes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();
    private List<Way> ways = new ArrayList<>();

    public List<cls_node> getNodes() {
        return nodes;
    }

    public List<Relation> getRelations() {
        return relations;
    }

    public List<Way> getWays() {
        return ways;
    }

    public void loadData()
    {
        nodes.clear();
        relations.clear();
        ways.clear();

        try
        {
            File file = new File(PATH);
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document document = db.parse(file);
            document.getDocumentElement().normalize();

            NodeList node_list = document.getElementsByTagName("node");
            for(int node_counter = 0; node_counter < node_list.getLength(); node_counter++)
            {
                Element new_node_data = (Element)node_list.item(node_counter);
                Integer id = Integer.parseInt(new_node_data.getAttribute("id"));
                Double lon = Double.parseDouble(new_node_data.getAttribute("lon"));
                Double lat = Double.parseDouble(new_node_data.getAttribute("lat"));
                Map<String,String> tags = extractTagsFromElement(new_node_data);
                cls_node new_node = new cls_node(id, lon, lat, (HashMap)tags);
            }


            NodeList ways_list = document.getElementsByTagName("way");
            for(int ways_counter = 0; ways_counter < ways_list.getLength(); ways_counter++)
            {
                Element new_way_data = (Element)ways_list.item(ways_counter);
                Integer id = Integer.parseInt(new_way_data.getAttribute("id"));
                String type = (new_way_data.getAttribute("id"));
                Map<String,String> tags = extractTagsFromElement(new_way_data);

                //To be continued
            }

            NodeList relations_list = document.getElementsByTagName("relation");
            for(int relation_counter = 0; relation_counter < relations_list.getLength(); relation_counter++)
            {
                Element new_relation_data = (Element)relations_list.item(relation_counter);
                String type = new_relation_data.getAttribute("type");
                Map<String,String> tags = extractTagsFromElement(new_relation_data);

                List<Member> members_list = new ArrayList<>();
                NodeList members_list_data = new_relation_data.getElementsByTagName("member");
                for(int member_counter = 0; member_counter < members_list_data.getLength(); member_counter++)
                {
                    Element new_member_data = (Element)members_list_data.item(member_counter);
                    String role = (new_member_data.getAttribute("role"));
                    Integer reference = Integer.parseInt(new_member_data.getAttribute("ref"));
                    Member new_member = new Member(reference, type, role);
                    members_list.add(new_member);
                }

                Relation new_relation = new Relation(type, tags, members_list);
                relations.add(new_relation);
            }

        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private Map<String, String> extractTagsFromElement(Element element)
    {
        Map<String, String> tags = new HashMap<>();
        NodeList node_list = element.getElementsByTagName("tag");
        for(int node_counter = 0; node_counter < node_list.getLength(); node_counter++)
        {
            Element new_tag = (Element)node_list.item(node_counter);
            if(!new_tag.getAttribute("k").isEmpty())
            {
                tags.put(new_tag.getAttribute("k"), new_tag.getAttribute("v"));
            }
        }
        return tags;
    }
}




