package com.jsfcourse.reservation;

import java.io.Serializable;
import java.util.List;

import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.jsf.dao.ReservationDAO;
import com.jsf.dao.ReservationSeatDAO;
import com.jsf.entities.Reservation;
import com.jsf.entities.ReservationSeat;

@Named
@ViewScoped
public class ReservationDetailsBB implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer reservationId;
    private Reservation reservation;
    private List<ReservationSeat> seats;

    @Inject
    private ReservationDAO reservationDAO;

    @Inject
    private ReservationSeatDAO reservationSeatDAO;

    public void load() {
        if (reservationId == null) return;

        reservation = reservationDAO.find(reservationId);
        seats = reservationSeatDAO.findByReservationId(reservationId);
    }

    public Integer getReservationId() { return reservationId; }
    public void setReservationId(Integer reservationId) { this.reservationId = reservationId; }

    public Reservation getReservation() { return reservation; }
    public List<ReservationSeat> getSeats() { return seats; }
}
