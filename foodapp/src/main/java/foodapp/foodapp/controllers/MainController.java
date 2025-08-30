package foodapp.foodapp.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;

@Controller
public class MainController {

    @GetMapping("/")
    public String welcomePage() {
        return "welcome.html";
    }

    @GetMapping("/cart")
    public String cartPage() {
        return "cart.html";
    }

    @GetMapping("/login")
    public String userLoginPage() {
        return "login.html";
    }

    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "dashboard.html";
    }

    @GetMapping("/forgotpassword")
    public String forgotpasswordPage() {
        return "forgotpassword.html";
    }

    @GetMapping("/currentpassword")
    public String currentpasswordPage() {
        return "currentpassword.html";
    }

    @GetMapping("/checkout")
    public String checkoutPage() {
        return "checkout.html";
    }

    @GetMapping("/food-details")
    public String foodDetailsPage() {
        return "fooddetails.html";
    }

    @GetMapping("/menu")
    public String menuPage() {
        return "menu.html";
    }

    @GetMapping("/orderconfirm")
    public String orderconfirmPage() {
        return "orderconfirm.html";
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "profile.html";
    }

    @GetMapping("/signup-page")
    public String signupPage() {
        return "signup.html";
    }
    @GetMapping("/FoodOrderTracking")
    public String FoodOrderTracking() {
        return "FoodOrderTracking.html";
    }
}