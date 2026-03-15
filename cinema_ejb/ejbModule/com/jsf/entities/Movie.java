package com.jsf.entities;

import java.io.Serializable;
import java.sql.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;

/**
 * The persistent class for the movies database table.
 * 
 */
@Entity
@Table(name = "movies")
@NamedQuery(name = "Movie.findAll", query = "SELECT m FROM Movie m")
public class Movie implements Serializable {
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "movie_id", unique = true, nullable = false)
	private Integer movieId;

	@Column(name = "title", nullable = false, length = 200)
	private String title;

	@Column(name = "description") 
	private String description;
	
	@Lob 
	@Column(name = "plot")
	private String plot;
	
	@Temporal(TemporalType.DATE)
	@Column(name = "release_date")
	private Date releaseDate;

	@Column(name = "poster_url", length = 255)
	private String posterUrl;
	
	@Column(name = "trailer_url", length = 255)
	private String trailerUrl;

	@Column(name = "duration_min", nullable = false)
	private Integer durationMin;

	@Column(name = "age_rating", length = 10)
	private String ageRating;

	@Column(name = "genre", length = 100)
	private String genre;

	@Column(name = "director", length = 150)
	private String director;

	@Column(name = "language", length = 50)
	private String language;
	
	@Column(name = "cast", columnDefinition = "TEXT")
    private String cast;
	
	

	public Movie() {
	}


	public Integer getMovieId() {
		return movieId;
	}

	public void setMovieId(Integer movieId) {
		this.movieId = movieId;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}
	
	public Date getReleaseDate() { 
		return releaseDate; 
	}
	
	public void setReleaseDate(Date releaseDate) { 
		this.releaseDate = releaseDate; 
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
	
	public String getPlot() {
		return plot; 
	}
	
	public void setPlot(String plot) { 
		this.plot = plot; 
	}


	public Integer getDurationMin() {
		return durationMin;
	}

	public void setDurationMin(Integer durationMin) {
		this.durationMin = durationMin;
	}

	public String getAgeRating() {
		return ageRating;
	}

	public void setAgeRating(String ageRating) {
		this.ageRating = ageRating;
	}

	public String getGenre() {
		return genre;
	}

	public void setGenre(String genre) {
		this.genre = genre;
	}

	public String getDirector() {
		return director;
	}

	public void setDirector(String director) {
		this.director = director;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}
	
	public String getPosterUrl() { 
		return posterUrl; 
	}

	public void setPosterUrl(String posterUrl) { 
		this.posterUrl = posterUrl; 
	}
	
	public String getTrailerUrl() { 
		return trailerUrl; 
	}

	public void setTrailerUrl(String trailerUrl) { 
		this.trailerUrl = trailerUrl; 
	}
	
	public String getCast() {
        return this.cast;
    }

    public void setCast(String cast) {
        this.cast = cast;
    }
}
