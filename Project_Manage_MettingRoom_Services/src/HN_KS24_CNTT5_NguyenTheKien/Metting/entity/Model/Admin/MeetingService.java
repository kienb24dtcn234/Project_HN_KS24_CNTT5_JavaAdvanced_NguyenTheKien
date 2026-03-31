package HN_KS24_CNTT5_NguyenTheKien.Metting.entity.Model.Admin;

public class MeetingService {

    private int id;
    private String name;
    private double unitPrice;
    private String status; // ACTIVE / INACTIVE

    public MeetingService() {
    }

    public MeetingService(int id, String name, double unitPrice, String status) {
        this.id = id;
        this.name = name;
        this.unitPrice = unitPrice;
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

    public double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
