--Ariana Hrlic--
--Sample insert values to a few tables ---


---inserts into  businesses table------
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('1268','Michael''s Eatery',' 44 Commercial','Ajax','ON','L1S2H5','Breakfast Place.','..','72','Full-service restaurants','..','..',43.85078,-79.02413,null);
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('1058','Ministry Of Children & Youth Services',' 235 Bayly','Ajax','ON','L1S3K3','Provincial Admin For Youth Justice Services.','..','91','Other provincial and territorial public administration','..','..',43.84146,-79.02638,null);
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('1936','Moodies Motor Inn',' 778 Kingston','Ajax','ON','L1T3A1','Motel And Bar/ Off Track Betting','..','72','Motels','..','..',43.85265,-79.06426,null);
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('1906','Mount Everest Indian Cuisine',' 611 Kingston','Ajax','ON','L1S6L9','Fine Indian Cuisine, Dine In','..','72','Full-service restaurants','..','..',43.85424,-79.05581,null);
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('2379','Mr. Sub',' 15 Westney','Ajax','ON','L1T1P4','Fast Food, Sub Shop.','..','72','Limited-service eating places','..','..',43.85936,-79.03971,null);
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('2536','Mr. Sub',' 570 Westney','Ajax','ON','L1S6V4','Fresh Sub Sandwiches','..','72','Limited-service eating places','..','..',43.82968,-79.03272,null);
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('1664','Mucho Burrito',' 320 Harwood','Ajax','ON','L1S2J1','Mexican Food','..','72','Limited-service eating places','..','..',43.84434,-79.01906,null);
Insert into STATS_DB.BUSINESSES (BUSINESS_ID,BUSINESS_NAME,ADDRESS,CITY,STATE,POSTAL_CODE,BUSINESS_SECTOR,BUSINESS_SUBSECTOR,NAICS,NAICS_DESCRIPTION,EMPLOYEES,STATUS,LATITUDE,LONGITUDE,CATEGORY_ID) values ('289837','Myrtle''s Kitchen',' 37 Station','Ajax','ON','L1S1S2','Jamaican Cuisine.','..','72','Full-service restaurants','..','..',43.85076,-79.02231,null);

---inserts for Categories table----
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (202,'Limited-service eating places','72','Burger Shop.','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (203,'Drinking places (alcoholic beverages)','72','Bar And Grill With Lounge.','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (204,'Limited-service eating places','72','Limited Service Restaurant: Fast Food.','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (205,'Limited-service eating places','72','Breakfast And Brunch. Bakery, Eatery And Catering.','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (206,'Limited-service eating places','72','Fast Food, Fish And Chips','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (207,'Limited-service eating places','72','Caribbean Restaurant.','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (208,'Limited-service eating places','72','Limited Service Restaurant: Chinese Cuisine','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (209,'Limited-service eating places','72','Smoothie And Juice Store','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (210,'Limited-service eating places','72','Cafe And Take Out Food.','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (211,'Limited-service eating places','72','Coffee Shop','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (212,'Full-service restaurants','72','Specializing In Canadian And Caribbean Cuisine. Lounge, Catering And Events.','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (213,'Limited-service eating places','72','Afghan Authentic Cuisine','..');
Insert into STATS_DB.CATEGORIES (CATEGORY_ID,CATEGORY_NAME,NAICS,BUSINESS_SECTOR,BUSINESS_SUBSECTOR) values (214,'Limited-service eating places','72','Fish And Chips In-Dining And Take-Out Restaurant','..');


---inserts into BSCateogires, table for results that had more than one entry, ---
----for testing I wouldnt run this part since I did these inserts based off the massive csv import-----
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('..',29);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('1013',131);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('101336',127);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('101376',82);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('101443',180);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('101689',122);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('1029',51);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('1031',143);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('1032',52);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('1036',151);
Insert into STATS_DB.BUSINESS_CATEGORIES (BUSINESS_ID,CATEGORY_ID) values ('1037',56);



---inserts into users -------------
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U001', 'john_doe', 'john.doe@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U002', 'jane_smith', 'jane.smith@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U003', 'mike_jones', 'mike.jones@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U004', 'sarah_williams', 'sarah.williams@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U005', 'david_brown', 'david.brown@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U006', 'emma_davis', 'emma.davis@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U007', 'alex_taylor', 'alex.taylor@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U008', 'olivia_martin', 'olivia.martin@example.com');
INSERT INTO USERS (User_ID, Username, Email) VALUES ('U009', 'chris_anderson', 'chris.anderson@example.com');
INSERT INTO USERS (User_ID, Username, Email)VALUES ('U010', 'lisa_thompson', 'lisa.thompson@example.com');


