package at.tugraz.oop2;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Ranking {
    int amenity_ID;
    long score;
    int average_stars;
    long reviews_number;
    long distance;
    double overall_score;
}
