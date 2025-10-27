package be.ucll.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import be.ucll.model.Publication;
import be.ucll.repository.PublicationRepository;

@Service
public class PublicationService {

    private PublicationRepository publicationRepository;

    @Autowired
    public PublicationService(PublicationRepository publicationRepository) {
        this.publicationRepository = publicationRepository;
    }

    public List<Publication> findPublicationsByTitleAndType(String title, String type) {
        if (title == null || title.isEmpty()) {
            if ("Book".equals(type)) {
                return publicationRepository.findByTypeIgnoreCase("book");
            } else if ("Magazine".equals(type)) {
                return publicationRepository.findByTypeIgnoreCase("magazine");
            } else {
                return publicationRepository.findAll();
            }
        }
        
        return publicationRepository.findByTitleContainingIgnoreCaseAndTypeContainingIgnoreCase(title, type);
    }

    public List<Publication> findPublicationsByAvailableCopies(int copies) {
        return publicationRepository.findByAvailableCopiesGreaterThanEqual(copies);
    }

    
}
