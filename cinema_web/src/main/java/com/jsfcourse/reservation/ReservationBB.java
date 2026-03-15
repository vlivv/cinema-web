package com.jsfcourse.reservation;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import com.jsf.dao.ReservationDAO;
import com.jsf.dao.ReservationSeatDAO;
import com.jsf.dao.SeatDAO;
import com.jsf.entities.Reservation;
import com.jsf.entities.ReservationSeat;
import com.jsf.entities.Screening;
import com.jsf.entities.Seat;
import com.jsfcourse.login.LoginBB;

@Named("reservationBB")
@SessionScoped
public class ReservationBB implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Map<String, Object>> allSeats = new ArrayList<>();
    private List<String> rowLabels = new ArrayList<>();
    private final Set<Integer> selectedSeatIds = new HashSet<>();
    private Set<Integer> occupiedSeatIds = new HashSet<>();

    private Integer screeningId;


    private String movieTitle;
    private String screeningTime;

    @Inject
    private SeatDAO seatDAO;

    @Inject
    private ReservationSeatDAO reservationSeatDAO;

    @Inject
    private ReservationDAO reservationDAO;

    @Inject
    private LoginBB loginBB;

    @PostConstruct
    public void init() {
        generateSeatsIfEmpty();
        updateRowLabels();
    }
    
    
    public void loadData() {
        allSeats.clear();
        rowLabels.clear();


        List<Seat> seats = seatDAO.getFullList();
        for (Seat seat : seats) {
            Map<String, Object> m = new HashMap<>();
            m.put("seat_id", seat.getSeatId());
            m.put("row_label", seat.getRowLabel());
            m.put("seat_number", seat.getSeatNumber());
            allSeats.add(m);
        }

        updateRowLabels();


        reloadOccupiedSeats();
    }
    

    public String start(Integer screeningId) {
        this.screeningId = screeningId;
        selectedSeatIds.clear();
        loadData();
        return "/public/reservation.xhtml?faces-redirect=true";
    }
    

    private void generateSeatsIfEmpty() {
        if (!allSeats.isEmpty()) return;

        for (int r = 1; r <= 10; r++) {
            for (int s = 1; s <= 10; s++) {
                Map<String, Object> seat = new HashMap<>();
                seat.put("seat_id", (r * 100) + s);
                seat.put("row_label", String.valueOf(r));
                seat.put("seat_number", s);
                allSeats.add(seat);
            }
        }
    }

    private void updateRowLabels() {
        this.rowLabels = allSeats.stream()
                .map(s -> s.get("row_label").toString())
                .distinct()
                .sorted(Comparator.comparingInt(Integer::parseInt))
                .collect(Collectors.toList());
    }

 
    private void reloadOccupiedSeats() {
        occupiedSeatIds.clear();
        if (screeningId == null) return;

        occupiedSeatIds.addAll(reservationSeatDAO.getOccupiedSeatIdsForScreening(screeningId));
    }



    public List<String> getRowLabels() {
        return rowLabels;
    }

    public List<Map<String, Object>> getSeatsInRow(String row) {
        return allSeats.stream()
                .filter(s -> s.get("row_label").equals(row))
                .sorted(Comparator.comparingInt(s -> (Integer) s.get("seat_number")))
                .collect(Collectors.toList());
    }

    public int getSelectedCount() {
        return selectedSeatIds.size();
    }

    public boolean isOccupied(Integer seatId) {
        return occupiedSeatIds.contains(seatId);
    }

    public void toggleSeat(Integer seatId) {
      
        if (isOccupied(seatId)) return;

        if (selectedSeatIds.contains(seatId)) selectedSeatIds.remove(seatId);
        else selectedSeatIds.add(seatId);
    }

    public String getSeatClass(Integer seatId) {
        if (isOccupied(seatId)) return "seat-occupied";
        return selectedSeatIds.contains(seatId) ? "seat-selected" : "seat-available";
    }
    
    

    public String proceedToPayment() {
        FacesContext fc = FacesContext.getCurrentInstance();

        if (loginBB == null || loginBB.getUser() == null) {
            return "/public/login.xhtml?faces-redirect=true";
        }

        if (screeningId != null) {
            fc.getExternalContext().getSessionMap().put("savedScreeningId", screeningId);
        }

        return "/pages/user/summary.xhtml?faces-redirect=true";

    }

    public String confirmReservation() {
        System.out.println(">>> CONFIRM, screeningId = " + screeningId);

        if (screeningId == null) return null;
        if (loginBB.getUser() == null) return "/public/login.xhtml?faces-redirect=true";
        if (selectedSeatIds.isEmpty()) return null;

     
        reloadOccupiedSeats();

       
        for (Integer seatId : selectedSeatIds) {
            if (isOccupied(seatId)) {
                
                System.out.println("Seat already occupied: " + seatId);
               
            }
        }

      
        Reservation res = new Reservation();
        Screening screeningRef = reservationDAO.getScreeningRef(screeningId); // <-- metoda z DAO
        res.setScreening(screeningRef);

        res.setUser(loginBB.getUser());
        res.setReservationTime(new Date());
        res.setStatus("CONFIRMED");

        BigDecimal pricePerSeat = new BigDecimal("25.00");
        BigDecimal total = pricePerSeat.multiply(BigDecimal.valueOf(selectedSeatIds.size()));
        res.setTotalAmount(total);

        reservationDAO.create(res);

      
        for (Integer seatId : selectedSeatIds) {
            ReservationSeat rs = new ReservationSeat();
            rs.setReservation(res);
            rs.setScreening(res.getScreening());          
            rs.setSeat(seatDAO.getReference(seatId));     
            rs.setPrice(pricePerSeat);                    

            reservationSeatDAO.create(rs);
        }

      
        selectedSeatIds.clear();
        FacesContext.getCurrentInstance().getExternalContext().getSessionMap().remove("savedScreeningId");

     
        reloadOccupiedSeats();

        return "/pages/user/account.xhtml?faces-redirect=true";
    }
    
    public String cancelReservation() {
        selectedSeatIds.clear(); 
        return "/public/reservation.xhtml?faces-redirect=true";
    }

    
    


    public Integer getScreeningId() {
        return screeningId;
    }

    public void setScreeningId(Integer screeningId) {
        this.screeningId = screeningId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getScreeningTime() {
        return screeningTime;
    }

    public void setScreeningTime(String screeningTime) {
        this.screeningTime = screeningTime;
    }
}
