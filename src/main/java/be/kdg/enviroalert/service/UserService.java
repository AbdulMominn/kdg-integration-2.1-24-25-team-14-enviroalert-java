package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User findByID(Long id);
    User findByName(String name);
    User createUser(User user);
    void saveAll(List<User> userList);
    List<User> getAllUsers();
    Optional<User> getUserByUsername(String username);
    Optional<User> getUserByEmail(String email);
    void deleteUser(Long id);
}
