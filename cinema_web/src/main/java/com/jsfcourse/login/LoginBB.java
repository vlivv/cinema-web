package com.jsfcourse.login;

import java.io.Serializable;
import java.util.List;
import java.security.MessageDigest;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import com.jsf.dao.UserDAO;
import com.jsf.entities.User;
import com.jsfcourse.reservation.ReservationBB;
import com.jsfcourse.security.RemoteClient;

@Named
@SessionScoped 
public class LoginBB implements Serializable { 
    private static final long serialVersionUID = 1L;

    private static final String PAGE_MAIN = "/public/home.xhtml?faces-redirect=true";
    private static final String PAGE_LOGIN = "/public/login.xhtml?faces-redirect=true";

    private String login;
    private String pass;
    private User user; 
    

    private RemoteClient<User> remoteClient; 

    @EJB
    UserDAO userDAO;
    
    @Inject
    ReservationBB reservationBB;

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    public String doLogin() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        String hashedPass = hashPassword(pass);
        User userFromDb = userDAO.getUserFromDatabase(login, hashedPass);

        if (userFromDb == null) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Nieprawidłowy login lub hasło.", null));
            return null;
        }

        this.user = userFromDb;
        

        this.remoteClient = new RemoteClient<User>();
        this.remoteClient.setDetails(userFromDb);
        
        List<String> roles = userDAO.getUserRolesFromDatabase(userFromDb);
        System.out.println(">>> roles raw from DB = [" + roles + "]");
        if (roles != null) {
            for (String role : roles) {
                this.remoteClient.getRoles().add(role);
            }
        }

        HttpServletRequest request = (HttpServletRequest) ctx.getExternalContext().getRequest();
        request.getSession().setAttribute("remoteClient", this.remoteClient);

        if (reservationBB != null && reservationBB.getSelectedCount() > 0) {
            return "/pages/user/summary.xhtml?faces-redirect=true";
        }

        return PAGE_MAIN;
    }


    public RemoteClient<User> getRemoteClient() {
        return remoteClient;
    }


    public User getUser() { return user; }
    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }

    public String doLogout(){
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(true);
        session.invalidate();
        this.user = null;
        this.remoteClient = null; 
        return PAGE_LOGIN;
    }
}