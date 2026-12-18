# Lab 12 --- Jenkins CI/CD

**Student:** Sidra Tul Muntaha\
**GitHub username:** `sidra2244`\
**Repository:** `https://github.com/sidra2244/DevOps`\
**Lab directory:** `Labs/Lab12`

## Objective

Configure Jenkins jobs and a Freestyle CI workflow for a Java Maven
application, including repository checkout, Maven build, Docker image
creation, Docker Hub publishing, and Nexus registry publishing.

## Environment

-   Jenkins: `http://192.168.95.129:8080`
-   Nexus UI: `http://192.168.95.129:8006`
-   Nexus Docker registry: `192.168.95.129:8007`
-   Jenkins job: `Pull-Repo`
-   Source repository:
    `https://github.com/WaqasSaleem47/java-maven-app.git`
-   Source branch: `jenkins-jobs`

> IP addresses are specific to the lab VM and may change if its network
> changes.

## Work and verification summary

-   Jenkins setup and Maven/NodeJS tool configuration evidence is
    included.
-   Downstream job trigger and Maven/NodeJS/NPM console evidence is
    included.
-   The `Pull-Repo` Freestyle job checks out the `jenkins-jobs` branch.
-   Maven tests and packaging completed successfully.
-   Docker image `sidra2244/java-maven-app:1.0` was built and pushed to
    Docker Hub.
-   Jenkins authenticated to the Nexus Docker registry at
    `192.168.95.129:8007` and pushed `java-maven-app:1.0`.
-   The supplied Nexus console screenshot shows `Login Succeeded`, all
    image layers pushed, and `Finished: SUCCESS`.

## Screenshots

All supplied screenshots are stored in `screenshots/` and embedded in
`Lab12_Solution.pdf`.

### Task 1

-   `task1_jenkins_dashboard.PNG`
-   `task1_jenkins_running.PNG`
-   `task1_jenkins_volume.PNG`

### Task 2

-   `task2_jenkins_maven.PNG`
-   `task2_jenkins_nodejs_plugin.PNG`
-   `task2_jenkins_nodejs_tool.PNG`
-   `task2_nodejs_versions.PNG`

### Task 3

-   `task3_downstream_trigger.PNG`
-   `task3_maven_console.PNG`
-   `task3_nodejs_console.PNG`
-   `task3_npm_console.PNG`

### Task 4

-   `task4_pull_repo_build_files.PNG`
-   `task4_pull_repo_console.PNG`
-   `task4_pull_repo_git_config.PNG`
-   `task4_pull_repo_workspace.PNG`

### Task 5

-   `task5_freestyle_script_console.PNG`
-   `task5_maven_jar.PNG`
-   `task5_maven_package_console.PNG`
-   `task5_maven_test_console.PNG`

### Task 6

-   `task6_docker_build_console.PNG`
-   `task6_dockerhub_tag.PNG`
-   `task6_java_maven_image.PNG`
-   `task6_redis_image.PNG`

### Task 7

-   `task7_nexus_push_console.PNG` --- successful push confirmation.
-   `task7_nexus_image_tag.PNG` --- included as supplied; please
    verify/recapture if the repository path shown is not
    `v2/java-maven-app/tags/1.0`.

## Final submission structure

``` text
Labs/
└── Lab12/
    ├── README.md
    ├── Lab12_Solution.pdf
    └── screenshots/
        ├── task1_*.PNG
        ├── task2_*.PNG
        ├── task3_*.PNG
        ├── task4_*.PNG
        ├── task5_*.PNG
        ├── task6_*.PNG
        └── task7_*.PNG
```

## Final checks

-   [ ] Confirm student registration number on the submitted report if
    required.
-   [ ] Verify the Nexus UI screenshot shows
    `docker-hosted/v2/java-maven-app/tags/1.0`.
-   [ ] Review all screenshot captions and ensure they match the lab
    handout.
-   [ ] Commit and push the completed `Labs/Lab12` folder to GitHub.
