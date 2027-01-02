package jm.task.controller;

import jakarta.validation.Valid;
import jm.task.model.Role;
import jm.task.model.User;
import jm.task.service.RoleService;
import jm.task.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@Controller
@RequestMapping("/admin/users")
public class UserController {

    private final UserService userService;
    private final RoleService roleService;

    public UserController(UserService userService,
                          RoleService roleService) {
        this.userService = userService;
        this.roleService = roleService;
    }

    @ModelAttribute
    public void addCurrentUser(
            @AuthenticationPrincipal User currentUser,
            Model model) {
        model.addAttribute("currentUser", currentUser);
    }

    @GetMapping
    public String getAllUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", roleService.getAllRoles());
        return "users";
    }

    @GetMapping("/new")
    public String newUser(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("selectedRoleIds", List.of());
        addRoles(model);
        return "user-form";
    }

    @PostMapping("/save")
    public String saveUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            @RequestParam(value = "roleIds", required = false) List<Long> roleIds,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("selectedRoleIds",
                    roleIds == null ? List.of() : roleIds);
            addRoles(model);
            return "user-form";
        }

        user.setRoles(resolveRoles(roleIds));

        try {
            userService.saveUser(user);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue(
                    "username",
                    "duplicate",
                    ex.getMessage()
            );

            model.addAttribute("selectedRoleIds", roleIds);
            addRoles(model);
            return "user-form";
        }

        return "redirect:/admin/users";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);

        if (user == null) {
            return "redirect:/admin/users";
        }

        model.addAttribute("user", user);
        model.addAttribute("selectedRoleIds",
                user.getRoles().stream()
                        .map(Role::getId)
                        .toList());

        addRoles(model);
        return "user-form";
    }

    @PostMapping("/update")
    public String updateUser(
            @Valid @ModelAttribute("user") User user,
            BindingResult bindingResult,
            @RequestParam(value = "roleIds", required = false) List<Long> roleIds,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("selectedRoleIds",
                    roleIds == null ? List.of() : roleIds);
            addRoles(model);
            return "user-form";
        }

        user.setRoles(resolveRoles(roleIds));

        try {
            userService.updateUser(user);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue(
                    "username",
                    "duplicate",
                    ex.getMessage()
            );

            model.addAttribute("selectedRoleIds", roleIds);
            addRoles(model);
            return "user-form";
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        User user = userService.getUserById(id);

        if (user != null) {
            userService.removeUser(user);
        }

        return "redirect:/admin/users";
    }

    private void addRoles(Model model) {
        model.addAttribute("roles", roleService.getAllRoles());
    }

    private Set<Role> resolveRoles(List<Long> roleIds) {
        return roleService.getRolesByIds(roleIds);
    }
}