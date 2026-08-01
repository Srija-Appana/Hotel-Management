package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Room;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.*;

public class RoomsController {

    @FXML private TextField roomNoField, priceField, searchField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private CheckBox acCheck;
    @FXML private Label statsLabel;
    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String>  colRoomNo, colType, colStatus;
    @FXML private TableColumn<Room, Boolean> colAc;
    @FXML private TableColumn<Room, Double>  colPrice;
    @FXML
private void handleClear() {
    clearFields();
}

    private ObservableList<Room> allRooms = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Add items to ComboBox in Java code
        typeCombo.getItems().addAll("Single", "Double", "Deluxe");

        colRoomNo.setCellValueFactory(new PropertyValueFactory<>("roomNo"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colAc.setCellValueFactory(new PropertyValueFactory<>("ac"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        typeCombo.getSelectionModel().selectFirst();
        loadRooms();
    }

    @FXML
    private void handleAddRoom() {
        String roomNo = roomNoField.getText().trim();
        String type   = typeCombo.getValue();
        boolean ac    = acCheck.isSelected();
        double price;

        if (roomNo.isEmpty()) {
            showAlert("Room number cannot be empty.");
            return;
        }
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException e) {
            showAlert("Enter a valid price.");
            return;
        }

        try (Connection c = DatabaseManager.getConnection();
             PreparedStatement ps = c.prepareStatement(
                "INSERT OR REPLACE INTO rooms(room_no,type,ac,price,status) VALUES(?,?,?,?,?)")) {
            ps.setString(1, roomNo);
            ps.setString(2, type);
            ps.setInt(3, ac ? 1 : 0);
            ps.setDouble(4, price);
            ps.setString(5, "Available");
            ps.executeUpdate();
            loadRooms();
            clearFields();
            showAlert("Room " + roomNo + " added successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase();
        ObservableList<Room> filtered = FXCollections.observableArrayList();
        for (Room r : allRooms) {
            if (r.getRoomNo().toLowerCase().contains(query)) {
                filtered.add(r);
            }
        }
        roomTable.setItems(filtered);
    }

    @FXML
    private void handleAvailableFilter() {
        ObservableList<Room> filtered = FXCollections.observableArrayList();
        for (Room r : allRooms) {
            if (r.getStatus().equals("Available")) {
                filtered.add(r);
            }
        }
        roomTable.setItems(filtered);
        statsLabel.setText("Showing Available: " + filtered.size());
    }

    @FXML
    private void handleShowAll() {
        roomTable.setItems(allRooms);
        updateStats();
    }

    private void loadRooms() {
        allRooms.clear();
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT * FROM rooms")) {
            while (rs.next()) {
                allRooms.add(new Room(
                    rs.getString("room_no"),
                    rs.getString("type"),
                    rs.getInt("ac") == 1,
                    rs.getDouble("price"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        roomTable.setItems(allRooms);
        updateStats();
    }

    private void updateStats() {
        long avail = allRooms.stream()
                             .filter(r -> r.getStatus().equals("Available"))
                             .count();
        statsLabel.setText("Available: " + avail +
                           "  Occupied: " + (allRooms.size() - avail));
    }

    private void clearFields() {
        roomNoField.clear();
        priceField.clear();
        acCheck.setSelected(false);
        typeCombo.getSelectionModel().selectFirst();
    }

    private void showAlert(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }
}