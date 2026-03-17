package thws.fiw.de.java_backend.controller;

import jakarta.servlet.http.HttpSession;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.repository.UserRepository;
import thws.fiw.de.java_backend.service.UserExerciseService;

@RestController
@RequestMapping("/api/user-exercises")
@CrossOrigin(origins = "*")
public class UserExerciseController {

    private final UserExerciseService userExerciseService;
    private final UserRepository userRepository;

    public UserExerciseController(UserExerciseService userExerciseService, UserRepository userRepository) {
        this.userExerciseService = userExerciseService;
        this.userRepository = userRepository;
    }

    @GetMapping("/exercise/{exerciseId}")
    public ResponseEntity<UserExerciseService.UserExerciseStatus> getExerciseStatus(
            @PathVariable Long exerciseId,
            HttpSession session) {
        Optional<User> userOpt = resolveUser(session);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        return userExerciseService.getStatus(userOpt.get(), exerciseId)
                .map(ResponseEntity::ok)
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    private Optional<User> resolveUser(HttpSession session) {
        Object userIdObj = session.getAttribute("userId");
        if (!(userIdObj instanceof Long)) {
            return Optional.empty();
        }
        Long userId = (Long) userIdObj;
        return userRepository.findById(userId);
    }
}
