## Java Version : 
        openjdk 17.0.15 2025-04-15 LTS
        OpenJDK Runtime Environment Microsoft-11369865 (build 17.0.15+6-LTS)
        OpenJDK 64-Bit Server VM Microsoft-11369865 (build 17.0.15+6-LTS, mixed mode, sharing)


## How to run with Credentials:

    First we will run the following 2 commands on cmd  to create databases(tables):
        "mysql -u root -p < sql/auth_schema.sql"
        "mysql -u root -p < sql/erp_schema.sql"


    Then we will run the following 2 commands to create the out folder for .class files:
        "rm -rf out"
        "mkdir -p out " 


    Then, we run the following command to make source.txt(we will compile all files by storing their names here and then using this as input):
        "find src/main/java -name "*.java" | sort > sources.txt"


    Then, to compile, we do this: 
        "javac -cp "lib/*" -d out @sources.txt"

    Then copy application.properties to out folder

    Then, we run the following command to load the seed users: 
        "java -cp "out;lib/*" edu.univ.erp.seed.SeedUsers"


    Then, we start execution of main.java file by running the command:
        "java -cp "out;lib/*" edu.univ.erp.Main"

    Credentials:
    Admin Account
        Username: admin1
        Password: adminpass
    Instructor Account
        Username : inst1
        Password : instpass
    Student Accounts:
    1.  Username : stu1
        Password : stupass
    2.  Username : stu2
        Password : stupass2



