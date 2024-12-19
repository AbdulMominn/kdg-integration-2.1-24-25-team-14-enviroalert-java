package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.presentation.viewmodel.SensorDTO;
import be.kdg.enviroalert.presentation.viewmodel.UserDTO;
import be.kdg.enviroalert.service.SensorService;
import be.kdg.enviroalert.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Controller for the Admin Dashboard.
 * Accessible only by users with the ADMIN role.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {
    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);
    private final UserService userService;
    private final SensorService sensorService;

    public AdminController(UserService userService, SensorService sensorService) {
        this.userService = userService;
        this.sensorService = sensorService;
    }

    /**
     * Displays the admin dashboard with a list of all users.
     *
     * @param model the Model object to pass data to the view.
     * @return the admin dashboard template.
     */
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        List<UserDTO> users = userService.getUserDTOs();
        model.addAttribute("users", users);
        return "admin/dashboard";
    }

    @GetMapping("/user-details")
    public String getUserDetails(@RequestParam Long userId, Model model) {
        logger.info("Fetching details for user with ID: {}", userId);

        User user = userService.findByID(userId);

        if (user != null) {
            logger.info("User found: {}", user.getUsername());
            model.addAttribute("user", user);

            // Fetch sensors using SensorService
            List<SensorDTO> sensorDTOs = sensorService.getSensorDTOsByUser(user);
            model.addAttribute("sensors", sensorDTOs);
        } else {
            logger.warn("User with ID: {} not found.", userId);
            model.addAttribute("error", "User not found.");
        }
        return "admin/user-details";
    }
}