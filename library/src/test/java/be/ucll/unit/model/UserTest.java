package be.ucll.unit.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.Validator;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import be.ucll.model.Membership;
import be.ucll.model.User;

public class UserTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    public static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Test
    public void givenValidValues_whenCreatingUser_thenUserIsCreatedWithThoseValues() {
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");

        assertEquals("John Doe", user.getName());
        assertEquals(56, user.getAge());
        assertEquals("john.doe@ucll.be", user.getEmail());
        assertEquals("john1234", user.getPassword());
    }

    @Test
    public void givenEmptyName_whenSettingName_thenAnExceptionIsThrown() {
        User user = new User("", 56, "john.doe@ucll.be", "john1234");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertEquals(1, violations.size());
        assertEquals("Name is required.", violations.iterator().next().getMessage());
    }

    @Test
    public void givenInvalidPassword_whenCreatingUser_thenAnExceptionIsThrown() {
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertEquals(1, violations.size());
        assertEquals("Password must be at least 8 characters long.", violations.iterator().next().getMessage());
    }

    @Test
    public void givenInvalidEmail_whenCreatingUser_thenAnExceptionIsThrown() {
        User user = new User("John Doe", 56, "john.doe", "john1234");
        Set<ConstraintViolation<User>> violations = validator.validate(user);
        assertEquals(1, violations.size());
        assertEquals("E-Mail must be a valid format.", violations.iterator().next().getMessage());
    }

    @Test
    public void givenOverlappingDates_whenAddingMembership_thenARuntimeExceptionIsThrown() {
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");
        Membership membership = new Membership(LocalDate.of(2024, 10, 10), LocalDate.of(2025, 10, 10), "GOLD", 12);
        Membership overlappingMembership = new Membership(LocalDate.of(2024, 11, 10), LocalDate.of(2025, 11, 10), "GOLD", 12);


        user.addMembership(membership);

        assertThrows(RuntimeException.class, () -> user.addMembership(overlappingMembership), "Membership dates are overlapping.");   
    }

    @Test
    public void givenValidMemberships_whenGettingMemberships_thenListOfMembershipsIsReturned() {
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");
        Membership membership = new Membership(LocalDate.of(2024, 10, 10), LocalDate.of(2025, 10, 10), "GOLD", 12);
        Membership secondMembership = new Membership(LocalDate.of(2025, 11, 10), LocalDate.of(2026, 11, 10), "GOLD", 12);


        user.addMembership(membership);
        user.addMembership(secondMembership);

        assertEquals(membership, user.getMemberships().get(0));
        assertEquals(secondMembership, user.getMemberships().get(1));

    }

    @AfterAll
    public static void close() {
        validatorFactory.close();
    }
}
