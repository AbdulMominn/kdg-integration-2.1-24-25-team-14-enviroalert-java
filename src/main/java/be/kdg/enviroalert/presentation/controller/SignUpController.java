package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.Gender;
import be.kdg.enviroalert.domain.Role;
import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;


@Controller
public class SignUpController {

    private static final Logger logger = LoggerFactory.getLogger(SignUpController.class);

    private final UserService userService;


    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/test-password")
    @ResponseBody
    public String testPassword(@RequestParam String rawPassword, @RequestParam String encodedPassword) {
        boolean matches = passwordEncoder.matches(rawPassword, encodedPassword);
        return matches ? "Password matches" : "Password does not match";
    }

    public SignUpController(UserService userService) {
        this.userService = userService;

    }
    // Show the signup form
    @RequestMapping("/Signup")
    public String SignUp(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("gender", Gender.values());
        return "CreateUser";
    }

    // Handle form submission for creating a new user
    @PostMapping("/SignupUser")
    public String SignUpUser(@AuthenticationPrincipal @RequestParam("username") String username,
                             @RequestParam("password") String password,
                             @RequestParam("email") String email,
                             @RequestParam("gender") Gender gender) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setGender(gender);
        user.setRole(Role.USER);
        userService.createUser(user);
        return "redirect:/Login";


    }
}
