package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.GenericHibernate;
import com.example.courseprifs.model.*;
import jakarta.persistence.EntityManagerFactory;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class UserForm implements Initializable {

    @FXML
    public RadioButton userRadio;
    @FXML
    public RadioButton restaurantRadio;
    @FXML
    public RadioButton clientRadio;
    @FXML
    public RadioButton driverRadio;
    @FXML
    public ToggleGroup Select;
    @FXML
    public TextField addressField;
    @FXML
    public TextField usernameField;
    @FXML
    public PasswordField passwordField;
    @FXML
    public TextField nameField;
    @FXML
    public TextField surnameField;
    @FXML
    public TextField phoneField;
    public Button updateButton;
    public ComboBox<VehicleType> comboTest;

    // Papildomi laukai vairuotojui
    public TextField licenceField;
    public DatePicker birthDatePicker;

    private EntityManagerFactory entityManagerFactory;
    private GenericHibernate genericHibernate;
    private User userForUpdate;
    private boolean isForUpdate;

    public void setData(EntityManagerFactory entityManagerFactory, User user, boolean isForUpdate) {
        this.entityManagerFactory = entityManagerFactory;
        this.genericHibernate = new GenericHibernate(entityManagerFactory);
        this.userForUpdate = user;
        this.isForUpdate = isForUpdate;
        fillUserDataForUpdate();
    }

    private void fillUserDataForUpdate() {
        if(userForUpdate != null && isForUpdate){
            usernameField.setText(userForUpdate.getLogin());
            passwordField.setText(userForUpdate.getPassword());
            nameField.setText(userForUpdate.getName());
            surnameField.setText(userForUpdate.getSurname());
            phoneField.setText(userForUpdate.getPhoneNumber());

            if (userForUpdate instanceof Driver driver) {
                addressField.setText(driver.getAddress());
                licenceField.setText(driver.getLicence());
                birthDatePicker.setValue(driver.getBDate());
                comboTest.setValue(driver.getVehicleType());
                driverRadio.setSelected(true);
            } else if (userForUpdate instanceof Restaurant restaurant) {
                addressField.setText(restaurant.getAddress());
                restaurantRadio.setSelected(true);
            } else if (userForUpdate instanceof BasicUser basicUser) {
                addressField.setText(basicUser.getAddress());
                clientRadio.setSelected(true);
            } else {
                userRadio.setSelected(true);
            }
            disableFields();
        } else {
            updateButton.setVisible(false);
        }
    }

    public void disableFields() {
        if (userRadio.isSelected()) {
            addressField.setDisable(true);
            licenceField.setDisable(true);
            birthDatePicker.setDisable(true);
            comboTest.setDisable(true);
        } else if (restaurantRadio.isSelected()) {
            addressField.setDisable(false);
            licenceField.setDisable(true);
            birthDatePicker.setDisable(true);
            comboTest.setDisable(true);
        } else if (clientRadio.isSelected()) {
            addressField.setDisable(false);
            licenceField.setDisable(true);
            birthDatePicker.setDisable(true);
            comboTest.setDisable(true);
        } else if (driverRadio.isSelected()) {
            addressField.setDisable(false);
            licenceField.setDisable(false);
            birthDatePicker.setDisable(false);
            comboTest.setDisable(false);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        disableFields();
        comboTest.getItems().addAll(VehicleType.values());
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                phoneField.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });
    }

    public void createNewUser() {
        // Validacija
        if (usernameField.getText().isBlank() || passwordField.getText().isBlank() ||
                nameField.getText().isBlank() || surnameField.getText().isBlank() ||
                phoneField.getText().isBlank()) {
            showError("Užpildykite visus privalomus laukus!");
            return;
        }

        if (userRadio.isSelected()) {
            User user = new User(
                    usernameField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText()
            );
            genericHibernate.create(user);
            showSuccess("User sukurtas sėkmingai!");

        } else if (restaurantRadio.isSelected()) {
            if (addressField.getText().isBlank()) {
                showError("Įveskite restorano adresą!");
                return;
            }
            Restaurant restaurant = new Restaurant(
                    usernameField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText(),
                    addressField.getText()
            );
            genericHibernate.create(restaurant);
            showSuccess("Restoranas sukurtas sėkmingai!");

        } else if (clientRadio.isSelected()) {
            // KLIENTAS (BasicUser)
            if (addressField.getText().isBlank()) {
                showError("Įveskite kliento adresą!");
                return;
            }
            BasicUser client = new BasicUser(
                    usernameField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText(),
                    addressField.getText()
            );
            genericHibernate.create(client);
            showSuccess("Klientas sukurtas sėkmingai!");

        } else if (driverRadio.isSelected()) {
            // VAIRUOTOJAS (Driver)
            if (addressField.getText().isBlank() || licenceField.getText().isBlank() ||
                    birthDatePicker.getValue() == null || comboTest.getValue() == null) {
                showError("Užpildykite visus vairuotojo laukus!");
                return;
            }
            Driver driver = new Driver(
                    usernameField.getText(),
                    passwordField.getText(),
                    nameField.getText(),
                    surnameField.getText(),
                    phoneField.getText(),
                    addressField.getText(),
                    licenceField.getText(),
                    birthDatePicker.getValue(),
                    comboTest.getValue()
            );
            genericHibernate.create(driver);
            showSuccess("Vairuotojas sukurtas sėkmingai!");
        }
    }

    public void updateUser(ActionEvent actionEvent) {
        if (userForUpdate == null) return;

        userForUpdate.setLogin(usernameField.getText());
        userForUpdate.setPassword(passwordField.getText());
        userForUpdate.setName(nameField.getText());
        userForUpdate.setSurname(surnameField.getText());
        userForUpdate.setPhoneNumber(phoneField.getText());

        if (userForUpdate instanceof Driver driver) {
            driver.setAddress(addressField.getText());
            driver.setLicence(licenceField.getText());
            driver.setBDate(birthDatePicker.getValue());
            driver.setVehicleType(comboTest.getValue());
        } else if (userForUpdate instanceof Restaurant restaurant) {
            restaurant.setAddress(addressField.getText());
        } else if (userForUpdate instanceof BasicUser basicUser) {
            basicUser.setAddress(addressField.getText());
        }

        genericHibernate.update(userForUpdate);
        showSuccess("Naudotojas atnaujintas sėkmingai!");
        updateButton.getScene().getWindow().hide();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Klaida");
        alert.setHeaderText("Nepavyko atlikti operacijos");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sėkmė");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}