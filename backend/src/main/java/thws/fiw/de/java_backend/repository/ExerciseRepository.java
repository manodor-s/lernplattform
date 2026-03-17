package thws.fiw.de.java_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import thws.fiw.de.java_backend.model.Exercise;

@Repository
public interface ExerciseRepository extends JpaRepository<Exercise, Long> {

    List<Exercise> findByLesson_Id(Long lessonId);

    @Query(value = "SELECT id FROM exercise WHERE solutionklasse <> 'todo'", nativeQuery = true)
    List<Long> findIdsWhereSolutionklasseNotTodo();

}
