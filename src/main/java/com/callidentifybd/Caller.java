package com.callidentifybd;

public class Caller {
    private final String phoneNumber;
    private final String name;
    private final String status;
    private final String carrier;
    private final String country;

    public Caller(String phoneNumber, String name, String status,
                  String carrier, String country) {
        this.phoneNumber = phoneNumber;
        this.name = name;
        this.status = status;
        this.carrier = carrier;
        this.country = country;
    }

    public String getPhoneNumber() { return phoneNumber; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public String getCarrier() { return carrier; }
    public String getCountry() { return country; }
}
