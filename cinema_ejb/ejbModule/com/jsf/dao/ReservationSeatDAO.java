package com.jsf.dao;

import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import com.jsf.entities.ReservationSeat;
import com.jsf.entities.Screening;

@Stateless
public class ReservationSeatDAO {

    private static final String UNIT_NAME = "jsfcourse-simplePU";

    @PersistenceContext(unitName = UNIT_NAME)
    private EntityManager em;

    public void create(ReservationSeat reservationSeat) {
        em.persist(reservationSeat);
    }

    public ReservationSeat merge(ReservationSeat reservationSeat) {
        return em.merge(reservationSeat);
    }

    public void remove(ReservationSeat reservationSeat) {
        em.remove(em.merge(reservationSeat));
    }

    public ReservationSeat find(Object id) {
        return em.find(ReservationSeat.class, id);
    }
   
    public List<ReservationSeat> getFullList() {
		List<ReservationSeat> list = null;

		Query query = em.createQuery("select rs from ReservationSeat rs");

		try {
			list = query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}
    
    public List<Integer> getOccupiedSeatIdsForScreening(Integer screeningId) {
        TypedQuery<Integer> q = em.createQuery(
            "select rs.seat.seatId from ReservationSeat rs " +
            "where rs.reservation.screening.screeningId = :sid " +
            "and rs.reservation.status = 'CONFIRMED'",
            Integer.class
        );
        q.setParameter("sid", screeningId);
        return q.getResultList();
    }
    
    public List<ReservationSeat> findByReservationId(Integer rid) {
        return em.createQuery(
                "SELECT rs FROM ReservationSeat rs " +
                "JOIN FETCH rs.seat " +
                "WHERE rs.reservation.reservationId = :rid",
                ReservationSeat.class
        ).setParameter("rid", rid)
         .getResultList();
    }
    
    public Screening findScreening(Integer id) {
        return em.find(Screening.class, id);
    }

    
}
