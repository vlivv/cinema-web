package com.jsfcourse.movie;

import java.io.Serializable;
import java.util.*;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import com.jsf.dao.MovieDAO;
import com.jsf.dao.ScreeningDAO;
import com.jsf.entities.Movie;
import com.jsf.entities.Screening;

@Named
@ViewScoped
public class MovieBB implements Serializable {

    @EJB
    private MovieDAO movieDAO;
    @EJB
    private ScreeningDAO screeningDAO;

    private Date selectedDate = new Date();

    public List<Date> getAvailableDates() {
        List<Date> dates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 7; i++) {
            dates.add(cal.getTime());
            cal.add(Calendar.DAY_OF_MONTH, 1);
        }
        return dates;
    }

    public void setSelectedDate(Date date) {
        this.selectedDate = date;
    }

    public Date getSelectedDate() {
        return selectedDate;
    }

    public boolean isDateSelected(Date date) {
        if (date == null || selectedDate == null) return false;
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd");
        return fmt.format(date).equals(fmt.format(selectedDate));
    }

    public List<Movie> getFilteredMovies() {

        List<Movie> movies = movieDAO.getFullList();
        if (movies == null || movies.isEmpty()) {
            System.out.println("DEBUG: movieDAO.getFullList() jest pusta!");
            return new ArrayList<>();
        }


        return movies.stream().filter(movie -> {
 
            List<Screening> movieScreenings = screeningDAO.getScreeningsForMovie(movie.getMovieId());
            

            return movieScreenings.stream().anyMatch(s -> isSameDay(s.getStartTime(), selectedDate));
        }).collect(Collectors.toList());
    }

    public List<Screening> getScreeningsForMovie(Movie movie) {
        List<Screening> screenings = screeningDAO.getScreeningsForMovie(movie.getMovieId());
        return screenings.stream()
                .filter(s -> isSameDay(s.getStartTime(), selectedDate))
                .sorted(Comparator.comparing(Screening::getStartTime))
                .collect(Collectors.toList());
    }
    private boolean isSameDay(Date d1, Date d2) {
        if (d1 == null || d2 == null) return false;
        SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMdd");
        return fmt.format(d1).equals(fmt.format(d2));
    }
    
    public boolean isPast(Date screeningDate) {
        if (screeningDate == null) return true;
        return screeningDate.before(new Date());
    }
    
    public List<Movie> getFeaturedMovies() {
        List<Movie> allMovies = movieDAO.getFullList();
        if (allMovies == null) return new ArrayList<>();


        List<String> targetTitles = Arrays.asList("Pomoc domowa", "Zwierzogród 2", "Interstellar");

        return allMovies.stream()
                .filter(m -> targetTitles.contains(m.getTitle()))
                .sorted(Comparator.comparingInt(m -> targetTitles.indexOf(m.getTitle()))) 
                .collect(Collectors.toList());
    }

  
    
}