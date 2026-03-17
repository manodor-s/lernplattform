package thws.fiw.de.java_backend.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.repository.UserExerciseRepository;
import thws.fiw.de.java_backend.repository.UserLessonRepository;
import thws.fiw.de.java_backend.repository.UserRepository;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final UserExerciseRepository userExerciseRepository;
    private final UserLessonRepository userLessonRepository;
    private final UserRepository userRepository;

    public ProfileController(UserExerciseRepository userExerciseRepository,
                             UserLessonRepository userLessonRepository,
                             UserRepository userRepository) {
        this.userExerciseRepository = userExerciseRepository;
        this.userLessonRepository = userLessonRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<ProfileProgress> getProfileProgress(HttpServletRequest request) {
        User user = getSessionUser(request);
        if (user == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        long finishedLessons = userLessonRepository.countFinishedByUserId(user.getId());
        long finishedExercises = userExerciseRepository.countFinishedByUserId(user.getId());

        return ResponseEntity.ok(new ProfileProgress(finishedLessons, finishedExercises));
    }

    @GetMapping("/details")
    public ResponseEntity<ProfileDetails> getProfileDetails(HttpServletRequest request) {
        User user = getSessionUser(request);
        if (user == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        return ResponseEntity.ok(new ProfileDetails(user.getName(), user.getEmail(), user.getAvatarData()));
    }

    @PutMapping
    public ResponseEntity<?> updateProfile(@RequestBody ProfileUpdateRequest updateRequest,
                                           HttpServletRequest request) {
        User sessionUser = getSessionUser(request);
        if (sessionUser == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        User user = userRepository.findById(sessionUser.getId())
            .orElse(null);
        if (user == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        String newName = normalize(updateRequest.getName());
        String newEmail = normalize(updateRequest.getEmail());

        if (newName != null && !newName.equals(user.getName())) {
            if (userRepository.findByName(newName).isPresent()) {
                return ResponseEntity.badRequest().body("Benutzername bereits vergeben");
            }
            user.setName(newName);
        }

        if (newEmail != null && !newEmail.equals(user.getEmail())) {
            if (userRepository.findByEmail(newEmail).isPresent()) {
                return ResponseEntity.badRequest().body("E-Mail bereits registriert");
            }
            user.setEmail(newEmail);
        }

        userRepository.save(user);
        setSessionUser(request, user);

        return ResponseEntity.ok(new ProfileDetails(user.getName(), user.getEmail(), user.getAvatarData()));
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> updateAvatar(@RequestParam("file") MultipartFile file,
                                          HttpServletRequest request) {
        User sessionUser = getSessionUser(request);
        if (sessionUser == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body("Kein Bild hochgeladen");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body("Nur Bilddateien erlaubt");
        }

        if (file.getSize() > 2_000_000) {
            return ResponseEntity.badRequest().body("Bild ist zu groß (max 2MB)");
        }

        User user = userRepository.findById(sessionUser.getId())
            .orElse(null);
        if (user == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        try {
            String base64 = Base64.getEncoder().encodeToString(file.getBytes());
            String dataUrl = "data:" + contentType + ";base64," + base64;
            user.setAvatarData(dataUrl);
            userRepository.save(user);
            setSessionUser(request, user);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Profilbild konnte nicht gespeichert werden");
        }

        return ResponseEntity.ok(new ProfileDetails(user.getName(), user.getEmail(), user.getAvatarData()));
    }

    public static class ProfileProgress {
        private final long finishedLessons;
        private final long finishedExercises;

        public ProfileProgress(long finishedLessons, long finishedExercises) {
            this.finishedLessons = finishedLessons;
            this.finishedExercises = finishedExercises;
        }

        public long getFinishedLessons() {
            return finishedLessons;
        }

        public long getFinishedExercises() {
            return finishedExercises;
        }
    }

    public static class ProfileDetails {
        private final String name;
        private final String email;
        private final String avatarData;

        public ProfileDetails(String name, String email, String avatarData) {
            this.name = name;
            this.email = email;
            this.avatarData = avatarData;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getAvatarData() {
            return avatarData;
        }
    }

    public static class ProfileUpdateRequest {
        private String name;
        private String email;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    private User getSessionUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        Object userIdObj = session.getAttribute("userId");
        if (!(userIdObj instanceof Long)) {
            return null;
        }
        Long userId = (Long) userIdObj;
        return userRepository.findById(userId).orElse(null);
    }

    private void setSessionUser(HttpServletRequest request, User user) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute("userId", user != null ? user.getId() : null);
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
