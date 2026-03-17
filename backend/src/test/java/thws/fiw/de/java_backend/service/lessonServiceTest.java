package thws.fiw.de.java_backend.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import thws.fiw.de.java_backend.model.Lesson;
import thws.fiw.de.java_backend.repository.LessonRepository;

class LessonServiceTest {

    @Mock
    private LessonRepository lessonRepository;

    @InjectMocks
    private LessonService lessonService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllLessons_returnsLessons() {
        Lesson lesson1 = new Lesson();
        Lesson lesson2 = new Lesson();
        when(lessonRepository.findAllByOrderByMetaOrdinalAsc()).thenReturn(List.of(lesson1, lesson2));

        List<Lesson> result = lessonService.getAllLessons();

        assertEquals(2, result.size());
        verify(lessonRepository).findAllByOrderByMetaOrdinalAsc();
    }

    @Test
    void getLessonById_found() {
        Lesson lesson = new Lesson();
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));

        Optional<Lesson> result = lessonService.getLessonById(1L);

        assertTrue(result.isPresent());
        assertEquals(lesson, result.get());
        verify(lessonRepository).findById(1L);
    }

    @Test
    void getLessonById_notFound() {
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Lesson> result = lessonService.getLessonById(1L);

        assertFalse(result.isPresent());
        verify(lessonRepository).findById(1L);
    }

    @Test
    void createLesson_savesLesson() {
        Lesson lesson = new Lesson();
        when(lessonRepository.save(lesson)).thenReturn(lesson);

        Lesson result = lessonService.createLesson(lesson);

        assertEquals(lesson, result);
        verify(lessonRepository).save(lesson);
    }

    @Test
    void updateLesson_found_updatesAndSaves() {
        Lesson existing = new Lesson();
        Lesson update = new Lesson();
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(lessonRepository.save(existing)).thenReturn(existing);

        Optional<Lesson> result = lessonService.updateLesson(1L, update);

        assertTrue(result.isPresent());
        verify(lessonRepository).findById(1L);
        verify(lessonRepository).save(existing);
    }

    @Test
    void updateLesson_notFound_returnsEmpty() {
        Lesson update = new Lesson();
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        Optional<Lesson> result = lessonService.updateLesson(1L, update);

        assertFalse(result.isPresent());
        verify(lessonRepository).findById(1L);
        verify(lessonRepository, never()).save(any());
    }

    @Test
    void deleteLesson_found_deletes() {
        Lesson lesson = new Lesson();
        when(lessonRepository.findById(1L)).thenReturn(Optional.of(lesson));

        boolean result = lessonService.deleteLesson(1L);

        assertTrue(result);
        verify(lessonRepository).delete(lesson);
    }

    @Test
    void deleteLesson_notFound_returnsFalse() {
        when(lessonRepository.findById(1L)).thenReturn(Optional.empty());

        boolean result = lessonService.deleteLesson(1L);

        assertFalse(result);
        verify(lessonRepository, never()).delete(any());
    }
}
