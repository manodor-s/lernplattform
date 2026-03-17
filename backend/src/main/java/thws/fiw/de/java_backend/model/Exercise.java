package thws.fiw.de.java_backend.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;

@Entity
@Table(name = "exercise")
@XmlRootElement(name = "exercise")
@XmlAccessorType(XmlAccessType.FIELD)
public class Exercise {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id")
    @JsonIgnore
    private Lesson lesson;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @jakarta.persistence.Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "exercise_id")
    @XmlElementWrapper(name = "hints")
    @XmlElement(name = "hint")
    @JsonManagedReference
    private List<Hint> hints;

    @jakarta.persistence.Column(columnDefinition = "TEXT")
    private String testklasse;

    @jakarta.persistence.Column(columnDefinition = "TEXT")
    private String templateklasse;

    @jakarta.persistence.Column(columnDefinition = "TEXT")
    private String solutionklasse;

    public Lesson getLesson() {
        return lesson;
    }

    public void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }

    @JsonProperty("lessonId")
    public Long getLessonId() {
        return lesson != null ? lesson.getId() : null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Hint> getHints() {
        return hints;
    }

    public void setHints(List<Hint> hints) {
        this.hints = hints;
    }

    public String getTestklasse() {
        return testklasse;
    }

    public void setTestklasse(String testklasse) {
        this.testklasse = testklasse;
    }

    public String getTemplateklasse() {
        return templateklasse;
    }

    public void setTemplateklasse(String templateklasse) {
        this.templateklasse = templateklasse;
    }

    public String getSolutionklasse() {
        return solutionklasse;
    }

    public void setSolutionklasse(String solutionklasse) {
        this.solutionklasse = solutionklasse;
    }
}
