# Web Search Engine

## Build and run

Install a JDK 25 and point `JAVA_HOME` to it. The Gradle Wrapper downloads the
required Gradle version, so a separate Gradle installation is not needed.

```sh
./gradlew clean build
```

On Windows, use `gradlew.bat clean build`. The build tests the application in
Tomcat and produces `build/libs/WebSrcEngine.war`.

To run the application, deploy that WAR to Apache Tomcat 11 running on Java 25.
For a standard local Tomcat installation, copy it into `$CATALINA_BASE/webapps/`,
start Tomcat, and open <http://localhost:8080/WebSrcEngine/>. The search index
is initialized from the crawler data bundled in the WAR; no separate data file
or crawl is needed.

## Features

This application is built using JAVA, JS, BootStrap and Jquery. 
The Application consists of below functionalities: 
 1. Web Crawler - which is gathering the string tokens from a URL recursively. Currently, we have limited the scope of URL crawling to be 10,000. But can easily be changed. 
 2. Inverted Index - We have used the inverted Index to store the Data Dictionary from Web Crawler Output. This is implemented using Trie(for Data Dictionary) and HashMap(Occurrences of Strings in a URL). 
 3. Ranking of Webpages: QuickSelect Algorithm is used to rank the top 5 web pages for the searched String.
 4. Autocompletion of words using Trie.
 5. Correct Word recommendation using EDIT Distance Algorithm. Currently, we are recommending the words from Data Dictionary which are 1 edit distance away from the User's Searched word.
