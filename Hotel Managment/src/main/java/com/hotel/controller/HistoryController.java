package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Booking;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

public class HistoryController {

    @FXML private TableView<Booking> historyTable;
    @FXML private TableColumn<Booking, String> hColName, hColRoom,
                                               hColIn, hColOut, hColPayment;
    @FXML private TableColumn<Booking, Double> hColTotal;
    @FXML private TextField searchField;
    @FXML private Label countLabel;

    private ObservableList<Booking> allHistory = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        hColName.setCellValueFactory(new PropertyValueFactory<>("name"));
        hColRoom.setCellValueFactory(new PropertyValueFactory<>("roomNo"));
        hColIn.setCellValueFactory(new PropertyValueFactory<>("checkIn"));
        hColOut.setCellValueFactory(new PropertyValueFactory<>("checkOut"));
        hColPayment.setCellValueFactory(new PropertyValueFactory<>("payment"));
        hColTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        loadHistory();
    }

    @FXML
    private void handleSearch() {
        String q = searchField.getText().toLowerCase();
        ObservableList<Booking> filtered = FXCollections.observableArrayList();
        for (Booking b : allHistory) {
            if (b.getName().toLowerCase().contains(q)) filtered.add(b);
        }
        historyTable.setItems(filtered);
        countLabel.setText("Total records: " + filtered.size());
    }

    private void loadHistory() {
        allHistory.clear();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(
                "SELECT name,room_no,check_in,check_out,total,payment FROM bookings WHERE status='Checked-Out'")) {
            while (rs.next()) {
                allHistory.add(new Booking(
                    rs.getString("name"), rs.getString("room_no"),
                    rs.getString("check_in"), rs.getString("check_out"),
                    rs.getDouble("total"), rs.getString("payment")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        historyTable.setItems(allHistory);
        countLabel.setText("Total records: " + allHistory.size());
    }
}