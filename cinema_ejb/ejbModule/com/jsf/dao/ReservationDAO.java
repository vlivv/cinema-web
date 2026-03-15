package com.jsf.dao;

import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import com.jsf.entities.Reservation;
import com.jsf.entities.Screening;

@Stateless
public class ReservationDAO {

    private static final String UNIT_NAME = "jsfcourse-simplePU";

    @PersistenceContext(unitName = UNIT_NAME)
    private EntityManager em;
    
    

    public void create(Reservation reservation) {
        em.persist(reservation);
    }

    public Reservation merge(Reservation reservation) {
        return em.merge(reservation);
    }

    public void remove(Reservation reservation) {
        em.remove(em.merge(reservation));
    }

    public Reservation find(Object id) {
        return em.find(Reservation.class, id);
    }

	public List<Reservation> getFullList() {
		List<Reservation> list = null;

		Query query = em.createQuery("select r from Reservation r");

		try {
			list = query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}
	
	public List<Reservation> getByUserId(Integer userId) {
	    TypedQuery<Reservation> q = em.createQuery(
	        "select r from Reservation r " +
	        "where r.user.userId = :uid " +
	        "order by r.reservationTime desc",
	        Reservation.class
	    );
	    q.setParameter("uid", userId);
	    return q.getResultList();
	}
	
	public Screening getScreeningRef(Integer screeningId) {
	    return em.getReference(Screening.class, screeningId);
	}
	
	public List<Reservation> findPage(String userEmail, String status, int first, int pageSize) {
        StringBuilder jpql = new StringBuilder("SELECT r FROM Reservation r JOIN FETCH r.user JOIN FETCH r.screening JOIN FETCH r.screening.movie WHERE 1=1 ");
        
        if (userEmail != null && !userEmail.isEmpty()) jpql.append("AND r.user.email LIKE :email ");
        if (status != null && !status.isEmpty()) jpql.append("AND r.status = :status ");
        
        jpql.append("ORDER BY r.reservationTime DESC");

        TypedQuery<Reservation> q = em.createQuery(jpql.toString(), Reservation.class);
        if (userEmail != null && !userEmail.isEmpty()) q.setParameter("email", "%" + userEmail + "%");
        if (status != null && !status.isEmpty()) q.setParameter("status", status);

        q.setFirstResult(first);
        q.setMaxResults(pageSize);
        return q.getResultList();
    }

    public long countFiltered(String userEmail, String status) {
        StringBuilder jpql = new StringBuilder("SELECT COUNT(r) FROM Reservation r WHERE 1=1 ");
        if (userEmail != null && !userEmail.isEmpty()) jpql.append("AND r.user.email LIKE :email ");
        if (status != null && !status.isEmpty()) jpql.append("AND r.status = :status ");

        TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
        if (userEmail != null && !userEmail.isEmpty()) q.setParameter("email", "%" + userEmail + "%");
        if (status != null && !status.isEmpty()) q.setParameter("status", status);

        return q.getSingleResult();
    }

	
	public long countAll() {
	    return em.createQuery("SELECT COUNT(r) FROM Reservation r", Long.class).getSingleResult();
	}
	
}
