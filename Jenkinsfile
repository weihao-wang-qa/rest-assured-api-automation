pipeline {
    // In this learning setup, the only available executor is the Jenkins Controller.
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '10'))
    }

    // These parameters are exposed to the build as environment variables.
    // Passwords remain in Jenkins Credentials and are bound only during the test step.
    parameters {
        string(
            name: 'BASE_URL',
            defaultValue: 'https://conduit-api.bondaracademy.com/api',
            description: 'API base URL for this test run.'
        )
        string(
            name: 'ADMIN_EMAIL',
            defaultValue: 'koori@test.com',
            description: 'Administrator test account email (used by future admin tests).'
        )
        string(
            name: 'USER1_EMAIL',
            defaultValue: 'koori1@text.com',
            description: 'Email for the user1 API test account.'
        )
        string(
            name: 'USER2_EMAIL',
            defaultValue: 'koori2@test.com',
            description: 'Email for the user2 API test account.'
        )
    }

    stages {
        stage('Checkout') {
            steps {
                // Uses the repository URL and GitHub credential configured on the Jenkins job.
                checkout scm
            }
        }

        stage('Verify Controller runtime') {
            steps {
                sh '''
                    set -eu
                    java -version
                    git --version
                    chmod +x mvnw

                    # This project requires Java 21 (see pom.xml). Avoid a regex here:
                    # Groovy parses backslash escapes even inside a multiline Jenkins string.
                    JAVA_VERSION_OUTPUT="$(java -version 2>&1)"
                    case "$JAVA_VERSION_OUTPUT" in
                        *'version "21.'*) ;;
                        *)
                        echo 'ERROR: Java 21 is required by this project.' >&2
                        exit 1
                        ;;
                    esac
                '''
            }
        }

        stage('Validate test configuration') {
            steps {
                sh '''
                    set -eu
                    # .env is git-ignored. These values come from Jenkins build parameters.
                    [ -n "${BASE_URL:-}" ] || { echo 'ERROR: Missing Jenkins environment variable: BASE_URL' >&2; exit 1; }
                    [ -n "${USER1_EMAIL:-}" ] || { echo 'ERROR: Missing Jenkins environment variable: USER1_EMAIL' >&2; exit 1; }
                    [ -n "${USER2_EMAIL:-}" ] || { echo 'ERROR: Missing Jenkins environment variable: USER2_EMAIL' >&2; exit 1; }
                '''
            }
        }

        stage('Run API tests') {
            steps {
                withCredentials([
                    string(credentialsId: 'ADMIN_PASSWORD', variable: 'ADMIN_PASSWORD'),
                    string(credentialsId: 'USER1_PASSWORD', variable: 'USER1_PASSWORD'),
                    string(credentialsId: 'USER2_PASSWORD', variable: 'USER2_PASSWORD')
                ]) {
                    sh '''
                        set -eu
                        ./mvnw --batch-mode --no-transfer-progress clean test
                    '''
                }
            }
        }
    }

    post {
        always {
            junit allowEmptyResults: true,
                  testResults: '**/TEST-*.xml'

            // Publishes the Allure report in Jenkins whenever test results were created.
            script {
                if (fileExists('allure-results')) {
                    allure includeProperties: false,
                           results: [[path: 'allure-results']]
                }
            }

            archiveArtifacts artifacts: '''
                allure-results/**/*,
                target/surefire-reports/**/*,
                test-output/**/*
            ''', allowEmptyArchive: true
        }
    }
}
