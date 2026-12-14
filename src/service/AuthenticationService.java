package service;

import model.Admin;
import model.Student;
import model.User;

public class AuthenticationService {

    private final UserService userService;

    public AuthenticationService(UserService userService) {
        this.userService = userService;
    }

    public AuthenticationService() {
        this.userService = new UserService();
    }

    public void registerStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student details cannot be null.");
        }
        if (student.getPassword() == null || student.getPassword().trim().length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters long.");
        }
        userService.registerUser(student);
    }

    
    public Student loginStudent(String identifier, String password) {
        User user = findUserByIdOrEmail(identifier);
        if (user == null || !(user instanceof Student)) {
            return null;
        }
        if (password == null || !password.equals(user.getPassword())) {
            return null;
        }
        return (Student) user;
    }

    
    public Admin loginAdmin(String identifier, String password) {
        User user = findUserByIdOrEmail(identifier);
        if (user == null || !(user instanceof Admin)) {
            return null;
        }
        if (password == null || !password.equals(user.getPassword())) {
            return null;
        }
        return (Admin) user;
    }

    private User findUserByIdOrEmail(String identifier) {
        if (identifier == null || identifier.trim().isEmpty()) {
            return null;
        }
        String trimmed = identifier.trim();
        User user = userService.searchUserById(trimmed);
        if (user == null) {
            user = userService.searchUserByEmail(trimmed);
        }
        return user;
    }
}
