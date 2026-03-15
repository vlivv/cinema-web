package com.jsfcourse.movie;

import java.io.Serializable;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped; // ZMIANA: z enterprise na faces.view
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import com.jsf.dao.MovieDAO;
import com.jsf.dao.ScreeningDAO;
import com.jsf.entities.Movie;
import com.jsf.entities.Screening;

@Named
@ViewScoped 
public class MovieDetailsBB implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private MovieDAO movieDAO;

    @EJB
    private ScreeningDAO screeningDAO;

    private Movie movie;
    private List<Screening> screenings;
    private Date selectedDate = new Date();


    public boolean isDateSelected(Date date) {
        return isSameDay(this.selectedDate, date);
    }


    public void setSelectedDate(Date selectedDate) {
        this.selectedDate = selectedDate;
    }
    
    public Date getSelectedDate() {
        return selectedDate;
    }
    
    public Date getCurrentTime() {
        return new Date();
    }

    public List<Date> getAvailableDates() {
        List<Date> dates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();

        for (int i = 0; i < 7; i++) {
            dates.add(cal.getTime());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return dates;
    }

    public List<Screening> getFilteredScreenings() {

        if (movie == null) getMovie();
        if (screenings == null) return new ArrayList<>();
        
        return screenings.stream()
            .filter(s -> isSameDay(s.getStartTime(), selectedDate))
            .sorted((s1, s2) -> s1.getStartTime().compareTo(s2.getStartTime()))
            .collect(Collectors.toList());
    }

    private boolean isSameDay(Date d1, Date d2) {
        if (d1 == null || d2 == null) return false;
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd");
        return fmt.format(d1).equals(fmt.format(d2));
    }
    
    public boolean isPast(Date screeningDate) {
        if (screeningDate == null) return true;
        

        Date now = new Date();
        

        boolean past = screeningDate.before(now);
        

        return past;
    }

    public Movie getMovie() {
        if (movie == null) {
            Integer id = getIdFromRequest();
            if (id != null) {
                movie = movieDAO.find(id);
                if (movie != null) {
                    loadScreenings(id);
                }
            }
        }
        return movie;
    }

    private void loadScreenings(Integer movieId) {
        screenings = screeningDAO.getScreeningsForMovie(movieId);
    }

    private Integer getIdFromRequest() {
        String idParam = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap()
                .get("id");
        if (idParam == null || idParam.isBlank()) return null;
        try {
            return Integer.valueOf(idParam);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    

    public List<Screening> getScreenings() { return screenings; }
    public boolean isLoaded() { return getMovie() != null; }
}
