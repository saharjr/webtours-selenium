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

        // Etape 1 : Recuperation du projet GitHub
        stage('Checkout GitHub') {
            steps {
                echo 'Recuperation du projet GitHub'
                deleteDir()
                checkout scm
            }
        }

        // Etape 2 : Verification des outils
        stage('Verification des outils') {
            steps {
                echo 'Verification de Java'
                bat 'java -version'

                echo 'Verification de Maven'
                bat 'mvn -version'

                echo 'Verification de Git'
                bat 'git --version'
            }
        }

        // Etape 3 : Verification du serveur WebTours
        stage('Verification WebTours') {
            steps {
                echo 'Verification du serveur WebTours'

                bat '''
                    curl.exe --fail --silent --show-error --max-time 15 http://127.0.0.1:1080/WebTours/index.htm -o NUL
                '''
            }
        }

        // Etape 4 : Compilation du projet
        stage('Compilation Maven') {
            steps {
                echo 'Compilation du projet Maven'

                bat 'mvn -B clean test-compile'
            }
        }

        // Etape 5 : Execution des tests Selenium
        stage('Tests Selenium') {
            steps {
                echo 'Execution des tests automatiques Selenium'

                withCredentials([
                    usernamePassword(
                        credentialsId: 'webtours-credentials',
                        usernameVariable: 'WEBTOURS_USERNAME',
                        passwordVariable: 'WEBTOURS_PASSWORD'
                    )
                ]) {

                    echo 'Verification des variables WebTours'

                    bat '''
                        @echo off

                        if not defined WEBTOURS_USERNAME (
                            echo ERREUR : WEBTOURS_USERNAME manquant
                            exit /b 1
                        )

                        if not defined WEBTOURS_PASSWORD (
                            echo ERREUR : WEBTOURS_PASSWORD manquant
                            exit /b 1
                        )

                        echo Variables WebTours disponibles
                    '''

                    echo 'Lancement des tests JUnit et Selenium'

                    bat 'mvn -B test -DfailIfNoTests=true -Dmaven.test.failure.ignore=true'
                }
            }

            post {
                always {
                    echo 'Publication des rapports JUnit'

                    junit 'target/surefire-reports/TEST-*.xml'
                }
            }
        }
    }

    post {

        always {
            echo 'Archivage des rapports et des preuves'

            archiveArtifacts(
                artifacts: 'target/surefire-reports/**,evidence/**',
                allowEmptyArchive: true
            )
        }

        success {
            echo '==================================='
            echo 'PIPELINE SUCCESS'
            echo 'Tous les tests ont reussi'
            echo '==================================='
        }

        failure {
            echo '==================================='
            echo 'PIPELINE FAILURE'
            echo 'Consultez les rapports de tests'
            echo '==================================='
        }

        unstable {
            echo 'Des tests sont en echec'
        }
    }
}