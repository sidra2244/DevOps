# Lab 11: Publish and Run Docker Images with Docker Hub

**Student:** Sidra Tul Muntaha\
**Registration Number:** `2023-BCS-084`\
**GitHub Username:** `sidra2244`\
**Repository:** `DevOps`\
**Submission Directory:** `Labs/Lab11`

## Lab Objective

Build a Node.js Docker image from the `staging` branch, publish it to
Docker Hub, run the published image with Docker Compose alongside
MongoDB and Mongo Express, and push the same image to a Nexus Docker
hosted registry.

## Directory Structure

``` text
Labs/
└── Lab11/
    ├── README.md
    ├── Lab11_Solution.pdf
    ├── assets/
    └── screenshots/
        ├── task1_image_build.png
        ├── task1_push_denied.png
        ├── task1_docker_login.png
        ├── task1_image_push.png
        ├── task1_dockerhub_tag.png
        ├── task1_local_image_removed.png
        ├── task2_registry_compose.png
        ├── task2_compose_pull.png
        ├── task2_compose_ps.png
        ├── task2_mongo_express_webpage.png
        ├── task2_profile_webpage.png
        ├── task3_nexus_login.png
        ├── task3_nexus_push.png
        ├── task3_nexus_tag.png
        └── task4_registry_logout.png
```

## Prerequisites

-   Ubuntu server with Git, Docker, and Docker Compose installed.
-   Docker Hub account with a verified email address.
-   Docker Hub personal access token with **Read & Write** repository
    permissions.
-   Nexus instance from Lab 06, with the Docker hosted connector
    available on port `8007`.
-   Ports `3000`, `8080`, and `27017` available on the Ubuntu server.

## Configuration

The Docker Hub image used in this lab is:

``` text
sidra2244/my-app:1.0
```

Replace `NEXUS_HOST` in the commands below with the IP address of the
assigned Ubuntu server. Do not put passwords, access tokens, or other
secrets in this README or in screenshots.

## Task 1: Build and Push to Docker Hub

Clone the `staging` branch and move into the project directory:

``` bash
git clone --branch staging --single-branch https://github.com/WaqasSaleem97/nodejs-app.git ~/nodejs-app-staging
cd ~/nodejs-app-staging
```

Build the image using the Docker Hub namespace:

``` bash
docker build -t sidra2244/my-app:1.0 .
```

Create a **public** Docker Hub repository named `my-app` under the
`sidra2244` namespace.

First, attempt to push while signed out to verify that Docker requires
authentication:

``` bash
docker push sidra2244/my-app:1.0
```

Sign in using a Docker Hub personal access token when prompted:

``` bash
docker login -u sidra2244
```

Push the image:

``` bash
docker push sidra2244/my-app:1.0
```

Verify that tag `1.0` appears in the Docker Hub repository. After
verification, remove the local image tag:

``` bash
docker rmi sidra2244/my-app:1.0
```

## Task 2: Run the Docker Hub Image with Docker Compose

In `~/nodejs-app-staging/compose.yaml`, update the `my-app` service to
use the published image. Remove `build: .` from this service and set:

``` yaml
services:
  my-app:
    image: docker.io/sidra2244/my-app:1.0
```

Keep the remaining application settings, MongoDB service, Mongo Express
service, and volume configuration unchanged.

Start the stack and check its status:

``` bash
docker compose up -d
docker compose ps
```

Verify the services in a browser:

-   Mongo Express: `http://NEXUS_HOST:8080` (use the Ubuntu server IP in
    place of `NEXUS_HOST`).
-   Node.js User Profile page: `http://NEXUS_HOST:3000` (use the Ubuntu
    server IP in place of `NEXUS_HOST`).

The lab guide specifies Mongo Express credentials as username `admin`
and password `pass`.

## Task 3: Push the Image to Nexus

Ensure the Nexus container is running. If it was removed, it can be
recreated with:

``` bash
docker run -d \
  --name nexus \
  --restart unless-stopped \
  -p 8006:8081 \
  -p 8007:8007 \
  -v nexus-data:/nexus-data \
  sonatype/nexus3:latest
```

The Nexus web interface uses port `8006`; Docker registry operations use
port `8007`. Ensure the `docker-hosted` repository is online, its HTTP
connector is `8007`, and **Docker Bearer Token Realm** is active.

Configure Docker to allow the lab's HTTP registry. Create or edit
`/etc/docker/daemon.json` and add the Nexus endpoint to the existing
`insecure-registries` list:

``` json
{
  "insecure-registries": [
    "NEXUS_HOST:8007"
  ]
}
```

If the file already contains other settings, preserve them. Reload
Docker:

``` bash
sudo systemctl reload docker
```

Log in to Nexus:

``` bash
docker login NEXUS_HOST:8007
```

Tag the image pulled by Compose and push it to Nexus:

``` bash
docker tag sidra2244/my-app:1.0 \
  NEXUS_HOST:8007/my-app:1.0

docker push NEXUS_HOST:8007/my-app:1.0
```

Open `http://NEXUS_HOST:8006`, go to **Browse → docker-hosted**, and
verify that `my-app` has tag `1.0`.

## Task 4: Log Out of Both Registries

Check Docker CLI configuration privately before logging out. The file
may contain encoded credentials, so do not include its contents in
screenshots or submit them:

``` bash
cat ~/.docker/config.json
```

Log out of Docker Hub and Nexus:

``` bash
docker logout
docker logout NEXUS_HOST:8007
```

Check the configuration again and confirm that the Docker Hub and Nexus
registry entries have been removed:

``` bash
cat ~/.docker/config.json
```

## Screenshot Evidence

All screenshots are stored in `screenshots/` and are included in
`Lab11_Solution.pdf` in task order.

  Task     Screenshot
  -------- -----------------------------------
  Task 1   `task1_image_build.png`
  Task 1   `task1_push_denied.png`
  Task 1   `task1_docker_login.png`
  Task 1   `task1_image_push.png`
  Task 1   `task1_dockerhub_tag.png`
  Task 1   `task1_local_image_removed.png`
  Task 2   `task2_registry_compose.png`
  Task 2   `task2_compose_pull.png`
  Task 2   `task2_compose_ps.png`
  Task 2   `task2_mongo_express_webpage.png`
  Task 2   `task2_profile_webpage.png`
  Task 3   `task3_nexus_login.png`
  Task 3   `task3_nexus_push.png`
  Task 3   `task3_nexus_tag.png`
  Task 4   `task4_registry_logout.png`

## Final Checklist

-   [ ] Built `sidra2244/my-app:1.0` from the `staging` branch.
-   [ ] Created the Docker Hub repository and verified tag `1.0`.
-   [ ] Captured the denied push, successful login, and successful push
    evidence.
-   [ ] Removed the local image tag after publishing it to Docker Hub.
-   [ ] Updated Compose to use `docker.io/sidra2244/my-app:1.0` without
    `build: .` for `my-app`.
-   [ ] Started the Compose stack and verified all three services.
-   [ ] Opened Mongo Express on port `8080` and the profile application
    on port `3000`.
-   [ ] Pushed the image to Nexus and verified tag `1.0` in
    `docker-hosted`.
-   [ ] Logged out of Docker Hub and Nexus and verified the registry
    entries were removed.
-   [ ] Saved all 15 screenshots in `screenshots/`.
-   [ ] Included the evidence in `Lab11_Solution.pdf`.

## Official References

-   [Docker Hub: Create a
    repository](https://docs.docker.com/docker-hub/repos/create/)
-   [Docker Hub: Personal access
    tokens](https://docs.docker.com/security/access-tokens/personal-access-tokens/)
-   [Docker CLI:
    Login](https://docs.docker.com/reference/cli/docker/login/)
-   [Docker CLI:
    Logout](https://docs.docker.com/reference/cli/docker/logout/)
-   [Docker CLI: Image
    tag](https://docs.docker.com/reference/cli/docker/image/tag/)
-   [Docker Compose: Start
    services](https://docs.docker.com/reference/cli/docker/compose/up/)
-   [Docker daemon: Insecure
    registries](https://docs.docker.com/reference/cli/dockerd/#insecure-registries)
-   [Sonatype Nexus: Docker
    authentication](https://help.sonatype.com/en/docker-authentication.html)
