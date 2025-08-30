package adminfooddelivery.adminfooddelivery.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;

@Controller
public class MainController {
    @GetMapping("/")
    public String Welcomepage() {
        return "welcomepage";
    }
    @GetMapping("/login") 
    public String loginpage() {
        return "login_page";
    }
    @GetMapping("/signup")
    public String signup() {
        return "signup_page";
    }
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard_page";
    }
    @GetMapping("/orders")
    public String orders() {
        return "orders_page";
    }
    @GetMapping("/items")
    public String items() {
        return "items_page";
    }
    @GetMapping("/profile")
    public String profile() {
        return "profile_page";
    }    
}
