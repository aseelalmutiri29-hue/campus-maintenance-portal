package edu.campus.maintenance.accounts;

import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;

@Service
public class AccountService {
    private final UserStore users;
    private final PasswordEncoder encoder;
    public AccountService(UserStore users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }
    public void register(RegistrationForm form) {
        String email = form.getEmail().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmail(email)) throw new IllegalArgumentException("Email is already registered.");
        if (form.getPassword().getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalArgumentException("Password is too long.");
        try {
            users.saveAndFlush(new CampusUser(form.getFullName().trim(), email,
                encoder.encode(form.getPassword()), AccountRole.STUDENT));
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Email is already registered.");
        }
    }
}
