
pipeline {
    agent any

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Maven Build and Test') {
            steps {
                bat 'mvn -B clean verify'
            }
        }
    }

    post {
        success {
            echo 'Student Manager CI Pipeline Successful!'
        }
        failure {
            echo 'Student Manager CI Pipeline Failed! failers'
        }
    }
}
