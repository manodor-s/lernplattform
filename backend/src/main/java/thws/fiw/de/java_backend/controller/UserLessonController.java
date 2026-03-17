package thws.fiw.de.java_backend.controller;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.model.UserLesson;
import thws.fiw.de.java_backend.repository.UserRepository;
import thws.fiw.de.java_backend.service.UserLessonService;

import java.util.Optional;

@RestController
@RequestMapping("/api/user-lessons")
@CrossOrigin(origins = "*")
public class UserLessonController {

    private final UserLessonService userLessonService;
    private final UserRepository userRepository;

    public UserLessonController(UserLessonService userLessonService, UserRepository userRepository) {
        this.userLessonService = userLessonService;
        this.userRepository = userRepository;
    }

    @GetMapping("/lesson/{lessonId}")
    public ResponseEntity<UserLessonStatusResponse> getLessonStatus(@PathVariable Long lessonId, HttpSession session) {
        Optional<User> userOpt = resolveUser(session);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        boolean finished = userLessonService.getFinishedStatus(userOpt.get().getId(), lessonId);
        return ResponseEntity.ok(new UserLessonStatusResponse(lessonId, finished));
    }

    @PatchMapping("/lesson/{lessonId}")
    public ResponseEntity<UserLessonStatusResponse> updateLessonStatus(
            @PathVariable Long lessonId,
            @RequestBody UserLessonStatusRequest request,
            HttpSession session) {
        Optional<User> userOpt = resolveUser(session);
        if (userOpt.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        if (request == null) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

        Optional<UserLesson> updated = userLessonService.setFinished(userOpt.get(), lessonId, request.isFinished());
        if (updated.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return ResponseEntity.ok(new UserLessonStatusResponse(lessonId, updated.get().isFinished()));
    }

    private Optional<User> resolveUser(HttpSession session) {
        Object userIdObj = session.getAttribute("userId");
        if (!(userIdObj instanceof Long)) {
            return Optional.empty();
        }
        Long userId = (Long) userIdObj;
        return userRepository.findById(userId);
    }

    public static class UserLessonStatusRequest {
        private boolean finished;

        public boolean isFinished() {
            return finished;
        }

        public void setFinished(boolean finished) {
            this.finished = finished;
        }
    }

    public static class UserLessonStatusResponse {
        private Long lessonId;
        private boolean finished;

        public UserLessonStatusResponse(Long lessonId, boolean finished) {
            this.lessonId = lessonId;
            this.finished = finished;
        }

        public Long getLessonId() {
            return lessonId;
        }

        public void setLessonId(Long lessonId) {
            this.lessonId = lessonId;
        }

        public boolean isFinished() {
            return finished;
        }

        public void setFinished(boolean finished) {
            this.finished = finished;
        }
    }
}
