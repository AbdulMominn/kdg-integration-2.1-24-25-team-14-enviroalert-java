package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.presentation.viewmodel.UserDTO;

import java.util.List;
import java.util.Optional;


public interface UserService {
    User findByID(Long id);
    User findByName(String name);
    User createUser(User user);
    void saveAll(List<User> userList);
    List<User> getAllUsers();
    List<UserDTO> getUserDTOs();
    User getUserByUsername(String username);
    User getUserByEmail(String email);
    void deleteUser(Long id);
}
