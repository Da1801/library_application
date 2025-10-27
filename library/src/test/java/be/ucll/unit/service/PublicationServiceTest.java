package be.ucll.unit.service;

import be.ucll.model.Book;
import be.ucll.model.Magazine;
import be.ucll.repository.PublicationRepository;
import be.ucll.service.PublicationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PublicationServiceTest {

    @Mock
    private PublicationRepository publicationRepository;

    @InjectMocks
    private PublicationService publicationService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // --- findPublicationsByTitleAndType ---

    @Test
    void givenEmptyTitleAndTypeBook_whenFindPublications_thenReturnsBooks() {
        // Given
        Book book = new Book("Java Basics", "John Doe", "978-3-16-148410-0", 2023, 5);
        when(publicationRepository.findByTypeIgnoreCase("book")).thenReturn(List.of(book));

        // When
        List<?> result = publicationService.findPublicationsByTitleAndType("", "Book");

        // Then
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof Book);
        assertEquals("Java Basics", ((Book) result.get(0)).getTitle());
        verify(publicationRepository).findByTypeIgnoreCase("book");
    }

    @Test
    void givenEmptyTitleAndTypeMagazine_whenFindPublications_thenReturnsMagazines() {
        // Given
        Magazine magazine = new Magazine("Tech Weekly", "Jane Editor", "123456789", 2024, 10);
        when(publicationRepository.findByTypeIgnoreCase("magazine")).thenReturn(List.of(magazine));

        // When
        List<?> result = publicationService.findPublicationsByTitleAndType("", "Magazine");

        // Then
        assertEquals(1, result.size());
        assertTrue(result.get(0) instanceof Magazine);
        assertEquals("Tech Weekly", ((Magazine) result.get(0)).getTitle());
        verify(publicationRepository).findByTypeIgnoreCase("magazine");
    }

    @Test
    void givenEmptyTitleAndUnknownType_whenFindPublications_thenReturnsAll() {
        // Given
        Book book = new Book("Clean Code", "Robert Martin", "978-1-23-456789-0", 2008, 3);
        Magazine magazine = new Magazine("Science Daily", "Editor A", "987654321", 2023, 7);
        when(publicationRepository.findAll()).thenReturn(List.of(book, magazine));

        // When
        List<?> result = publicationService.findPublicationsByTitleAndType("", "Unknown");

        // Then
        assertEquals(2, result.size());
        verify(publicationRepository).findAll();
    }

    @Test
    void givenNonEmptyTitleAndType_whenFindPublications_thenReturnsFiltered() {
        // Given
        String title = "Science";
        String type = "magazine";
        Magazine magazine = new Magazine("Science Today", "Editor Z", "987654321", 2023, 8);
        when(publicationRepository.findByTitleContainingIgnoreCaseAndTypeContainingIgnoreCase(title, type))
                .thenReturn(List.of(magazine));

        // When
        List<?> result = publicationService.findPublicationsByTitleAndType(title, type);

        // Then
        assertEquals(1, result.size());
        assertTrue(((Magazine) result.get(0)).getTitle().contains("Science"));
        verify(publicationRepository)
                .findByTitleContainingIgnoreCaseAndTypeContainingIgnoreCase(title, type);
    }

    // --- findPublicationsByAvailableCopies ---

    @Test
    void givenCopiesThreshold_whenFindPublications_thenReturnsMatching() {
        // Given
        Book book = new Book("Effective Java", "Joshua Bloch", "978-0-12-345678-9", 2018, 5);
        Magazine magazine = new Magazine("Dev Monthly", "Editor B", "123456789", 2023, 6);

        when(publicationRepository.findByAvailableCopiesGreaterThanEqual(5))
                .thenReturn(Arrays.asList(book, magazine));

        // When
        List<?> result = publicationService.findPublicationsByAvailableCopies(5);

        // Then
        assertEquals(2, result.size());
        verify(publicationRepository).findByAvailableCopiesGreaterThanEqual(5);
    }
}
