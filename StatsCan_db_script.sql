--Ariana Hrlic
--Database Creation Script

-- PART 1 Create Tables ------------------------------------------------------------

DROP TABLE BUSINESS_CATEGORIES;
DROP TABLE REVIEWS;
DROP TABLE FAVOURITES;
DROP TABLE CATEGORIES;
DROP TABLE BUSINESSES;
DROP TABLE USERS;
DROP TABLE ROELS;


-- PART 2: Create Tables ------------------------------------------------

CREATE TABLE USERS
(
    User_ID       VARCHAR2(100) NOT NULL,
    Username      VARCHAR2(100) NOT NULL,
    Email         VARCHAR2(200),
    Password      VARCHAR2(255),
    Role_ID       NUMBER
);

CREATE TABLE ROLES
(
    Role_ID       NUMBER NOT NULL,
    Role_Name     VARCHAR2(100) NOT NULL,
    Description   VARCHAR2(300),

    CONSTRAINT PK_ROLES PRIMARY KEY (Role_ID),
    CONSTRAINT UQ_ROLES_NAME UNIQUE (Role_Name)
);

CREATE TABLE BUSINESSES
(
    Business_ID          VARCHAR2(100) NOT NULL,
    Business_Name        VARCHAR2(200),
    Address              VARCHAR2(300),
    City                 VARCHAR2(100),
    State                VARCHAR2(100),
    Postal_Code          VARCHAR2(20),
    Business_Sector      VARCHAR2(200),
    Business_Subsector   VARCHAR2(200),
    NAICS                VARCHAR2(20),
    NAICS_Description    VARCHAR2(300),
    Employees            VARCHAR2(50),
    Status               VARCHAR2(50),
    Latitude             NUMBER(10,6),
    Longitude            NUMBER(10,6)
);


CREATE TABLE CATEGORIES
(
    Category_ID       INTEGER NOT NULL,
    Category_Name     VARCHAR2(200) NOT NULL
);


CREATE TABLE BUSINESS_CATEGORIES
(
    Business_ID       VARCHAR2(100) NOT NULL,
    Category_ID       INTEGER NOT NULL
);


CREATE TABLE REVIEWS
(
    User_ID           VARCHAR2(100) NOT NULL,
    Review_ID         VARCHAR2(100) NOT NULL,
    Business_ID       VARCHAR2(100) NOT NULL,
    Review_Text       VARCHAR2(4000)
);


CREATE TABLE FAVOURITES
(
    User_ID           VARCHAR2(100) NOT NULL,
    Business_ID       VARCHAR2(100) NOT NULL
);


-- PART 3: Create Sequences ---------------------------------------------

CREATE SEQUENCE Category_ID_seq;
CREATE SEQUENCE Review_ID_seq;

CREATE SEQUENCE Role_ID_seq
START WITH 1
INCREMENT BY 1;

-- PART 4: Create Primary Keys ------------------------------------------

ALTER TABLE USERS
ADD CONSTRAINT PK_USERS
PRIMARY KEY (User_ID);


ALTER TABLE BUSINESSES
ADD CONSTRAINT PK_BUSINESSES
PRIMARY KEY (Business_ID);


ALTER TABLE CATEGORIES
ADD CONSTRAINT PK_CATEGORIES
PRIMARY KEY (Category_ID);


ALTER TABLE BUSINESS_CATEGORIES
ADD CONSTRAINT PK_BUSINESS_CATEGORIES
PRIMARY KEY (Business_ID, Category_ID);


ALTER TABLE REVIEWS
ADD CONSTRAINT PK_REVIEWS
PRIMARY KEY (Review_ID);


ALTER TABLE FAVOURITES
ADD CONSTRAINT PK_FAVOURITES
PRIMARY KEY (User_ID, Business_ID);


-- PART 5: Create Foreign Keys ------------------------------------------

ALTER TABLE BUSINESS_CATEGORIES
ADD CONSTRAINT FK_BC_BUSINESS
FOREIGN KEY (Business_ID)
REFERENCES BUSINESSES(Business_ID);


ALTER TABLE BUSINESS_CATEGORIES
ADD CONSTRAINT FK_BC_CATEGORY
FOREIGN KEY (Category_ID)
REFERENCES CATEGORIES(Category_ID);


ALTER TABLE REVIEWS
ADD CONSTRAINT FK_REVIEWS_BUSINESS
FOREIGN KEY (Business_ID)
REFERENCES BUSINESSES(Business_ID);


ALTER TABLE REVIEWS
ADD CONSTRAINT FK_REVIEWS_USER
FOREIGN KEY (User_ID)
REFERENCES USERS(User_ID);


ALTER TABLE FAVOURITES
ADD CONSTRAINT FK_FAVOURITES_USER
FOREIGN KEY (User_ID)
REFERENCES USERS(User_ID);


ALTER TABLE FAVOURITES
ADD CONSTRAINT FK_FAVOURITES_BUSINESS
FOREIGN KEY (Business_ID)
REFERENCES BUSINESSES(Business_ID);

ALTER TABLE USERS
ADD CONSTRAINT UQ_USERS_USERNAME
UNIQUE (Username);

ALTER TABLE USERS
ADD CONSTRAINT FK_USERS_ROLE
FOREIGN KEY (Role_ID)
REFERENCES ROLES(Role_ID);

-- PART 6: Alters to Tables  ------------------------------------------

ALTER TABLE Categories
ADD (
    NAICS VARCHAR2(20),
    BUSINESS_SECTOR VARCHAR2(150),
    BUSINESS_SUBSECTOR VARCHAR2(150)
);

ALTER TABLE Businesses
ADD CATEGORY_ID NUMBER;


