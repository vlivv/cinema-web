package com.jsf.dao;

import java.util.List;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;

import java.util.Date;
import java.util.List;


import com.jsf.entities.Screening;

@Stateless
public class ScreeningDAO {

    private static final String UNIT_NAME = "jsfcourse-simplePU";

    @PersistenceContext(unitName = UNIT_NAME)
    private EntityManager em;

    public void create(Screening screening) {
        em.persist(screening);
    }

    public Screening merge(Screening screening) {
        return em.merge(screening);
    }

    public void remove(Screening screening) {
        em.remove(em.merge(screening));
    }

    public Screening find(Object id) {
        return em.find(Screening.class, id);
    }
    
    public List<Screening> getFullList() {
		List<Screening> list = null;

		Query query = em.createQuery("select sc from Screening sc");

		try {
			list = query.getResultList();
		} catch (Exception e) {
			e.printStackTrace();
		}

		return list;
	}
    
    public List<Screening> getScreeningsForMovie(Integer movieId) {
        return em.createQuery("SELECT s FROM Screening s WHERE s.movie.movieId = :movieId ORDER BY s.startTime", Screening.class)
                 .setParameter("movieId", movieId)
                 .getResultList();
    }
    
    public long countAll() {
        return em.createQuery("SELECT COUNT(sc) FROM Screening sc", Long.class).getSingleResult();
    }


    public List<Screening> findPage(Integer movieId, Integer hallId, Date from, Date to, Boolean futureOnly,
            int first, int pageSize) {

	StringBuilder jpql = new StringBuilder(
	"select sc from Screening sc " +
	"join fetch sc.movie " +
	"join fetch sc.cinemaHall " +
	"where 1=1 "
	);
	
	if (movieId != null && movieId > 0) jpql.append("and sc.movie.movieId = :movieId ");
	if (hallId != null && hallId > 0) jpql.append("and sc.cinemaHall.hallId = :hallId ");
	if (from != null) jpql.append("and sc.startTime >= :from ");
	if (to != null) jpql.append("and sc.startTime <= :to ");
	if (futureOnly != null && futureOnly) jpql.append("and sc.startTime >= :now ");
	
	jpql.append("order by sc.startTime desc");
	
	TypedQuery<Screening> q = em.createQuery(jpql.toString(), Screening.class);
	
	if (movieId != null && movieId > 0) q.setParameter("movieId", movieId);
	if (hallId != null && hallId > 0) q.setParameter("hallId", hallId);
	if (from != null) q.setParameter("from", from);
	if (to != null) q.setParameter("to", to);
	if (futureOnly != null && futureOnly) q.setParameter("now", new Date());
	
	q.setFirstResult(first);
	q.setMaxResults(pageSize);
	
	return q.getResultList();
	}
	
	public long countFiltered(Integer movieId, Integer hallId, Date from, Date to, Boolean futureOnly) {
	
	StringBuilder jpql = new StringBuilder(
	"select count(sc) from Screening sc where 1=1 "
	);
	
	if (movieId != null && movieId > 0) jpql.append("and sc.movie.movieId = :movieId ");
	if (hallId != null && hallId > 0) jpql.append("and sc.cinemaHall.hallId = :hallId ");
	if (from != null) jpql.append("and sc.startTime >= :from ");
	if (to != null) jpql.append("and sc.startTime <= :to ");
	if (futureOnly != null && futureOnly) jpql.append("and sc.startTime >= :now ");
	
	TypedQuery<Long> q = em.createQuery(jpql.toString(), Long.class);
	
	if (movieId != null && movieId > 0) q.setParameter("movieId", movieId);
	if (hallId != null && hallId > 0) q.setParameter("hallId", hallId);
	if (from != null) q.setParameter("from", from);
	if (to != null) q.setParameter("to", to);
	if (futureOnly != null && futureOnly) q.setParameter("now", new Date());
	
	return q.getSingleResult();
	}
}