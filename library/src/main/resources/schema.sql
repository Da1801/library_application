DROP TABLE IF EXISTS loan_publications;
DROP TABLE IF EXISTS publication;
DROP TABLE IF EXISTS loan;
DROP TABLE IF EXISTS membership;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS profile;

CREATE TABLE profile(
    profile_id LONG PRIMARY KEY AUTO_INCREMENT,
    bio varchar(100),
    location varchar(75),
    interests varchar(200)
);

CREATE TABLE users(
    id LONG AUTO_INCREMENT PRIMARY KEY,
    name varchar(50),
    age smallint,
    email varchar(50),
    password varchar(50),
    profile_id LONG,
    FOREIGN KEY(profile_id) REFERENCES profile(profile_id)
);

CREATE TABLE publication(
    id LONG AUTO_INCREMENT PRIMARY KEY,
    title varchar(255),
    publication_year smallint,
    available_copies smallint,
    author varchar(100),
    isbn varchar(20),
    editor varchar(100),
    issn varchar(20),
    type varchar(255)
);

CREATE TABLE membership(
    id LONG AUTO_INCREMENT PRIMARY KEY,
    start_date DATE,
    end_date DATE,
    type varchar(10),
    user_id LONG,
    FOREIGN KEY (user_id) REFERENCES users,
    free_loans smallint
);

CREATE TABLE loan(
    id LONG AUTO_INCREMENT PRIMARY KEY,
    start_date DATE,
    end_date DATE,
    return_date DATE,
    user_id LONG,
    FOREIGN KEY (user_id) REFERENCES users,
    price DOUBLE PRECISION
);

CREATE TABLE loan_publications (
    loan_id BIGINT,
    publication_id BIGINT,
    PRIMARY KEY (loan_id, publication_id),
    FOREIGN KEY (loan_id) REFERENCES loan(id),
    FOREIGN KEY (publication_id) REFERENCES publication(id)
);