package be.ucll.repository;

import be.ucll.model.Book;
import be.ucll.model.Loan;
import be.ucll.model.Magazine;
import be.ucll.model.Membership;
import be.ucll.model.Profile;
import be.ucll.model.Publication;
import be.ucll.model.User;
import jakarta.annotation.PostConstruct;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class DbInitializer {

    private UserRepository userRepository;
    private ProfileRepository profileRepository;
    private PublicationRepository publicationRepository;
    private MembershipRepository membershipRepository;
    private JdbcTemplate jdbcTemplate;
    private LoanRepository loanRepository;

    public DbInitializer(UserRepository userRepository, ProfileRepository profileRepository, JdbcTemplate jdbcTemplate, PublicationRepository publicationRepository, MembershipRepository membershipRepository,LoanRepository loanRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.publicationRepository = publicationRepository;
        this.membershipRepository = membershipRepository;
        this.loanRepository = loanRepository;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute("DELETE FROM users");
        jdbcTemplate.execute("DELETE FROM profile");
        jdbcTemplate.execute("DELETE FROM publication");

        List<User> users = new ArrayList<>(List.of(
            new User("John Doe", 25, "john.doe@ucll.be", "john1234"),
            new User("Jane Toe", 30, "jane.toe@ucll.be", "jane1234"),
            new User("Jack Doe", 5, "jack.doe@ucll.be", "jack1234"),
            new User("Sarah Doe", 4, "sarah.doe@ucll.be", "sarah1234"),
            new User("Birgit Doe", 18, "birgit.doe@ucll.be", "birgit1234"))
        );

        List<Profile> profiles = new ArrayList<>(List.of(
            new Profile("Lecturer at UCLL", "Leuven", "Cooking, reading"),
            new Profile("Student at UCLL", "Leuven", "Travelling, dancing"),
            new Profile("Student", "Limburg", "Gaming, hanging out with friends"),
            new Profile("Retired", "Wijgmaal", "Knitting, walking"),
            new Profile("Manager at company", "Brussels", "Sports, football")));

        
        List<Publication> publications = new ArrayList<>(List.of(
        new Book("Test Book", "John Doe", "978-0-3064-7169-1", 2021, 2),
        new Book("The Great Gatsby", "F. Scott Fitzgerald","978-0-5027-7162-1", 1925, 3),
        new Book("Dune", "Frank Herbert", "978-0-441-17271-7", 1965, 3),
        new Book("The Lord of the Rings", "J.R.R. Tolkien", "978-0-618-34399-4", 1954, 4),
        new Magazine("Test Magazine", "Jane Doe", "1234-5678", 2024, 1),
        new Magazine("National Geographic", "Robin A. Palmer", "0027-9358", 1998, 5),
        new Magazine("Wired", "Nicholas Thompson", "1059-1028", 1993, 3),
        new Magazine("Vogue", "Anna Wintour", "0039-2681", 1892, 4)
        ));

        List<Loan> loans = new ArrayList<>(List.of(


        new Loan(users.get(4), LocalDate.now().minusDays(7), LocalDate.now().minusDays(2), List.of(publications.get(2))),
        new Loan(users.get(3), LocalDate.now(), LocalDate.now().plusDays(30), List.of(publications.get(4))),

        new Loan(users.get(0), List.of(publications.get(0)), LocalDate.now().minusDays(7), LocalDate.now().plusDays(30), LocalDate.now().minusDays(4)),
        new Loan(users.get(1), List.of(publications.get(1)), LocalDate.now().minusDays(14), LocalDate.now().plusDays(30), LocalDate.now().plusDays(1))
        ));


        for (User user : users) {
            userRepository.save(user);
        }

        for (Profile profile : profiles) {
            profileRepository.save(profile);
        }

        for (Publication publication : publications) {
            publicationRepository.save(publication);
        }
        Profile profile = new Profile("Student at UGhent", "Ghent", "Cooking, reading");
        Membership membership = new Membership(LocalDate.now(), LocalDate.now().plusYears(1), "GOLD", 13);
        User user = new User("Barkan Durukan", 25, "barkan.durukan@ucll.be", "barkan1234");
        
        
        user.setProfile(profile);
        user.addMembership(membership);
        profileRepository.save(profile);
        userRepository.save(user);
        membership.setUser(user);
        membershipRepository.save(membership);
        
        for (Loan loan : loans) {
            loanRepository.save(loan);
        }
    }
}