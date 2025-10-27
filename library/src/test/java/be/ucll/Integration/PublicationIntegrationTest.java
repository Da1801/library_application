package be.ucll.Integration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.reactive.server.WebTestClient;

import be.ucll.repository.DbInitializer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)

@AutoConfigureWebTestClient
@Sql("classpath:schema.sql")
public class PublicationIntegrationTest {
  @Autowired
  private WebTestClient webTestClient;

  @Autowired
  private DbInitializer dbInitializer;



  @BeforeEach
  public void setup() {
    dbInitializer.initialize();
  }

    @Test
    public void givenDuplicateName_whenFetchingMagazine_thenTheDistinctTypeWithGivenNameReturned() {
        webTestClient
                .get().uri("/publications?title=Test&type=Magazine").exchange().expectStatus().isOk()
                .expectBody().json("""
                  [
                  {
                    "id": 5,
                    "title": "Test Magazine",
                    "publicationYear": 2024,
                    "availableCopies": 0,
                    "type": "magazine",
                    "editor": "Jane Doe",
                    "issn": "1234-5678",
                    "details": "Magazine: Test Magazine edited by Jane Doe"
                  }
                ]""");
    }

    @Test
    public void givenDuplicateName_whenFetchingBook_thenTheDistinctTypeWithGivenNameReturned() {
        webTestClient
                .get().uri("/publications?title=Test&type=Book").exchange().expectStatus().isOk()
                .expectBody().json("""
                  [
                    {
                    "title": "Test Book",
                    "publicationYear": 2021,
                    "availableCopies": 1,
                    "type": "book",
                    "author": "John Doe",
                    "isbn": "978-0-3064-7169-1",
                    "details": "Book: Test Book written by John Doe"
                  }
                  ]
                """);
    }

    @Test
    public void givenAvailableCopies_whenFetchingPublications_thenPublicationWithMinAvailableCopiesAreShown() {
        webTestClient
                .get().uri("/publications/stock/2").exchange().expectStatus().isOk()
                .expectBody().json("""
                  [
                    {
                      "id": 2,
                      "title": "The Great Gatsby",
                      "publicationYear": 1925,
                      "availableCopies": 2,
                      "type": "book",
                      "author": "F. Scott Fitzgerald",
                      "isbn": "978-0-5027-7162-1",
                      "details": "Book: The Great Gatsby written by F. Scott Fitzgerald"
                    },
                    {
                      "id": 3,
                      "title": "Dune",
                      "publicationYear": 1965,
                      "availableCopies": 2,
                      "type": "book",
                      "author": "Frank Herbert",
                      "isbn": "978-0-441-17271-7",
                      "details": "Book: Dune written by Frank Herbert"
                    },
                    {
                      "id": 4,
                      "title": "The Lord of the Rings",
                      "publicationYear": 1954,
                      "availableCopies": 4,
                      "type": "book",
                      "author": "J.R.R. Tolkien",
                      "isbn": "978-0-618-34399-4",
                      "details": "Book: The Lord of the Rings written by J.R.R. Tolkien"
                    },
                    {
                      "id": 6,
                      "title": "National Geographic",
                      "publicationYear": 1998,
                      "availableCopies": 5,
                      "type": "magazine",
                      "editor": "Robin A. Palmer",
                      "issn": "0027-9358",
                      "details": "Magazine: National Geographic edited by Robin A. Palmer"
                    },
                    {
                      "id": 7,
                      "title": "Wired",
                      "publicationYear": 1993,
                      "availableCopies": 3,
                      "type": "magazine",
                      "editor": "Nicholas Thompson",
                      "issn": "1059-1028",
                      "details": "Magazine: Wired edited by Nicholas Thompson"
                    },
                    {
                      "id": 8,
                      "title": "Vogue",
                      "publicationYear": 1892,
                      "availableCopies": 4,
                      "type": "magazine",
                      "editor": "Anna Wintour",
                      "issn": "0039-2681",
                      "details": "Magazine: Vogue edited by Anna Wintour"
                    }
                  ]""");
                        
    }

    @Test
    public void givenNotMatchingAvailableCopies_whenFetchingPublications_thenEmptyJSONReturned() {
        webTestClient
        .get().uri("/publications/stock/99").exchange().expectStatus().isOk()
        .expectBody().json("""
                []
                """);
    }
}
