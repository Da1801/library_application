package be.ucll.unit.service;

import be.ucll.model.Membership;
import be.ucll.model.Profile;
import be.ucll.model.User;
import be.ucll.repository.LoanRepository;
import be.ucll.repository.MembershipRepository;
import be.ucll.repository.ProfileRepository;
import be.ucll.repository.UserRepository;
import be.ucll.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProfileRepository profileRepository;

    @Mock
    private MembershipRepository membershipRepository;

    @Mock
    private LoanRepository loanRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void givenValidUserAndProfile_whenAddUser_thenUserIsSavedWithProfile() {
        User user = new User("John Doe", 25, "john@ucll.be", "pass123");
        Profile profile = new Profile("Bio", "City", "Interests");

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(false);
        when(profileRepository.save(profile)).thenReturn(profile);
        when(userRepository.save(user)).thenReturn(user);

        User result = userService.addUser(user, profile);

        assertEquals(user, result);
        verify(profileRepository).save(profile);
        verify(userRepository).save(user);
    }

    @Test
    void givenExistingEmail_whenAddUser_thenExceptionIsThrown() {
        User user = new User("John Doe", 25, "john@ucll.be", "pass123");

        when(userRepository.existsByEmail(user.getEmail())).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.addUser(user, null));
        assertTrue(ex.getMessage().contains("already exists"));

        verify(userRepository, never()).save(any());
    }
 @Test
    void givenValidUserAndValidMembership_whenAddMembership_thenMembershipIsAddedCorrectly() {
        // Given
        String email = "jane@ucll.be";
        User user = new User("Jane", 30, email, "pw123");

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusYears(1);
        Membership membership = new Membership(startDate, endDate, "GOLD", 12);

        when(userRepository.existsByEmail(email)).thenReturn(true);
        when(userRepository.findByEmail(email)).thenReturn(user);

        // When
        User result = userService.addMembership(email, membership);

        // Then
        assertEquals(user, result);
        assertEquals(user, membership.getUser());
        assertTrue(user.getMemberships().contains(membership));
        assertEquals("GOLD", membership.getType());
        assertEquals(12, membership.getFreeLoans());

        verify(membershipRepository).save(membership);
        verify(userRepository).save(user);
    }

    @Test
    void givenInvalidFreeLoansForMembershipType_whenAddMembership_thenThrowsException() {
        // Given
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusYears(1);

        // Invalid: GOLD should have 11–15 freeLoans
        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                new Membership(startDate, endDate, "GOLD", 5));

        assertTrue(exception.getMessage().contains("Invalid number of free loans"));
    }

    @Test
    void givenInvalidEndDate_whenCreatingMembership_thenThrowsException() {
        LocalDate startDate = LocalDate.now();
        LocalDate invalidEndDate = startDate.plusMonths(6); // Not 1 year

        RuntimeException exception = assertThrows(RuntimeException.class, () ->
                new Membership(startDate, invalidEndDate, "SILVER", 7));

        assertTrue(exception.getMessage().contains("End date must be 1 year after the start date"));
    }

    @Test
    void givenMembershipWithNoFreeLoans_whenRedeemFreeLoan_thenThrowsException() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusYears(1);

        Membership membership = new Membership(startDate, endDate, "BRONZE", 0);

        RuntimeException exception = assertThrows(RuntimeException.class, membership::redeemFreeLoan);
        assertTrue(exception.getMessage().contains("No more free loans"));
    }

    @Test
    void givenValidMembershipWithFreeLoans_whenRedeemFreeLoan_thenDecreasesFreeLoan() {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusYears(1);

        Membership membership = new Membership(startDate, endDate, "SILVER", 7);
        membership.redeemFreeLoan();

        assertEquals(6, membership.getFreeLoans());
    }

    @Test
    void givenUserWithNoActiveLoans_whenDeleteUser_thenUserIsDeleted() {
        String email = "user@ucll.be";
        User user = new User("User", 35, email, "pw");

        when(userRepository.findByEmail(email)).thenReturn(user);
        when(loanRepository.existsByUserEmailAndEndDateIsNull(email)).thenReturn(false);

        userService.deleteUser(email);

        verify(loanRepository).deleteByUserEmail(email);
        verify(userRepository).delete(user);
    }

    @Test
    void givenUserWithActiveLoans_whenDeleteUser_thenExceptionIsThrown() {
        String email = "active@ucll.be";
        User user = new User("Active", 40, email, "pw");

        when(userRepository.findByEmail(email)).thenReturn(user);
        when(loanRepository.existsByUserEmailAndEndDateIsNull(email)).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> userService.deleteUser(email));
        assertTrue(ex.getMessage().contains("active loans"));

        verify(userRepository, never()).delete(any());
    }
}
