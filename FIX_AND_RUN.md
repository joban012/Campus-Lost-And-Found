Campus Lost and Found — corrected compile/start setup

IMPORTANT: The Java source was compile-checked successfully after correcting InputHelper and Main.java. Database-backed functions still need to be tested on your own MySQL installation with your local credentials and data.

1) Open this folder in VS Code.
2) Edit config/db.properties and set db.password to your actual local MySQL password. Do not commit or share this password file publicly.
3) In the VS Code PowerShell terminal, run:

   javac -cp "lib/*" -d out (Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName })

4) If compilation succeeds, run:

   java -cp "out;lib/*" Main

5) Register a student from the menu, then try logging in with the User ID/email and password you registered.

The project creates the campus_lost_found database if it does not exist. It does not drop the database or delete existing records.

Compile validation: all Java files in src compiled successfully with javac and the project's lib classpath.
