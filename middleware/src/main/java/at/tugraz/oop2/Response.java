package at.tugraz.oop2;

import java.util.List;
import java.util.Map;

public class Response {
    private List<?> entries;
    private Map<String, Integer> paging;



    public Response(List<?> entries, Map<String, Integer> paging) {
        this.entries = entries;
        this.paging = paging;

    }
     public List<?> getEntries() {
        return entries;
    }

    public Map<String, Integer> getPaging() {
        return paging;
    }


}
