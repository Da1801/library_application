package be.ucll.unit.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Set;

import org.junit.jupiter.api.Test;

import be.ucll.model.Profile;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
public class ProfileTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;


    @BeforeAll
    public static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Test
    void givenInvalidBio_whenCreatingProfile_thenAnExceptionIsThrown() {
        Profile profile = new Profile("", "Leuven", "Cooking, Reading");
        Set<ConstraintViolation<Profile>> violations = validator.validate(profile);
        assertEquals(1, violations.size());
        assertEquals("Bio is required.", violations.iterator().next().getMessage());
    }
    @Test
    void givenInvalidLocation_whenCreatingProfile_thenAnExceptionIsThrown() {
        Profile profile = new Profile("Teacher at UCLL", "", "Cooking, Reading");
        Set<ConstraintViolation<Profile>> violations = validator.validate(profile);
        assertEquals(1, violations.size());
        assertEquals("Location is required.", violations.iterator().next().getMessage());
    }
    @Test
    void givenInvalidInterests_whenCreatingProfile_thenAnExceptionIsThrown() {
        Profile profile = new Profile("Teacher at UCLL", "Leuven", "");
        Set<ConstraintViolation<Profile>> violations = validator.validate(profile);
        assertEquals(1, violations.size());
        assertEquals("Interests are required.", violations.iterator().next().getMessage());
    }

    @AfterAll
    public static void close() {
        validatorFactory.close();
    }
    
}
