package com.marketplace.user.ejb;

import com.marketplace.user.model.User;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Singleton
@Startup
public class AdminServiceBean {

    @PersistenceContext(unitName = "UserPU")
    private EntityManager em;

    private AtomicLong totalRegistrations = new AtomicLong(0);

    @PostConstruct
    public void init() {
        Long count = em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
        totalRegistrations.set(count);
        System.out.println("[AdminServiceBean] Singleton initialized. Total users in system: " + count);
    }

    
    @Lock(LockType.READ)
    public List<User> getAllUsers() {
        return em.createNamedQuery("User.findAll", User.class).getResultList();
    }

    
    @Lock(LockType.READ)
    public long getTotalRegistrations() {
        return totalRegistrations.get();
    }

    
    @Lock(LockType.WRITE)
    public void incrementRegistrationCount() {
        totalRegistrations.incrementAndGet();
    }

    
    @Lock(LockType.READ)
    public String getSystemStats() {
        long total = totalRegistrations.get();
        long customers = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.role = 'CUSTOMER'", Long.class).getSingleResult();
        long providers = em.createQuery("SELECT COUNT(u) FROM User u WHERE u.role = 'PROVIDER'", Long.class).getSingleResult();
        return String.format("{\"totalUsers\": %d, \"customers\": %d, \"providers\": %d}", total, customers, providers);
    }
}
