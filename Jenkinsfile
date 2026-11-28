pipeline {
    // This node supplies Git and a Docker engine; tests run inside the Docker container.
    agent {
        label 'qa-agent'
    }

    options {
        skipDefaultCheckout(true)
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '10'))
    }

    triggers { cron('*/30 * * * *') }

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
                // Maven clean removes target only. Clear the whole job workspace so
                // root-level allure-results and test-output cannot leak into this build.
                deleteDir()
                // Uses the repository URL and GitHub credential configured on the Jenkins job.
                checkout scm
            }
        }

        stage('Verify qa-agent runtime') {
            steps {
                sh '''
                    set -eu
                    echo '===== Execution Environment ====='
                    echo "Hostname: $(hostname)"
                    echo "User: $(whoami)"
                    echo "Working Directory: $(pwd)"
                    if hostname -I >/dev/null 2>&1; then
                        echo "IP Addresses: $(hostname -I)"
                    else
                        echo 'IP Addresses: unavailable on this operating system'
                    fi
                    echo '===== Git Version ====='
                    git --version
                    echo '===== Docker Version ====='
                    docker --version
                '''
            }
        }

        stage('Verify Docker permission') {
            steps {
                sh '''
                    set -eu
                    echo '===== USER ====='
                    id
                    echo '===== DOCKER SOCKET ====='
                    ls -l /var/run/docker.sock
                    echo '===== DOCKER ACCESS ====='
                    docker ps
                '''
            }
        }

        stage('Build test runner image') {
            steps {
                sh '''
                    set -eu
                    docker build --tag hello-cicd-test-runner:local .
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

        stage('Diagnose API login') {
            steps {
                withCredentials([
                    string(credentialsId: 'USER1_PASSWORD', variable: 'USER1_PASSWORD')
                ]) {
                    sh '''
                        set +x
                        docker run --rm --user "$(id -u):$(id -g)" -e HOME=/tmp -e BASE_URL -e USER1_EMAIL -e USER1_PASSWORD hello-cicd-test-runner:local sh -c '
                            set -eu
                            curl -sS -o /dev/null -w "HTTP=%{http_code} DNS=%{time_namelookup} TCP=%{time_connect} TLS=%{time_appconnect} TOTAL=%{time_total}" --connect-timeout 10 --max-time 30 -H "Content-Type: application/json" -X POST --data-binary @- "$BASE_URL/users/login" <<JSON
{"user":{"email":"$USER1_EMAIL","password":"$USER1_PASSWORD"}}
JSON
                            echo
                        '
                    '''
                }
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
                        # Use the qa-agent UID so generated reports remain removable by Jenkins.
                        docker run --rm --user "$(id -u):$(id -g)" -e HOME=/tmp -e BASE_URL -e ADMIN_EMAIL -e ADMIN_PASSWORD -e USER1_EMAIL -e USER1_PASSWORD -e USER2_EMAIL -e USER2_PASSWORD -v "$WORKSPACE:/workspace" -w /workspace hello-cicd-test-runner:local sh -c 'set -eu; java -version; git --version; chmod +x mvnw; ./mvnw --batch-mode --no-transfer-progress clean test'
                    '''
                }
            }
        }
    }

    post {
        always {
            // TestNG writes one JUnit report per test class here. Do not also
            // publish Surefire's aggregate TEST-TestSuite.xml, or cases duplicate.
            junit allowEmptyResults: true,
                  testResults: 'target/surefire-reports/junitreports/TEST-*.xml'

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
