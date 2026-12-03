# Lab 8: Building, Networking, and Publishing Docker Applications

## Introduction

This lab focuses on building Docker images, creating and running containers, managing Docker networks, and deploying applications using Docker.

The lab covers six main tasks:

1. Building an Ubuntu Docker image that prints a text file.
2. Serving an HTML webpage using a Docker container.
3. Understanding the difference between `CMD` and `ENTRYPOINT`.
4. Connecting containers through a custom Docker network.
5. Running MongoDB and mongo-express on a shared Docker network.
6. Running a Node.js application directly on Ubuntu and inside a Docker container.

**Environment:** Ubuntu Linux  
**Container Platform:** Docker  
**Repository:** DevOps  
**Lab Directory:** `Labs/Lab08`

---

## Learning Objectives

- Understand Dockerfiles and commonly used Docker instructions.
- Build, run, and manage Docker images and containers.
- Publish container ports to access web applications.
- Understand the difference between `CMD` and `ENTRYPOINT`.
- Create and inspect Docker networks.
- Enable communication between containers using container names.
- Run MongoDB and mongo-express together.
- Connect a Node.js application to MongoDB.
- Build and deploy a Node.js application as a Docker image.

---

## Task 1: Build an Ubuntu Image that Prints a File

### Objective

Create a custom Ubuntu Docker image that copies a text file into the container, modifies it during the build process, downloads an external file, and displays the text file when the container starts.

### Dockerfile

```dockerfile
FROM ubuntu
LABEL maintainer="your-email@example.com"
COPY myfile /app/
RUN echo "my text" >> /app/myfile
ADD https://www.python.org/static/community_logos/python-logo.png /app/
WORKDIR /app
CMD ["cat", "myfile"]
```

### Commands

```bash
cd ~/DevOps/Labs/Lab08/task1
docker build -t my-ubuntu:1.0 .
docker images
docker run --name my-ubuntu-demo my-ubuntu:1.0
docker logs my-ubuntu-demo
```

### Expected Output

```text
Hello from myfile
my text
```

### Explanation

- `FROM` selects the Ubuntu base image.
- `LABEL` adds maintainer information.
- `COPY` copies the local text file into the image.
- `RUN` appends additional text during image building.
- `ADD` downloads the Python logo.
- `WORKDIR` sets the working directory.
- `CMD` displays the contents of the text file.

### Screenshots

![Task 1 Dockerfile](screenshots/task1_dockerfile.png)

![Task 1 Image Build](screenshots/task1_image_build.png)

![Task 1 Image Run](screenshots/task1_image_run.png)

![Task 1 Container Logs](screenshots/task1_container_logs.png)

---

## Task 2: Serve an HTML Page on Port 3000

### Objective

Build a Docker image that installs Python 3 and serves an HTML webpage using Python's built-in HTTP server.

### Dockerfile

```dockerfile
FROM ubuntu
LABEL maintainer="your-email@example.com"
RUN apt-get update && apt-get install -y python3
ENV PAGE_TITLE="DevOps"
WORKDIR /app
RUN echo "<title>$PAGE_TITLE</title><h1>I am a DevOps engineer</h1>" > index.html
EXPOSE 3000
CMD ["python3", "-m", "http.server", "3000", "--bind", "0.0.0.0"]
```

### Commands

```bash
cd ~/DevOps/Labs/Lab08/task2
docker build -t my-ubuntu:1.1 .
docker run -d --name my-ubuntu-web -p 3000:3000 my-ubuntu:1.1
docker ps
```

Open the webpage in a browser:

```text
http://SERVER-IP:3000
```

### Expected Result

The webpage displays:

**I am a DevOps engineer**

The browser tab title displays **DevOps**.

### Explanation

- `ENV` defines the webpage title.
- `RUN` creates the HTML file during image building.
- `EXPOSE` documents the container port.
- `CMD` starts the Python web server.
- `-d` runs the container in the background.
- `-p 3000:3000` maps the host port to the container port.

### Screenshots

![Task 2 Web Files](screenshots/task2_web_files.png)

![Task 2 Image Build](screenshots/task2_image_build.png)

![Task 2 Container Running](screenshots/task2_container_running.png)

![Task 2 Webpage](screenshots/task2_webpage.png)

---

## Task 3: Compare CMD and ENTRYPOINT

### Objective

Understand how Docker handles commands and additional arguments using `CMD` and `ENTRYPOINT`.

### Part A: CMD

Dockerfile:

```dockerfile
FROM ubuntu
CMD ["echo", "Hello from CMD"]
```

Build and run:

```bash
cd ~/DevOps/Labs/Lab08/task3/cmd
docker build -t my-image:cmd .
docker run my-image:cmd
docker run my-image:cmd ls -l
```

Expected output from the default command:

```text
Hello from CMD
```

When `ls -l` is provided, it replaces the default CMD.

### Part B: ENTRYPOINT

Dockerfile:

```dockerfile
FROM ubuntu
ENTRYPOINT ["echo", "Hello from ENTRYPOINT"]
```

Build and run:

```bash
cd ~/DevOps/Labs/Lab08/task3/entrypoint
docker build -t my-image:entrypoint .
docker run my-image:entrypoint
docker run my-image:entrypoint goodbye
```

Expected output:

```text
Hello from ENTRYPOINT
Hello from ENTRYPOINT goodbye
```

### Difference Between CMD and ENTRYPOINT

| CMD | ENTRYPOINT |
|---|---|
| Provides a default command. | Defines the main executable. |
| Can be replaced by arguments passed to `docker run`. | Additional arguments are appended to the configured executable. |
| Useful for default container behavior. | Useful when a container should always execute a particular command. |

### Screenshots

![CMD Dockerfile](screenshots/task3_cmd_dockerfile.png)

![CMD Image Build](screenshots/task3_cmd_build.png)

![CMD Run](screenshots/task3_cmd_run.png)

![ENTRYPOINT Dockerfile](screenshots/task3_entrypoint_dockerfile.png)

![ENTRYPOINT Image Build](screenshots/task3_entrypoint_build.png)

![ENTRYPOINT Run](screenshots/task3_entrypoint_run.png)

---

## Task 4: Connect Containers with a Docker Network

### Objective

Create a custom Docker network and test communication between containers using their container names.

### Commands

Create the network:

```bash
docker network ls
docker network create app-net
docker network ls
```

Start an NGINX container:

```bash
docker run -d --name nginx --network app-net nginx:alpine
```

Test communication using Alpine:

```bash
docker run --rm --network app-net alpine ping -c 3 nginx
```

Request the NGINX webpage:

```bash
docker run --rm --network app-net alpine wget -qO- http://nginx
```

Start an Ubuntu container:

```bash
docker run -it --network app-net --name ubuntu-app-net ubuntu /bin/bash
```

Inside the Ubuntu container, install the required tools:

```bash
apt update && apt install -y iputils-ping curl
```

Test HTTP communication:

```bash
curl http://nginx
```

Test network connectivity:

```bash
ping nginx
```

Stop ping using `Ctrl+C`.

Inspect the network from the host:

```bash
docker network inspect app-net
```

Clean up the containers and network:

```bash
docker network disconnect app-net nginx
docker network connect app-net nginx
docker rm -f nginx
docker rm -f ubuntu-app-net
docker network rm app-net
```

### Explanation

A Docker custom bridge network allows containers to communicate with each other using their container names.

In this task:

- `app-net` is the custom network.
- `nginx` is the web server container.
- Alpine and Ubuntu containers test connectivity.
- `ping` checks network connectivity.
- `wget` and `curl` request the NGINX webpage.
- `docker network inspect` displays network details.
- The final commands remove the containers and network.

### Screenshots

![Network Setup](screenshots/task4_network_setup.png)

![Alpine Ping](screenshots/task4_alpine_ping.png)

![Alpine HTTP](screenshots/task4_alpine_http.png)

![Ubuntu Packages](screenshots/task4_ubuntu_packages.png)

![Ubuntu HTTP](screenshots/task4_ubuntu_http.png)

![Ubuntu Ping](screenshots/task4_ubuntu_ping.png)

![Network Inspect](screenshots/task4_network_inspect.png)

![Network Cleanup](screenshots/task4_network_cleanup.png)

---

## Task 5: Run MongoDB and mongo-express on a Docker Network

### Objective

Run MongoDB and mongo-express as separate containers connected through the same Docker network.

### Step 1: Download Images

```bash
docker pull mongo
docker pull mongo-express
```

### Step 2: Create a Docker Network

```bash
docker images
docker network create mongo-network
docker network ls
```

### Step 3: Start MongoDB

```bash
docker run -d \
  -e MONGO_INITDB_ROOT_USERNAME=admin \
  -e MONGO_INITDB_ROOT_PASSWORD=password \
  --name mongodb \
  --network mongo-network \
  mongo
```

### Step 4: Start mongo-express

```bash
docker run -d \
  -p 8081:8081 \
  -e ME_CONFIG_MONGODB_ADMINUSERNAME=admin \
  -e ME_CONFIG_MONGODB_ADMINPASSWORD=password \
  -e ME_CONFIG_MONGODB_SERVER=mongodb \
  --network mongo-network \
  --name mongo-express \
  mongo-express
```

Check running containers:

```bash
docker ps
```

### Step 5: Access mongo-express

Open the following URL in a browser:

```text
http://SERVER-IP:8081
```

Web interface login:

| Field | Value |
|---|---|
| Username | admin |
| Password | pass |

MongoDB database credentials:

| Field | Value |
|---|---|
| Username | admin |
| Password | password |

### Explanation

- MongoDB stores database information.
- mongo-express provides a browser-based administration interface.
- Both containers are connected through `mongo-network`.
- The database container is accessible by its name `mongodb`.
- Port `8081` is published to access mongo-express from the host browser.

### Screenshots

![MongoDB Image Pull](screenshots/task5_mongo_pull.png)

![Mongo Express Image Pull](screenshots/task5_mongo_express_pull.png)

![Images and Network](screenshots/task5_images_network.png)

![Containers Running](screenshots/task5_containers_run.png)

![Mongo Express Webpage](screenshots/task5_mongo_express_webpage.png)

---

## Task 6: Run the Node.js App on the Host and in Docker

### Objective

Run a Node.js application directly on the Ubuntu host, connect it to MongoDB, and then build and run the application inside a Docker container.

### Step 1: Install Node.js and npm

```bash
sudo apt update -y
sudo apt install -y nodejs npm
```

### Step 2: Recreate MongoDB with a Published Port

Stop and remove the existing MongoDB container:

```bash
docker stop mongodb
docker rm mongodb
```

Start MongoDB with port mapping:

```bash
docker run -d \
  -p 27017:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=admin \
  -e MONGO_INITDB_ROOT_PASSWORD=password \
  --name mongodb \
  --network mongo-network \
  mongo
```

Restart mongo-express:

```bash
docker restart mongo-express
```

Stop the previous web container to free port 3000:

```bash
docker stop my-ubuntu-web
```

### Step 3: Clone the Node.js Application

```bash
cd ~
git clone https://github.com/WaqasSaleem97/nodejs-app.git
cd nodejs-app/app
```

### Step 4: Configure MongoDB Connection for the Host

Open `server.js` and update the MongoDB connection string:

```javascript
let mongoUrlLocal = "mongodb://admin:password@localhost:27017";
```

Install dependencies:

```bash
npm install
```

### Step 5: Run the Application on Ubuntu

```bash
node server.js
```

Expected message:

```text
app listening on port 3000!
```

Open the application:

```text
http://SERVER-IP:3000
```

### Step 6: Configure MongoDB Connection for Docker

Stop the host application using `Ctrl+C`.

Edit `server.js` again and change the connection string:

```javascript
let mongoUrlLocal = "mongodb://admin:password@mongodb:27017";
```

The hostname `mongodb` refers to the MongoDB container on the shared Docker network.

### Step 7: Build the Docker Image

Move to the repository root:

```bash
cd ~/nodejs-app
docker build -t my-app:1.0 .
```

### Step 8: Run the Application Container

```bash
docker run -d \
  -p 3000:3000 \
  --network mongo-network \
  --name my-app \
  my-app:1.0
```

Check running containers:

```bash
docker ps
```

Open the application again:

```text
http://SERVER-IP:3000
```

The User Profile application should now be accessible through the Docker container.

### Explanation

- MongoDB is published on host port `27017`.
- The Node.js application first connects through `localhost`.
- The application is then configured to connect through the Docker hostname `mongodb`.
- `npm install` installs the application dependencies.
- `docker build` creates the `my-app:1.0` image.
- `docker run` starts the application on port `3000` and connects it to `mongo-network`.

### Screenshots

![Server JS Host Configuration](screenshots/task6_server_js.png)

![Node App Running](screenshots/task6_app_running.png)

![Node App Webpage](screenshots/task6_webpage.png)

![Server JS Docker Configuration](screenshots/task6_container_server_js.png)

![Docker Image Build](screenshots/task6_image_build.png)

![Docker Container Webpage](screenshots/task6_container_webpage.png)

---

## Bonus Task: AWS Elastic Container Registry (ECR)

**Status: Skipped**

The AWS ECR bonus task was not completed because it requires an AWS account and paid or configured AWS resources.

---

## Final Summary

In this lab, Docker images were built using Ubuntu, containers were created and executed, and web applications were made accessible through published ports.

The `CMD` and `ENTRYPOINT` instructions were compared to understand how Docker handles commands and arguments. A custom Docker network was created to test communication between containers. MongoDB and mongo-express were deployed together, and a Node.js application was connected to MongoDB first from the Ubuntu host and then from a Docker container.

The lab provided practical experience with Docker image creation, container management, port mapping, networking, database connectivity, and application deployment.

---

## Repository Structure

```text
DevOps/
└── Labs/
    └── Lab08/
        ├── README.md
        ├── task1/
        │   ├── Dockerfile
        │   └── myfile
        ├── task2/
        │   └── Dockerfile
        ├── task3/
        │   ├── cmd/
        │   │   └── Dockerfile
        │   └── entrypoint/
        │       └── Dockerfile
        └── screenshots/
            ├── task1_*.png
            ├── task2_*.png
            ├── task3_*.png
            ├── task4_*.png
            ├── task5_*.png
            └── task6_*.png
```

## Submission

All lab files and screenshots are stored in the `Labs/Lab08` directory of the DevOps GitHub repository.

**AWS ECR bonus:** Skipped.
