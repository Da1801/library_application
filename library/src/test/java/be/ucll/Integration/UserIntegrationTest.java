package be.ucll.Integration;

import java.time.LocalDate;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.reactive.server.WebTestClient;

import be.ucll.repository.DbInitializer;
import be.ucll.repository.LoanRepository;
import be.ucll.repository.UserRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@Sql("classpath:schema.sql")
public class UserIntegrationTest {
    
    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private DbInitializer dbInitializer;

    @BeforeEach
    public void resetRepository(){
        dbInitializer.initialize();
    }
    
    @Test
public void givenUsers_whenGetUsers_thenUsersAreReturned() {
    LocalDate johnStartDate = LocalDate.now().minusDays(7);
    LocalDate johnReturnDate = LocalDate.now().minusDays(4);
    LocalDate johnEndDate = LocalDate.now().plusDays(30);

    LocalDate janeStartDate = LocalDate.now().minusDays(14);
    LocalDate janeReturnDate = LocalDate.now().plusDays(1);
    LocalDate janeEndDate = LocalDate.now().plusDays(30);

    LocalDate sarahStartDate = LocalDate.now();
    LocalDate sarahEndDate = LocalDate.now().plusDays(30);

    LocalDate birgitStartDate = LocalDate.now().minusDays(7);
    LocalDate birgitEndDate = LocalDate.now().minusDays(2);

    LocalDate barkanMembershipStart = LocalDate.now();
    LocalDate barkanMembershipEnd = LocalDate.now().plusYears(1);

    webTestClient
        .get().uri("/users").exchange().expectStatus().isOk()
        .expectBody().json("""
            [
                {
                    "name": "John Doe",
                    "password": "john1234",
                    "email": "john.doe@ucll.be",
                    "age": 25,
                    "profile": null,
                    "memberships": [],
                    "loans": [
                        {
                            "id": 3,
                            "price": null,
                            "startDate": "%s",
                            "endDate": "%s",
                            "returnDate": "%s",
                            "publications": [
                                {
                                    "id": 1,
                                    "title": "Test Book",
                                    "publicationYear": 2021,
                                    "availableCopies": 1,
                                    "type": "book",
                                    "author": "John Doe",
                                    "isbn": "978-0-3064-7169-1",
                                    "details": "Book: Test Book written by John Doe"
                                }
                            ]
                        }
                    ]
                },
                {
                    "name": "Jane Toe",
                    "password": "jane1234",
                    "email": "jane.toe@ucll.be",
                    "age": 30,
                    "profile": null,
                    "memberships": [],
                    "loans": [
                        {
                            "id": 4,
                            "price": null,
                            "startDate": "%s",
                            "endDate": "%s",
                            "returnDate": "%s",
                            "publications": [
                                {
                                    "id": 2,
                                    "title": "The Great Gatsby",
                                    "publicationYear": 1925,
                                    "availableCopies": 2,
                                    "type": "book",
                                    "author": "F. Scott Fitzgerald",
                                    "isbn": "978-0-5027-7162-1",
                                    "details": "Book: The Great Gatsby written by F. Scott Fitzgerald"
                                }
                            ]
                        }
                    ]
                },
                {
                    "name": "Jack Doe",
                    "password": "jack1234",
                    "email": "jack.doe@ucll.be",
                    "age": 5,
                    "profile": null,
                    "memberships": [],
                    "loans": []
                },
                {
                    "name": "Sarah Doe",
                    "password": "sarah1234",
                    "email": "sarah.doe@ucll.be",
                    "age": 4,
                    "profile": null,
                    "memberships": [],
                    "loans": [
                        {
                            "id": 2,
                            "price": null,
                            "startDate": "%s",
                            "endDate": "%s",
                            "returnDate": null,
                            "publications": [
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
                            ]
                        }
                    ]
                },
                {
                    "name": "Birgit Doe",
                    "password": "birgit1234",
                    "email": "birgit.doe@ucll.be",
                    "age": 18,
                    "profile": null,
                    "memberships": [],
                    "loans": [
                        {
                            "id": 1,
                            "price": null,
                            "startDate": "%s",
                            "endDate": "%s",
                            "returnDate": null,
                            "publications": [
                                {
                                    "id": 3,
                                    "title": "Dune",
                                    "publicationYear": 1965,
                                    "availableCopies": 2,
                                    "type": "book",
                                    "author": "Frank Herbert",
                                    "isbn": "978-0-441-17271-7",
                                    "details": "Book: Dune written by Frank Herbert"
                                }
                            ]
                        }
                    ]
                },
                {
                    "name": "Barkan Durukan",
                    "password": "barkan1234",
                    "email": "barkan.durukan@ucll.be",
                    "age": 25,
                    "profile": {
                        "bio": "Student at UGhent",
                        "location": "Ghent",
                        "interests": "Cooking, reading"
                    },
                    "memberships": [
                        {
                            "id": 1,
                            "startDate": "%s",
                            "endDate": "%s",
                            "type": "GOLD",
                            "freeLoans": 13
                        }
                    ],
                    "loans": []
                }
            ]""".formatted(
                // John
                johnStartDate.toString(), johnEndDate.toString(), johnReturnDate.toString(),
                // Jane
                janeStartDate.toString(), janeEndDate.toString(), janeReturnDate.toString(),
                // Sarah
                sarahStartDate.toString(), sarahEndDate.toString(),
                // Birgit
                birgitStartDate.toString(), birgitEndDate.toString(),
                // Barkan
                barkanMembershipStart.toString(), barkanMembershipEnd.toString()
        ));
}


    @Test
    public void givenUserByName_whenGetUsers_thenNamedUserIsReturned() {
        webTestClient
            .get().uri("/users?name=Jack Doe").exchange().expectStatus().isOk()
            .expectBody().json("""
                [
                    {
                        "name": "Jack Doe",
                        "password": "jack1234",
                        "email": "jack.doe@ucll.be",
                        "age": 5,
                        "profile": null,
                        "memberships": [],
                        "loans": []
                    }
                ]""");
    }

@Test
public void givenUsers_whenGetAdultUsers_thenUsersAreReturned() {
    LocalDate johnStartDate = LocalDate.now().minusDays(7);
    LocalDate johnReturnDate = LocalDate.now().minusDays(4);
    LocalDate johnEndDate = LocalDate.now().plusDays(30);

    LocalDate janeStartDate = LocalDate.now().minusDays(14);
    LocalDate janeReturnDate = LocalDate.now().plusDays(1);
    LocalDate janeEndDate = LocalDate.now().plusDays(30);

    LocalDate birgitStartDate = LocalDate.now().minusDays(7);
    LocalDate birgitEndDate = LocalDate.now().minusDays(2);

    LocalDate barkanMembershipStart = LocalDate.now();
    LocalDate barkanMembershipEnd = LocalDate.now().plusYears(1);

    webTestClient
        .get().uri("/users/adults").exchange().expectStatus().isOk()
        .expectBody().json("""
            [
                {
                    "name": "John Doe",
                    "password": "john1234",
                    "email": "john.doe@ucll.be",
                    "age": 25,
                    "profile": null,
                    "memberships": [],
                    "loans": [
                        {
                            "id": 3,
                            "price": null,
                            "startDate": "%s",
                            "endDate": "%s",
                            "returnDate": "%s",
                            "publications": [
                                {
                                    "id": 1,
                                    "title": "Test Book",
                                    "publicationYear": 2021,
                                    "availableCopies": 1,
                                    "type": "book",
                                    "author": "John Doe",
                                    "isbn": "978-0-3064-7169-1",
                                    "details": "Book: Test Book written by John Doe"
                                }
                            ]
                        }
                    ]
                },
                {
                    "name": "Jane Toe",
                    "password": "jane1234",
                    "email": "jane.toe@ucll.be",
                    "age": 30,
                    "profile": null,
                    "memberships": [],
                    "loans": [
                        {
                            "id": 4,
                            "price": null,
                            "startDate": "%s",
                            "endDate": "%s",
                            "returnDate": "%s",
                            "publications": [
                                {
                                    "id": 2,
                                    "title": "The Great Gatsby",
                                    "publicationYear": 1925,
                                    "availableCopies": 2,
                                    "type": "book",
                                    "author": "F. Scott Fitzgerald",
                                    "isbn": "978-0-5027-7162-1",
                                    "details": "Book: The Great Gatsby written by F. Scott Fitzgerald"
                                }
                            ]
                        }
                    ]
                },
                {
                    "name": "Birgit Doe",
                    "password": "birgit1234",
                    "email": "birgit.doe@ucll.be",
                    "age": 18,
                    "profile": null,
                    "memberships": [],
                    "loans": [
                        {
                            "id": 1,
                            "price": null,
                            "startDate": "%s",
                            "endDate": "%s",
                            "returnDate": null,
                            "publications": [
                                {
                                    "id": 3,
                                    "title": "Dune",
                                    "publicationYear": 1965,
                                    "availableCopies": 2,
                                    "type": "book",
                                    "author": "Frank Herbert",
                                    "isbn": "978-0-441-17271-7",
                                    "details": "Book: Dune written by Frank Herbert"
                                }
                            ]
                        }
                    ]
                },
                {
                    "name": "Barkan Durukan",
                    "password": "barkan1234",
                    "email": "barkan.durukan@ucll.be",
                    "age": 25,
                    "profile": {
                        "bio": "Student at UGhent",
                        "location": "Ghent",
                        "interests": "Cooking, reading"
                    },
                    "memberships": [
                        {
                            "id": 1,
                            "startDate": "%s",
                            "endDate": "%s",
                            "type": "GOLD",
                            "freeLoans": 13
                        }
                    ],
                    "loans": []
                }
            ]""".formatted(
                johnStartDate.toString(), johnEndDate.toString(), johnReturnDate.toString(),
                janeStartDate.toString(), janeEndDate.toString(), janeReturnDate.toString(),
                birgitStartDate.toString(), birgitEndDate.toString(),
                barkanMembershipStart.toString(), barkanMembershipEnd.toString()
        ));
    }

    

    @Test
    public void givenAgeRangeUsers_whenGetUsers_thenAgeRangeUsersAreReturned() {
        LocalDate birgitStartDate = LocalDate.now().minusDays(7);
        LocalDate birgitEndDate = LocalDate.now().minusDays(2);

        webTestClient
            .get().uri("/users/age/10/20").exchange().expectStatus().isOk()
            .expectBody().json("""
                [
                    {
                        "name": "Birgit Doe",
                        "password": "birgit1234",
                        "email": "birgit.doe@ucll.be",
                        "age": 18,
                        "profile": null,
                        "memberships": [],
                        "loans": [
                            {
                                "id": 1,
                                "price": null,
                                "startDate": "%s",
                                "endDate": "%s",
                                "returnDate": null,
                                "publications": [
                                    {
                                        "id": 3,
                                        "title": "Dune",
                                        "publicationYear": 1965,
                                        "availableCopies": 2,
                                        "type": "book",
                                        "author": "Frank Herbert",
                                        "isbn": "978-0-441-17271-7",
                                        "details": "Book: Dune written by Frank Herbert"
                                    }
                                ]
                            }
                        ]
                    }
                ]
                """.formatted(birgitStartDate.toString(),birgitEndDate.toString()));
    }

    @Test
    public void givenEmailUser_whenGetUserLoans_thenUserWithLoansAreReturned() {
        LocalDate todayMinusSevenDays = LocalDate.now().minusDays(7);
        LocalDate todayMinusFourDays =LocalDate.now().minusDays(4);
        LocalDate todayPlusThirtyDays = LocalDate.now().plusDays(30);
        webTestClient
            .get().uri("/users/john.doe@ucll.be/loans").exchange().expectStatus().isOk()
            .expectBody().json("""
                [
                    {
                        "id": 3,
                        "price": null,
                        "startDate": "%s",
                        "endDate": "%s",
                        "returnDate": "%s",
                        "publications": [
                            {
                                "id": 1,
                                "title": "Test Book",
                                "publicationYear": 2021,
                                "availableCopies": 1,
                                "type": "book",
                                "author": "John Doe",
                                "isbn": "978-0-3064-7169-1",
                                "details": "Book: Test Book written by John Doe"
                            }
                        ]
                    }
                ]""".formatted(todayMinusSevenDays.toString(), todayPlusThirtyDays.toString(),todayMinusFourDays.toString()));
    }
    
    // add a new user named jimmy doe
    @Test
    public void givenUser_whenPostUser_userIsAdded() {
        webTestClient
        .post().uri("/users").header("Content-Type", "application/json")
        .bodyValue("""
            {
            "name": "Jimmy Doe",
            "password": "jimmy1234",
            "email": "jimmy.doe@ucll.be",
            "age": 37
            }
    """).exchange().expectStatus().isOk()
    .expectBody().json("""
        {
            "name": "Jimmy Doe",
            "password": "jimmy1234",
            "email": "jimmy.doe@ucll.be",
            "age": 37
        }
        """);

        Assertions.assertEquals("Jimmy Doe", userRepository.findByEmail("jimmy.doe@ucll.be").getName());
    }

    // changing name from John Doe to J
    @Test
    public void givenUser_whenPutUser_userIsUpdated() {
    webTestClient
    .put().uri("/users/john.doe@ucll.be").header("Content-Type", "application/json")
    .bodyValue("""
        {
            "name": "J",
            "password": "john1234",
            "email": "john.doe@ucll.be",
            "age": 25
        }
    """).exchange().expectStatus().isOk()
    .expectBody().json("""
        {
        "name": "J",
        "password": "john1234",
        "email": "john.doe@ucll.be",
        "age": 25
        }
        """);

        Assertions.assertEquals("J", userRepository.findByEmail("john.doe@ucll.be").getName());
    }
    
    // delete inactive loan for john doe
    @Test
    public void givenUserEmail_whenDeletingLoans_thenLoansAreRemoved() {
        webTestClient.delete()
                .uri("/users/john.doe@ucll.be/loans")
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody(String.class)
                .isEqualTo("Loans of user successfully deleted.");

        Assertions.assertTrue(loanRepository.findByUserEmail("john.doe@ucll.be").isEmpty());
    }
    
    // delete user with inactive loans 
    @Test
    public void givenUserEmail_whenDeletingUser_thenUserIsRemoved() {
        webTestClient.delete()
                .uri("/users/john.doe@ucll.be")
                .exchange()
                .expectStatus().is2xxSuccessful()
                .expectBody(String.class)
                .isEqualTo("User successfully deleted.");

        Assertions.assertFalse( userRepository.existsByEmail("john.doe@ucll.be"));
    }

     @Test
  public void givenUserWithProfile_whenPostUser_userIsAddedWithProfile() {
    webTestClient
    .post().uri("/users").header("Content-Type", "application/json")
    .bodyValue("""
      {
        "name": "John Doe",
        "password": "john1234",
        "email": "bab.doe@ucll.be",
        "age": 25,
        "profile": {
          "bio": "Bio for John Doe",
          "location": "Location for John Doe",
          "interests": "Interests for John Doe"
        }
      }
        """).exchange().expectStatus().isOk()
        .expectBody().json("""
          {
            "name": "John Doe",
            "password": "john1234",
            "email": "bab.doe@ucll.be",
            "age": 25,
            "profile": {
              "bio": "Bio for John Doe",
              "location": "Location for John Doe",
              "interests": "Interests for John Doe"
            }
          }
            """);

        Assertions.assertEquals("Bio for John Doe",userRepository.findByEmail("bab.doe@ucll.be").getProfile().getBio());
  }
  @Test
  public void givenUsers_whenGetUsers_thenOldestUserIsReturned() {
    webTestClient
        .get().uri("/users/oldest").exchange().expectStatus().isOk()
        .expectBody().json("""
          {
            "name": "Jane Toe",
            "password": "jane1234",
            "email": "jane.toe@ucll.be",
            "age": 30,
            "profile": null
          }
          """);
        }

  @Test
  public void givenUserAndMembership_whenPostMembership_thenMembershipIsAdded() {
    LocalDate starDate = LocalDate.now();
    LocalDate endDate = LocalDate.now().plusYears(1);
    webTestClient
    .post().uri("/users/jack.doe@ucll.be/membership").header("Content-Type", "application/json")
    .bodyValue("""
      {
        "startDate" : "%s",
        "endDate": "%s",
        "type": "GOLD"
        }
      }
        """.formatted(starDate.toString(),endDate.toString())).exchange().expectStatus().isOk()
        .expectBody().json("""
          {
            "name": "Jack Doe",
            "password": "jack1234",
            "email": "jack.doe@ucll.be",
            "age": 5,
            "profile": null,
            "memberships": [
              {
                "id": 2,
                "startDate": "%s",
                "endDate": "%s",
                "type": "GOLD"
              }
            ]
          }
            """.formatted(starDate.toString(),endDate.toString()));

  }

  @Test
  public void givenUserAndPublication_whenRegisteringLoans_thenLoanIsRegistered() {
    webTestClient
    .post().uri("/users/jack.doe@ucll.be/loans/2024-05-20").header("Content-Type", "application/json")
    .bodyValue("""
      [3]
  """).exchange().expectStatus().isOk()
  .expectBody().json("""
    {
      "id": 5,
      "price": null,
      "startDate": "2024-05-20",
      "endDate": "2024-06-19",
      "returnDate": null,
      "publications": [
        {
          "id": 3,
          "title": "Dune",
          "publicationYear": 1965,
          "availableCopies": 1,
          "type": "book",
          "author": "Frank Herbert",
          "isbn": "978-0-441-17271-7",
          "details": "Book: Dune written by Frank Herbert"
        }
      ]
    }""");


  }

  @Test
  public void givenUserAndValidDateForMembership_whenFetchingIfMembershipIsActive_thenMembershipInfoIsReturned() {
    LocalDate startDate = LocalDate.now();
    LocalDate endDate = LocalDate.now().plusDays(30);
    LocalDate returnDate = LocalDate.now().plusDays(2);
    
    webTestClient
    .put().uri("/users/sarah.doe@ucll.be/loans/return/%s".formatted(returnDate.toString())).header("Content-Type", "application/json")
    .exchange().expectStatus().isOk()
    .expectBody().json("""
      {
        "id": 2,
        "price": 2.0,
        "startDate": "%s",
        "endDate": "%s",
        "returnDate": "%s",
        "publications": [
          {
            "id": 5,
            "title": "Test Magazine",
            "publicationYear": 2024,
            "availableCopies": 1,
            "type": "magazine",
            "editor": "Jane Doe",
            "issn": "1234-5678",
            "details": "Magazine: Test Magazine edited by Jane Doe"
          }
        ]
      }
    """.formatted(startDate.toString(),endDate.toString(),returnDate.toString()));
    
  }

    @Test
  public void givenUserEmailAndCurrentDate_whenGetMemberships_thenMembershipInfoIsReturned() {
    LocalDate date = LocalDate.now().plusDays(50);
    LocalDate startDate = LocalDate.now();
    LocalDate endDate = LocalDate.now().plusYears(1);
    webTestClient
        .get().uri("/users/barkan.durukan@ucll.be/membership?date=%s".formatted(date.toString())).exchange().expectStatus().isOk()
        .expectBody().json("""
        {
            "id": 1,
            "startDate": "%s",
            "endDate": "%s",
            "type": "GOLD",
            "freeLoans": 13
        }
          """.formatted(startDate.toString(),endDate.toString()));
        }
}
