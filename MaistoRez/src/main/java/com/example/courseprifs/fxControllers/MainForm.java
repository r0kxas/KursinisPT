package com.example.courseprifs.fxControllers;

import com.example.courseprifs.HelloApplication;
import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.*;
import jakarta.persistence.EntityManagerFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class MainForm implements Initializable {


    // <editor-fold desc="User Management UI Controls">

    @FXML public Tab userTab;
    @FXML public TableView<UserTableParameters> userTable;
    @FXML public TableColumn<UserTableParameters, Integer> idCol;
    @FXML public TableColumn<UserTableParameters, String> userTypeCol;
    @FXML public TableColumn<UserTableParameters, String> loginCol;
    @FXML public TableColumn<UserTableParameters, String> passwordCol;
    @FXML public TableColumn<UserTableParameters, String> nameCol;
    @FXML public TableColumn<UserTableParameters, String> surnameCol;
    @FXML public TableColumn<UserTableParameters, String> addressCol;
    @FXML public TableColumn<UserTableParameters, String> phoneNumberCol;
    @FXML public TableColumn<UserTableParameters, Void> dummyCol;

    // </editor-fold>

    // <editor-fold desc="Alternative User Management Tab">


    @FXML public ListView<User> userListField;
    @FXML public Tab altTab;

    // </editor-fold>

    // <editor-fold desc="Order Management UI">
    // ======================================================================

    public ListView<FoodOrder> ordersList;
    public TextField titleField;
    public ComboBox<BasicUser> clientList;
    public TextField priceField;
    public ComboBox<Restaurant> restaurantField;
    public ListView<BasicUser> basicUserList;
    public ComboBox<OrderStatus> orderStatusField;
    public ComboBox<OrderStatus> filterStatus;
    public ComboBox<BasicUser> filterClients;
    public DatePicker filterFrom;
    public DatePicker filterTo;
    public ListView<Cuisine> foodList;
    public Tab managementTab;

    // </editor-fold>

    // <editor-fold desc="Cuisine Management UI">
    // ======================================================================

    public TextField titleCuisineField;
    public ListView<Restaurant> restaurantList;
    public TextField cuisinePriceField;
    public CheckBox isDeadly;
    public CheckBox isVegan;
    public ListView<Cuisine> cuisineList;
    public Tab foodTab;
    public ListView<IngredientType> allIngredientsList;
    public ListView<IngredientType> selectedIngredientsList;
    public Button addIngredientBtn;
    public Button removeIngredientBtn;

    // </editor-fold>

    // <editor-fold desc="Admin Chat Management UI">
    // ======================================================================

    public ListView<Chat> allChats;
    public ListView<Review> chatMessages;
    public Tab chatTab;

    // </editor-fold>

    // <editor-fold desc="Internal State & Data">

    @FXML public TabPane tabsPane;

    private ObservableList<UserTableParameters> data = FXCollections.observableArrayList();
    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;
    private User currentUser;

    // </editor-fold>

    // <editor-fold desc="Initialization">
    // ======================================================================

    @Override
    public void initialize(URL location, ResourceBundle resources) {

        userTable.setEditable(true);

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        userTypeCol.setCellValueFactory(new PropertyValueFactory<>("userType"));
        loginCol.setCellValueFactory(new PropertyValueFactory<>("login"));

        passwordCol.setCellValueFactory(new PropertyValueFactory<>("password"));
        passwordCol.setCellFactory(TextFieldTableCell.forTableColumn());
        passwordCol.setOnEditCommit(event -> {
            event.getRowValue().setPassword(event.getNewValue());
            User u = customHibernate.getEntityById(User.class, event.getRowValue().getId());
            u.setPassword(event.getNewValue());
            customHibernate.update(u);
        });

        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        nameCol.setOnEditCommit(event -> {
            event.getRowValue().setName(event.getNewValue());
            User u = customHibernate.getEntityById(User.class, event.getRowValue().getId());
            u.setName(event.getNewValue());
            customHibernate.update(u);
        });

        phoneNumberCol.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        phoneNumberCol.setCellFactory(TextFieldTableCell.forTableColumn());
        phoneNumberCol.setOnEditCommit(event -> {
            event.getRowValue().setPhoneNumber(event.getNewValue());
            User u = customHibernate.getEntityById(User.class, event.getRowValue().getId());
            u.setPhoneNumber(event.getNewValue());
            customHibernate.update(u);
        });

        surnameCol.setCellValueFactory(new PropertyValueFactory<>("surname"));
        surnameCol.setCellFactory(TextFieldTableCell.forTableColumn());
        surnameCol.setOnEditCommit(event -> {
            event.getRowValue().setSurname(event.getNewValue());
            User u = customHibernate.getEntityById(User.class, event.getRowValue().getId());
            u.setSurname(event.getNewValue());
            customHibernate.update(u);
        });

        dummyCol.setCellFactory(column -> new TableCell<>() {
            private final Button deleteBtn = new Button("Delete");

            {
                deleteBtn.setOnAction(e -> {
                    UserTableParameters sel = getTableView().getItems().get(getIndex());

                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                            "Delete this user?", ButtonType.YES, ButtonType.NO);

                    alert.showAndWait();
                    if (alert.getResult() == ButtonType.YES) {
                        customHibernate.delete(User.class, sel.getId());
                        reloadTableData();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });
    }

    // </editor-fold>

    // <editor-fold desc="General Data Setup">
    // ======================================================================

    public void setData(EntityManagerFactory emf, User user) {
        this.entityManagerFactory = emf;
        this.currentUser = user;
        this.customHibernate = new CustomHibernate(emf);
        setUserFormVisibility();
        reloadTableData();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText("Invalid data");
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void setUserFormVisibility() {
        if (currentUser instanceof Restaurant) {
            tabsPane.getTabs().remove(altTab);
        }
    }

    // </editor-fold>

    // <editor-fold desc="Reload Data Based on Selected Tab">
    // ======================================================================

    public void reloadTableData() {

        if (userTab.isSelected()) {
            userTable.getItems().clear();
            data.clear();

            List<User> users = customHibernate.getAllRecords(User.class);
            for (User u : users) {
                UserTableParameters r = new UserTableParameters();
                r.setId(u.getId());
                r.setLogin(u.getLogin());
                r.setPassword(u.getPassword());
                r.setName(u.getName());
                r.setSurname(u.getSurname());
                r.setUserType(u.getClass().getSimpleName());
                r.setPhoneNumber(u.getPhoneNumber());

                if (u instanceof BasicUser b) r.setAddress(b.getAddress());
                if (u instanceof Restaurant r2) r.setAddress(r2.getAddress());
                if (u instanceof Driver d) r.setAddress(d.getAddress());

                data.add(r);
            }

            userTable.getItems().addAll(data);
        }

        else if (managementTab.isSelected()) {
            clearAllOrderFields();
            ordersList.getItems().addAll(getFoodOrders());

            clientList.getItems().addAll(customHibernate.getAllRecords(BasicUser.class));
            basicUserList.getItems().addAll(customHibernate.getAllRecords(BasicUser.class));
            restaurantField.getItems().addAll(customHibernate.getAllRecords(Restaurant.class));
            orderStatusField.getItems().setAll(OrderStatus.values());

            filterStatus.getItems().clear();
            filterStatus.getItems().add(null);
            filterStatus.getItems().addAll(OrderStatus.values());

            filterClients.getItems().clear();
            filterClients.getItems().add(null);
            filterClients.getItems().addAll(customHibernate.getAllRecords(BasicUser.class));
        }

        else if (altTab.isSelected()) {
            userListField.getItems().setAll(customHibernate.getAllRecords(User.class));
        }

        else if (foodTab.isSelected()) {
            clearAllCuisineFields();
            restaurantList.getItems().addAll(customHibernate.getAllRecords(Restaurant.class));
            allIngredientsList.getItems().setAll(IngredientType.values());
        }

        else if (chatTab.isSelected()) {
            allChats.getItems().setAll(customHibernate.getAllRecords(Chat.class));
        }
    }

    // </editor-fold>

    // <editor-fold desc="User Management">

    public void addUser(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("user-form.fxml"));
        Parent parent = loader.load();
        UserForm form = loader.getController();
        form.setData(entityManagerFactory, null, false);

        Stage st = new Stage();
        st.initModality(Modality.APPLICATION_MODAL);
        st.setScene(new Scene(parent));
        st.showAndWait();
    }

    public void loadUser(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("user-form.fxml"));
        Parent parent = loader.load();
        UserForm form = loader.getController();

        User selected = userListField.getSelectionModel().getSelectedItem();
        form.setData(entityManagerFactory, selected, true);

        Stage st = new Stage();
        st.initModality(Modality.APPLICATION_MODAL);
        st.setScene(new Scene(parent));
        st.showAndWait();
    }

    public void deleteUser() {
        User s = userListField.getSelectionModel().getSelectedItem();
        customHibernate.delete(User.class, s.getId());
    }

    public static boolean isNumeric(String s) {
        try { Double.parseDouble(s); return true; }
        catch (Exception e) { return false; }
    }

    // </editor-fold>

    // <editor-fold desc="Order Management">
    // ======================================================================

    private List<FoodOrder> getFoodOrders() {
        if (currentUser instanceof Restaurant r)
            return customHibernate.getRestaurantOrders(r);
        return customHibernate.getAllRecords(FoodOrder.class);
    }

    public void createOrder() {

        if (titleField.getText().isBlank()) { showError("Order name cannot be empty"); return; }
        if (!isNumeric(priceField.getText())) { showError("Price must be a number"); return; }
        if (clientList.getValue() == null) { showError("Select client"); return; }
        if (restaurantField.getValue() == null) { showError("Select restaurant"); return; }

        FoodOrder o = new FoodOrder(
                titleField.getText(),
                Double.parseDouble(priceField.getText()),
                clientList.getValue(),
                foodList.getSelectionModel().getSelectedItems(),
                restaurantField.getValue()
        );

        o.setOrderStatus(orderStatusField.getValue() != null ?
                orderStatusField.getValue() : OrderStatus.PENDING);

        customHibernate.create(o);
        fillOrderLists();
    }

    public void updateOrder() {
        FoodOrder o = ordersList.getSelectionModel().getSelectedItem();
        o.setRestaurant(restaurantField.getSelectionModel().getSelectedItem());
        o.setName(titleField.getText());
        o.setPrice(Double.valueOf(priceField.getText()));
        o.setOrderStatus(orderStatusField.getValue());
        o.setBuyer(clientList.getSelectionModel().getSelectedItem());

        customHibernate.update(o);
        fillOrderLists();
    }

    public void deleteOrder() {
        FoodOrder s = ordersList.getSelectionModel().getSelectedItem();
        customHibernate.delete(FoodOrder.class, s.getId());
        fillOrderLists();
    }

    private void fillOrderLists() {
        ordersList.getItems().clear();
        ordersList.getItems().addAll(getFoodOrders());
    }

    public void loadOrderInfo() {
        FoodOrder o = ordersList.getSelectionModel().getSelectedItem();
        if (o == null) return;

        titleField.setText(o.getName());
        priceField.setText(o.getPrice().toString());

        clientList.getItems().stream()
                .filter(c -> c.getId() == o.getBuyer().getId())
                .findFirst().ifPresent(c -> clientList.getSelectionModel().select(c));

        restaurantField.getItems().stream()
                .filter(r -> r.getId() == o.getRestaurant().getId())
                .findFirst().ifPresent(r -> restaurantField.getSelectionModel().select(r));

        orderStatusField.getSelectionModel().select(o.getOrderStatus());
    }

    public void filterOrders() {
        List<FoodOrder> filtered = customHibernate.getFilteredOrders(
                filterStatus.getSelectionModel().getSelectedItem(),
                filterClients.getSelectionModel().getSelectedItem(),
                filterFrom.getValue(),
                filterTo.getValue(),
                (currentUser instanceof Restaurant r ? r : null)
        );

        ordersList.getItems().setAll(filtered);
    }

    private void clearAllOrderFields() {
        ordersList.getItems().clear();
        basicUserList.getItems().clear();
        clientList.getItems().clear();
        restaurantField.getItems().clear();
        titleField.clear();
        priceField.clear();
    }

    // </editor-fold>

    // <editor-fold desc="Cuisine Management">


    public void createNewMenuItem(ActionEvent e) {
        if (!isNumeric(cuisinePriceField.getText())) { showError("Price must be a number"); return; }
        if (titleCuisineField.getText().isBlank()) { showError("Enter dish name"); return; }
        if (restaurantList.getSelectionModel().getSelectedItem() == null) { showError("Select restaurant"); return; }

        Cuisine c = new Cuisine();
        c.setName(titleCuisineField.getText());
        c.setPrice(Double.parseDouble(cuisinePriceField.getText()));
        c.setSpicy(isDeadly.isSelected());
        c.setVegan(isVegan.isSelected());
        c.setRestaurant(restaurantList.getSelectionModel().getSelectedItem());

        c.getIngredientsList().clear();
        c.getIngredientsList().addAll(selectedIngredientsList.getItems());

        customHibernate.create(c);
        loadRestaurantCuisineList();
    }

    public void updateMenuItem(ActionEvent e) {
        Cuisine c = cuisineList.getSelectionModel().getSelectedItem();
        if (c == null) return;

        c.setName(titleCuisineField.getText());
        c.setPrice(Double.parseDouble(cuisinePriceField.getText()));
        c.setSpicy(isDeadly.isSelected());
        c.setVegan(isVegan.isSelected());

        c.getIngredientsList().clear();
        c.getIngredientsList().addAll(selectedIngredientsList.getItems());

        customHibernate.update(c);
        loadRestaurantCuisineList();
    }

    public void loadRestaurantCuisine() {
        Cuisine c = cuisineList.getSelectionModel().getSelectedItem();
        if (c == null) return;

        titleCuisineField.setText(c.getName());
        cuisinePriceField.setText(c.getPrice().toString());
        isDeadly.setSelected(c.isSpicy());
        isVegan.setSelected(c.isVegan());

        selectedIngredientsList.getItems().setAll(c.getIngredientsList());
    }

    public void loadRestaurantCuisineList() {
        cuisineList.getItems().setAll(customHibernate.getRestaurantCuisine(
                restaurantList.getSelectionModel().getSelectedItem()
        ));
    }

    public void loadRestaurantMenuForOrder() {
        foodList.getItems().setAll(
                customHibernate.getRestaurantCuisine(restaurantField.getSelectionModel().getSelectedItem())
        );
    }

    public void addIngredientToCuisine() {
        IngredientType i = allIngredientsList.getSelectionModel().getSelectedItem();
        if (i != null) selectedIngredientsList.getItems().add(i);
    }

    public void removeIngredientFromCuisine() {
        IngredientType i = selectedIngredientsList.getSelectionModel().getSelectedItem();
        if (i != null) selectedIngredientsList.getItems().remove(i);
    }

    public void deleteCuisineItem() {
        Cuisine c = cuisineList.getSelectionModel().getSelectedItem();
        if (c == null) return;

        customHibernate.delete(Cuisine.class, c.getId());
        loadRestaurantCuisineList();
    }

    private void clearAllCuisineFields() {
        foodList.getItems().clear();
        cuisinePriceField.clear();
        titleCuisineField.clear();
        isDeadly.setSelected(false);
        isVegan.setSelected(false);
        restaurantList.getItems().clear();
    }

    // </editor-fold>

    // <editor-fold desc="Admin Chat">

    public void loadChatMessages() {
        Chat c = allChats.getSelectionModel().getSelectedItem();
        if (c == null) return;
        chatMessages.getItems().setAll(customHibernate.getChatMessages(c));
    }


    public void deleteChat() {
        Chat c = allChats.getSelectionModel().getSelectedItem();
        if (c == null) return;

        customHibernate.delete(Chat.class, c.getId());
        allChats.getItems().setAll(customHibernate.getAllRecords(Chat.class));
        chatMessages.getItems().clear();
    }

    public void deleteMessage() {
        Review r = chatMessages.getSelectionModel().getSelectedItem();
        if (r == null) return;

        customHibernate.delete(Review.class, r.getId());
        loadChatMessages();
    }

    public void loadChatForm() {
        FoodOrder o = ordersList.getSelectionModel().getSelectedItem();
        if (o == null) return;

        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("chat-form.fxml"));
            Parent parent = loader.load();
            ChatForm controller = loader.getController();

            controller.setData(entityManagerFactory, currentUser, o);

            Stage st = new Stage();
            st.setScene(new Scene(parent));
            st.initModality(Modality.APPLICATION_MODAL);
            st.show();
        }
        catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    // </editor-fold>

}
