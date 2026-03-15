package com.jsf.dao;

import java.util.ArrayList;
import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

import com.jsf.entities.User;

@Stateless
public class UserDAO {

    private static final String UNIT_NAME = "jsfcourse-simplePU";

    @PersistenceContext(unitName = UNIT_NAME)
    private EntityManager em;

    public void create(User user) {
        em.persist(user);
        em.flush();
    }

    public User merge(User user) {
        return em.merge(user);
    }

    public void remove(User user) {
        em.remove(em.merge(user));
    }

    public User find(Object id) {
        return em.find(User.class, id);
    }
   
    
    public List<User> getFullList() {
  		List<User> list = null;

  		Query query = em.createQuery("select us from User us");

  		try {
  			list = query.getResultList();
  		} catch (Exception e) {
  			e.printStackTrace();
  		}

  		return list;
  	}
    
    public User getUserFromDatabase(String login, String pass) {
        try {
            TypedQuery<User> query = em.createQuery(
                "SELECT u FROM User u WHERE u.login = :login AND u.password = :pass", User.class);
            query.setParameter("login", login);
            query.setParameter("pass", pass);

            return query.getSingleResult();
        } catch (NoResultException e) {
            return null; 
        }
    }
    
    public void assignDefaultUserRole(User user) {

        Integer roleId = ((Number) em.createNativeQuery(
                "SELECT role_id FROM roles WHERE name = 'user'"
        ).getSingleResult()).intValue();

        em.createNativeQuery(
            "INSERT INTO user_roles (assignment_date, revocation_date, user_id, role_id) " +
            "VALUES (CURRENT_TIMESTAMP, NULL, ?, ?)"
        )
        .setParameter(1, user.getUserId())
        .setParameter(2, roleId)
        .executeUpdate();
    }

    public List<String> getUserRolesFromDatabase(User user) {
        try {
            TypedQuery<String> query = em.createQuery(
            	"SELECT ur.role.name FROM UserRole ur WHERE ur.user.userId = :id", String.class);
            
            query.setParameter("id", user.getUserId());
            
            return query.getResultList();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
    
    public long countAll() {
        return em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
    }
}