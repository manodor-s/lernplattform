package thws.fiw.de.java_backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import thws.fiw.de.java_backend.model.Exercise;
import thws.fiw.de.java_backend.model.Hint;

@Repository
public interface HintRepository extends JpaRepository<Hint, Long> {

    List<Hint> findByExercise(Exercise exercise);
}
