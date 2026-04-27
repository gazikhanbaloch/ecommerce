package com.bookstore.repository;

import com.bookstore.exception.UserNotFoundException;
import com.bookstore.model.User;
import java.util.*;

public class UserRepository {
    private final Map<String, User> usersById    = new HashMap<>();
    private final Map<String, User> usersByEmail = new HashMap<>();

    public void save(User user) {
        usersById.put(user.getUserId(), user);
        usersByEmail.put(user.getEmail().toLowerCase(), user);
    }

    public User findById(String userId) {
        User u = usersById.get(userId);
        if (u == null) throw new UserNotFoundException(userId);
        return u;
    }

    public User findByEmail(String email) {
        User u = usersByEmail.get(email.toLowerCase());
        if (u == null) throw new UserNotFoundException(email);
        return u;
    }

    public boolean existsByEmail(String email) {
        return usersByEmail.containsKey(email.toLowerCase());
    }

    public List<User> findAll()          { return new ArrayList<>(usersById.values()); }

    public boolean delete(String userId) {
        User u = usersById.remove(userId);
        if (u != null) { usersByEmail.remove(u.getEmail().toLowerCase()); return true; }
        return false;
    }

    public int count() { return usersById.size(); }
}