package at.tugraz.oop2;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@AllArgsConstructor
@Data
public class Routes {
    Double length;
    Double time;
    List<RoadData> roads;
//    List<Long> routes;
}
