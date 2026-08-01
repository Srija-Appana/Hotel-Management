package com.hotel.model;

import javafx.beans.property.*;

public class Room {
    private StringProperty roomNo = new SimpleStringProperty();
    private StringProperty type   = new SimpleStringProperty();
    private BooleanProperty ac    = new SimpleBooleanProperty();
    private DoubleProperty price  = new SimpleDoubleProperty();
    private StringProperty status = new SimpleStringProperty();

    public Room(String roomNo, String type, boolean ac, double price, String status) {
        this.roomNo.set(roomNo);
        this.type.set(type);
        this.ac.set(ac);
        this.price.set(price);
        this.status.set(status);
    }

    public String getRoomNo()   { return roomNo.get(); }
    public String getType()     { return type.get(); }
    public boolean isAc()       { return ac.get(); }
    public double getPrice()    { return price.get(); }
    public String getStatus()   { return status.get(); }

    public StringProperty roomNoProperty()  { return roomNo; }
    public StringProperty typeProperty()    { return type; }
    public BooleanProperty acProperty()     { return ac; }
    public DoubleProperty priceProperty()   { return price; }
    public StringProperty statusProperty()  { return status; }
}