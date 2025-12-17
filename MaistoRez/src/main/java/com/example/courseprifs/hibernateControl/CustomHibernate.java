package com.example.courseprifs.hibernateControl;

import com.example.courseprifs.model.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CustomHibernate extends com.example.courseprifs.hibernateControl.GenericHibernate {

    public CustomHibernate(EntityManagerFactory entityManagerFactory) {
        super(entityManagerFactory);
    }

    public User getUserByCredentials(String login, String psw) {
        User user = null;
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<User> query = cb.createQuery(User.class);
            Root<User> root = query.from(User.class);

            query.select(root).where(cb.and(cb.equal(root.get("login"), login),
                    cb.equal(root.get("password"), psw)));
            Query q = entityManager.createQuery(query);
            user = (User) q.getSingleResult();
        } catch (Exception e) {

        }
        return user;

    }
    public List<FoodOrder> getRestaurantOrders(Restaurant restaurant) {
        List<FoodOrder> orders = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<FoodOrder> query = cb.createQuery(FoodOrder.class);
            Root<FoodOrder> root = query.from(FoodOrder.class);

            query.select(root).where(cb.equal(root.get("restaurant"), restaurant));
            Query q = entityManager.createQuery(query);
            orders = q.getResultList();
        } catch (Exception e) {

        }
        return orders;
    }
    public List<Cuisine> getRestaurantCuisine(Restaurant restaurant) {
        List<Cuisine> menu = new ArrayList<>();
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Cuisine> query = cb.createQuery(Cuisine.class);
            Root<Cuisine> root = query.from(Cuisine.class);

            query.select(root).where(cb.equal(root.get("restaurant"), restaurant));
            Query q = entityManager.createQuery(query);
            menu = q.getResultList();
        } catch (Exception e) {

        }
        return menu;
    }
    public List<FoodOrder> getFilteredOrders(
            OrderStatus status,
            BasicUser client,
            LocalDate start,
            LocalDate end,
            Restaurant restaurant
    ) {
        try (EntityManager em = entityManagerFactory.createEntityManager()) {
            CriteriaBuilder cb = em.getCriteriaBuilder();
            CriteriaQuery<FoodOrder> cq = cb.createQuery(FoodOrder.class);
            Root<FoodOrder> root = cq.from(FoodOrder.class);

            List<Predicate> ps = new ArrayList<>();

            if (restaurant != null) ps.add(cb.equal(root.get("restaurant"), restaurant));
            if (status != null) ps.add(cb.equal(root.get("orderStatus"), status));
            if (client != null) ps.add(cb.equal(root.get("buyer"), client));
            if (start != null) ps.add(cb.greaterThanOrEqualTo(root.get("dateCreated"), start));
            if (end != null) ps.add(cb.lessThanOrEqualTo(root.get("dateCreated"), end));

            cq.where(ps.toArray(Predicate[]::new));

            return em.createQuery(cq).getResultList();
        }
    }

    //<editor-fold desc="Chat">
    public List<Review> getChatMessages(Chat chat) {
        try {
            entityManager = entityManagerFactory.createEntityManager();
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Review> cq = cb.createQuery(Review.class);
            Root<Review> root = cq.from(Review.class);

            cq.select(root).where(cb.equal(root.get("chat"), chat));

            return entityManager.createQuery(cq).getResultList();
        } finally {
            if (entityManager != null) entityManager.close();
        }
    }
    //</editor-fold>



}