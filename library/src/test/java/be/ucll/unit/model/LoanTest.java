package be.ucll.unit.model;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import be.ucll.model.Book;
import be.ucll.model.Loan;
import be.ucll.model.Publication;
import be.ucll.model.User;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.Validator;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;


public class LoanTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    public static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }


    @Test
    public void givenValidUserAndPublicaton_whenCreatingLoan_thenLoanIsCreated() {
        List<Publication> publications = new ArrayList<>();
        publications.add(new Book("Test Book", "John Doe", "978-0-3064-7169-1", 2021, 5));
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(14);
        Loan loan = new Loan(user, publications, startDate, endDate, null);
        assertEquals(user, loan.getUser());
        assertEquals(publications, loan.getPublications());
        assertEquals(startDate, loan.getStartDate());
        assertEquals(endDate, loan.getEndDate());
        assertEquals(4, publications.get(0).getAvailableCopies());
    }

    @Test
    public void givenFutureStartDate_whenCreatingLoan_thenRuntimeExceptionThrown() {
        List<Publication> publications = new ArrayList<>();
        publications.add(new Book("Test Book", "John Doe", "978-0-3064-7169-1", 2021, 5));
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");        
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = startDate.plusDays(14);
        assertThrows(RuntimeException.class, () -> new Loan(user, publications, startDate, endDate, null));
    }

    @Test
    public void givenEndDateBeforeStartDate_whenCreatingLoan_thenRuntimeExceptionThrown() {
        List<Publication> publications = new ArrayList<>();
        publications.add(new Book("Test Book", "John Doe", "978-0-3064-7169-1", 2021, 5));
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.minusDays(1);
        assertThrows(RuntimeException.class, () -> new Loan(user, publications, startDate, endDate, null));
    }

    @Test
    public void givenNoAvailableCopies_whenCreatingLoan_thenRuntimeExceptionThrown() {
        List<Publication> publications = new ArrayList<>();
        publications.add(new Book("Test Book", "John Doe", "978-0-3064-7169-1", 2021, 0));
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(14);
        assertThrows(RuntimeException.class, () -> new Loan(user, publications, startDate, endDate, null));
    }

    @Test
    public void givenALoan_whenGettingPublications_thenPublicationsReturnedWithUpdatedAvailableCopies() {
        List<Publication> publications = new ArrayList<>();
        publications.add(new Book("Test Book", "John Doe", "978-0-3064-7169-1", 2021, 5));
        User user = new User("John Doe", 56, "john.doe@ucll.be", "john1234");        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(14);
        Loan loan = new Loan(user, publications, startDate, endDate, null);
        loan.returnPublications();
        assertEquals(5, publications.get(0).getAvailableCopies());
    }

    @AfterAll
    public static void close() {
        validatorFactory.close();
    }
}