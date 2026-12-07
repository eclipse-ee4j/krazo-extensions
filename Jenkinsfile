pipeline {
  agent any

  tools {
    maven "apache-maven-latest"
    jdk "temurin-jdk21-latest"
  }

  stages {
    stage("Install") {
      steps {
        withMaven() {
          sh "mvn -U -Psnapshots,staging clean install"
        }
      }
    }

    stage("Tests") {
      steps {
        withMaven() {
          sh "mvn -Psnapshots,staging test"
        }
      }
    }

    stage("Integration-Test") {
        steps {
            withMaven() {
              sh "wget https://repo1.maven.org/maven2/org/glassfish/main/distributions/glassfish/9.0.0-M4/glassfish-9.0.0-M4.zip"
              sh "unzip glassfish-9.0.0-M4.zip"
              sh "glassfish9/bin/asadmin start-domain"

              sh "mvn -Psnapshots,staging,testsuite-glassfish verify"

              sh "glassfish9/bin/asadmin stop-domain"
            }
        }
    }
 }
}
