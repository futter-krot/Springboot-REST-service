package at.tugraz.oop2;

import org.apache.commons.lang3.ObjectUtils;
import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.*;
import org.locationtech.jts.operation.linemerge.LineMerger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

//import javax.management.relation.Relation;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.lang.reflect.Array;
import java.util.*;

import at.tugraz.oop2.MapLogger;

public class DOM_parser
{
    private List<cls_node> nodes = new ArrayList<>();
    private List<Relation> relations = new ArrayList<>();
    private List<Way> ways = new ArrayList<>();
    private Map<Long, Way> waysById = new HashMap<>();
    Map<Long, cls_node> nodesById = new HashMap<>();
    private MapLogger mapLogger = new MapLogger();

    private String default_path = "data/graz_tiny_reduced.osm";
    private String fetched_path = System.getenv().getOrDefault("JMAP_BACKEND_OSMFILE", default_path);
    private String path = "";

    public DOM_parser()
    {
        if(!fetched_path.equals(""))
        {
            path = fetched_path;
        }
        else
        {
            path = default_path;
        }
    }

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
        waysById.clear();

        try
        {
            File file = new File(path);
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
            DocumentBuilder db = dbf.newDocumentBuilder();
            Document document = db.parse(file);
            document.getDocumentElement().normalize();
            GeometryFactory gf = new GeometryFactory(new PrecisionModel(), 4326);

            NodeList node_list = document.getElementsByTagName("node");
            for(int node_counter = 0; node_counter < node_list.getLength(); node_counter++)
            {
                Element new_node_data = (Element)node_list.item(node_counter);
                Long node_id = Long.parseLong(new_node_data.getAttribute("id"));
                Double node_lon = Double.parseDouble(new_node_data.getAttribute("lon"));
                Double node_lat = Double.parseDouble(new_node_data.getAttribute("lat"));
                Point node_point = gf.createPoint(new Coordinate(node_lon, node_lat));

                Map<String, String> node_tags = extractTagsFromElement(new_node_data);
                String node_name = node_tags.get("name");
                String node_type = node_tags.get("type");
                //cls_node new_node = new cls_node(node_id, node_lon, node_lat, (HashMap)node_tags);
                //neues Format: cls_node(long id_, Geometry geometry_, Map<String, String> tags_, String name_, String type_)
                cls_node new_node = new cls_node(node_id, node_point, (HashMap)node_tags, node_name, node_type);

                nodes.add(new_node);
                nodesById.put(node_id, new_node);
            }


            NodeList ways_list = document.getElementsByTagName("way");
            for(int ways_counter = 0; ways_counter < ways_list.getLength(); ways_counter++)
            {
                Element new_way_data = (Element)ways_list.item(ways_counter);
                Long way_id = Long.parseLong(new_way_data.getAttribute("id"));
                //String way_type = (new_way_data.getAttribute("id"));
                Map<String,String> way_tags = extractTagsFromElement(new_way_data);
                String way_type = way_tags.get("highway");

                List<Long> way_node_refs = new ArrayList<>();
                NodeList way_nd_list = new_way_data.getElementsByTagName("nd");
                for(int way_nd_counter = 0; way_nd_counter < way_nd_list.getLength(); way_nd_counter++)
                {
                    Element new_nd_data = (Element)way_nd_list.item(way_nd_counter);
                    long new_reference = Long.parseLong(new_nd_data.getAttribute("ref"));
                    way_node_refs.add(new_reference);
                }

                List<List<Double>> coordinates = new ArrayList<>();
                for(long reference: way_node_refs)
                {
                    cls_node new_node_for_way_coords = nodesById.get(reference);
//                    for(int way_ref_fetcher = 0; way_ref_fetcher < node_list.getLength(); way_ref_fetcher++)
//                    {
//                        Element new_nd_data = (Element)node_list.item(way_ref_fetcher);
//                        if (Long.parseLong(new_nd_data.getAttribute("id")) == reference)
//                        {
//                            Long id_in_way_node = Long.parseLong(new_nd_data.getAttribute("id"));
//                            Double lon_in_way_node = Double.parseDouble(new_nd_data.getAttribute("lon"));
//                            Double lat_in_way_node = Double.parseDouble(new_nd_data.getAttribute("lat"));
//                            Map<String,String> tags_in_way = extractTagsFromElement(new_nd_data);
//
//                            Point way_point = gf.createPoint(new Coordinate(lon_in_way_node, lat_in_way_node));
//
//                            String way_node_name = tags_in_way.get("name");
//                            String way_node_type = tags_in_way.get("type");
//                            new_node_for_way_coords = new cls_node(id_in_way_node, way_point, (HashMap)tags_in_way,  way_node_name, way_node_type);
//                            break;
//                        }
//                    }

                    if (new_node_for_way_coords == null || new_node_for_way_coords.getGeometry() == null)
                    {
                        continue;
                    }

                    List<Double> coord_pair = new ArrayList<>();
                    coord_pair.add(new_node_for_way_coords.getGeometry().getCoordinate().x);
                    coord_pair.add(new_node_for_way_coords.getGeometry().getCoordinate().y);
                    coordinates.add(coord_pair);
                }

                String geom_type = coordsFormAPolygon(coordinates) ? "Polygon" : "LineString";
                //Geom way_geometry = new Geom(geom_type, coordinates, new Geom.Crs("name", new Geom.Crs.Properties("EPSG:0")));
                Geometry way_geometry_jts = geomToJTS(geom_type, coordinates, 4326);
                Way new_way = new Way(way_id, way_node_refs, way_tags, way_geometry_jts, way_type);
                ways.add(new_way);
                waysById.put(way_id, new_way);
            }

            NodeList relations_list = document.getElementsByTagName("relation");
            for(int relation_counter = 0; relation_counter < relations_list.getLength(); relation_counter++)
            {
                Element new_relation_data = (Element)relations_list.item(relation_counter);
                //String relation_type = new_relation_data.getAttribute("type");
                Map<String,String> relation_tags = extractTagsFromElement(new_relation_data);
                String relation_type = relation_tags.get("type");

                List<Member> relation_members_list = new ArrayList<>();
                NodeList members_list_data = new_relation_data.getElementsByTagName("member");
                for(int relation_member_counter = 0; relation_member_counter < members_list_data.getLength(); relation_member_counter++)
                {
                    Element new_member_data = (Element) members_list_data.item(relation_member_counter);
                    String relation_member_role = new_member_data.getAttribute("role");
                    Long relation_member_reference = Long.parseLong(new_member_data.getAttribute("ref"));
                    String memberType = new_member_data.getAttribute("type");
                    Member new_relation_member = new Member(relation_member_reference, memberType, relation_member_role);
                    relation_members_list.add(new_relation_member);
                }

                Geometry relation_geom = buildRelationFromGeometry(relation_type, relation_members_list, gf);

                Relation new_relation = new Relation(relation_type, relation_tags, relation_members_list, relation_geom);
                relations.add(new_relation);
            }
            mapLogger.backendLoadFinished(nodes.size(), ways.size(), relations.size());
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

    private boolean coordsFormAPolygon(List<List<Double>> coordinates)
    {
        if(coordinates.size() <= 2)
        {
            return false;
        }

        List<Double> start_point = coordinates.get(0);
        List<Double> end_point = coordinates.get(coordinates.size() - 1);

        return (start_point.get(0) == end_point.get(0) &&  start_point.get(1) == end_point.get(1));
    }

    private Geometry geomToJTS(String type_, List<List<Double>> coords_, Integer number_in_name_)
    {

        //Integer number_in_name = Integer.parseInt(geom.getCrs().getProperties().getName().split(",")[1]);
        Integer number_in_name = number_in_name_;
        String geom_type = type_;

        List<List<Double>> unfinished_coordinates = coords_;
        Coordinate[] usable_coordinates = geomCoorinatesToJTSCoordinates(unfinished_coordinates);

        GeometryFactory factory = new GeometryFactory(new PrecisionModel(), number_in_name);

        switch (geom_type) {
            case "Point":
                Point p = factory.createPoint();
                if(usable_coordinates.length > 0)
                {
                    p = factory.createPoint(usable_coordinates[0]);
                }
                return p;
            case "LineString":
                LineString ls = factory.createLineString();
                if(usable_coordinates.length > 1)
                {
                    ls = factory.createLineString(usable_coordinates);
                }
                return ls;

                case "Polygon":
                    Polygon poly = factory.createPolygon();
                    if(usable_coordinates.length > 2 && coordsFormAPolygon(unfinished_coordinates))
                    {
                        LinearRing lr = factory.createLinearRing(usable_coordinates);
                        poly = factory.createPolygon(lr, null);
                    }
                    return poly;
            default:
                return null;
        }
    }

    private Coordinate[] geomCoorinatesToJTSCoordinates(List<List<Double>> geom_coordinates)
    {
        List<Coordinate> real_coordinates = new ArrayList<>();
        for(List<Double> coordinate : geom_coordinates)
        {
            if(coordinate.size() < 2) continue;
            Double x = coordinate.get(0);
            Double y = coordinate.get(1);
            if(x == null || y == null) continue;
            real_coordinates.add(new Coordinate(x, y));
        }

        return real_coordinates.toArray(new Coordinate[0]);
    }

    private Geometry buildRelationFromGeometry(String relationType, List<Member> members, GeometryFactory factory)
    {
        List<Geometry> memberGeometries = new ArrayList<>();

        for(Member single_member : members)
        {
            if ("way".equals(single_member.getType()))
            {
                Way member_way = waysById.get(single_member.getRef());
                if (member_way == null || member_way.getJTS() == null)
                {
                    continue;
                }

                Geometry member_geometry = member_way.getJTS();

                if ("building".equals(relationType))
                {
                    if ("outline".equals(single_member.getRole()))
                    {
                        memberGeometries.add(member_geometry);
                    }
                    else if ("part".equals(single_member.getRole()))
                    {
                        continue;
                    }
                    else
                    {
                        memberGeometries.add(member_geometry);
                    }
                }
                else
                {
                    memberGeometries.add(member_geometry);
                }
            }
        }

        if (memberGeometries.isEmpty())
        {
            return null;
        }

        if ("multipolygon".equals(relationType))
        {
            List<Polygon> polygons = new ArrayList<>();

            LineMerger merger = new LineMerger();
            for(Geometry single_mg : memberGeometries)
            {
                if (single_mg instanceof Polygon)
                {
                    polygons.add((Polygon) single_mg);
                }
                else if (single_mg instanceof LineString)
                {
                    merger.add(single_mg);
                }
            }

            Collection<?> merged_line_string = merger.getMergedLineStrings();
            for(Object obj : merged_line_string)
            {
                LineString ls = (LineString) obj;
                if (ls.isClosed() && ls.getNumPoints() > 3)
                {
                    polygons.add(factory.createPolygon(ls.getCoordinateSequence()));
                }
            }

            if (!polygons.isEmpty())
            {
                MultiPolygon mp = factory.createMultiPolygon(polygons.toArray(new Polygon[0]));
                return factory.createGeometryCollection(new Geometry[]{ mp });
            }
        }

        return factory.createGeometryCollection(memberGeometries.toArray(new Geometry[0]));
    }


}
