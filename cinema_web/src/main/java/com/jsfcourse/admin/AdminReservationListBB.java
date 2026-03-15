package com.jsfcourse.admin;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.jsf.dao.ReservationDAO;
import com.jsf.entities.Reservation;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("adminReservationListBB")
@ViewScoped
public class AdminReservationListBB implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject private ReservationDAO reservationDAO;

    private List<Reservation> reservations;


    private String filterEmail;
    private String filterStatus;


    private int page = 1;
    private int pageSize = 10;
    private long total = 0;

    public void load() {
        search();
    }

    public void search() {
        if (page < 1) page = 1;
        total = reservationDAO.countFiltered(filterEmail, filterStatus);
        int first = (page - 1) * pageSize;

        if (first >= total && total > 0) {
            page = (int) Math.ceil(total / (double) pageSize);
            first = (page - 1) * pageSize;
        }
        reservations = reservationDAO.findPage(filterEmail, filterStatus, first, pageSize);
    }


    public String cancelReservation(Reservation res) {
        try {
            res.setStatus("Cancelled");
            reservationDAO.merge(res);
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_INFO, "Reservation #" + res.getReservationId() + " cancelled.", null));
            search();
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(FacesMessage.SEVERITY_ERROR, "Error: " + e.getMessage(), null));
        }
        return null;
    }

    public String clearFilters() {
        this.filterEmail = null;
        this.filterStatus = null;
        this.page = 1;
        search();
        return null;
    }


    public String firstPage() { page = 1; search(); return null; }
    public String lastPage() { page = getTotalPages(); search(); return null; }
    public String nextPage() { page++; search(); return null; }
    public String prevPage() { if (page > 1) page--; search(); return null; }

    public int getTotalPages() {
        if (total == 0) return 1;
        return (int) Math.ceil(total / (double) pageSize);
    }

    public List<Integer> getPageNumbers() {
        List<Integer> pages = new ArrayList<>();
        for (int i = 1; i <= getTotalPages(); i++) pages.add(i);
        return pages;
    }

    public boolean isHasPrev() { return page > 1; }
    public boolean isHasNext() { return page < getTotalPages(); }


    public List<Reservation> getReservations() { return reservations; }
    public String getFilterEmail() { return filterEmail; }
    public void setFilterEmail(String filterEmail) { this.filterEmail = filterEmail; }
    public String getFilterStatus() { return filterStatus; }
    public void setFilterStatus(String filterStatus) { this.filterStatus = filterStatus; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; search(); }
    public long getTotal() { return total; }
}