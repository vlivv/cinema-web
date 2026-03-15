package com.jsfcourse.admin;

import java.io.Serializable;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import com.jsf.dao.CinemaHallDAO;
import com.jsf.dao.MovieDAO;
import com.jsf.dao.ScreeningDAO;
import com.jsf.entities.CinemaHall;
import com.jsf.entities.Movie;
import com.jsf.entities.Screening;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("adminScreeningEditBB")
@RequestScoped
public class AdminScreeningEditBB implements Serializable {

    @Inject private ScreeningDAO screeningDAO;
    @Inject private MovieDAO movieDAO;
    @Inject private CinemaHallDAO cinemaHallDAO;

    private Integer id;
    private Screening screening = new Screening();


    private Integer selectedMovieId;
    private Integer selectedHallId;
    private String startTimeText; 

    public void load() {

        if (screening == null) screening = new Screening();

        if (id != null && id != 0) {
            Screening fromDb = screeningDAO.find(id);
            if (fromDb != null) {
                screening = fromDb;


                if (screening.getMovie() != null) {
                    selectedMovieId = screening.getMovie().getMovieId();
                }
                if (screening.getCinemaHall() != null) {
                    selectedHallId = screening.getCinemaHall().getHallId();
                }
                if (screening.getStartTime() != null) {
                    startTimeText = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm")
                            .format(screening.getStartTime());
                }
            }
        } else {
        }
    }


    public String save() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        try {

            Movie m = movieDAO.find(selectedMovieId);
            if (m == null) {
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Movie not found", null));
                return null;
            }
            screening.setMovie(m);

            CinemaHall h = cinemaHallDAO.find(selectedHallId);
            if (h == null) {
                ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Hall not found", null));
                return null;
            }
            screening.setCinemaHall(h);

            Date parsed = new SimpleDateFormat("yyyy-MM-dd HH:mm").parse(startTimeText);
            screening.setStartTime(parsed);

            if (screening.getScreeningId() == null) screeningDAO.create(screening);
            else screeningDAO.merge(screening);

            return "/pages/admin/screeningList.xhtml?faces-redirect=true";

        } catch (Exception e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Save failed: " + e.getMessage(), null));
            return null;
        }
    }

    public boolean isEditMode() { return id != null && id != 0; }


    public List<Movie> getMovies() { return movieDAO.getFullList(); }
    public List<CinemaHall> getHalls() { return cinemaHallDAO.getFullList(); }


    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Screening getScreening() { return screening; }

    public Integer getSelectedMovieId() { return selectedMovieId; }
    public void setSelectedMovieId(Integer selectedMovieId) { this.selectedMovieId = selectedMovieId; }

    public Integer getSelectedHallId() { return selectedHallId; }
    public void setSelectedHallId(Integer selectedHallId) { this.selectedHallId = selectedHallId; }

    public String getStartTimeText() { return startTimeText; }
    public void setStartTimeText(String startTimeText) { this.startTimeText = startTimeText; }
}
