package be.ucll.unit.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import be.ucll.model.Membership;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

public class MembershipTest {
        private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    public static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Test
    public void givenValidParameters_whenCreatingMembership_thenMembershipCreated() {
        Membership membership = new Membership(LocalDate.now(), LocalDate.now().plusYears(1), "GOLD", 12);

        assertEquals(LocalDate.now(), membership.getStartDate());
        assertEquals(LocalDate.now().plusYears(1), membership.getEndDate());
        assertEquals("GOLD", membership.getType());
        assertEquals(12, membership.getFreeLoans());
    }


    @Test
    public void givenInvalidEndDate_whenCreatingMembership_thenRuntimeExceptionThrown() {
        assertThrows(RuntimeException.class, () -> new Membership(LocalDate.now(), LocalDate.of(2024, 10, 20), "GOLD", 12), "End date must be 1 year after the start date.");
    }

    @Test
    public void givenEmptyEndDate_whenCreatingMembership_thenRuntimeExceptionThrown() {
        assertThrows(RuntimeException.class, () -> new Membership(LocalDate.now(), null, "GOLD", 12), "End date is required.");
    }



    @Test
    public void givenInvalidType_whenCreatingMembership_thenAnExceptionThrown() {
        Membership membership = new Membership(LocalDate.now(), LocalDate.now().plusYears(1), "gold", 12);
        Set<ConstraintViolation<Membership>> violations = validator.validate(membership);
        assertEquals(1, violations.size());
        assertEquals("Invalid membership type.", violations.iterator().next().getMessage());    
    }

    @Test
    public void givenEmptyType_whenCreatingMembership_thenAnExceptionThrown() {
        Membership membership = new Membership(LocalDate.now(), LocalDate.now().plusYears(1), null, 12);
        Set<ConstraintViolation<Membership>> violations = validator.validate(membership);
        assertEquals(1, violations.size());
        assertEquals("Membership type is required.", violations.iterator().next().getMessage());    
    }

    @Test
    public void givenInvalidStartDate_whenCreatingMembership_thenAnExceptionThrown() {
        Membership membership = new Membership(LocalDate.now().minusDays(1), LocalDate.now().minusDays(1).plusYears(1), "GOLD", 12);
        Set<ConstraintViolation<Membership>> violations = validator.validate(membership);
        assertEquals(1, violations.size());
        assertEquals("Start date must be equal or after today.", violations.iterator().next().getMessage());    
    }


    @Test
    public void givenNullStartDate_whenCreatingMembership_thenAnExceptionThrown() {
        Membership membership = new Membership(null, LocalDate.now().minusDays(1).plusYears(1), "GOLD", 12);
        Set<ConstraintViolation<Membership>> violations = validator.validate(membership);
        assertEquals(1, violations.size());
        assertEquals("Start date is required.", violations.iterator().next().getMessage());   
    }

    @AfterAll
    public static void close() {
        validatorFactory.close();
    }
}
