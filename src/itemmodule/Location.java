package itemmodule;

public class Location {
    private String place;
    private String landmark;

    public Location() {

    }

    public Location(String place, String landmark) {
        this.place = place;
        this.landmark = landmark;
    }

    public String getPlace() {
        return place;
    }

    public void setPlace(String place) {
        this.place = place;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }

    @Override
    public String toString() {
        return "Place: " + place +
                "\nLandmark: " + landmark;
    }
}
