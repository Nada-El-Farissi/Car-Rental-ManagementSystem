import java.time.LocalDateTime;

public class Car {

    private final int id;
    private String brand;
    private String model;
    private String status;
    private Integer costPerDay;
    private Integer customerId;
    private LocalDateTime lastRentDate;
    private String renterName;

    public Car(int id, String brand, String model,
               String status, Integer costPerDay,
               Integer customerId, LocalDateTime lastRentDate) {
        this(id, brand, model, status, costPerDay,
                customerId, lastRentDate, null);
    }

    public Car(int id, String brand, String model,
               String status, Integer costPerDay,
               Integer customerId, LocalDateTime lastRentDate,
               String renterName) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.status = status;
        setCostPerDay(costPerDay);
        this.customerId = customerId;
        this.lastRentDate = lastRentDate;
        this.renterName = renterName;
    }

    // Getters

    public int getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public String getStatus() {
        return status;
    }

    public Integer getCostPerDay() {
        return costPerDay;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public LocalDateTime getLastRentDate() {
        return lastRentDate;
    }

    public String getRenterName() {
        return renterName;
    }

    // Setters

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCostPerDay(Integer costPerDay) {
        if (costPerDay != null && costPerDay <= 0) {
            throw new IllegalArgumentException(
                    "Cost per day must be positive.");
        }

        this.costPerDay = costPerDay;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public void setLastRentDate(LocalDateTime lastRentDate) {
        this.lastRentDate = lastRentDate;
    }

    public void setRenterName(String renterName) {
        this.renterName = renterName;
    }
}