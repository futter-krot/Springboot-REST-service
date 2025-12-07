package at.tugraz.oop2;

import lombok.Getter;
import lombok.Setter;
import org.geotools.geometry.jts.JTS;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.Point;

import java.util.Map;
import java.util.HashMap;

class cls_node implements AmenityData
{
    private Geometry geometry;
    private Map<String, String> tags = new HashMap<>();
    private long id;
    private String name;
    private String type;
//    @Getter
//    private long[] child_ids;
//    @Setter
//    private boolean referenced;

    public cls_node(long id_, Geometry geometry_, Map<String, String> tags_, String name_,
                    String type_)
    {
        id = id_;
        geometry = geometry_;
        tags = tags_;
        name = name_;
        type = type_;
//        child_ids = child_ids_;
//        referenced = referenced_;
    }

    public cls_node()
    {

    }

    @Override
    public long getId()
    {
        return id;
    }

    @Override
    public Map<String, String> getTags()
    {
        return tags;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getAmenityType()
    {
        return type;
    }

    @Override
    public Geometry getGeometry()
    {
        return geometry;
    }

    //    public void setReferenced(boolean referenced) {this.referenced = referenced;}
}
