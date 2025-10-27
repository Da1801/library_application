package be.ucll.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


import be.ucll.model.Publication;


@Repository
public interface PublicationRepository extends JpaRepository<Publication, Long>{

    List<Publication> findByTypeIgnoreCase(String type);

    List<Publication> findByTitleContainingIgnoreCaseAndTypeContainingIgnoreCase(String title, String type);

    List<Publication> findByAvailableCopiesGreaterThanEqual(int copies);

};
