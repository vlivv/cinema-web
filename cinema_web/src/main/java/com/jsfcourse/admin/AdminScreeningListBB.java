package com.jsfcourse.admin;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.jsf.dao.MovieDAO;
import com.jsf.dao.CinemaHallDAO;
import com.jsf.dao.ScreeningDAO;
import com.jsf.entities.CinemaHall;
import com.jsf.entities.Movie;
import com.jsf.entities.Screening;

import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

@Named("adminScreeningListBB")
@ViewScoped
public class AdminScreeningListBB implements Serializable {

    @Inject private ScreeningDAO screeningDAO;
    @Inject private MovieDAO movieDAO;
    @Inject private CinemaHallDAO cinemaHallDAO;


    private List<Screening> screenings;


    private Integer filterMovieId;
    private Integer filterHallId;
    private Date filterFrom;
    private Date filterTo;
    private boolean futureOnly = false;


    private int page = 1;
    private int pageSize = 10;
    private long total = 0;
    private int currentPage = 0;

    public void load() {
        search();
    }

    public void search() {

        if (page < 1) page = 1;

        total = screeningDAO.countFiltered(filterMovieId, filterHallId, filterFrom, filterTo, futureOnly);
        int first = (page - 1) * pageSize;


        if (first >= total && total > 0) {
            page = (int) Math.ceil(total / (double) pageSize);
            first = (page - 1) * pageSize;
        }

        screenings = screeningDAO.findPage(filterMovieId, filterHallId, filterFrom, filterTo, futureOnly, first, pageSize);
    }

    public String delete(Screening sc) {
        FacesContext ctx = FacesContext.getCurrentInstance();
        try {
            screeningDAO.remove(sc);
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Screening deleted.", null));
            search();
            return null;
        } catch (Exception e) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Delete failed: " + e.getMessage(), null));
            return null;
        }
    }



    public List<Integer> getPageNumbers() {
        List<Integer> pages = new ArrayList<>();
        int totalPages = getTotalPages();
        for (int i = 1; i <= totalPages; i++) {
            pages.add(i);
        }
        return pages;
    }


    public int getCurrentPage() {
        return page;
    }

    public void setCurrentPage(int currentPage) {
        this.currentPage = currentPage;
    }

    public String nextPage() { page++; search(); return null; }
    public String prevPage() { if (page > 1) page--; search(); return null; }
    public String firstPage() { page = 1; search(); return null; }
    public String lastPage() { page = getTotalPages(); search(); return null; }

    public int getTotalPages() {
        if (total == 0) return 1;
        return (int) Math.ceil(total / (double) pageSize);
    }

    public String clearFilters() {
        this.filterMovieId = null;
        this.filterHallId = null;
        this.filterFrom = null;
        this.filterTo = null;
        this.futureOnly = false;
        this.page = 1;
        search();
        return null;
    }
    
    public boolean isHasPrev() { return page > 1; }
    public boolean isHasNext() { return page < getTotalPages(); }


    public List<Movie> getMovies() { return movieDAO.getFullList(); }
    public List<CinemaHall> getHalls() { return cinemaHallDAO.getFullList(); }


    public List<Screening> getScreenings() { return screenings; }

    public Integer getFilterMovieId() { return filterMovieId; }
    public void setFilterMovieId(Integer filterMovieId) { this.filterMovieId = filterMovieId; }

    public Integer getFilterHallId() { return filterHallId; }
    public void setFilterHallId(Integer filterHallId) { this.filterHallId = filterHallId; }

    public Date getFilterFrom() { return filterFrom; }
    public void setFilterFrom(Date filterFrom) { this.filterFrom = filterFrom; }

    public Date getFilterTo() { return filterTo; }
    public void setFilterTo(Date filterTo) { this.filterTo = filterTo; }

    public boolean isFutureOnly() { return futureOnly; }
    public void setFutureOnly(boolean futureOnly) { this.futureOnly = futureOnly; }

    public int getPage() { return page; }
    public void setPage(int page) {
        this.page = page;
        search(); 
    }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public long getTotal() { return total; }
}
