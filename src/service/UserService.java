package service;

import model.Admin;
import model.Student;
import model.User;
import utility.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    public void validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null.");
        }
        if (isBlank(user.getUserId())) {
            throw new IllegalArgumentException("User ID is required.");
        }
        if (isBlank(user.getName())) {
            throw new IllegalArgumentException("Name is required.");
        }
        if (isBlank(user.getEmail()) || !isValidEmail(user.getEmail())) {
            throw new IllegalArgumentException("A valid email address is required.");
        }
        if (isBlank(user.getPhoneNumber()) || !isValidPhone(user.getPhoneNumber())) {
            throw new IllegalArgumentException("Phone number must contain 10 to 15 digits.");
        }

        if (user instanceof Student) {
            Student student = (Student) user;
            if (isBlank(student.getStudentId())) {
                throw new IllegalArgumentException("Student ID is required.");
            }
            if (isBlank(student.getCourse())) {
                throw new IllegalArgumentException("Course is required.");
            }
            if (student.getYear() < 1 || student.getYear() > 10) {
                throw new IllegalArgumentException("Year must be between 1 and 10.");
            }
        } else if (user instanceof Admin) {
            Admin admin = (Admin) user;
            if (isBlank(admin.getAdminId())) {
                throw new IllegalArgumentException("Admin ID is required.");
            }
            if (isBlank(admin.getDesignation())) {
                throw new IllegalArgumentException("Designation is required.");
            }
        }
    }

    public void registerUser(User user) {
        validateUser(user);

        if (existsByUserId(user.getUserId())) {
            throw new IllegalArgumentException("User ID already exists: " + user.getUserId());
        }
        if (existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email is already registered: " + user.getEmail());
        }
        if (user instanceof Student) {
            Student student = (Student) user;
            if (existsByStudentId(student.getStudentId())) {
                throw new IllegalArgumentException("Student ID is already registered: " + student.getStudentId());
            }
        }

        String sql = "INSERT INTO users "
                + "(user_id, name, email, phone_number, password, role, "
                + "student_id, course, year, admin_id, designation) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getUserId().trim());
            ps.setString(2, user.getName().trim());
            ps.setString(3, user.getEmail().trim());
            ps.setString(4, user.getPhoneNumber().trim());
            ps.setString(5, user.getPassword() != null ? user.getPassword() : "");

            if (user instanceof Student) {
                Student student = (Student) user;
                ps.setString(6, "Student");
                ps.setString(7, student.getStudentId().trim());
                ps.setString(8, student.getCourse().trim());
                ps.setInt(9, student.getYear());
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.VARCHAR);
            } else if (user instanceof Admin) {
                Admin admin = (Admin) user;
                ps.setString(6, "Admin");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setString(10, admin.getAdminId().trim());
                ps.setString(11, admin.getDesignation().trim());
            } else {
                ps.setString(6, "User");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.INTEGER);
                ps.setNull(10, Types.VARCHAR);
                ps.setNull(11, Types.VARCHAR);
            }

            ps.executeUpdate();
            System.out.println("User registered successfully!");

        } catch (SQLException e) {
            throw new RuntimeException("Error registering user: " + e.getMessage(), e);
        }
    }

    public User searchUserById(String userId) {
        if (isBlank(userId)) {
            return null;
        }
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching user: " + e.getMessage());
        }

        return null;
    }

    public User searchUserByEmail(String email) {
        if (isBlank(email)) {
            return null;
        }
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error searching user by email: " + e.getMessage());
        }

        return null;
    }

    public void displayUsers() {
        List<User> users = getAllUsers();

        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for (User user : users) {
            System.out.println("----------------------------------");
            System.out.println(user);
        }
        System.out.println("----------------------------------");
    }

    public void updateUser(User user) {
        validateUser(user);

        User existingByEmail = searchUserByEmail(user.getEmail());
        if (existingByEmail != null && !existingByEmail.getUserId().equalsIgnoreCase(user.getUserId().trim())) {
            throw new IllegalArgumentException("Email is already used by another user.");
        }

        String sql = "UPDATE users SET name = ?, email = ?, phone_number = ?, password = ?, "
                + "student_id = ?, course = ?, year = ?, admin_id = ?, designation = ? "
                + "WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user.getName().trim());
            ps.setString(2, user.getEmail().trim());
            ps.setString(3, user.getPhoneNumber().trim());
            ps.setString(4, user.getPassword() != null ? user.getPassword() : "");

            if (user instanceof Student) {
                Student student = (Student) user;
                ps.setString(5, student.getStudentId().trim());
                ps.setString(6, student.getCourse().trim());
                ps.setInt(7, student.getYear());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else if (user instanceof Admin) {
                Admin admin = (Admin) user;
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.INTEGER);
                ps.setString(8, admin.getAdminId().trim());
                ps.setString(9, admin.getDesignation().trim());
            } else {
                ps.setNull(5, Types.VARCHAR);
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.INTEGER);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            }

            ps.setString(10, user.getUserId().trim());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("User updated successfully!");
            } else {
                System.out.println("User not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error updating user: " + e.getMessage(), e);
        }
    }

    public void removeUser(String userId) {
        if (isBlank(userId)) {
            throw new IllegalArgumentException("User ID cannot be empty.");
        }

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, userId.trim());

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("User removed successfully!");
            } else {
                System.out.println("User not found.");
            }

        } catch (SQLException e) {
            System.out.println("Error removing user: " + e.getMessage());
        }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        String sql = "SELECT * FROM users ORDER BY user_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving users: " + e.getMessage());
        }

        return users;
    }

    public boolean existsByUserId(String userId) {
        return searchUserById(userId) != null;
    }

    public boolean existsByEmail(String email) {
        return searchUserByEmail(email) != null;
    }

    public boolean existsByStudentId(String studentId) {
        if (isBlank(studentId)) {
            return false;
        }
        String sql = "SELECT 1 FROM users WHERE student_id = ?";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Error checking student ID: " + e.getMessage());
            return false;
        }
    }

    public String generateStudentUserId() {
        int maxNumber = 100;
        String sql = "SELECT user_id FROM users WHERE user_id LIKE 'U%'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("user_id");
                if (id != null && id.length() > 1) {
                    try {
                        int num = Integer.parseInt(id.substring(1));
                        if (num > maxNumber) {
                            maxNumber = num;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (SQLException e) {
            System.out.println("Error generating user ID: " + e.getMessage());
        }
        return "U" + (maxNumber + 1);
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        String userId = rs.getString("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String phone = rs.getString("phone_number");
        String password = rs.getString("password");
        String role = rs.getString("role");

        if ("Student".equalsIgnoreCase(role)) {
            return new Student(
                    userId,
                    name,
                    email,
                    phone,
                    password,
                    rs.getString("student_id"),
                    rs.getString("course"),
                    rs.getInt("year"));
        } else if ("Admin".equalsIgnoreCase(role)) {
            return new Admin(
                    userId,
                    name,
                    email,
                    phone,
                    password,
                    rs.getString("admin_id"),
                    rs.getString("designation"));
        } else {
            return new User(userId, name, email, phone, password);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isValidEmail(String email) {
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        int dotIndex = trimmed.lastIndexOf('.');
        return atIndex > 0 && dotIndex > atIndex + 1 && dotIndex < trimmed.length() - 1;
    }

    private boolean isValidPhone(String phone) {
        String digitsOnly = phone.replaceAll("[\\s\\-+()]", "");
        return digitsOnly.matches("\\d{10,15}");
    }
}
