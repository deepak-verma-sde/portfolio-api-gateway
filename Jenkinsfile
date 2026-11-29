
pipeline {

    agent any

    options {
        timestamps()
        timeout(time: 20, unit: 'MINUTES')
    }

    environment {

        DOCKER_IMAGE = 'deepak2222002/portfolio-api-gateway:1.0'
        CONTAINER_NAME = 'portfolio-api-gateway'
        DOCKER_NETWORK = 'db-network'

        APP_PORT = '8090'
        HOST_PORT = '8090'

        PORTFOLIO_SERVICE_URL = 'http://portfolio-service:8091'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build JAR') {
            steps {
                sh '''
                    mvn clean package -DskipTests
                '''
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    docker build -t "$DOCKER_IMAGE" .
                '''
            }
        }

        stage('Docker Login & Push') {
            steps {
                withCredentials([
                    usernamePassword(
                        credentialsId: 'dockerhub',
                        usernameVariable: 'DOCKER_USERNAME',
                        passwordVariable: 'DOCKER_PASSWORD'
                    )
                ]) {

                    sh '''
                        set +x

                        echo "$DOCKER_PASSWORD" | docker login \
                            -u "$DOCKER_USERNAME" \
                            --password-stdin

                        docker push "$DOCKER_IMAGE"

                        docker logout
                    '''
                }
            }
        }

        stage('Deploy API Gateway') {
            steps {
                sh '''
                    docker pull "$DOCKER_IMAGE"

                    docker rm -f "$CONTAINER_NAME" || true

                    docker network inspect "$DOCKER_NETWORK" \
                        >/dev/null 2>&1 || \
                    docker network create "$DOCKER_NETWORK"

                    docker run -d \
                        --name "$CONTAINER_NAME" \
                        --restart unless-stopped \
                        --network "$DOCKER_NETWORK" \
                        -p "$HOST_PORT:$APP_PORT" \
                        -e PORTFOLIO_SERVICE_URL="$PORTFOLIO_SERVICE_URL" \
                        "$DOCKER_IMAGE"
                '''
            }
        }

        stage('Verify Deployment') {
            steps {
                sh '''
                    echo "Checking API Gateway container..."

                    docker ps --filter "name=$CONTAINER_NAME"

                    sleep 10

                    docker inspect \
                        -f '{{.State.Status}}' "$CONTAINER_NAME"

                    echo "API Gateway logs:"
                    docker logs --tail 50 "$CONTAINER_NAME"

                    echo "Checking service configurations:"

                    docker exec "$CONTAINER_NAME" printenv PORTFOLIO_SERVICE_URL
                '''
            }
        }
    }

    post {

        success {
            echo 'API Gateway deployed successfully!'
            echo 'API Gateway Port: 8090'
            echo 'Portfolio Service: auth-service:8091'

        }

        failure {
            echo 'API Gateway deployment failed!'
        }

        always {
            echo 'API Gateway pipeline completed.'
        }
    }
}
