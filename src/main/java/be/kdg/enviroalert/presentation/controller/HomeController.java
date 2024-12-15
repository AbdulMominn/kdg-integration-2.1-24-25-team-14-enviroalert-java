package be.kdg.enviroalert.presentation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class HomeController {
    @GetMapping("/contact")
    public String showContactPage() {
        return "contact";
    }

    @GetMapping("/FAQ")
    public String showFaqPage() {
        return "FAQ";
    }

//    @GetMapping("/GasLeakReports")
//    public String showReportsPage() {
//        return "gasLeakReports";
//    }

    @GetMapping("/Guide")
    public String showGuidePage() {
        return "guide";
    }

    @GetMapping("/Home")
    public String showHomePage() {
        return "MainPage";
    }

    @GetMapping("/team")
    public String showTeamPage() {
        return "team";
    }
//
//    @GetMapping("/Login")
//    public String LoginPage() { return "LoginUser"; }

    ////for tracer bullet
    @GetMapping("/index")
    public String showIndexPage() {
        return "index";
    }


//    @GetMapping("/AddDevice")
//    public String showAddDevicePage() {
//        return "Add Device";
//    }


}
