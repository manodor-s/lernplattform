package thws.fiw.de.java_backend.service;

import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;

    public AuthService(UserRepository userRepository,
                       BCryptPasswordEncoder encoder) {
        this.userRepository = userRepository;
        this.encoder = encoder;
    }

    public void register(String name, String email, String password) {
        System.out.println("AuthService.register called with:");
        System.out.println("Username: " + name);
        System.out.println("Email: " + email);

        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("E-Mail bereits registriert");
        }

        if (userRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Benutzername bereits vergeben");
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(encoder.encode(password));

        userRepository.save(user);
        System.out.println("User saved successfully: " + name);
    }

    public User login(String email, String password) {
        var user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("User nicht gefunden"));

        if (!encoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Falsches Passwort");
        }

        System.out.println("Login successful for: " + email);
        return user;
    }
}