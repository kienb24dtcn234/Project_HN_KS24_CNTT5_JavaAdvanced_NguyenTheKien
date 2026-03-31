package HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model;

public class Room {

    private int id;
    private String name;
    private int capacity;
    private String location;
    private String note;
    private String status;
    private double price;
    private String type; // VIP / NORMAL / TRAINING ...

    public Room() {
    }

    public Room(int id, String name, int capacity, String location, String note, String status) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.location = location;
        this.note = note;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

}
