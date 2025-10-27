package be.ucll.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@DiscriminatorValue("magazine")
public class Magazine extends Publication {
    @NotBlank(message = "Editor is required.")
    private String editor;

    @Size(min = 9, max = 9, message = "Invalid ISSN.")
    private String issn;

    protected Magazine() {};

    public Magazine(String title, String editor, String issn, int publicationYear, int availableCopies) {
        super(title, publicationYear, availableCopies, "magazine");
        this.editor = editor;
        this.issn = issn;
    }

    public String getEditor() {
        return editor;
    }

    public void setEditor(String editor) {

    }

    public String getISSN() {
        return issn;
    }

    public void setISSN(String issn) {

    }

    @Override
    public String getDetails() {
        return "Magazine: " + getTitle() + " edited by " + editor;
    }

    @Override
    public String toString() {
        return "Magazine [title=" + title + ", editor="+ editor+  ", availableCopies=" + availableCopies + ", issn=" + issn + ", publicationYear=" + publicationYear + "]";
    }
}
