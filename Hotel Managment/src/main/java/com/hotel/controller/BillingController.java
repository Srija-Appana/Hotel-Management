package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Booking;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

public class BillingController {

    @FXML private Label totalRevenueLabel, totalBookingsLabel, avgBillLabel;
    @FXML private TextField searchField;
    @FXML private TableView<Booking> billingTable;
    @FXML private TableColumn<Booking, String> bColName, bColRoom, bColIn, bColOut, bColPayment;
    @FXML private TableColumn<Booking, Double> bColTotal;

    private ObservableList<Booking> allRecords = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        bColName.setCellValueFactory(new PropertyValueFactory<>("name"));
        bColRoom.setCellValueFactory(new PropertyValueFactory<>("roomNo"));
        bColIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        bColOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        bColPayment.setCellValueFactory(new PropertyValueFactory<>("payment"));
        bColTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        loadBilling();
    }

    @FXML
    private void handleRefresh() { loadBilling(); }

    @FXML
    private void handleSearch() {
        String q = searchField.getText().toLowerCase();
        ObservableList<Booking> filtered = FXCollections.observableArrayList();
        for (Booking b : allRecords) {
            if (b.getName().toLowerCase().contains(q)) filtered.add(b);
        }
        billingTable.setItems(filtered);
    }

    private void loadBilling() {
        allRecords.clear();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement()) {
            ResultSet rs = s.executeQuery(
                "SELECT name,room_no,check_in,check_out,total,payment FROM bookings WHERE status='Checked-Out'");
            while (rs.next()) {
                allRecords.add(new Booking(
                    rs.getString("name"), rs.getString("room_no"),
                    rs.getString("check_in"), rs.getString("check_out"),
                    rs.getDouble("total"), rs.getString("payment")
                ));
            }

            double totalRev = allRecords.stream().mapToDouble(Booking::getTotal).sum();
            int count = allRecords.size();
            double avg = count > 0 ? totalRev / count : 0;

            totalRevenueLabel.setText("Rs." + (int) totalRev);
            totalBookingsLabel.setText(String.valueOf(count));
            avgBillLabel.setText("Rs." + (int) avg);
        } catch (SQLException e) { e.printStackTrace(); }
        billingTable.setItems(allRecords);
    }
}