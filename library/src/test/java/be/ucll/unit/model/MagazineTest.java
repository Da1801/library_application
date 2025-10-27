package be.ucll.unit.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;

import org.junit.jupiter.api.Test;

import be.ucll.model.Magazine;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;


public class MagazineTest {

    
    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    public static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }


    @Test
    void givenValidMagazine_whenCreatingMagazine_thenMagazineCreated() {
        Magazine magazine = new Magazine("Test Magazine", "John Doe", "1234-5678", 2021, 5);
        assertEquals("Test Magazine", magazine.getTitle());
        assertEquals("John Doe", magazine.getEditor());
        assertEquals("1234-5678", magazine.getISSN());
        assertEquals(2021, magazine.getPublicationYear());
        assertEquals(5, magazine.getAvailableCopies());
    }

    @Test
    void givenInvalidTitle_whenCreatingMagazine_thenAnExceptionIsThrown() {
        Magazine magazine = new Magazine("", "John Doe", "1234-5678", 2021, 5);
        Set<ConstraintViolation<Magazine>> violations = validator.validate(magazine);
        assertEquals(1, violations.size());
        assertEquals("Title is required.", violations.iterator().next().getMessage());
    }

    @Test 
    void givenInvalidISSN_whenCreatingMagazine_thenAnExceptionIsThrown() {
        Magazine magazine = new Magazine("Zibab", "John Doe", "123-", 2021, 5);
        Set<ConstraintViolation<Magazine>> violations = validator.validate(magazine);
        assertEquals(1, violations.size());
        assertEquals("Invalid ISSN.", violations.iterator().next().getMessage());
    }

    @Test
    void givenInvalidEditor_whenCreatingMagazine_thenAnExceptionIsThrown() {
        Magazine magazine = new Magazine("Zibab", "   ", "1234-5678", 2021, 5);
        Set<ConstraintViolation<Magazine>> violations = validator.validate(magazine);
        assertEquals(1, violations.size());
        assertEquals("Editor is required.", violations.iterator().next().getMessage());
    }

    @Test
    void givenFuturePublicationYear_whenCreatingMagazine_thenAnExceptionIsThrown() {
        Magazine magazine = new Magazine("Zibab", "John Doe", "1234-5678", 2040, 5);
        assertThrows(RuntimeException.class, () -> magazine.setPublicationYear(2040));
    }
    @Test
    void givenNegativePublicationYear_whenCreatingMagazine_thenAnExceptionIsThrown() {
        Magazine magazine = new Magazine("Zibab", "John Doe", "1234-5678", -2025, 5);
        Set<ConstraintViolation<Magazine>> violations = validator.validate(magazine);
        assertEquals(1, violations.size());
        assertEquals("Year should be greater than 0.", violations.iterator().next().getMessage());
    }

    @Test
    void givenNegativeAvailableCopies_whenCreatingBook_thenAnExceptionIsThrown() {
        Magazine magazine = new Magazine("Zibab", "John Doe", "1234-5678", 2021, -5);
        Set<ConstraintViolation<Magazine>> violations = validator.validate(magazine);
        assertEquals(1, violations.size());
        assertEquals("Available copies should be greater than or equal to 0.", violations.iterator().next().getMessage());
    }

    @AfterAll
    public static void close() {
        validatorFactory.close();
    }
    
}
