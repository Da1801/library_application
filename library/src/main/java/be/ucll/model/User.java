package be.ucll.model;


import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity 
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @NotBlank(message = "Name is required.")
    private String name;

    @Size(min = 8, message = "Password must be at least 8 characters long.")
    private String password;

    @Email(message = "E-Mail must be a valid format.")
    private String email;

    @Min(value = 0, message = "Age must be minimum 0 year(s).")
    @Max(value = 101, message = "Age must be maximum 101 year(s).")
    @Positive(message = "Age must be positive.")
    private int age;

    protected User() {};

    @OneToOne(optional = true)
    @JoinColumn(name = "profile_id")
    private Profile profile;

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
    private List<Membership> memberships;

    @OneToMany(mappedBy = "user")
    @Valid
    @JsonManagedReference
    private List<Loan> loans;

    public User(String name, int age, String email, String password){
        this.name = name;
        this.password = password;
        this.email = email;
        this.age = age;
        this.memberships = new ArrayList<>();
        this.loans = new ArrayList<>();
    }
    public boolean validName (String name) {
        return name != null && ! name.strip().isEmpty();
    }

    public void setName (String name) {
        this.name = name;
    }
    public void setPassword (String password) {
        this.password = password;
    }
    public void setEmail (String email) {
        this.email = email;
    }
    public String getName() {
        return name;
    }
    public String getPassword() {
        return password;
    }
    public String getEmail() {
        return email;
    }
    public int getAge() {
        return age;
    }
    public void setAge (int age) {
        this.age = age;
    }
    public void updateDetails(User newUser) {
        // Ensure email cannot be changed
        if (!this.email.equals(newUser.getEmail())) {
            throw new RuntimeException("Email cannot be changed.");
        }
        
        // Update other details
        this.name = newUser.getName();
        this.password = newUser.getPassword();
        this.age = newUser.getAge();
    } 
    public void setProfile(Profile profile) {
        if (this.age < 17) {
            throw new RuntimeException("User must be at least 18 years old to have a profile.");
        } else {
            this.profile = profile;
        }
    }
    public Profile getProfile() {
        return profile;
    }

    public void addMembership(Membership newMembership) {
        for (Membership existingMembership : this.memberships) {
            if ((newMembership.getStartDate().isBefore(existingMembership.getEndDate()) && newMembership.getEndDate().isAfter(existingMembership.getStartDate())) ||
                (existingMembership.getStartDate().isBefore(newMembership.getEndDate()) && existingMembership.getEndDate().isAfter(newMembership.getStartDate()))) {
                throw new RuntimeException("Membership dates are overlapping.");
            }
        }
        memberships.add(newMembership);
    }
    
    public List<Membership> getMemberships() {
        return memberships;
    }

    public void addLoan(Loan loan) {
        loans.add(loan);
    }

    public List<Loan> getLoans() {
        return loans;
    }
    
}
    



