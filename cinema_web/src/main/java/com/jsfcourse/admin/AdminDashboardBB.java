package com.jsfcourse.admin;

import java.io.Serializable;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.jsf.dao.UserDAO;
import com.jsf.dao.MovieDAO;
import com.jsf.dao.ScreeningDAO;
import com.jsf.dao.ReservationDAO;

@Named("adminDashboardBB")
@RequestScoped
public class AdminDashboardBB implements Serializable {
    private static final long serialVersionUID = 1L;

    private long usersCount;
    private long moviesCount;
    private long screeningsCount;
    private long reservationsCount;

    @Inject private UserDAO userDAO;
    @Inject private MovieDAO movieDAO;
    @Inject private ScreeningDAO screeningDAO;
    @Inject private ReservationDAO reservationDAO;

    @PostConstruct
    public void init() {
        usersCount = userDAO.countAll();
        moviesCount = movieDAO.countAll();
        screeningsCount = screeningDAO.countAll();
        reservationsCount = reservationDAO.countAll();
    }

    public long getUsersCount() { return usersCount; }
    public long getMoviesCount() { return moviesCount; }
    public long getScreeningsCount() { return screeningsCount; }
    public long getReservationsCount() { return reservationsCount; }
}
