package be.ucll.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import be.ucll.model.Loan;
import be.ucll.model.Publication;
import be.ucll.model.User;
import be.ucll.repository.LoanRepository;
import be.ucll.repository.PublicationRepository;
import be.ucll.repository.UserRepository;



@Service
public class LoanService {

    private LoanRepository loanRepository;
    private UserRepository userRepository;
    private PublicationRepository publicationRepository;

    public LoanService(LoanRepository loanRepository, UserRepository userRepository, PublicationRepository publicationRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
        this.publicationRepository = publicationRepository;
    }


    public List<Loan> getLoansByUserEmail(String userEmail, boolean onlyActive) {
        if (!userRepository.existsByEmail(userEmail)) {
            throw new RuntimeException("User with email " + userEmail + " not found.");
        } else {
            if (onlyActive)
            return loanRepository.findByUserEmailAndReturnDateIsNull(userEmail);

            return loanRepository.findByUserEmail(userEmail);
        }
    }
    
    @Transactional
    public void deleteLoansByUserEmail(String userEmail) {
        if (!userRepository.existsByEmail(userEmail)) {
            throw new RuntimeException("User does not exist.");
        }

        if (loanRepository.existsByUserEmailAndReturnDateIsNull(userEmail)) {
            throw new RuntimeException("User has active loans.");
        }

        loanRepository.deleteByUserEmail(userEmail);
    }

    public Loan registerLoan(String email, LocalDate startDate, List<Long> publicationIDList) {
        if (!userRepository.existsByEmail(email)) {
            throw new RuntimeException("User with email " + email + " not found.");
        } 

        if (loanRepository.existsByUserEmailAndReturnDateIsNull(email)) {
            throw new RuntimeException("User already has an active loan.");
        }

        List<Publication> publications = new ArrayList<>();
        for (Long id : publicationIDList) {
            Publication publication = publicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Publication with id " + id + " not found."));
            publications.add(publication);
        }

        User user = userRepository.findByEmail(email);
        Loan loan = new Loan(user, publications, startDate, startDate.plusDays(30), null);
        user.addLoan(loan);
        loan = loanRepository.save(loan);
        publicationRepository.saveAll(publications);
        return loan;
    }

    public Loan loanReturn(String email, LocalDate returnDate) {
        if (email == null || email.isBlank()) {
            throw new RuntimeException("Email is required.");
        }

        if (!userRepository.existsByEmail(email)) {
            throw new RuntimeException("User does not exist.");
        } 
        
        if (loanRepository.findByUserEmailAndReturnDateIsNull(email).size() == 0) {
            throw new RuntimeException("User has no active loans.");
        }
        Loan loan = loanRepository.findByUserEmailAndReturnDateIsNull(email).get(0);
        if (returnDate.isBefore(loan.getStartDate())) {
            throw new RuntimeException("Invalid return date. Return date must be after start date.");
        }
        
        loan.returnPublication(returnDate);
        return loanRepository.save(loan);

    }
}
