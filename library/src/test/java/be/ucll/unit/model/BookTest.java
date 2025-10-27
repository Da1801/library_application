package be.ucll.unit.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.Test;

import be.ucll.model.Book;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;


public class BookTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    public static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Test
    void givenValidBook_whenCreatingBook_thenBookCreated() {
        Book book = new Book("Test Book", "John Doe", "978-0-3064-7169-1", 2021, 2);
        assertEquals("Test Book", book.getTitle());
        assertEquals("John Doe", book.getAuthor());
        assertEquals("978-0-3064-7169-1", book.getISBN());
        assertEquals(2021, book.getPublicationYear());
        assertEquals(2, book.getAvailableCopies());
    }

    @Test
    void givenInvalidTitle_whenCreatingBook_thenAnExceptionIsThrown() {
        Book book = new Book("", "John Doe", "978-0-3064-7169-1", 2021, 2);
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertEquals(1, violations.size());
        assertEquals("Title is required.", violations.iterator().next().getMessage());
    }

    @Test 
    void givenInvalidISBN_whenCreatingBook_thenAnExceptionIsThrown() {
        Book book = new Book("Zibab", "John Doe", "978-", 2021, 2 );
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertEquals(1, violations.size());
        assertEquals("ISBN should be 17 digits long.", violations.iterator().next().getMessage());
    }

    @Test
    void givenInvalidAuthor_whenCreatingBook_thenAnExceptionIsThrown() {
        Book book = new Book("Zibab", "   ", "978-0-3064-7169-1", 2021, 2);
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertEquals(1, violations.size());
        assertEquals("Author is required.", violations.iterator().next().getMessage());
    }

    @Test
    void givenFuturePublicationYear_whenCreatingBook_thenAnExceptionIsThrown() {
        Book book = new Book("Zibab", "John Doe", "978-0-3064-7169-1", 2040, 2);
        assertThrows(RuntimeException.class, () -> book.setPublicationYear(2040));
    }
    @Test
    void givenNegativePublicationYear_whenCreatingBook_thenAnExceptionIsThrown() {
        Book book = new Book("Zibab", "John Doe", "978-0-3064-7169-1", -2025, 2);
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertEquals(1, violations.size());
        assertEquals("Year should be greater than 0.", violations.iterator().next().getMessage());
    }

    @Test
    void givenNegativeAvailableCopies_whenCreatingBook_thenAnExceptionIsThrown() {
        Book book = new Book("Zibab", "John Doe", "978-0-3064-7169-1", 2021, -1);
        Set<ConstraintViolation<Book>> violations = validator.validate(book);
        assertEquals(1, violations.size());
        assertEquals("Available copies should be greater than or equal to 0.", violations.iterator().next().getMessage());
    }
    
    @AfterAll
    public static void close() {
        validatorFactory.close();
    }
    
}
