package com.hotel.model;

import javafx.beans.property.*;

public class Booking {
    private StringProperty name     = new SimpleStringProperty();
    private StringProperty roomNo   = new SimpleStringProperty();
    private StringProperty checkIn  = new SimpleStringProperty();
    private StringProperty checkOut = new SimpleStringProperty();
    private DoubleProperty total    = new SimpleDoubleProperty();
    private StringProperty payment  = new SimpleStringProperty();

    public Booking(String name, String roomNo, String checkIn,
                   String checkOut, double total, String payment) {
        this.name.set(name);
        this.roomNo.set(roomNo);
        this.checkIn.set(checkIn);
        this.checkOut.set(checkOut);
        this.total.set(total);
        this.payment.set(payment);
    }

    public String getName()     { return name.get(); }
    public String getRoomNo()   { return roomNo.get(); }
    public String getCheckIn()  { return checkIn.get(); }
    public String getCheckOut() { return checkOut.get(); }
    public double getTotal()    { return total.get(); }
    public String getPayment()  { return payment.get(); }

    public StringProperty nameProperty()     { return name; }
    public StringProperty roomNoProperty()   { return roomNo; }
    public StringProperty checkInProperty()  { return checkIn; }
    public StringProperty checkOutProperty() { return checkOut; }
    public DoubleProperty totalProperty()    { return total; }
    public StringProperty paymentProperty()  { return payment; }
}