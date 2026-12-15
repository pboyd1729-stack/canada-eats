# canada-eats
CST8319 Software Development Project - Canada Eats


Quick Instructions to run database scripts (Oracle):

    1. Run "StatsCan_db_grant_script.sql" to create the role and establish the connection being used. Use your SYS Role to run this script and provide privelleges.
    2. Connect to you created DB connection, using password,Run "StatsCan_db_script.sql" and remove the "DROP TABLE" statements if the tables do not exist to avoid errors.
    3. Run the StatsCan_Sample_inserts_.sql to get a quick snipet of the data to be used in the database.
    4. In Sql developer or import through command line for Oracle, run the canada_eats_dataset2.csv generated from the python script at the time of the creation of this project.
    5. Run "StatsCan_insert_script.sql" to insert certain rows from the dataset into the correct tables.

These scripts have all been run, and working as inteded, any issues when running the script may regard being in the wrong role, copy paste issues or as mentioned the drop statements if the tables dont exist. 

Familairity with Oracle Database is helpful to navigate the set up.

Oracle Version: 21c Enterprise Edition, SQL Developer



HOW TO GIT + NOT BREAK PROJECT: 

Create branch -> pull current version of Project from main -> add java files / make changes -> push your changes through to your branch -> merge changes via pull request + add a reviewer 

delete your branch at the end of development of this project, once it is merged into main


HOW TO CONNECT GIT TO NETBEANS PROJECT (menu steps are similar for Eclipse IDE or alternatives):

Clone repository (Team -> Git -> Clone) -> paste URL to repo, enter your Github username, enter your PAT as the password -> select folder to clone repository to in your file system -> select which parts of the application you want to clone -> open project and use git as intended, other git commands such as PUSH and PULL might require sign in with the PAT to your github account. 

PAT: 
A Personal Access Token may be generated per user. This is a token to not be shared but stored safely on your device to not be lost. 
Tokens may be regenerated if lost. 

Click your Profile on Github in the top right corner -> click settings -> scroll to the bottom and select Developer Settings -> Select the drop down for PAT and select 'Classic' as the type -> Generate new Classic Token -> provide name for token, an expiry date of your choice (I recommend the end of this course / project scope) -> copy PAT once created and you are ready to go for connecting this git repository to your editor.


