package be.ucll.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import be.ucll.model.Loan;


@Repository
public interface LoanRepository extends JpaRepository<Loan,Long> {

    //Only active False
    List<Loan> findByUserEmailIgnoreCase(String email);

    //Only active True
    List<Loan> findByUserEmailIgnoreCaseAndEndDateAfter(String email, LocalDate date);

    Boolean existsByUserEmailIgnoreCase(String email);

    boolean existsByUserEmailAndEndDateIsNull(String email);

    boolean existsByUserEmailAndReturnDateIsNull(String email);

    void deleteByUserEmail(String email);

    List<Loan> findByUserEmailAndReturnDateIsNull(String email);

    List<Loan> findByUserEmail(String email);

} 



