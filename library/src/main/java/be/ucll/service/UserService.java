package be.ucll.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.ucll.model.Membership;
import be.ucll.model.Profile;
import be.ucll.model.User;
import be.ucll.repository.LoanRepository;
import be.ucll.repository.MembershipRepository;
import be.ucll.repository.ProfileRepository;
import be.ucll.repository.UserRepository;

@Service
public class UserService {
    private UserRepository userRepository;
    private ProfileRepository profileRepository;
    private MembershipRepository membershipRepository;
    private LoanRepository loanRepository;

    public UserService(UserRepository userRepository, ProfileRepository profileRepository, MembershipRepository membershipRepository, LoanRepository loanRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.membershipRepository = membershipRepository;
        this.loanRepository = loanRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<User> getAdultUsers() {
        return userRepository.findByAgeGreaterThan(17);
    }

    public List<User> getAgeRangeUsers(int min, int max) {
        if (min < 0 || max > 150) {
            throw new RuntimeException("Invalid age range. Age must be between 0 and 150");
        }
        if (min > max) {
            throw new RuntimeException("Minimum age cannot be greater than maximum age.");
        }

        return userRepository.findByAgeBetween(min, max);

    }

    public List<User> getUsersByName(String name) {
        if (name == null || name.isEmpty()) {
            return userRepository.findAll();
        }
        boolean userExists = false;
        for (User user : userRepository.findAll()) {
            if (user.getName().toLowerCase().contains(name.toLowerCase())) {
                userExists = true;
                break;
            }
        }
        if (!userExists) {
            throw new RuntimeException("There is no user with the specified name.");
        }
        return userRepository.findByNameContaining(name);
    }

    public User addUser(User user, Profile profile) {
        
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("User with email " + user.getEmail() + " already exists.");
        }   

        if (profile != null) {
            profile = profileRepository.save(profile);
            user.setProfile(profile);
        }
        
        return userRepository.save(user);
    }

    public User updateUser(String email, User newUser) {
        User existingUser = userRepository.findByEmail(email);
        if (existingUser == null) {
            throw new RuntimeException("User with email " + email + " does not exist.");
        }
    
        if (!existingUser.getEmail().equals(newUser.getEmail())) {
            throw new RuntimeException("Email address cannot be changed.");
        }
    
        existingUser.updateDetails(newUser);
            
        return userRepository.save(existingUser);
        }

        @Transactional
        public void deleteUser(String email) {
            User user = userRepository.findByEmail(email);
            if (user == null) {
                throw new RuntimeException("User does not exist.");
            }
    
            if (loanRepository.existsByUserEmailAndEndDateIsNull(email)) {
                throw new RuntimeException("User has active loans.");
            }
    
            // Remove inactive loans (if any)
            loanRepository.deleteByUserEmail(email);
    
            // Delete the user
            userRepository.delete(user);
        }

        
    public Optional<User> getOldestUser() {
       if (userRepository.findAll().isEmpty()) {
        throw new RuntimeException("No oldest user found.");
       } else {
        return userRepository.findFirstByOrderByAgeDesc();
       }
    }
    public List<User> getUsersByInterest(String interest) throws RuntimeException {
        if (interest == null || interest.isBlank()){
            throw new RuntimeException("Interest cannot be empty.");
        }
    
        List<User> users = userRepository.findByProfileInterestsContaining(interest);
        if (users.isEmpty()) {
            throw new RuntimeException("No users found with interest in " + interest);
        }
    
        return users;
    }
    public List<User> getUsersByInterestAndAge(String interest, int age) throws RuntimeException {
        List<User> users = userRepository.findByProfileInterestsContainingAndAgeGreaterThanOrderByProfileLocation(interest,age);
        if (users.isEmpty()) {
            throw new RuntimeException("No users found with interest in " + interest + "and older than "+age);
        }
        if (interest.isEmpty()|| interest == null ){
            throw new RuntimeException("Interest cannot be empty.");
        }
        if (age <0 || age >150 ){
            throw new RuntimeException("Invalid age!! Age must be in between 0 and 150.");
        }
        return users;
    }

    public User addMembership(String email, Membership membership) {
        User user = userRepository.findByEmail(email);

        if (!userRepository.existsByEmail(email)) {
            throw new RuntimeException("User is not found.");
        }

        user.addMembership(membership);
        membership.setUser(user);
        membershipRepository.save(membership);
        userRepository.save(user);
        return user;

    }

    public Membership getMembershipByDate(String email, LocalDate date) {
        if (!userRepository.existsByEmail(email)) {
            throw new RuntimeException("User does not exist.");
        }
        User user = userRepository.findByEmail(email);
        Boolean bool = false;
        for (Membership m : user.getMemberships()){
            if ((m.getStartDate().isBefore(date) || m.getStartDate().isEqual(date)) && (m.getEndDate().isAfter(date) || m.getEndDate().isEqual(date))){
                bool = true;
                return m;
            }
        }
        if (!bool){
            throw new RuntimeException("No membership found for user on date " + date + ".");
        }
        return null;
    }
}
