Unit tests (JUnit 4). Copy the contents of this folder to:

  app/src/test/java/com/example/college_life/

and add to app/build.gradle(.kts):

  testImplementation("junit:junit:4.13.2")

Run: ./gradlew test   (or right-click the test folder in Android Studio > Run Tests)
