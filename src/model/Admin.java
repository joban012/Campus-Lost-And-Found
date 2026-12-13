package model;

public class Admin extends User {
    private String adminId;
    private String designation;

    public Admin() {
        super();
    }

    public Admin(String userId, String name, String email,
            String phoneNumber, String adminId,
            String designation) {

        super(userId, name, email, phoneNumber);

        this.adminId = adminId;
        this.designation = designation;
    }

    public Admin(String userId, String name, String email,
            String phoneNumber, String password, String adminId,
            String designation) {

        super(userId, name, email, phoneNumber, password);

        this.adminId = adminId;
        this.designation = designation;
    }

    public String getAdminId() {
        return adminId;
    }

    public String getDesignation() {
        return designation;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    @Override
    public String toString() {
        return super.toString() +
                "\nRole: Admin" +
                "\nAdmin ID: " + adminId +
                "\nDesignation: " + designation;
    }
}
