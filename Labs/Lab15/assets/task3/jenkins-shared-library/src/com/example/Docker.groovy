#!/usr/bin/env groovy
package com.example

class Docker implements Serializable {
    def script

    Docker(script) {
        this.script = script
    }

    def buildDockerImage(String imageName) {
        script.echo "building the docker image..."
        script.sh "docker build -t <dockerhub-username>/$imageName ."
        script.sh "docker tag <dockerhub-username>/$imageName <NEXUS_HOST>:8007/$imageName"
    }

    def dockerLogin() {
        script.withCredentials([script.usernamePassword(
            credentialsId: 'docker-hub-repo',
            passwordVariable: 'PASS',
            usernameVariable: 'USER'
        )]) {
            script.sh 'echo "$PASS" | docker login -u "$USER" --password-stdin'
        }

        script.withCredentials([script.usernamePassword(
            credentialsId: 'nexus-docker-repo',
            passwordVariable: 'NEXUS_PASS',
            usernameVariable: 'NEXUS_USER'
        )]) {
            script.sh 'echo "$NEXUS_PASS" | docker login -u "$NEXUS_USER" --password-stdin <NEXUS_HOST>:8007'
        }
    }

    def dockerPush(String imageName) {
        script.sh "docker push <dockerhub-username>/$imageName"
        script.sh "docker push <NEXUS_HOST>:8007/$imageName"
    }
}
