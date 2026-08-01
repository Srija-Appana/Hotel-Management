package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Booking;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

public class DashboardController {

    @FXML private Label totalRoomsLabel, availableLabel, occupiedLabel, revenueLabel;
    @FXML private TableView<Booking> recentTable;
    @FXML private TableColumn<Booking, String> dColName, dColRoom, dColIn, dColOut, dColStatus;
    @FXML private TableColumn<Booking, Double> dColTotal;

    @FXML
    public void initialize() {
        dColName.setCellValueFactory(new PropertyValueFactory<>("name"));
        dColRoom.setCellValueFactory(new PropertyValueFactory<>("roomNo"));
        dColIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        dColOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        dColTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        dColStatus.setCellValueFactory(new PropertyValueFactory<>("payment"));
        loadStats();
    }

    @FXML
    private void handleRefresh() { loadStats(); }

    private void loadStats() {
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement()) {
            ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM rooms");
            if (rs.next()) totalRoomsLabel.setText(String.valueOf(rs.getInt(1)));

            ResultSet rs2 = s.executeQuery("SELECT COUNT(*) FROM rooms WHERE status='Available'");
            if (rs2.next()) availableLabel.setText(String.valueOf(rs2.getInt(1)));

            ResultSet rs3 = s.executeQuery("SELECT COUNT(*) FROM rooms WHERE status='Booked'");
            if (rs3.next()) occupiedLabel.setText(String.valueOf(rs3.getInt(1)));

            ResultSet rs4 = s.executeQuery("SELECT SUM(total) FROM bookings WHERE status='Checked-Out'");
            if (rs4.next()) revenueLabel.setText("Rs." + (int) rs4.getDouble(1));

            ObservableList<Booking> list = FXCollections.observableArrayList();
            ResultSet rs5 = s.executeQuery(
                "SELECT name,room_no,check_in,check_out,total,payment FROM bookings ORDER BY id DESC LIMIT 10");
            while (rs5.next()) {
                list.add(new Booking(
                    rs5.getString("name"), rs5.getString("room_no"),
                    rs5.getString("check_in"), rs5.getString("check_out"),
                    rs5.getDouble("total"), rs5.getString("payment")
                ));
            }
            recentTable.setItems(list);
        } catch (SQLException e) { e.printStackTrace(); }
    }
}