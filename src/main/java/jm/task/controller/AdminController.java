package jm.task.controller;

import jm.task.model.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @ModelAttribute
    public void addCurrentUser(
            @AuthenticationPrincipal User currentUser,
            Model model) {
        model.addAttribute("currentUser", currentUser);
    }

    @GetMapping
    public String adminHome() {
        return "admin";
    }
}