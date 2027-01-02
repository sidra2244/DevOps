# Lab 15: Reuse Pipeline Code with Jenkins Shared Libraries

**Execution environment:** Your assigned Ubuntu server  
**Submission repository:** `DevOps`  
**Submission directory:** `Labs/Lab15`  
**Screenshot directory:** `Labs/Lab15/screenshots`

Create a separate GitHub repository for reusable Jenkins Pipeline steps. Store the Maven packaging and Docker build steps under `vars/`, register the library in Jenkins, and call its steps from the `jenkins-shared-lib` branch of your Java Maven application. Then move the Docker operations into a shared Groovy class.

```text
DevOps/
└── Labs/
    └── Lab15/
        ├── README.md
        ├── Lab15_Solution.pdf
        ├── assets/
        └── screenshots/
            ├── task1_shared_library_repository.png
            ├── task1_jenkins_shared_library_config.png
            ├── task2_shared_library_branch.png
            ├── task2_shared_library_console_3_0.png
            ├── task2_shared_library_console_4_0.png
            ├── task3_docker_class_console_5_0.png
            └── task4_dynamic_library_console_5_0.png
```

## Lab Objective

- Create a Jenkins Shared Library repository with separate directories for Pipeline steps and Groovy classes.
- Define reusable steps to package the Java application with Maven and build and tag its Docker image as `3.0`.
- Configure Jenkins to retrieve the library from the `main` branch using Modern SCM.
- Load the library in a Multibranch Pipeline, then pass an image tag to reuse the build step.
- Use a shared Docker class to build, tag, and publish the `5.0` image to both registries.
- Load the shared library directly from Git using the `library` step and Modern SCM.

## Prerequisites

- Jenkins is running on your assigned Ubuntu server at `http://YOUR_UBUNTU_IP:8000`. Reuse your setup from [Lab 14](../Lab14/README.md).
- The **Pipeline: Groovy Libraries** and **Git** plugins are installed. Use your Jenkins administrator account to add the global library.
- You can create a GitHub repository and push to it from Ubuntu. Keep your Docker Hub username and the Nexus host from Lab 14 handy.
- For Task 2, reuse your `java-maven-app` fork, the Jenkins tool named `Maven`, the `docker-hub-repo` and `nexus-docker-repo` credentials, and `my-multi-branch-pipeline` from Lab 14.

## Task List

- [Task 1: Create and Register a Jenkins Shared Library](#task-1-create-and-register-a-jenkins-shared-library)
- [Task 2: Use the Shared Library in a Multibranch Pipeline](#task-2-use-the-shared-library-in-a-multibranch-pipeline)
- [Task 3: Build and Push Images with a Shared Docker Class](#task-3-build-and-push-images-with-a-shared-docker-class)
- [Task 4: Load the Shared Library Directly from Git](#task-4-load-the-shared-library-directly-from-git)
- [Final Submission Checklist](#final-submission-checklist)
- [Submission](#submission)

---

## Screenshot Rules

Read these rules before starting.

**Exam evaluation screenshots are not graded.** They are for practice only and do not count toward the lab marks.

1. Use an Ubuntu account whose terminal prompt shows your registered GitHub username before `@` and `ubuntu` as the hostname:

   ```text
   YourGitHubUsername@ubuntu:~$
   ```

   The spelling must match the `user_name` registered in the Student Marks Portal. The comparison is case-insensitive.

2. For terminal evidence, show your prompt, the requested commands, and the relevant output. For browser evidence, show the page and its address bar with your Ubuntu terminal visible beside it.
3. Follow the screenshot instruction directly below each step. Group only the commands requested for that screenshot.
4. Save readable, unedited PNGs inside `Labs/Lab15/screenshots/` with the exact filenames below.
5. Keep passwords and access tokens out of your screenshots and submission.
6. Capture your own work. The examples in `assets/` are for guidance.
7. Commit and push your completed `Labs/Lab15` directory to your `DevOps` repository before the deadline.

### Required Screenshot Filenames

Tasks 1 through 4 require these seven screenshots. Save them in `Labs/Lab15/screenshots/`:

```text
task1_shared_library_repository.png
task1_jenkins_shared_library_config.png
task2_shared_library_branch.png
task2_shared_library_console_3_0.png
task2_shared_library_console_4_0.png
task3_docker_class_console_5_0.png
task4_dynamic_library_console_5_0.png
```

## Getting Started

Copy this lab's `README.md` and `assets/` into `Labs/Lab15/` in your `DevOps` submission repository. On your assigned Ubuntu server, create the evidence directory:

```bash
mkdir -p ~/DevOps/Labs/Lab15/screenshots
```

If your `DevOps` checkout is stored elsewhere, use its actual path.

---

## Task 1: Create and Register a Jenkins Shared Library

### Create the GitHub Repository

1. On GitHub, select **New repository**. Name it `jenkins-shared-library`, set its visibility to **Public**, initialize it with a README, and create it. Confirm that its default branch is `main`.
2. On Ubuntu, clone your new repository. Replace `<github-username>` with your GitHub username before running the command. If you use SSH for GitHub, use the SSH clone URL shown by GitHub.

   ```bash
   git clone https://github.com/<github-username>/jenkins-shared-library.git
   cd jenkins-shared-library
   mkdir -p src/com/example vars
   ```

   `vars/` holds the steps that a Pipeline can call. Leave `src/com/example/` empty for now. Its Groovy classes will be added in a later task.

### Add the Shared Library Steps

1. Create [`vars/buildJar.groovy`](assets/task1/jenkins-shared-library/vars/buildJar.groovy):

   ```groovy
   #!/usr/bin/env groovy
   def call() {
       echo "building the application ..."
       sh 'mvn package'
   }
   ```

2. Create [`vars/buildImage.groovy`](assets/task1/jenkins-shared-library/vars/buildImage.groovy):

   ```groovy
   #!/usr/bin/env groovy
   def call() {
       echo "building the docker image..."
       sh 'docker build -t <dockerhub-username>/java-maven-app:3.0 .'
       sh 'docker tag <dockerhub-username>/java-maven-app:3.0 <NEXUS_HOST>:8007/java-maven-app:3.0'
   }
   ```

   Replace `<dockerhub-username>` with your Docker Hub username and `<NEXUS_HOST>` with your Nexus server's hostname or IP address. The `docker tag` line uses the `3.0` image built by the previous line and tags it as `3.0` for Nexus. You will call this step from a pipeline in Task 2.

3. Commit and push both scripts to `main` from the `jenkins-shared-library` repository:

   ```bash
   git add vars/buildJar.groovy vars/buildImage.groovy
   git commit -m "Add Jenkins shared library steps"
   git push -u origin main
   ```

   - Screenshot as `task1_shared_library_repository.png` — show your `jenkins-shared-library` GitHub repository on `main` with `buildJar.groovy` and `buildImage.groovy` visible in `vars/`.

### Register the Library in Jenkins

1. In Jenkins, open **Manage Jenkins → System → Global Trusted Pipeline Libraries**. The older screen in the example calls this section **Global Pipeline Libraries**. Select **Add**.
2. Enter the following settings:

   | Jenkins field | Value |
   | --- | --- |
   | Name | `jenkins-shared-library` |
   | Default version | `main` |
   | Load implicitly | Off |
   | Allow default version to be overridden | On |
   | Include `@Library` changes in job recent changes | On |
   | Retrieval method | **Modern SCM** |
   | Source Code Management | **Git** |
   | Project Repository | `https://github.com/<github-username>/jenkins-shared-library.git` |

   ![Jenkins Global Pipeline Libraries form with jenkins-shared-library and default version main](assets/task1/jenkins-shared-library-main.png)

   Select **Modern SCM** to reveal the Git fields below the options shown here.

3. Leave **Credentials** unset because the shared library repository is public. Click **Save**, then reopen the configuration and confirm that the settings were saved.

   Use a repository you control for the trusted library. Limit write access because Jenkins runs trusted library code outside the Groovy sandbox.

   - Screenshot as `task1_jenkins_shared_library_config.png` — show the saved library name, default version `main`, options, and Git source.

## Task 2: Use the Shared Library in a Multibranch Pipeline

### Create the Branch and Build Image `3.0`

1. Open your `java-maven-app` fork from Labs 13 and 14. In its local checkout, create `jenkins-shared-lib` from `jenkins-jobs`:

   ```bash
   git fetch origin
   git checkout -b jenkins-shared-lib origin/jenkins-jobs
   ```

2. Copy your [Lab 14 Jenkinsfile](../Lab14/assets/task2/Jenkinsfile) and [Lab 14 script.groovy](../Lab14/assets/task2/script.groovy) from `complete-pipeline` to the root of `jenkins-shared-lib`. Reuse the same registry values you used in Lab 14. Replace the first `def gv` line in `Jenkinsfile` with this header:

   ```groovy
   #!/usr/bin/env groovy
   @Library('jenkins-shared-library')
   def gv
   ```

   `@Library` attaches to the `def gv` declaration on the next line, so there is no `_` placeholder.

3. In the **build jar** stage, replace `gv.buildJar()` with `buildJar()`. In the **build image** stage, replace `gv.buildImage()` with `buildImage()`.
4. **Remove the old build functions.** In `script.groovy`, delete only the `buildJar()` and `buildImage()` definitions. Keep `runTest()`, `deployApp()`, and `return this`. Compare your edits with the [Jenkinsfile](assets/task2/v3/Jenkinsfile) and [script.groovy](assets/task2/script.groovy) examples.

### Run the Pipeline and View the Output

5. **Commit and push** `Jenkinsfile` and `script.groovy` to `jenkins-shared-lib` in your `java-maven-app` repository:

   ```bash
   git add Jenkinsfile script.groovy
   git commit -m "Use shared library for Maven and Docker builds"
   git push -u origin jenkins-shared-lib
   ```

6. In Jenkins, open **my-multi-branch-pipeline** from [Lab 14, Task 3](../Lab14/README.md#task-3-create-and-rescan-a-multibranch-pipeline) and select **Scan Multibranch Pipeline Now**. When the scan finishes, look for the `jenkins-shared-lib` child job under **Branches**.

   - Screenshot as `task2_shared_library_branch.png` — show the new child job under **my-multi-branch-pipeline**.

7. Open `jenkins-shared-lib` and select **Build Now** if the scan did not start a build. Open the run's **Pipeline Overview** and **Console Output**. Look for the shared library load, `mvn package`, and the Docker build and tag commands for `java-maven-app:3.0`.

   `gv.deployApp()` still uses the Lab 14 deployment settings, including its `2.0` tag. Check the new tag in the **build image** output.

   - Screenshot as `task2_shared_library_console_3_0.png` — show the Docker build and tag commands for `3.0` in **Console Output**.

### Pass Image `4.0` to the Shared Step

1. Wait for the `3.0` build to finish. In the `jenkins-shared-library` repository on `main`, update [`vars/buildImage.groovy`](assets/task2/jenkins-shared-library/vars/buildImage.groovy) to accept an image name and tag:

   ```groovy
   #!/usr/bin/env groovy
   def call(String imageName) {
       echo "building the docker image..."
       sh "docker build -t <dockerhub-username>/$imageName ."
       sh "docker tag <dockerhub-username>/$imageName <NEXUS_HOST>:8007/$imageName"
   }
   ```

   Replace `<dockerhub-username>` and `<NEXUS_HOST>` before you commit. The argument `imageName` supplies both the image name and its tag, such as `java-maven-app:4.0`.

2. Update [`vars/buildJar.groovy`](assets/task2/jenkins-shared-library/vars/buildJar.groovy) to print the branch Jenkins is building:

   ```groovy
   #!/usr/bin/env groovy
   def call() {
       echo "building the application for ${env.BRANCH_NAME}"
       sh 'mvn package'
   }
   ```

3. Commit and push both files from the shared library checkout:

   ```bash
   git add vars/buildJar.groovy vars/buildImage.groovy
   git commit -m "Parameterize the shared Docker image step"
   git push origin main
   ```

4. Return to the `java-maven-app` checkout on `jenkins-shared-lib`. In the **build image** stage of `Jenkinsfile`, replace `buildImage()` with:

   ```groovy
   buildImage 'java-maven-app:4.0'
   ```

   This is the only change to the `4.0` [Jenkinsfile](assets/task2/v4/Jenkinsfile).

5. Commit and push `Jenkinsfile` on `jenkins-shared-lib`:

   ```bash
   git add Jenkinsfile
   git commit -m "Build and deploy java-maven-app 4.0"
   git push origin jenkins-shared-lib
   ```

6. After both repositories are updated, open **my-multi-branch-pipeline → jenkins-shared-lib** and select **Build Now** to trigger the pipeline manually. Open **Console Output** and check that the Maven message includes `jenkins-shared-lib` and the **build image** stage builds and tags `java-maven-app:4.0`.

   - Screenshot as `task2_shared_library_console_4_0.png` — show the `4.0` image in the console for the manually triggered run.

---

## Task 3: Build and Push Images with a Shared Docker Class

### Add the Docker Class and Shared Steps

1. In your `jenkins-shared-library` repository on `main`, create [`src/com/example/Docker.groovy`](assets/task3/jenkins-shared-library/src/com/example/Docker.groovy). Create the `src/com/example/` directory first if it is missing from your checkout.

   ```groovy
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
   ```

   Replace `<dockerhub-username>` and `<NEXUS_HOST>` with the values you used earlier in this lab. The class uses your existing `docker-hub-repo` and `nexus-docker-repo` Jenkins credentials from [Lab 14](../Lab14/README.md#task-1-create-the-pipeline-and-registry-credentials). The shell expands the password variables inside each credential block.

2. Replace [`vars/buildImage.groovy`](assets/task3/jenkins-shared-library/vars/buildImage.groovy) with this code:

   ```groovy
   #!/usr/bin/env groovy
   import com.example.Docker
   def call(String imageName) {
       return new Docker(this).buildDockerImage(imageName)
   }
   ```

3. Create [`vars/dockerLogin.groovy`](assets/task3/jenkins-shared-library/vars/dockerLogin.groovy):

   ```groovy
   #!/usr/bin/env groovy
   import com.example.Docker
   def call() {
       return new Docker(this).dockerLogin()
   }
   ```

4. Create [`vars/dockerPush.groovy`](assets/task3/jenkins-shared-library/vars/dockerPush.groovy):

   ```groovy
   #!/usr/bin/env groovy
   import com.example.Docker
   def call(String imageName) {
       return new Docker(this).dockerPush(imageName)
   }
   ```

   Each file in `vars/` passes its Pipeline context to `Docker` through `new Docker(this)`. The class uses that context to call Jenkins steps such as `sh` and `withCredentials`.

5. Commit and push the class and shared steps to `main` in `jenkins-shared-library`:

   ```bash
   git add src/com/example/Docker.groovy vars/buildImage.groovy vars/dockerLogin.groovy vars/dockerPush.groovy
   git commit -m "Move Docker operations into a shared library class"
   git push origin main
   ```

### Use the Shared Steps in the Jenkinsfile

1. In the `java-maven-app` repository, open `Jenkinsfile` on the `jenkins-shared-lib` branch. In the **build image** stage, replace `buildImage 'java-maven-app:4.0'` with:

   ```groovy
   buildImage 'java-maven-app:5.0'
   ```

2. In the **deploy** stage, replace `gv.deployApp()` with these two calls, in order:

   ```groovy
   dockerLogin()
   dockerPush 'java-maven-app:5.0'
   ```

   Compare your changes with the [complete `5.0` Jenkinsfile](assets/task3/Jenkinsfile). Jenkins logs in to Docker Hub and Nexus before pushing the same `5.0` image to both registries.

3. Commit and push `Jenkinsfile` to `jenkins-shared-lib`:

   ```bash
   git add Jenkinsfile
   git commit -m "Build and push java-maven-app 5.0 with shared Docker steps"
   git push origin jenkins-shared-lib
   ```

4. In Jenkins, open **my-multi-branch-pipeline → jenkins-shared-lib** and select **Build Now**. Open the new build's **Console Output**. Check that Jenkins built and tagged `java-maven-app:5.0`, pushed it to Docker Hub and Nexus, and reported `Finished: SUCCESS`.

   - Screenshot as `task3_docker_class_console_5_0.png` — show the `5.0` Docker build and push output.

---

## Task 4: Load the Shared Library Directly from Git

1. Finish the Task 3 build and capture its console output. In Jenkins, go to **Manage Jenkins → System → Global Trusted Pipeline Libraries** (called **Global Pipeline Libraries** in the older interface). Remove the `jenkins-shared-library` entry you added in Task 1, then select **Save**.

2. In `java-maven-app`, open `Jenkinsfile` on the `jenkins-shared-lib` branch. Replace the `@Library` header with the following. Keep a single `def gv` declaration after the `library` step:

   ```groovy
   #!/usr/bin/env groovy
   library identifier: 'jenkins-shared-library@main', retriever: modernSCM(
       [$class: 'GitSCMSource',
           remote: 'https://github.com/<github-username>/jenkins-shared-library.git'
       ]
   )

   def gv
   ```

   Replace `<github-username>` with the GitHub account that owns your `jenkins-shared-library` repository. The repository is public, so Jenkins can fetch it without a Git credential. The `@main` in `identifier` tells Jenkins which branch to load. See the [complete Task 4 Jenkinsfile](assets/task4/Jenkinsfile).

3. Commit and push the updated `Jenkinsfile` to `jenkins-shared-lib`:

   ```bash
   git add Jenkinsfile
   git commit -m "Load the shared library directly from Git"
   git push origin jenkins-shared-lib
   ```

4. In Jenkins, open **my-multi-branch-pipeline → jenkins-shared-lib** and select **Build Now**. Open the new build's **Console Output**. Check that Jenkins loads `jenkins-shared-library@main` from your GitHub URL and still builds and pushes `java-maven-app:5.0`.

   - Screenshot as `task4_dynamic_library_console_5_0.png` — show the library load in `Console Output`, including `jenkins-shared-library@main` and your GitHub library URL.

## Summary

You registered a Shared Library and used its Maven and Docker steps in the `jenkins-shared-lib` child job. The first run used a fixed tag, `3.0`. The second run passed `java-maven-app:4.0` as an argument to the same build step. In Task 3, you moved the Docker commands into `com.example.Docker` and verified the `5.0` build and push in the console. In Task 4, you removed the original Jenkins library registration and loaded the public GitHub library directly from the Jenkinsfile.

## Final Submission Checklist

- [ ] My `jenkins-shared-library` repository contains the shared steps in `vars/` and the `com.example.Docker` class on `main`.
- [ ] I verified the fixed `3.0` tag on the first run and the parameterized `4.0` tag on the second run.
- [ ] I registered `jenkins-shared-library` with Modern SCM and default version `main` in Task 1, then removed that registration in Task 4.
- [ ] `my-multi-branch-pipeline` shows the `jenkins-shared-lib` child job, and I manually ran the updated pipeline.
- [ ] My `jenkins-shared-lib` Jenkinsfile uses the shared Docker steps to build and push `java-maven-app:5.0`.
- [ ] The Task 4 build loads `jenkins-shared-library@main` directly from my public GitHub repository.
- [ ] The seven screenshots for Tasks 1 through 4 are in `Labs/Lab15/screenshots/` and contain no credentials.
- [ ] I saved `Lab15_Solution.pdf` and pushed my `Labs/Lab15` directory to GitHub.

## Submission

Save the report as `Labs/Lab15/Lab15_Solution.pdf`. Include your full name, registration number, GitHub username, and the required screenshots with short captions in task order. Keep the original screenshots in `Labs/Lab15/screenshots/`.

If Git ignores PDFs in your repository, stage the report with `git add -f Labs/Lab15/Lab15_Solution.pdf`. Submit the URL of your own `DevOps/Labs/Lab15` directory.

## Official References

- [Jenkins: Extending with Shared Libraries](https://www.jenkins.io/doc/book/pipeline/shared-libraries/)
- [Jenkins: Dynamic retrieval of a Shared Library](https://www.jenkins.io/doc/book/pipeline/shared-libraries/#dynamic-retrieval)
- [Jenkins: Pipeline Groovy Libraries plugin](https://plugins.jenkins.io/pipeline-groovy-lib/)
- [Jenkins: Branches and pull requests](https://www.jenkins.io/doc/book/pipeline/multibranch/)
- [Jenkins: Credentials Binding](https://www.jenkins.io/doc/pipeline/steps/credentials-binding/)
- [Docker: Tag an image](https://docs.docker.com/reference/cli/docker/image/tag/)
