package be.ucll.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name ="membership")
public class Membership {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Valid
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private User user;


    @FutureOrPresent(message = "Start date must be equal or after today.") 
    @NotNull(message = "Start date is required.")  
    private LocalDate startDate;

    @NotNull(message = "End date is required.")
    private LocalDate endDate;

    @NotBlank(message = "Membership type is required.")
    @Pattern(regexp = "BRONZE|SILVER|GOLD", message = "Invalid membership type.")
    private String type;

    private Integer freeLoans;

    
    protected Membership() {};

    public Membership(LocalDate startDate, LocalDate endDate, String type, int freeLoans) {
        this.startDate = startDate;
        setEndDate(endDate);
        this.type = type;

        if (type != null && ((type.equals("BRONZE") && !(freeLoans >= 0 && freeLoans <= 5)) ||
            (type.equals("SILVER") && !(freeLoans >= 6 && freeLoans <= 10)) ||
            (type.equals("GOLD") && !(freeLoans >= 11 && freeLoans <= 15)))) {
            throw new RuntimeException("Invalid number of free loans for membership type.");
        }
        
        this.freeLoans = freeLoans;
    }


    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        if (startDate != null && !startDate.plusYears(1).equals(endDate)) {
            throw new RuntimeException("End date must be 1 year after the start date.");
        }
        this.endDate = endDate;
    }

    public boolean Overlapping(LocalDate start, LocalDate end) {
        return (startDate.isBefore(start) && endDate.isAfter(start))
                || (startDate.isBefore(end) && endDate.isAfter(end))
                || (start.isBefore(startDate) && end.isAfter(startDate))
                || (start.isBefore(endDate) && end.isAfter(endDate))
                || startDate.isEqual(start) || endDate.isEqual(end);
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getId() {
        return id;
    }

    public void setId(long membership_id) {
        this.id = membership_id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getFreeLoans() {
        return freeLoans;
    }

    public void setFreeLoans(Integer freeLoans) {
        this.freeLoans = freeLoans;
    }

    public void redeemFreeLoan() {
        if (freeLoans <= 0) {
            throw new RuntimeException("No more free loans available within membership.");
        }
        freeLoans--;
    }


}
