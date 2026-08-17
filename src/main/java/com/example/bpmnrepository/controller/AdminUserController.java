package com.example.bpmnrepository.controller;

import com.example.bpmnrepository.entity.Role;
import com.example.bpmnrepository.entity.User;
import com.example.bpmnrepository.repository.RoleRepository;
import com.example.bpmnrepository.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Set;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserController(UserRepository userRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/create")
    public String createUser(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam(defaultValue = "ROLE_USER") String roleName) {

        if (userRepository.findByUsername(username).isPresent()) {
            return "redirect:/admin?error=UserExists";
        }

        // Rolle laden oder neu anlegen falls nicht vorhanden
        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> roleRepository.save(new Role(roleName)));

        // Passwörter MÜSSEN mit BCrypt verschlüsselt werden!
        String encodedPassword = passwordEncoder.encode(password);

        User newUser = new User(username, encodedPassword, Set.of());
        userRepository.save(newUser);

        return "redirect:/admin?success=UserCreated";
    }
}
