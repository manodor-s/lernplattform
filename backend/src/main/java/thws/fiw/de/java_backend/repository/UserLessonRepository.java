package thws.fiw.de.java_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import thws.fiw.de.java_backend.model.UserLesson;
import thws.fiw.de.java_backend.model.UserLessonId;

@Repository
public interface UserLessonRepository extends JpaRepository<UserLesson, UserLessonId> {
    @Query("select count(ul) from UserLesson ul where ul.user.id = :userId and ul.finished = true")
    long countFinishedByUserId(@Param("userId") Long userId);
}
