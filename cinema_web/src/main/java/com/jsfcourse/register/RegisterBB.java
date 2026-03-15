package com.jsfcourse.register;

import java.io.Serializable;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;

import com.jsf.dao.UserDAO;
import com.jsf.entities.User;

@Named
@RequestScoped
public class RegisterBB implements Serializable {
    private static final String PAGE_LOGIN = "/public/login.xhtml?faces-redirect=true";
    private static final String PAGE_STAY = null;

    private String login;
    private String pass;
    private String email; 
    private String pass2; 

    
    @EJB
    UserDAO userDAO;


    
    public String getPass2() {
        return pass2;
    }

    public void setPass2(String pass2) {
        this.pass2 = pass2;
    }



    public String doRegister() {
        FacesContext ctx = FacesContext.getCurrentInstance();

 
        if (pass == null || !pass.equals(pass2)) {
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Hasła nie są identyczne.", null));
            return PAGE_STAY;
        }

        try {
            User newUser = new User();
            newUser.setLogin(login);
            newUser.setEmail(email);

       
            String hashedPass = hashPassword(pass);
            newUser.setPassword(hashedPass);

          
            userDAO.create(newUser);
            userDAO.assignDefaultUserRole(newUser);
            

            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Rejestracja zakończona sukcesem.", null));
            
            return PAGE_LOGIN;
        } catch (Exception e) {
            e.printStackTrace();
            ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Błąd zapisu: " + e.getMessage(), null));
            return PAGE_STAY;
        }
    }
    
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas haszowania hasła", e);
        }
    }
    


    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
    public String getPass() { return pass; }
    public void setPass(String pass) { this.pass = pass; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}