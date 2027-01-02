def runTest() {
    echo "testing the application..."
    sh 'mvn test'
}

def deployApp() {
    echo 'deploying the application...'
    withCredentials([usernamePassword(credentialsId: 'docker-hub-repo', passwordVariable: 'PASS', usernameVariable: 'USER')]) {
        sh 'echo "$PASS" | docker login -u "$USER" --password-stdin'
        sh 'docker push <dockerhub-username>/java-maven-app:2.0'
    }

    withCredentials([usernamePassword(credentialsId: 'nexus-docker-repo', passwordVariable: 'PASS', usernameVariable: 'USER')]) {
        sh 'echo "$PASS" | docker login -u "$USER" --password-stdin <NEXUS_HOST>:8007'
        sh 'docker push <NEXUS_HOST>:8007/java-maven-app:2.0'
    }
}

return this
