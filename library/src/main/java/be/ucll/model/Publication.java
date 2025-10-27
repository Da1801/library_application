package be.ucll.model;

import java.time.Year;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
public abstract class Publication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotBlank(message = "Title is required.")
    protected String title;

    @Min(value = 0, message  = "Year should be greater than 0.")
    protected int publicationYear;

    @Min(value = 0, message = "Available copies should be greater than or equal to 0.")
    protected int availableCopies;

    @Column(insertable = false, updatable = false)
    private String type;

    public String getType() {
        return type;
    }

    protected Publication() {};

    public Publication(String title, int publicationYear, int availableCopies, String type) {
        this.title = title;
        this.publicationYear = publicationYear;
        this.availableCopies = availableCopies;
        this.type = type;
    }


    private boolean validPublicationYear(int publicationYear) {
        return publicationYear <= Year.now().getValue();
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        if (validPublicationYear(publicationYear)) {
            this.publicationYear = publicationYear;
        } else {
            throw new RuntimeException("Year should be before the present.");
        }
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public void setAvailableCopies(int availableCopies) {

    }

    public void lendPublication() {
        if (availableCopies > 0) {
            availableCopies--;
        } else {
            throw new IllegalArgumentException("No available copies left for " + getTitle());
        }
    }

    public void returnPublication() {
        availableCopies++;
    }

    public abstract String getDetails();

    @Override
    public String toString() {
        return "Publication [title=" + title + ", availableCopies=" + availableCopies + "]";
    }
}
