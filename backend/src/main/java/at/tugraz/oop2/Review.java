package at.tugraz.oop2;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Review_ {
    long amenity_id;
    long review_id;
    String username;
    String comment;
    int stars;
    String date;
}
