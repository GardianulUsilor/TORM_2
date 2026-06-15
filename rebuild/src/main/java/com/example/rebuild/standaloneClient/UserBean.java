package com.example.rebuild.standaloneClient;

import com.example.rebuild.ejb.UserDTO;
import com.example.rebuild.ejbClient.FirstStatelessEjbRemote;
import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named("userBean")
@ViewScoped
public class UserBean implements Serializable {
    private String name;
    private String password;
    private String id;
    private List<UserDTO> userList;

    @EJB
    private FirstStatelessEjbRemote firstStatelessEjb;

    @PostConstruct
    public void init() {
        // userList = firstStatelessEjb.getAllUsers();
        try {
            if (firstStatelessEjb == null) {
                System.err.println("EJB injection failed: firstStatelessEjb is null");
            } else {
                userList = firstStatelessEjb.getAllUsers();
            }
        } catch (Exception e) {
            System.err.println("Error during init(): " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void addUser() {
        try {
            UserDTO existing = firstStatelessEjb.findByUsername(name);
            if (existing != null) {
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "Username already exists, pick another.", null));
                return;
            }

            firstStatelessEjb.insert(name, password);
            userList = firstStatelessEjb.getAllUsers();
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_INFO,
                            "Account created successfully.", null));
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Registration failed: " + e.getMessage(), null));
            e.printStackTrace();
        }
    }

    public void login() {
        // firstStatelessEjb.getAllUsers();
        try {
            UserDTO user = firstStatelessEjb.getUserByUsername(name, password);
            if (user != null && user.getUserPassword().equals(password)) {
                id = String.valueOf(user.getUserId());
                System.out.println("Login successful for user: " + name);
                FacesContext.getCurrentInstance().getExternalContext().getSessionMap().put("userId", user.getUserId());
                FacesContext.getCurrentInstance().getExternalContext().redirect("home.xhtml");
            } else {
                System.out.println("Login failed for user: " + name);
                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_ERROR,
                                "Invalid username or password.", null));
            }
        } catch (Exception e) {
            System.err.println("Error during login: " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Login failed. Please try again.", null));
        }
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "users.xhtml?faces-redirect=true";
    }

    public String deleteAccount() {
        try {
            Integer userId = (Integer) FacesContext.getCurrentInstance()
                    .getExternalContext().getSessionMap().get("userId");

            if (userId != null) {
                firstStatelessEjb.deleteUser(userId);

                // clear the session
                FacesContext.getCurrentInstance().getExternalContext().invalidateSession();

                FacesContext.getCurrentInstance().addMessage(null,
                        new FacesMessage(FacesMessage.SEVERITY_INFO,
                                "Your account has been deleted.", null));

                // ✅ navigate to users.xhtml (redirect avoids stale view)
                return "users.xhtml?faces-redirect=true";
            }
        } catch (Exception e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR,
                            "Error deleting account: " + e.getMessage(), null));
            e.printStackTrace();
        }
        return null; // stay on the same page if something went wrong
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<UserDTO> getUserList() {
        return userList;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
