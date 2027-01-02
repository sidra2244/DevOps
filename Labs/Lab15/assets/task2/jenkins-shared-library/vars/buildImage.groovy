#!/usr/bin/env groovy
def call(String imageName) {
    echo "building the docker image..."
    sh "docker build -t <dockerhub-username>/$imageName ."
    sh "docker tag <dockerhub-username>/$imageName <NEXUS_HOST>:8007/$imageName"
}
