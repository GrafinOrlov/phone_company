package model;

public class User {

    private int id_user;
    private String login;
    private String hash_password;
    private String FIO;
    private String role;

    public User() {}

    public User(int id_user, String login, String hash_password,
                String FIO, String role) {
        this.id_user = id_user;
        this.login = login;
        this.hash_password = hash_password;
        this.FIO = FIO;
        this.role = role;
    }

    public int getId_user() { return id_user; }
    public void setId_user(int id_user) { this.id_user = id_user; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getHash_password() { return hash_password; }
    public void setHash_password(String hash_password) { this.hash_password = hash_password; }

    public String getFIO() { return FIO; }
    public void setFIO(String FIO) { this.FIO = FIO; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}