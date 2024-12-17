package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Controller for the Admin Dashboard.
 * Accessible only by users with the ADMIN role.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Displays the admin dashboard with a list of all users.
     *
     * @param model the Model object to pass data to the view.
     * @return the admin dashboard template.
     */
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/admin-dashboard";
    }
}