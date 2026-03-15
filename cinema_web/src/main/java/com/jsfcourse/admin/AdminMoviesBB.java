package com.jsfcourse.admin;

import java.io.Serializable;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import com.jsf.dao.MovieDAO;
import com.jsf.entities.Movie;

@Named("adminMoviesBB")
@RequestScoped
public class AdminMoviesBB implements Serializable {
    private static final long serialVersionUID = 1L;

    @Inject
    private MovieDAO movieDAO;

    public List<Movie> getMovies() {
        List<Movie> list = movieDAO.findAll(); 
        System.out.println(">>> AdminMoviesBB movies size = " + (list == null ? "null" : list.size()));
        return list;
    }

    public String deleteMovie(Integer id) {
        try {
            Movie m = movieDAO.find(id);
            if (m != null) movieDAO.remove(m);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
