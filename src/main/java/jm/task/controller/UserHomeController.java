package jm.task.controller;

import jm.task.model.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class UserHomeController {

    @ModelAttribute
    public void addCurrentUser(
            @AuthenticationPrincipal User currentUser,
            Model model) {
        model.addAttribute("currentUser", currentUser);
    }

    @GetMapping("/user")
    public String userHome(
            @AuthenticationPrincipal User user,
            Model model) {

        model.addAttribute("user", user);
        return "user";
    }
}