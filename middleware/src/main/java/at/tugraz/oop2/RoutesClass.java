package at.tugraz.oop2;

import lombok.Data;

import java.util.List;
import lombok.AllArgsConstructor;
@AllArgsConstructor
@Data
public class RoutesClass {
    Double length;
    Double time;
    List<RoadClass> roads;
}
