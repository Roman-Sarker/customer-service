pipeline {
    agent any

    environment {
        // --- CONFIGURE THESE ---
        DOCKER_IMAGE = 'customer-service'
        DOCKER_TAG   = "${env.BUILD_NUMBER}"
    }

    // ── NO 'tools' block needed ──────────────────────────────────────────────
    // We use ./mvnw (Maven Wrapper) which is bundled with the project.
    // Jenkins container already has JDK 17 built-in (used to run Jenkins itself).

    stages {

        // ── 1. CHECKOUT ──────────────────────────────────────────────────────
        stage('Checkout') {
            steps {
                echo '=== Checking out source code ==='
                checkout scm
            }
        }

        // ── 2. SETUP DOCKER CLI (auto-install if missing) ────────────────────
        stage('Setup Docker CLI') {
            steps {
                echo '=== Ensuring Docker CLI is available ==='
                sh '''
                    if ! command -v docker > /dev/null 2>&1; then
                        echo "Docker CLI not found. Installing..."
                        apt-get update -qq
                        install -m 0755 -d /etc/apt/keyrings
                        curl -fsSL https://download.docker.com/linux/debian/gpg | gpg --dearmor -o /etc/apt/keyrings/docker.gpg
                        chmod a+r /etc/apt/keyrings/docker.gpg
                        echo "deb [arch=amd64 signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/debian bookworm stable" > /etc/apt/sources.list.d/docker.list
                        apt-get update -qq
                        apt-get install -y -qq docker-ce-cli
                        echo "Docker CLI installed successfully."
                    else
                        echo "Docker CLI already available: $(docker --version)"
                    fi
                '''
            }
        }

        // ── 3. VERIFY ENVIRONMENT ────────────────────────────────────────────
        stage('Verify Environment') {
            steps {
                echo '=== Checking Java & Maven versions ==='
                sh 'java -version'
                sh 'chmod +x ./mvnw'
                sh './mvnw --version'
            }
        }

        // ── 3. BUILD & TEST ──────────────────────────────────────────────────
        stage('Build & Test') {
            steps {
                echo '=== Running Maven build ==='
                sh './mvnw clean package -B'
            }
            post {
                always {
                    // Publish JUnit test results
                    junit testResults: '**/target/surefire-reports/*.xml',
                          allowEmptyResults: true
                }
            }
        }

        // ── 4. BUILD DOCKER IMAGE ────────────────────────────────────────────
        stage('Build Docker Image') {
            steps {
                echo "=== Building Docker image: ${DOCKER_IMAGE}:${DOCKER_TAG} ==="
                sh "docker build -t ${DOCKER_IMAGE}:${DOCKER_TAG} ."
                sh "docker tag ${DOCKER_IMAGE}:${DOCKER_TAG} ${DOCKER_IMAGE}:latest"
            }
        }

        // ── 5. DEPLOY (run locally via Docker) ──────────────────────────────
        stage('Deploy') {
            steps {
                echo '=== Deploying container ==='
                sh """
                    docker stop customer-service || true
                    docker rm   customer-service || true
                    docker run -d \\
                        --name customer-service \\
                        --network host \\
                        -p 8081:8081 \\
                        ${DOCKER_IMAGE}:${DOCKER_TAG}
                """
            }
        }
    }

    // ── POST ACTIONS ─────────────────────────────────────────────────────────
    post {
        success {
            echo "✅ Pipeline succeeded! customer-service:${DOCKER_TAG} is running on port 8081."
        }
        failure {
            echo "❌ Pipeline failed. Check the logs above."
        }
        always {
            // Clean up dangling Docker images to save disk space
            sh 'docker image prune -f || true'
        }
    }
}
