package com.jsfcourse.admin;

import java.io.Serializable;
import java.util.List;
import java.util.Date;

import com.jsf.dao.ReservationDAO;
import com.jsf.dao.ScreeningDAO;
import com.jsf.dao.UserDAO;
import com.jsf.entities.Reservation;
import com.jsf.entities.Screening;
import com.jsf.entities.User;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("adminReservationEditBB")
@ViewScoped
public class AdminReservationEditBB implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject private ReservationDAO reservationDAO;
    @Inject private ScreeningDAO screeningDAO;
    @Inject private UserDAO userDAO; 

    private Integer id;
    private Reservation reservation = new Reservation();
    
    private Integer selectedUserId;
    private Integer selectedScreeningId;

    public void load() {
        if (id != null && id != 0) {
            Reservation fromDb = reservationDAO.find(id);
            if (fromDb != null) {
                reservation = fromDb;
                if (reservation.getUser() != null) {
                    selectedUserId = reservation.getUser().getUserId();
                }
                if (reservation.getScreening() != null) {
                    selectedScreeningId = reservation.getScreening().getScreeningId();
                }
            }
        } else {
            reservation = new Reservation();
            reservation.setReservationTime(new Date());
            reservation.setStatus("Pending");
        }
    }

    public String save() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        try {
            if (selectedUserId == null || selectedScreeningId == null) {
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Musisz wybrać użytkownika i seans!", null));
                return null;
            }

            User user = userDAO.find(selectedUserId);
            Screening screening = screeningDAO.find(selectedScreeningId);
            
            if (user == null || screening == null) {
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                    "Błąd: Nie znaleziono użytkownika lub seansu w bazie.", null));
                return null;
            }

            reservation.setUser(user);
            reservation.setScreening(screening);

          

            return "/pages/admin/reservationList.xhtml?faces-redirect=true";

        } catch (Exception e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, 
                "Błąd zapisu: " + e.getMessage(), null));
            return null;
        }
    }

    public boolean isEditMode() { 
        return id != null && id != 0; 
    }
    
    public List<User> getUsers() { 
        return userDAO.getFullList(); 
    }
    
    public List<Screening> getScreenings() { 
        return screeningDAO.getFullList();
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Reservation getReservation() { return reservation; }
    public void setReservation(Reservation reservation) { this.reservation = reservation; }
    public Integer getSelectedUserId() { return selectedUserId; }
    public void setSelectedUserId(Integer selectedUserId) { this.selectedUserId = selectedUserId; }
    public Integer getSelectedScreeningId() { return selectedScreeningId; }
    public void setSelectedScreeningId(Integer selectedScreeningId) { this.selectedScreeningId = selectedScreeningId; }
}