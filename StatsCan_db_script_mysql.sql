--Ariana Hrlic
-- MySQL Database Creation Script

-- PART 1: Drop Tables ------------------------------------------------

DROP TABLE IF EXISTS BUSINESS_CATEGORIES;
DROP TABLE IF EXISTS REVIEWS;
DROP TABLE IF EXISTS FAVOURITES;
DROP TABLE IF EXISTS CATEGORIES;
DROP TABLE IF EXISTS BUSINESSES;
DROP TABLE IF EXISTS USERS;


-- PART 2: Create Tables -----------------------------------------------

CREATE TABLE USERS
(
    User_ID       VARCHAR(100) NOT NULL,
    Username      VARCHAR(100) NOT NULL,
    Email         VARCHAR(200),

    CONSTRAINT PK_USERS PRIMARY KEY (User_ID),
    CONSTRAINT UQ_USERS_USERNAME UNIQUE (Username)
);


CREATE TABLE BUSINESSES
(
    Business_ID    VARCHAR(100) NOT NULL,
    Business_Name  VARCHAR(200),
    Address        VARCHAR(300),
    City           VARCHAR(100),
    State          VARCHAR(100),
    Postal_Code    VARCHAR(20),
    Stars          DECIMAL(2,1),
    Review_Count   INT,

    CONSTRAINT PK_BUSINESSES PRIMARY KEY (Business_ID)
);


CREATE TABLE CATEGORIES
(
    Category_ID    INT NOT NULL,
    Category_Name  VARCHAR(100) NOT NULL,

    CONSTRAINT PK_CATEGORIES PRIMARY KEY (Category_ID)
);


CREATE TABLE BUSINESS_CATEGORIES
(
    Business_ID    VARCHAR(100) NOT NULL,
    Category_ID    INT NOT NULL,

    CONSTRAINT PK_BUSINESS_CATEGORIES
        PRIMARY KEY (Business_ID, Category_ID),

    CONSTRAINT FK_BC_BUSINESS
        FOREIGN KEY (Business_ID)
        REFERENCES BUSINESSES(Business_ID),

    CONSTRAINT FK_BC_CATEGORY
        FOREIGN KEY (Category_ID)
        REFERENCES CATEGORIES(Category_ID)
);


CREATE TABLE REVIEWS
(
    User_ID        VARCHAR(100) NOT NULL,
    Review_ID      VARCHAR(100) NOT NULL,
    Business_ID    VARCHAR(100) NOT NULL,
    Review_Text    VARCHAR(4000),

    CONSTRAINT PK_REVIEWS PRIMARY KEY (Review_ID),

    CONSTRAINT FK_REVIEWS_BUSINESS
        FOREIGN KEY (Business_ID)
        REFERENCES BUSINESSES(Business_ID),

    CONSTRAINT FK_REVIEWS_USER
        FOREIGN KEY (User_ID)
        REFERENCES USERS(User_ID)
);


CREATE TABLE FAVOURITES
(
    User_ID       VARCHAR(100) NOT NULL,
    Business_ID   VARCHAR(100) NOT NULL,

    CONSTRAINT PK_FAVOURITES
        PRIMARY KEY (User_ID, Business_ID),

    CONSTRAINT FK_FAVOURITES_USER
        FOREIGN KEY (User_ID)
        REFERENCES USERS(User_ID),

    CONSTRAINT FK_FAVOURITES_BUSINESS
        FOREIGN KEY (Business_ID)
        REFERENCES BUSINESSES(Business_ID)
);


-- PART 3: Create Sequences --------------------------------------------

CREATE TABLE IF NOT EXISTS SEQUENCES_INFO
(
    Sequence_Name VARCHAR(100) PRIMARY KEY,
    Next_Value INT NOT NULL
);

INSERT INTO SEQUENCES_INFO (Sequence_Name, Next_Value)
VALUES
    ('Category_ID_seq', 1),
    ('Review_ID_seq', 1);
