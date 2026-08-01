package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Booking;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BookingController {

    @FXML private TextField nameField, contactField, emailField,
                            discountField, searchCustomer,
                            checkInField, checkOutField;
    @FXML private ComboBox<String> roomCombo, paymentCombo, checkoutCombo;
    @FXML private CheckBox foodCheck, laundryCheck;
    @FXML private Label billLabel;
    @FXML private TableView<Booking> bookingTable;
    @FXML private TableColumn<Booking, String> bColName, bColRoom,
                                               bColCheckIn, bColCheckOut;

    private ObservableList<Booking> allBookings = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        paymentCombo.getItems().addAll("Cash", "Card", "UPI");
        bColName.setCellValueFactory(new PropertyValueFactory<>("name"));
        bColRoom.setCellValueFactory(new PropertyValueFactory<>("roomNo"));
        bColCheckIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        bColCheckOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        loadAvailableRooms();
        loadActiveBookings();
    }

    @FXML
    private void handleBook() {
        String name     = nameField.getText().trim();
        String contact  = contactField.getText().trim();
        String email    = emailField.getText().trim();
        String room     = roomCombo.getValue();
        String inStr    = checkInField.getText().trim();
        String outStr   = checkOutField.getText().trim();
        String payment  = paymentCombo.getValue();

        if (name.isEmpty() || contact.isEmpty() || room == null
                || inStr.isEmpty() || outStr.isEmpty() || payment == null) {
            showAlert("Please fill all required fields.");
            return;
        }

        LocalDate in, out;
        try {
            in  = LocalDate.parse(inStr);
            out = LocalDate.parse(outStr);
        } catch (Exception e) {
            showAlert("Date format must be YYYY-MM-DD. Example: 2026-04-14");
            return;
        }

        if (!out.isAfter(in)) {
            showAlert("Check-out must be after check-in.");
            return;
        }

        long days        = ChronoUnit.DAYS.between(in, out);
        double roomPrice = getRoomPrice(room);
        double discount  = parseDiscount();
        double extra     = (foodCheck.isSelected() ? 500 : 0)
                         + (laundryCheck.isSelected() ? 200 : 0);
        double total = (roomPrice * days + extra * days) * (1 - discount / 100.0);

        try (Connection c = DatabaseManager.getConnection()) {
            PreparedStatement ps = c.prepareStatement(
                "INSERT INTO bookings(name,contact,email,room_no,check_in," +
                "check_out,payment,discount,food,laundry,total,status) " +
                "VALUES(?,?,?,?,?,?,?,?,?,?,?,'Active')");
            ps.setString(1, name);
            ps.setString(2, contact);
            ps.setString(3, email);
            ps.setString(4, room);
            ps.setString(5, inStr);
            ps.setString(6, outStr);
            ps.setString(7, payment);
            ps.setDouble(8, discount);
            ps.setInt(9, foodCheck.isSelected() ? 1 : 0);
            ps.setInt(10, laundryCheck.isSelected() ? 1 : 0);
            ps.setDouble(11, total);
            ps.executeUpdate();

            PreparedStatement upd = c.prepareStatement(
                "UPDATE rooms SET status='Booked' WHERE room_no=?");
            upd.setString(1, room);
            upd.executeUpdate();

            showAlert("Booking confirmed!\nDays: " + days + "\nTotal: Rs." + total);
            loadAvailableRooms();
            loadActiveBookings();
            clearBookingFields();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleCustomerSearch() {
        String q = searchCustomer.getText().toLowerCase();
        ObservableList<Booking> filtered = FXCollections.observableArrayList();
        for (Booking b : allBookings) {
            if (b.getName().toLowerCase().contains(q)) filtered.add(b);
        }
        bookingTable.setItems(filtered);
    }

    @FXML
    private void handleCheckout() {
        String room = checkoutCombo.getValue();
        if (room == null) { showAlert("Select a room to checkout."); return; }

        try (Connection c = DatabaseManager.getConnection()) {
            PreparedStatement ps = c.prepareStatement(
                "SELECT total FROM bookings WHERE room_no=? AND status='Active'");
            ps.setString(1, room);
            ResultSet rs = ps.executeQuery();
            double bill = rs.next() ? rs.getDouble("total") : 0;
            billLabel.setText("Bill: Rs." + bill);

            PreparedStatement upd = c.prepareStatement(
                "UPDATE bookings SET status='Checked-Out' WHERE room_no=? AND status='Active'");
            upd.setString(1, room);
            upd.executeUpdate();

            PreparedStatement freeRoom = c.prepareStatement(
                "UPDATE rooms SET status='Available' WHERE room_no=?");
            freeRoom.setString(1, room);
            freeRoom.executeUpdate();

            showAlert("Checkout successful! Bill: Rs." + bill);
            loadAvailableRooms();
            loadActiveBookings();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadAvailableRooms() {
        roomCombo.getItems().clear();
        checkoutCombo.getItems().clear();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement()) {
            ResultSet rs = s.executeQuery("SELECT room_no FROM rooms WHERE status='Available'");
            while (rs.next()) roomCombo.getItems().add(rs.getString("room_no"));
            ResultSet rs2 = s.executeQuery("SELECT room_no FROM rooms WHERE status='Booked'");
            while (rs2.next()) checkoutCombo.getItems().add(rs2.getString("room_no"));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void loadActiveBookings() {
        allBookings.clear();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                "SELECT name,room_no,check_in,check_out,total,payment FROM bookings WHERE status='Active'")) {
            while (rs.next()) {
                allBookings.add(new Booking(
                    rs.getString("name"), rs.getString("room_no"),
                    rs.getString("check_in"), rs.getString("check_out"),
                    rs.getDouble("total"), rs.getString("payment")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        bookingTable.setItems(allBookings);
    }

    private double getRoomPrice(String roomNo) {
        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "SELECT price FROM rooms WHERE room_no=?")) {
            ps.setString(1, roomNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("price");
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    private double parseDiscount() {
        try { return Double.parseDouble(discountField.getText().trim()); }
        catch (Exception e) { return 0; }
    }

    private void clearBookingFields() {
        nameField.clear(); contactField.clear(); emailField.clear();
        discountField.clear(); checkInField.clear(); checkOutField.clear();
        roomCombo.setValue(null); paymentCombo.setValue(null);
        foodCheck.setSelected(false); laundryCheck.setSelected(false);
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}