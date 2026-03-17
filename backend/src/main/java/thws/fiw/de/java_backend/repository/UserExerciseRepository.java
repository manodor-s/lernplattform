package thws.fiw.de.java_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import thws.fiw.de.java_backend.model.UserExercise;
import thws.fiw.de.java_backend.model.UserExerciseId;

@Repository
public interface UserExerciseRepository extends JpaRepository<UserExercise, UserExerciseId> {
    @Query("select count(ue) from UserExercise ue where ue.user.id = :userId and ue.finished = true")
    long countFinishedByUserId(@Param("userId") Long userId);
}
