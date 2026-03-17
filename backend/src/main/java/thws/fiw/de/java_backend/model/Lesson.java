package thws.fiw.de.java_backend.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

@Entity
@Table(name = "lesson")
@XmlRootElement(name = "lesson")
@XmlAccessorType(XmlAccessType.FIELD)
public class Lesson {

    @jakarta.persistence.Id
    @jakarta.persistence.GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @jakarta.persistence.Embedded
    @jakarta.xml.bind.annotation.XmlElement(name = "meta")
    private Meta meta;

    @jakarta.persistence.ElementCollection
    @jakarta.xml.bind.annotation.XmlElement(name = "section")
    private List<Section> sections;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;

    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setTitle(String title) {
        if (this.meta == null) {
            this.meta = new Meta();
        }
        this.meta.setTitle(title);
    }

    public String getTitle() {
        return this.meta != null ? this.meta.getTitle() : null;
    }

    public void setDescription(String description) {
        if (this.meta == null) {
            this.meta = new Meta();
        }
        this.meta.setDescription(description);
    }

    public String getDescription() {
        return this.meta != null ? this.meta.getDescription() : null;
    }

    public void setOrdinal(int ordinal) {
        if (this.meta == null) {
            this.meta = new Meta();
        }
        this.meta.setOrdinal(ordinal);
    }

    public int getOrdinal() {
        return this.meta != null ? this.meta.getOrdinal() : 0;
    }

    public Lesson() {
    }

    public Meta getMeta() {
        return meta;
    }

    public void setMeta(Meta meta) {
        this.meta = meta;
    }

    public List<Section> getSections() {
        return sections;
    }

    public void setSections(List<Section> sections) {
        this.sections = sections;
    }

    @jakarta.persistence.Embeddable
    @jakarta.xml.bind.annotation.XmlAccessorType(jakarta.xml.bind.annotation.XmlAccessType.FIELD)
    public static class Meta {

        @jakarta.xml.bind.annotation.XmlElement(name = "title")
        private String title;
        @jakarta.xml.bind.annotation.XmlElement(name = "description")
        private String description;
        @jakarta.xml.bind.annotation.XmlElement(name = "ordinal")
        private int ordinal;

        public Meta() {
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

        public int getOrdinal() {
            return ordinal;
        }

        public void setOrdinal(int ordinal) {
            this.ordinal = ordinal;
        }
    }

    @jakarta.persistence.Embeddable
    @jakarta.xml.bind.annotation.XmlAccessorType(jakarta.xml.bind.annotation.XmlAccessType.FIELD)
    public static class Section {

        @jakarta.xml.bind.annotation.XmlElement(name = "title")
        private String title;

        @jakarta.xml.bind.annotation.XmlAttribute(name = "type")
        private String type;

        @jakarta.xml.bind.annotation.XmlElement(name = "content")
        @jakarta.persistence.Embedded
        private Content content;

        public Section() {
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public Content getContent() {
            return content;
        }

        public void setContent(Content content) {
            this.content = content;
        }
    }

    @jakarta.persistence.Embeddable
    @jakarta.xml.bind.annotation.XmlAccessorType(jakarta.xml.bind.annotation.XmlAccessType.FIELD)
    public static class Content {

        @jakarta.xml.bind.annotation.XmlAttribute(name = "format")
        private String format;

        @jakarta.xml.bind.annotation.XmlValue
        @jakarta.persistence.Column(name = "content_value", columnDefinition = "TEXT")
        private String contentValue;

        public Content() {
        }

        public String getFormat() {
            return format;
        }

        public void setFormat(String format) {
            this.format = format;
        }

        public String getValue() {
            return contentValue;
        }

        public void setValue(String value) {
            this.contentValue = value;
        }
    }

}
