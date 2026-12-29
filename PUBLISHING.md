# Releasing Plain Location

The project uses the Maven coordinates `io.github.theofilos-chamalis:plain-location`. The version comes from [gradle.properties](gradle.properties). The [library metadata](library/gradle.properties) points to `Theofilos-Chamalis/PlainLocation` on GitHub.

## Local verification

Use JDK 21 and the SDK packages listed in the [README](README.md). Run these commands without publishing credentials.

```sh
./gradlew clean check :app:assembleDebug :library:publishToMavenLocal
```

Inspect the AAR, POM, Gradle module metadata, sources and Javadoc in the version directory under `~/.m2/repository/io/github/theofilos-chamalis/plain-location/`. Test the coordinates in a separate Android app. The CI workflow only builds and verifies the local publication.

## Independent GitHub repository

For the first release, create an empty public GitHub repository named `Theofilos-Chamalis/PlainLocation`. Use the new repository option and leave the README and license initialization unchecked. In this checkout, confirm that `main` contains only Plain Location history. The downloaded project remains on a separate local branch.

```sh
git log --oneline main
git remote -v
git remote add origin https://github.com/Theofilos-Chamalis/PlainLocation.git
git push -u origin main
```

Push only the selected branch and the individual release tag. The original checkout also contains historical tags. Wait for Android CI to pass.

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
