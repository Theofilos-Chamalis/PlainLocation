# Releasing Plain Location

The project uses the Maven coordinates `io.github.theofilos-chamalis:plain-location`. The version comes from [gradle.properties](gradle.properties). The [library metadata](library/gradle.properties) points to `Theofilos-Chamalis/PlainLocation` on GitHub.

## Local verification

Use JDK 21 and the SDK packages listed in the [README](README.md). Run these commands without publishing credentials.

```sh
./gradlew clean check :app:assembleDebug :library:publishToMavenLocal
```

Inspect the AAR, POM, Gradle module metadata, sources and Javadoc in the version directory under `~/.m2/repository/io/github/theofilos-chamalis/plain-location/`. Test the coordinates in a separate Android app. The CI workflow only builds and verifies the local publication.

## Maven Central

1. Confirm ownership of `io.github.theofilos-chamalis` in the [Central Portal](https://central.sonatype.org/register/namespace/). If the assigned namespace differs, update the group and installation examples before building.
2. Create a [Central user token](https://central.sonatype.org/publish/generate-portal-token/) and configure a [GPG signing key](https://central.sonatype.org/publish/requirements/gpg/) with a published public key.
3. Set the following environment variables in a private release environment. Keep these values outside the repository and out of pull request builds.

| Environment variable | Value |
| --- | --- |
| `ORG_GRADLE_PROJECT_mavenCentralUsername` | Central token username |
| `ORG_GRADLE_PROJECT_mavenCentralPassword` | Central token password |
| `ORG_GRADLE_PROJECT_signingInMemoryKey` | ASCII-armored private signing key |
| `ORG_GRADLE_PROJECT_signingInMemoryKeyPassword` | Signing key passphrase |

4. Confirm the release version, run local verification again with signing enabled, and check the signatures. From the tested commit, upload for manual review with `./gradlew :library:publishToMavenCentral --no-daemon`.
5. Check validation and the uploaded files in the Portal. Publish only after review. Released versions are immutable. See the [publishing plugin guide](https://vanniktech.github.io/gradle-maven-publish-plugin/central/) for details.
6. Verify resolution with only Google and Maven Central enabled. Tag the tested commit, push that single tag, create a GitHub release and update the README's availability statement.
