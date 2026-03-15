package com.jsfcourse.admin;

import java.io.Serializable;

import com.jsf.dao.MovieDAO;
import com.jsf.entities.Movie;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("adminMovieEditBB")
@RequestScoped
public class AdminMovieEditBB implements Serializable {
  @Inject private MovieDAO movieDAO;

  private Integer id;
  private Movie movie = new Movie();


  public void load() {
	  if (id != null && id != 0) {
	    movie = movieDAO.find(id);
	    if (movie == null) movie = new Movie();
	  }
	}

  public String save() {
    FacesContext ctx = FacesContext.getCurrentInstance();
    try {
      if (movie.getMovieId() == null) movieDAO.create(movie);
      else movieDAO.merge(movie);

      return "/pages/admin/movieList.xhtml?faces-redirect=true";
    } catch (Exception e) {
      ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Save failed: " + e.getMessage(), null));
      return null;
    }
  }

  public boolean isEditMode() { return id != null && id != 0; }

  public Integer getId() { return id; }
  public void setId(Integer id) { this.id = id; }
  public Movie getMovie() { return movie; }
}
