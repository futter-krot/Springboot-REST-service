package at.tugraz.oop2;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RankingScore {
    double score;
    double distance;
    long amenityId;
    double average_stars;
    int review_count;
}
