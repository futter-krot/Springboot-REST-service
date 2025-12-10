package at.tugraz.oop2;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Value;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({ "id", "userName", "comment", "stars" })
public class LoadReview {
    long id;
    String userName;
    String comment;
    Integer stars;
    String date;


    @JsonCreator
    public LoadReview(@JsonProperty(value = "userName", required = false) String userName,
                      @JsonProperty(value = "comment",required = false) String comment,
                      @JsonProperty(value = "stars", required = false) Integer stars)
    {
        this.id = getId();
        this.userName = userName;
        this.comment = comment;
        this.stars = stars;
        LocalDate date = LocalDate.now();
        this.date = date.toString();
    }
}
