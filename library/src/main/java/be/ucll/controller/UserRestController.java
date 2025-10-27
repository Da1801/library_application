package be.ucll.controller;

import org.springframework.web.bind.annotation.RestController;

import be.ucll.model.User;
import be.ucll.repository.UserRepository;
import be.ucll.service.UserService;
import jakarta.validation.Valid;
import be.ucll.model.Loan;
import be.ucll.model.Membership;
import be.ucll.service.LoanService;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;


@RestController
@RequestMapping("/users")
public class UserRestController {

    private UserService userService;
    private LoanService loanService;
   

    public UserRestController(UserService userService,LoanService loanService,UserRepository userRepository) {
        this.userService = userService;
        this.loanService = loanService;
    }
    
    @GetMapping
    public List<User> getAllUsers(@RequestParam(value = "name" , required = false) String name) {
        return userService.getUsersByName(name);
    }

    @GetMapping("/adults")
    public List<User> getAdultUsers() {
        return userService.getAdultUsers();
    }

    @GetMapping("/age/{min}/{max}")
    public List<User> getAgeRangeUsers(@PathVariable int min, @PathVariable int max) {
        return userService.getAgeRangeUsers(min, max);
    }

    @GetMapping("/{email}/loans")
    public List<Loan> getLoansByUser(@PathVariable(value = "email") String email, @RequestParam(value = "onlyActive",defaultValue = "false") Boolean onlyActive) {
        return loanService.getLoansByUserEmail(email, onlyActive);
    }
    @PostMapping
    public User addUser(@Valid @RequestBody User user) {
        return userService.addUser(user, user.getProfile());
    }
    @PutMapping("/{email}")
    public User updateUser(@PathVariable String email, @RequestBody User newUser) {
        return userService.updateUser(email, newUser);
    }
    @DeleteMapping("/{email}/loans")
    public ResponseEntity<String> deleteLoansByUser(@PathVariable String email) {
        try {
            loanService.deleteLoansByUserEmail(email);
            return ResponseEntity.ok("Loans of user successfully deleted.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    @DeleteMapping("/{email}")
    public ResponseEntity<String> deleteUser(@PathVariable String email) {
        try {
            userService.deleteUser(email);
            return ResponseEntity.ok("User successfully deleted.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/oldest")
    public Optional<User> getOldestUser() {
        return userService.getOldestUser();
    }
    @GetMapping("/interest/{interest}")
    public List<User> getUsersByInterest(@PathVariable String interest ) {
        return userService.getUsersByInterest(interest);
    }
    @GetMapping("/interest/{interest}/{age}")
    public List<User> getUsersByInterestAndAge(@PathVariable String interest, @PathVariable int age) {
        return userService.getUsersByInterestAndAge(interest, age);
    }
    @PostMapping("/{email}/membership")
    public User addMembership(
            @PathVariable(value = "email") String email,
            @RequestBody @Valid Membership membership) {
        return userService.addMembership(email, membership);
    }

    @PostMapping("/{email}/loans/{startDate}")
    public Loan addLoan(
            @PathVariable(value = "email") String email,
            @PathVariable(value = "startDate") LocalDate startDate,
            @RequestBody List<Long> publicationIDList) {
        return loanService.registerLoan(email, startDate, publicationIDList);
    }

    @GetMapping("/{email}/membership")
    public Membership getMembership(
            @PathVariable(value = "email") String email,
            @RequestParam(value = "date") LocalDate date) {
        return userService.getMembershipByDate(email, date);
    }

    @PutMapping("/{email}/loans/return/{returnDate}")
    public Loan returnLoan(
            @PathVariable(value = "email") String email,
            @PathVariable(value = "returnDate") LocalDate returnDate) {
        return loanService.loanReturn(email, returnDate);
    }
    



    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public Map<String, String> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors= new HashMap<>();
        for(FieldError error : ex.getFieldErrors()) {String fieldName= error.getField();String errorMessage= error.getDefaultMessage();
        errors.put(fieldName, errorMessage);
    }
        return errors;
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler({RuntimeException.class})
    public Map<String, String> handleRuntimeExceptions(RuntimeException ex) {
        Map<String, String> errors = new HashMap<>();
        errors.put(ex.getClass().getSimpleName(), ex.getMessage());
        return errors;
    }
    
};
