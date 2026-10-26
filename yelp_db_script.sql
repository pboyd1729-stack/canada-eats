--Ariana Hrlic
--Initial Database Creation files 
--Oracle 21c

-- PART 1 Create Tables ------------------------------------------------------------

DROP TABLE BUSINESS_CATEGORIES;
DROP TABLE REVIEWS;
DROP TABLE CATEGORIES;
DROP TABLE BUSINESSES;


CREATE TABLE BUSINESSES
(
    Business_ID    VARCHAR2(100) NOT NULL,
    Business_Name  VARCHAR2(200),
    Address        VARCHAR2(300),
    City           VARCHAR2(100),
    State          VARCHAR2(100),
    Postal_Code    VARCHAR2(20),
    Stars          NUMBER(2,1),
    Review_Count   INTEGER
);


CREATE TABLE CATEGORIES
(
    Category_ID    INTEGER NOT NULL,
    Category_Name  VARCHAR2(100) NOT NULL
);


CREATE TABLE BUSINESS_CATEGORIES
(
    Business_ID    VARCHAR2(100) NOT NULL,
    Category_ID    INTEGER NOT NULL
);


CREATE TABLE REVIEWS
(
    Review_ID      VARCHAR2(100) NOT NULL,
    Business_ID    VARCHAR2(100) NOT NULL,
    Review_Text    VARCHAR2(4000)
);


-- PART 2 Create Sequences ---------------------------------------------------------

CREATE SEQUENCE Category_ID_seq;
CREATE SEQUENCE Review_ID_seq;


-- PART 3 Create Primary Keys ------------------------------------------------------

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


-- PART 4 Create Foreign Keys ------------------------------------------------------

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


