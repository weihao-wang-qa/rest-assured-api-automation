# A small, repeatable runtime for the API test suite.
# Maven itself is supplied by the repository's Maven Wrapper (mvnw).
FROM eclipse-temurin:21-jdk-jammy

RUN apt-get update \
    && apt-get install -y --no-install-recommends git curl ca-certificates \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /workspace

# The Jenkins Pipeline mounts the checked-out workspace at /workspace and
# supplies the command plus runtime environment variables.
CMD ["bash"]
