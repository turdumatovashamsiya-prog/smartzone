package com.smartzone.model;

import java.util.Objects;

/** A saved delivery address. One user has many addresses (1:N users -> addresses). */
public class Address {
    private Long id;
    private long userId;
    private String title;
    private String city;
    private String street;
    private boolean defaultAddress;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title == null ? null : title.trim(); }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city == null ? null : city.trim(); }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street == null ? null : street.trim(); }

    public boolean isDefaultAddress() { return defaultAddress; }
    public void setDefaultAddress(boolean defaultAddress) { this.defaultAddress = defaultAddress; }

    /** The text written into an order: "Бишкек, ул. Киевская 1". */
    public String getFullText() { return city + ", " + street; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Address other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() { return "Address{" + id + ", " + title + ": " + getFullText() + "}"; }
}
