pipeline {
    agent any

    tools {
        jdk 'JDK21'
        maven 'Maven-3.9.14'
    }

    options {
        skipDefaultCheckout(true)
        disableConcurrentBuilds()
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {

        stage('Checkout GitHub') {
            steps {
                echo 'Recuperation du projet GitHub'
                deleteDir()
                checkout scm
            }
        }

        stage('Verification des outils') {
            steps {
                bat 'java -version'
                bat 'mvn -version'
                bat 'git --version'
            }
        }

        stage('Verification WebTours') {
            steps {
                echo 'Verification du serveur WebTours'

                bat '''
                    curl.exe --fail --silent --show-error --max-time 15 http://127.0.0.1:1080/WebTours/index.htm -o NUL
                '''
            }
        }

        stage('Compilation Maven') {
            steps {
                echo 'Compilation du projet'
                bat 'mvn -B clean test-compile'
            }
        }

        stage('Tests Selenium') {
            steps {
                echo 'Execution des tests automatiques'
                bat 'mvn -B test -DfailIfNoTests=true'
            }

            post {
                always {
                    junit 'target/surefire-reports/TEST-*.xml'
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts(
                artifacts: 'target/surefire-reports/**,evidence/**',
                allowEmptyArchive: true
            )
        }

        success {
            echo 'Tous les tests ont reussi !'
        }

        failure {
            echo 'Echec du pipeline. Consultez la console.'
        }
    }
}