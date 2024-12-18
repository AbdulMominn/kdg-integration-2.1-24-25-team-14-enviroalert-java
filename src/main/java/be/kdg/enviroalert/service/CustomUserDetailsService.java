package be.kdg.enviroalert.service;

import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.logging.Logger;

/**
 * Custom implementation of UserDetailsService for Spring Security.
 * This service loads user-specific data (by email) during authentication.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = Logger.getLogger(CustomUserDetailsService.class.getName());

    private final UserRepository userRepository;

    /**
     * Constructor for dependency injection of UserRepository.
     *
     * @param userRepository the repository used to fetch user details from the database.
     */
    @Autowired
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Loads user details by email for Spring Security authentication.
     *
     * @param email the email of the user attempting to authenticate.
     * @return the UserDetails object representing the authenticated user.
     * @throws UsernameNotFoundException if the user with the provided email is not found.
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        logger.info("Attempting to load user by email: " + email);

        // Fetch the user from the database using their email
        User user = userRepository.findByEmail(email);

        if (user == null) {
            logger.warning("User not found with email: " + email);
            throw new UsernameNotFoundException("User not found with email: " + email);
        }

        logger.info("User successfully loaded: " + email);

        // Return the user object, which implements UserDetails
        return user;
    }
}
