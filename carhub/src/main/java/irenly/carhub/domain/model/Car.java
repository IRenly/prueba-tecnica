package irenly.carhub.domain.model;

import java.time.Instant;

public class Car {
    private Long id;
    private Long userId;
    private String brand;
    private String model;
    private int year;
    private String licensePlate; // desacoplado de BD
    private String color;
    private Instant createdAt;

    public Car(Long id, Long userId, String brand, String model, int year, String licensePlate, String color, Instant createdAt) {
        this.id = id;
        this.userId = userId;
        this.brand = brand;
        this.model = model;
        this.year = year;
        this.licensePlate = licensePlate;
        this.color = color;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getLicensePlate() { return licensePlate; }
    public String getColor() { return color; }
    public Instant getCreatedAt() { return createdAt; }
}


