package be.kdg.enviroalert.presentation.controller;

import be.kdg.enviroalert.domain.User;
import be.kdg.enviroalert.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import be.kdg.enviroalert.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

//    private final UserService userService;
//
//    public LoginController(UserService userService) {
//        this.userService = userService;
//    }
    @RequestMapping("/Login")
    public String login(Model model) {
        model.addAttribute("user", new User());
        return "LoginUser";
    }

//        @PostMapping("/Username")
//        public String getUserById(@RequestParam @PathVariable String username) {
//        User user= userService.findByName(username);
//        logger.debug("Displaying details for user with name{}", username);
//        return "redirect:/Home";
    }


