package vn.iotstar.customersupportchat.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/customer")
    public String customer(Model model) {
        model.addAttribute("staff", false);
        return "chat";
    }

    @GetMapping("/support")
    public String support(Model model) {
        model.addAttribute("staff", true);
        return "chat";
    }
}
