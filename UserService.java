package com.placement.tracker.service;

import com.placement.tracker.model.AppUser;
import com.placement.tracker.model.Role;
import com.placement.tracker.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser u = users.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new UsernameNotFoundException("No account for " + email));
        return org.springframework.security.core.userdetails.User.withUsername(u.getEmail())
                .password(u.getPassword()).roles(u.getRole().name()).build();
    }

    public AppUser registerStudent(RegisterForm f) {
        AppUser u = new AppUser();
        u.setFullName(f.getFullName().trim());
        u.setEmail(f.getEmail().trim().toLowerCase());
        u.setPassword(encoder.encode(f.getPassword()));
        u.setRole(Role.STUDENT);
        u.setBranch(f.getBranch());
        u.setCgpa(f.getCgpa());
        u.setGraduationYear(f.getGraduationYear());
        return users.save(u);
    }

    public AppUser createAdmin(String name, String email, String rawPassword) {
        AppUser u = new AppUser();
        u.setFullName(name);
        u.setEmail(email.toLowerCase());
        u.setPassword(encoder.encode(rawPassword));
        u.setRole(Role.ADMIN);
        return users.save(u);
    }

    public AppUser current(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow();
    }
}
