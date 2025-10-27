package be.ucll.model;


import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@DiscriminatorValue("book")
public class Book extends Publication {

    @NotBlank(message = "Author is required.")
    private String author;

    @NotBlank(message = "ISBN is required.")
    @Size(min = 17, max = 17, message = "ISBN should be 17 digits long.")
    private String isbn;

    protected Book(){};

    public Book(String title, String author, String isbn, int publicationYear, int availableCopies) {
        super(title, publicationYear, availableCopies, "Book");
        this.author = author;
        this.isbn = isbn;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {

    }

    public String getISBN() {
        return isbn;
    }

    public void setISBN(String isbn) {

    }

    @Override
    public String getDetails() {
        return "Book: " + getTitle() + " written by " + author;
    }

    @Override
    public String toString() {
        return "Book [title=" + title + ", author="+ author + ", publicationYear=" + publicationYear + ", isbn=" + isbn + ", availableCopies=" + availableCopies + "]";
    }
}
