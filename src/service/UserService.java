package service;

import model.User;
import java.util.ArrayList;

public class UserService {

    private ArrayList<User> users;

    public UserService() {
        users = new ArrayList<>();
    }

    public boolean registerUser(User user) {

        if (user == null) {
            return false;
        }

        if (searchUserById(user.getUserId()) != null) {
            System.out.println("User already exists!");
            return false;
        }

        users.add(user);

        System.out.println("User registered successfully!");
        return true;
    }

    // Search user by ID
    public User searchUserById(String userId) {

        for (User user : users) {

            if (user.getUserId().equals(userId)) {
                return user;
            }
        }

        return null;
    }

    public void displayUsers() {

        if (users.isEmpty()) {
            System.out.println("No users registered.");
            return;
        }

        for (User user : users) {
            System.out.println(user);
        }
    }

    public boolean updateUser(User updatedUser) {

        if (updatedUser == null) {
            return false;
        }

        for (int i = 0; i < users.size(); i++) {

            if (users.get(i).getUserId()
                    .equals(updatedUser.getUserId())) {

                users.set(i, updatedUser);

                System.out.println("User updated successfully!");
                return true;
            }
        }

        System.out.println("User not found!");
        return false;
    }

    public boolean removeUser(String userId) {

        User user = searchUserById(userId);

        if (user != null) {

            users.remove(user);

            System.out.println("User removed successfully!");
            return true;
        }

        System.out.println("User not found!");
        return false;
    }

    public ArrayList<User> getAllUsers() {

        return new ArrayList<>(users);
    }
}