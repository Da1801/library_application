package be.ucll.unit.service;

import be.ucll.model.*;
import be.ucll.repository.LoanRepository;
import be.ucll.repository.PublicationRepository;
import be.ucll.repository.UserRepository;
import be.ucll.service.LoanService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PublicationRepository publicationRepository;

    @InjectMocks
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --- getLoansByUserEmail ---

    @Test
    void givenUserDoesNotExist_whenGetLoansByUserEmail_thenThrowsException() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                loanService.getLoansByUserEmail("user@example.com", true));

        assertEquals("User with email user@example.com not found.", exception.getMessage());
    }

    @Test
    void givenUserExistsAndOnlyActiveTrue_whenGetLoansByUserEmail_thenReturnsActiveLoans() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);
        Loan mockLoan = mock(Loan.class);
        when(loanRepository.findByUserEmailAndReturnDateIsNull("user@example.com")).thenReturn(List.of(mockLoan));

        List<Loan> result = loanService.getLoansByUserEmail("user@example.com", true);

        assertEquals(1, result.size());
        verify(loanRepository).findByUserEmailAndReturnDateIsNull("user@example.com");
    }

    @Test
    void givenUserExistsAndOnlyActiveFalse_whenGetLoansByUserEmail_thenReturnsAllLoans() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);
        Loan mockLoan = mock(Loan.class);
        when(loanRepository.findByUserEmail("user@example.com")).thenReturn(List.of(mockLoan));

        List<Loan> result = loanService.getLoansByUserEmail("user@example.com", false);

        assertEquals(1, result.size());
        verify(loanRepository).findByUserEmail("user@example.com");
    }

    // --- deleteLoansByUserEmail ---

    @Test
    void givenUserDoesNotExist_whenDeleteLoansByUserEmail_thenThrowsException() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                loanService.deleteLoansByUserEmail("user@example.com"));

        assertEquals("User does not exist.", exception.getMessage());
    }

    @Test
    void givenUserHasActiveLoans_whenDeleteLoansByUserEmail_thenThrowsException() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);
        when(loanRepository.existsByUserEmailAndReturnDateIsNull("user@example.com")).thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                loanService.deleteLoansByUserEmail("user@example.com"));

        assertEquals("User has active loans.", exception.getMessage());
    }

    @Test
    void givenUserHasNoActiveLoans_whenDeleteLoansByUserEmail_thenDeletesSuccessfully() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);
        when(loanRepository.existsByUserEmailAndReturnDateIsNull("user@example.com")).thenReturn(false);

        loanService.deleteLoansByUserEmail("user@example.com");

        verify(loanRepository).deleteByUserEmail("user@example.com");
    }

    // --- registerLoan ---

    @Test
    void givenValidInput_whenRegisterLoan_thenCreatesLoanSuccessfully() {
        String email = "user@example.com";
        LocalDate startDate = LocalDate.now();

        Book book = new Book("Title", "Author", "ISBN1234567890123", 2020, 3);
        User user = new User("John", 25, email, "password123");

        when(userRepository.existsByEmail(email)).thenReturn(true);
        when(userRepository.findByEmail(email)).thenReturn(user);
        when(loanRepository.existsByUserEmailAndReturnDateIsNull(email)).thenReturn(false);
        when(publicationRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Loan loan = loanService.registerLoan(email, startDate, List.of(1L));

        assertNotNull(loan);
        assertEquals(1, loan.getPublications().size());
        assertEquals(user, loan.getUser());
        assertEquals(startDate.plusDays(30), loan.getEndDate());
        verify(publicationRepository).saveAll(any());
    }

    @Test
    void givenUserDoesNotExist_whenRegisterLoan_thenThrowsException() {
        when(userRepository.existsByEmail("nonexistent@example.com")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                loanService.registerLoan("nonexistent@example.com", LocalDate.now(), List.of()));

        assertEquals("User with email nonexistent@example.com not found.", ex.getMessage());
    }

    @Test
    void givenUserHasActiveLoan_whenRegisterLoan_thenThrowsException() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);
        when(loanRepository.existsByUserEmailAndReturnDateIsNull("user@example.com")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                loanService.registerLoan("user@example.com", LocalDate.now(), List.of()));

        assertEquals("User already has an active loan.", ex.getMessage());
    }

    @Test
    void givenInvalidPublicationId_whenRegisterLoan_thenThrowsException() {
        String email = "user@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(true);
        when(userRepository.findByEmail(email)).thenReturn(new User("John", 25, email, "password"));
        when(loanRepository.existsByUserEmailAndReturnDateIsNull(email)).thenReturn(false);
        when(publicationRepository.findById(99L)).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                loanService.registerLoan(email, LocalDate.now(), List.of(99L)));

        assertEquals("Publication with id 99 not found.", ex.getMessage());
    }

    // --- loanReturn ---

    @Test
    void givenValidLoan_whenLoanReturnCalled_thenReturnDateIsSetAndLoanSaved() {
        String email = "user@example.com";
        LocalDate startDate = LocalDate.now().minusDays(5);
        LocalDate returnDate = LocalDate.now();

        User user = new User("John Doe", 30, email, "password123");
        Publication pub = new Book("Title", "Author", "ISBN1234567890123", 2021, 1);
        Loan loan = new Loan(user, List.of(pub), startDate, startDate.plusDays(30), null);

        when(userRepository.existsByEmail(email)).thenReturn(true);
        when(loanRepository.findByUserEmailAndReturnDateIsNull(email)).thenReturn(List.of(loan));
        when(loanRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Loan result = loanService.loanReturn(email, returnDate);

        assertNotNull(result);
        assertEquals(returnDate, result.getReturnDate());
        verify(loanRepository).save(loan);
    }

    @Test
    void givenEmptyEmail_whenLoanReturnCalled_thenThrowsException() {
        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                loanService.loanReturn(" ", LocalDate.now()));

        assertEquals("Email is required.", ex.getMessage());
    }

    @Test
    void givenUserDoesNotExist_whenLoanReturnCalled_thenThrowsException() {
        when(userRepository.existsByEmail("notfound@example.com")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                loanService.loanReturn("notfound@example.com", LocalDate.now()));

        assertEquals("User does not exist.", ex.getMessage());
    }

    @Test
    void givenUserHasNoActiveLoans_whenLoanReturnCalled_thenThrowsException() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(true);
        when(loanRepository.findByUserEmailAndReturnDateIsNull("user@example.com")).thenReturn(List.of());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                loanService.loanReturn("user@example.com", LocalDate.now()));

        assertEquals("User has no active loans.", ex.getMessage());
    }

    @Test
    void givenReturnDateBeforeStartDate_whenLoanReturnCalled_thenThrowsException() {
        String email = "user@example.com";
        LocalDate start = LocalDate.now();
        LocalDate returnDate = LocalDate.now().minusDays(2);

        User user = new User("Jane Doe", 28, email, "password123");
        Publication pub = new Book("Title", "Author", "ISBN1234567890123", 2021, 1);
        Loan loan = new Loan(user, List.of(pub), start, start.plusDays(30), null);

        when(userRepository.existsByEmail(email)).thenReturn(true);
        when(loanRepository.findByUserEmailAndReturnDateIsNull(email)).thenReturn(List.of(loan));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                loanService.loanReturn(email, returnDate));

        assertEquals("Invalid return date. Return date must be after start date.", ex.getMessage());
    }
}
