package com.jsfcourse.account;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.jsf.dao.ReservationDAO;
import com.jsf.entities.Reservation;
import com.jsfcourse.login.LoginBB;

@Named
@ViewScoped
public class AccountBB implements Serializable {
	
    private List<Reservation> reservations;

    @Inject
    private ReservationDAO reservationDAO;

    @Inject
    private LoginBB loginBB;
    
    private int currentPage = 0;
    private final int pageSize = 5;

    @PostConstruct
    public void init() {
        if (loginBB.getUser() != null) {
            reservations = reservationDAO.getByUserId(
                loginBB.getUser().getUserId()
            );
        }
    }

    public List<Reservation> getReservations() {
        return reservations;
    }
    
    public List<Reservation> getPaginatedReservations() {
        List<Reservation> all = getReservations(); 
        int start = currentPage * pageSize;
        int end = Math.min(start + pageSize, all.size());
        
        if (start >= all.size()) return new ArrayList<>();
        return all.subList(start, end);
    }

    public void nextPage() {
        if ((currentPage + 1) * pageSize < getReservations().size()) {
            currentPage++;
        }
    }

    public void previousPage() {
        if (currentPage > 0) {
            currentPage--;
        }
    }

    public int getCurrentPage() { return currentPage + 1; }
    public int getTotalPages() { 
        return (int) Math.ceil((double) getReservations().size() / pageSize); 
    }
    
    public List<Integer> getPageNumbers() {
        List<Integer> pages = new ArrayList<>();
        int total = getTotalPages();
        for (int i = 1; i <= total; i++) {
            pages.add(i);
        }
        return pages;
    }

    public void setPage(int p) {
        this.currentPage = p - 1; 
    }
}
