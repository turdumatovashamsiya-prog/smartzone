package com.smartzone.dto;

public class CheckoutForm {
    private String fullName;
    private String phone;
    private String city = "Бишкек";
    private String street;
    private String paymentMethod = "CARD";
    private String cardNumber;
    private String cardName;
    private String cardExpiry;
    private String cardCvv;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }
    public String getCardName() { return cardName; }
    public void setCardName(String cardName) { this.cardName = cardName; }
    public String getCardExpiry() { return cardExpiry; }
    public void setCardExpiry(String cardExpiry) { this.cardExpiry = cardExpiry; }
    public String getCardCvv() { return cardCvv; }
    public void setCardCvv(String cardCvv) { this.cardCvv = cardCvv; }

    /** Card data must never be shown again or stored: clear it before re-rendering the form. */
    public void clearCardData() {
        cardNumber = null;
        cardCvv = null;
        cardExpiry = null;
    }
}
