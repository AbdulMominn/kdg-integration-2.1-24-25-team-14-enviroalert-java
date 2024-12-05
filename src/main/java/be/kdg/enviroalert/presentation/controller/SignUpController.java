package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.Gender;
import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;


@Controller
public class SignUpController {

    private static final Logger logger = LoggerFactory.getLogger(SignUpController.class);

    private final UserService userService;

    public SignUpController(UserService userService) {
        this.userService = userService;
    }

    @RequestMapping("/Signup")
    public String SignUp(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("gender", Gender.values());
        return "CreateUser";
    }

    @PostMapping("/SignupUser")
    public String SignUpUser(@RequestParam("username") String username,
                             @RequestParam("password") String password,
                             @RequestParam("email") String email,
                             @RequestParam("gender") Gender gender) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);
        user.setGender(gender);
        userService.createUser(user);
        return "redirect:/Login";
    }
}
