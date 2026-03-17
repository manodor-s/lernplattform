package thws.fiw.de.java_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import thws.fiw.de.java_backend.service.AuthService;
import thws.fiw.de.java_backend.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String getRegisterForm() {
        return "Registration form would be here. Use POST to register.";
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
        try {
            System.out.println("Register request received:");
            System.out.println("Username: " + request.getName());
            System.out.println("Email: " + request.getEmail());
            System.out.println("Password: " + (request.getPassword() != null ? "[SET]" : "null"));

            authService.register(
                request.getName(),
                request.getEmail(),
                request.getPassword()
            );

            return ResponseEntity.ok("{\"message\":\"User registered successfully\",\"username\":\"" + request.getName() + "\"}");

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("{\"error\":\"Internal server error\"}");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        try {
            System.out.println("Login attempt for email: " + request.getEmail());

            User user = authService.login(request.getEmail(), request.getPassword());

            HttpSession session = httpRequest.getSession(true);
            session.setAttribute("userId", user.getId());

            return ResponseEntity.ok("{\"message\":\"Login successful\",\"name\":\"" + user.getName() + "\"}");

        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body("{\"error\":\"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("{\"error\":\"Internal server error\"}");
        }
    }

    public static class RegisterRequest {
        private String name;
        private String email;
        private String password;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    public static class LoginRequest {
        private String email;
        private String password;

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}