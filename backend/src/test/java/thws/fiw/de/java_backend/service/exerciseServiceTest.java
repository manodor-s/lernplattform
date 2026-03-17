package thws.fiw.de.java_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import thws.fiw.de.java_backend.model.Exercise;
import thws.fiw.de.java_backend.model.Hint;
import thws.fiw.de.java_backend.model.User;
import thws.fiw.de.java_backend.model.UserExerciseAnswer;
import thws.fiw.de.java_backend.repository.ExerciseRepository;
import thws.fiw.de.java_backend.repository.UserExerciseAnswerRepository;
import thws.fiw.de.java_backend.repository.UserRepository;

class ExerciseServiceTest {

    @Mock
    private ExerciseRepository exerciseRepository;
    @Mock
    private Judge0Service judge0Service;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserExerciseAnswerRepository userExerciseAnswerRepository;

    @InjectMocks
    private ExerciseService exerciseService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllExercises_returnsList() {
        Exercise ex1 = new Exercise();
        Exercise ex2 = new Exercise();
        when(exerciseRepository.findAll()).thenReturn(List.of(ex1, ex2));

        List<Exercise> result = exerciseService.getAllExercises();

        assertEquals(2, result.size());
        verify(exerciseRepository).findAll();
    }

    @Test
    void getExerciseById_found() {
        Exercise ex = new Exercise();
        when(exerciseRepository.findById(1L)).thenReturn(Optional.of(ex));

        Optional<Exercise> result = exerciseService.getExerciseById(1L);

        assertTrue(result.isPresent());
        assertEquals(ex, result.get());
        verify(exerciseRepository).findById(1L);
    }

    @Test
    void getExerciseById_notFound() {
        when(exerciseRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Exercise> result = exerciseService.getExerciseById(1L);

        assertFalse(result.isPresent());
        verify(exerciseRepository).findById(1L);
    }

    @Test
    void getExercisesByLessonId_returnsList() {
        Exercise ex = new Exercise();
        when(exerciseRepository.findByLesson_Id(5L)).thenReturn(List.of(ex));

        List<Exercise> result = exerciseService.getExercisesByLessonId(5L);

        assertEquals(1, result.size());
        verify(exerciseRepository).findByLesson_Id(5L);
    }

    @Test
    void saveExercise_savesAndReturns() {
        Exercise ex = new Exercise();
        when(exerciseRepository.save(ex)).thenReturn(ex);

        Exercise result = exerciseService.saveExercise(ex);

        assertEquals(ex, result);
        verify(exerciseRepository).save(ex);
    }

    @Test
    void updateExercise_found_updatesAndSaves() {
        Exercise existing = new Exercise();
        existing.setTitle("Old");
        Exercise update = new Exercise();
        update.setTitle("New");
        update.setDescription("desc");
        update.setHints(new ArrayList<>());

        when(exerciseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(exerciseRepository.save(existing)).thenReturn(existing);

        Optional<Exercise> result = exerciseService.updateExercise(1L, update);

        assertTrue(result.isPresent());
        assertEquals("New", existing.getTitle());
        verify(exerciseRepository).findById(1L);
        verify(exerciseRepository).save(existing);
    }

    @Test
    void updateExercise_notFound_returnsEmpty() {
        Exercise update = new Exercise();
        when(exerciseRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Exercise> result = exerciseService.updateExercise(1L, update);

        assertFalse(result.isPresent());
        verify(exerciseRepository).findById(1L);
        verify(exerciseRepository, never()).save(any());
    }

    @Test
    void deleteExercise_found_deletes() {
        Exercise ex = new Exercise();
        when(exerciseRepository.findById(1L)).thenReturn(Optional.of(ex));

        boolean result = exerciseService.deleteExercise(1L);

        assertTrue(result);
        verify(exerciseRepository).delete(ex);
    }

    @Test
    void deleteExercise_notFound_returnsFalse() {
        when(exerciseRepository.findById(1L)).thenReturn(Optional.empty());

        boolean result = exerciseService.deleteExercise(1L);

        assertFalse(result);
        verify(exerciseRepository, never()).delete(any());
    }

    @Test
    void saveExercise_withHints_savesHints() {
        Exercise ex = new Exercise();
        Hint hint1 = new Hint();
        hint1.setText("Tipp 1");
        Hint hint2 = new Hint();
        hint2.setText("Tipp 2");
        ex.setHints(List.of(hint1, hint2));

        when(exerciseRepository.save(ex)).thenReturn(ex);

        Exercise result = exerciseService.saveExercise(ex);

        assertEquals(2, result.getHints().size());
        assertEquals("Tipp 1", result.getHints().get(0).getText());
        assertEquals("Tipp 2", result.getHints().get(1).getText());
        verify(exerciseRepository).save(ex);
    }

    @Test
    void updateExercise_updatesHints() {
        Exercise existing = new Exercise();
        existing.setHints(new ArrayList<>());
        Exercise update = new Exercise();
        Hint newHint = new Hint();
        newHint.setText("Neuer Tipp");
        update.setHints(List.of(newHint));

        when(exerciseRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(exerciseRepository.save(existing)).thenReturn(existing);

        Optional<Exercise> result = exerciseService.updateExercise(1L, update);

        assertTrue(result.isPresent());
        assertEquals(1, existing.getHints().size());
        assertEquals("Neuer Tipp", existing.getHints().get(0).getText());
        verify(exerciseRepository).save(existing);
    }

}
