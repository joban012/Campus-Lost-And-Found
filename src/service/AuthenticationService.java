package service;

import model.User;

public class AuthenticationService {

    private final UserService userService;

    public AuthenticationService(UserService userService) {
        this.userService = userService;
    }

    public User login(String userId, String password) {

        if (userId == null || password == null) {
            return null;
        }

        User user = userService.searchUserById(userId);

        if (user != null && user.getPassword().equals(password)) {
            System.out.println("Login successful!");
            return user;
        }

        System.out.println("Invalid ID or password.");
        return null;
    }
}