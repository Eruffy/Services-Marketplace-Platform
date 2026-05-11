package com.marketplace.user.ejb;

import com.marketplace.user.model.User;
import com.marketplace.user.model.UserRole;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.NoResultException;
import java.math.BigDecimal;
import java.util.List;

@Stateless
public class UserServiceBean {

    @PersistenceContext(unitName = "UserPU")
    private EntityManager em;

    
    public User registerCustomer(String username, String password, BigDecimal initialBalance) {
        if (findByUsername(username) != null) {
            throw new IllegalArgumentException("Username '" + username + "' already exists");
        }

        User user = new User(username, password, UserRole.CUSTOMER);
        user.setWalletBalance(initialBalance != null ? initialBalance : BigDecimal.ZERO);
        em.persist(user);
        return user;
    }

    
    public User registerProvider(String username, String password, String profession) {
        if (findByUsername(username) != null) {
            throw new IllegalArgumentException("Username '" + username + "' already exists");
        }

        User user = new User(username, password, UserRole.PROVIDER);
        user.setProfession(profession);
        em.persist(user);
        return user;
    }

    
    public User login(String username, String password) {
        User user = findByUsername(username);
        if (user == null || !user.getPassword().equals(password)) {
            return null;
        }
        return user;
    }

    
    public User findById(Long id) {
        return em.find(User.class, id);
    }

    
    public User findByUsername(String username) {
        try {
            return em.createNamedQuery("User.findByUsername", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    
    public BigDecimal getWalletBalance(Long userId) {
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        return user.getWalletBalance();
    }

    
    public BigDecimal addFunds(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        user.setWalletBalance(user.getWalletBalance().add(amount));
        em.merge(user);
        return user.getWalletBalance();
    }

    
    public boolean deductFunds(Long userId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        User user = findById(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        if (user.getWalletBalance().compareTo(amount) < 0) {
            return false; // Insufficient balance
        }
        user.setWalletBalance(user.getWalletBalance().subtract(amount));
        em.merge(user);
        return true;
    }

    
    public BigDecimal refundFunds(Long userId, BigDecimal amount) {
        return addFunds(userId, amount);
    }

    
    public List<User> findAllUsers() {
        return em.createNamedQuery("User.findAll", User.class).getResultList();
    }
}
