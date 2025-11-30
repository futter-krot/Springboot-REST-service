package at.tugraz.oop2;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Value;

import java.time.LocalDate;

@Value
@Data
@AllArgsConstructor
public class LoadReview {
    long id;
    String userName;
    String comment;
    int stars;
    LocalDate localDate;

    @JsonCreator
    public LoadReview(@JsonProperty("userName") String userName, @JsonProperty("comment") String comment,
                      @JsonProperty("stars") int stars)
    {
        this.id = 1;
        this.userName = userName;
        this.comment = comment;
        this.stars = stars;
        this.localDate = LocalDate.now();
    }
}
