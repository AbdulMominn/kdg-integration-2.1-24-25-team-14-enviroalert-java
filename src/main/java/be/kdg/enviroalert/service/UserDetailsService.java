package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.repository.UserRepository;
import org.apache.commons.logging.Log;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.logging.Logger;

@Service
public class UserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    @Autowired
    private UserRepository userRepository;

//    FINDING DETAILS BY USERNAME
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        Logger logger = Logger.getLogger(UserDetailsService.class.getName());
//        logger.info("Attempting to load user: " + username);
//        User userOptional =  userRepository.findByUsername(username);
//
//
//        logger.info("User found: " + userOptional.getUsername());
//        logger.info("Encoded password in DB: " + userOptional.getPassword());
//
//        return org.springframework.security.core.userdetails.User
//                .withUsername(userOptional.getUsername())
//                .password(userOptional.getPassword())
//                .roles("USER")
//                .build();
//    }


//    FINDING DETAILS BY EMAIL
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Logger logger = Logger.getLogger(UserDetailsService.class.getName());
        logger.info("Attempting to load user: " + email);
        User userOptional =  userRepository.findByEmail(email);

        logger.info("User found: " + userOptional.getEmail());
        logger.info("Encoded password in DB: " + userOptional.getPassword());

        return org.springframework.security.core.userdetails.User
                .withUsername(userOptional.getEmail())
                .password(userOptional.getPassword())
                .roles("USER")
                .build();
    }
}
