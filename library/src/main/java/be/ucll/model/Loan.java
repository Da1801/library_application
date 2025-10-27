package be.ucll.model;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

@Entity
@Table(name = "loan")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private Double price;


    @Valid
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private User user;


    @NotNull(message = "Start date is required.")  
    @PastOrPresent(message = "Start date must be equal or after today.") 
    private LocalDate startDate;


    private LocalDate endDate;

    private LocalDate returnDate;

    @NotEmpty(message = "Loan needs at least one publication.")
    @ManyToMany
    @JoinTable(
        name = "loan_publications",
        joinColumns = @JoinColumn(name= "loan_id"),
        inverseJoinColumns = @JoinColumn(name = "publication_id")
    )
    private List<Publication> publications;

    protected Loan() {};

    public Loan(User user, LocalDate startDate, LocalDate endDate, List<Publication> publications) {
        this(user,publications, startDate, endDate, null);
    }

    public Loan(User user, List<Publication> publications, LocalDate startDate, LocalDate endDate, LocalDate returnDate) {
        this.user = user;
        this.publications = publications;
        
                if (startDate == null) {
                    throw new RuntimeException("Start date is required.");
                } else if (startDate.isBefore(LocalDate.now()) || startDate.isEqual(LocalDate.now())) {
                    this.startDate = startDate;
                }  else {
                    throw new RuntimeException("Start date cannot be in the future.");
                }
        this.startDate = startDate;
        this.endDate = startDate.plusDays(30);
        this.returnDate = returnDate;

        if (startDate.isBefore(endDate)) {
            this.endDate = endDate;
        } else {
            throw new RuntimeException("End date cannot be before start date");
        }

        if (publications == null || publications.isEmpty()) {
            throw new RuntimeException("At least one publication must be provided.");
        }

        for (Publication publication : publications) {
            if (publication.availableCopies > 0) {
                publication.availableCopies--;
            } else {
                throw new RuntimeException("No available copies left for " + publication.getTitle());
            }
        }
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        if (user.validName(user.getName())){
            this.user = user;
        } else {
            throw new RuntimeException("Name is required.");
        }
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        if (startDate == null) {
            throw new RuntimeException("Start date is required.");
        } else if (startDate.isBefore(LocalDate.now()) || startDate.isEqual(LocalDate.now())) {
            this.startDate = startDate;
        }  else {
            throw new RuntimeException("Start date cannot be in the future.");
        }
    }

    public void returnPublication(LocalDate returnDate) {
        if(!active()) {
            throw new RuntimeException("Loan has already been returned.");
        }
        setReturnDate(returnDate);
        for (Publication publication : publications) {
            publication.returnPublication();
        }
        calculatePrice();
    }

    private Boolean active() {
        return returnDate == null;
    }

    private void calculatePrice() {
        if (active() || user == null) {
            return;
        }
    
        double days = ChronoUnit.DAYS.between(startDate, returnDate);
        double daysLate = returnDate.isBefore(endDate) ? 0
                : ChronoUnit.DAYS.between(endDate, returnDate);
        double publicationCount = publications.size();
        double multiplier = 1;
    
        Optional<Membership> membership = user.getMemberships().stream()
                .filter(x -> x.Overlapping(returnDate, returnDate)).findFirst();
        if (membership.isPresent()) {
            Membership mem = membership.get();
            if (mem.getFreeLoans() != 0) {
                mem.redeemFreeLoan();
                multiplier = 0;
            } else {
                switch (mem.getType()) {
                    case "BRONZE":
                        multiplier = 0.75;
                        break;
                    case "SILVER":
                        multiplier = 0.5;
                        break;
                    case "GOLD":
                        multiplier = 0.25;
                        break;
                }
            }
        }
        price = days * multiplier * publicationCount;
        price += daysLate * publicationCount * 0.5;
    }

    public Double getPrice() {
        return price;
    }
    public LocalDate getEndDate() {
        return endDate;
    }

    public void lendPublication() {
        for (Publication publication : publications) {
            publication.lendPublication();
        }
    }

    public void returnPublications() {
        for (Publication publication : publications) {
            publication.returnPublication();
        }
    }

    public List<Publication> getPublications() {
        return publications;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public void setPublications(List<Publication> publications) {
        this.publications = publications;
    }
}