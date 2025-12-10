//package at.tugraz.oop2;
//
//import java.util.List;
//
//public class Geom {
//    private String type;
//    private List<List<Double>> coordinate;
//    private Crs crs;
//
//    public Geom(String type, List<List<Double>> coordinate , Crs crs) {
//        this.type = type;
//        this.crs = crs;
//        this.coordinate = coordinate;
//    }
//
//    public String getType() { return type; }
//    public List<List<Double>>  getCoordinates() { return coordinate;}
//    public Crs getCrs() { return crs; }
//
//
//    public static class Crs {
//        private String type;
//        private Properties properties;
//
//        public Crs(String type, Properties properties) {
//            this.type = type;
//            this.properties = properties;
//        }
//
//        public String getType() { return type; }
//        public Properties getProperties() { return properties; }
//
//
//        public static class Properties {
//            private String name;
//
//            public Properties(String type) {
//            this.name = type;
//
//            }
//
//            public String getName() { return name; }
//        }
//    }
//}


// ABANDON THIS FILE, WE USE GEOMETRY JTS INSTEAD