package at.tugraz.oop2;

import lombok.Data;
import lombok.Value;

@Data
@Value
public class Landuse {
    String type;
    Double area;
    Double share;

}
