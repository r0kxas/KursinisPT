package com.example.courseprifs.fxControllers;

import com.example.courseprifs.hibernateControl.CustomHibernate;
import com.example.courseprifs.model.*;
import jakarta.persistence.EntityManagerFactory;
import javafx.event.ActionEvent;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;

import java.util.List;

public class ChatForm {
    public ListView<com.example.courseprifs.model.Review> messageList;
    public TextArea messageBody;
    private EntityManagerFactory entityManagerFactory;
    private CustomHibernate customHibernate;
    private com.example.courseprifs.model.User currentUser;
    private com.example.courseprifs.model.FoodOrder currentFoodOrder;




    public void setData(EntityManagerFactory emf, com.example.courseprifs.model.User currentUser, com.example.courseprifs.model.FoodOrder order) {
        this.entityManagerFactory = emf;
        this.currentUser = currentUser;
        this.currentFoodOrder = order;
        this.customHibernate = new CustomHibernate(emf);

        loadMessages();
    }



    public void sendMessage() {
        String text = messageBody.getText();
        if (text == null || text.isBlank()) return;

        com.example.courseprifs.model.FoodOrder order = customHibernate.getEntityById(com.example.courseprifs.model.FoodOrder.class, currentFoodOrder.getId());

        com.example.courseprifs.model.Chat chat = order.getChat();
        if (chat == null) {
            chat = new com.example.courseprifs.model.Chat("Chat for order " + order.getName(), order);
            order.setChat(chat);
            customHibernate.update(order);
        }
        com.example.courseprifs.model.Review msg = new com.example.courseprifs.model.Review(text, currentUser, chat);
        customHibernate.create(msg);

        messageBody.clear();
        loadMessages();
    }

    private void loadMessages() {
        messageList.getItems().clear();

        com.example.courseprifs.model.FoodOrder order = customHibernate.getEntityById(com.example.courseprifs.model.FoodOrder.class, currentFoodOrder.getId());
        com.example.courseprifs.model.Chat chat = order.getChat();

        if (chat != null) {
            List<com.example.courseprifs.model.Review> messages = customHibernate.getChatMessages(chat);
            messageList.getItems().addAll(messages);
        }
    }

}
