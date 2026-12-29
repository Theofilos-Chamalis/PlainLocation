# Plain Location

Plain Location is a Java library for Android 6.0 (API 23) and above. It handles runtime permission requests, checks device location settings and can fall back from Google Play services to Android's GPS and network providers.

Created and maintained by [Theofilos Chamalis](https://github.com/Theofilos-Chamalis). Plain Location is based on [LocationManager 2.4.1](https://github.com/yayaa/LocationManager/tree/2.4.1) by Yahya Bayramoglu and contributors.

## Try it locally

Use JDK 21, the Android SDK platform for API 37 and Android SDK Build Tools 37.0.0. Set `ANDROID_HOME` or configure `sdk.dir` in `local.properties`.

```sh
./gradlew check :app:assembleDebug :library:publishToMavenLocal
```

Open the [sample app](app/src/main) in Android Studio to try the activity, fragment and service examples. Use the activity first to grant location permission. The service cannot show a permission prompt.

## Add the library to an Android app

Version 1.0.0 is prepared for local testing. It has not been published to Maven Central. After running the command above, add the local repository to your app's `settings.gradle` alongside Google and Maven Central.

```groovy
dependencyResolutionManagement {
    repositories {
        mavenLocal { content { includeGroup 'io.github.theofilos-chamalis' } }
        google()
        mavenCentral()
    }
}
```

Add the dependency to your app module's `build.gradle`.

```groovy
dependencies {
    implementation 'io.github.theofilos-chamalis:plain-location:1.0.0'
}
```

After the public release, remove the local repository to resolve the same coordinates from Maven Central. The Android archive uses Maven packaging `aar`.

## Compatibility

AppCompat 1.8.0 and Google Play services Location 21.4.0 both require API 23. Apps targeting older devices must raise their minimum SDK to use this build. The Java package and public method signatures are unchanged from the earlier local build.

Plain Location explicitly requests a five-minute interval and a one-minute minimum interval by default. When passing a custom `LocationRequest`, set the minimum interval explicitly if timing matters. [Play services Location 21.4.0](https://developers.google.com/android/guides/releases#june_25_2026) now uses half the requested interval as the implicit minimum.

## Request a location

The library manifest declares coarse location. The default configuration requests both coarse and fine permissions and reports `FailType.PERMISSION_DENIED` if either is denied. For that configuration, declare both in the host manifest.

```xml
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
```

Use an AppCompat theme and extend `LocationBaseActivity` to forward permission results and lifecycle events automatically. This example requests one location and displays the result.

```java
import android.location.Location;
import android.os.Bundle;
import android.widget.TextView;

import io.github.theofiloschamalis.plainlocation.base.LocationBaseActivity;
import io.github.theofiloschamalis.plainlocation.configuration.Configurations;
import io.github.theofiloschamalis.plainlocation.configuration.LocationConfiguration;

public class CoordinatesActivity extends LocationBaseActivity {
    private TextView result;

    @Override public LocationConfiguration getLocationConfiguration() {
        return Configurations.defaultConfiguration(
                "Allow location access to show your coordinates.",
                "Turn on GPS to find your location?");
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        result = new TextView(this);
        setContentView(result);
        getLocation();
    }

    @Override public void onLocationChanged(Location location) {
        result.setText(location.getLatitude() + ", " + location.getLongitude());
    }

    @Override public void onLocationFailed(int reason) {
        result.setText("Location unavailable (" + reason + ")");
    }
}
```

## Configure requests

- For approximate location, use `PermissionConfiguration.Builder.requiredPermissions` with only `Manifest.permission.ACCESS_COARSE_LOCATION` and choose providers that support it.
- For continuous updates, set `keepTracking(true)` on a `LocationConfiguration.Builder`. For a single request without dialogs, use `Configurations.silentConfiguration(false)` after the app has permission.
- For a fragment, forward activity results as in [SampleFragmentActivity](app/src/main/java/io/github/theofiloschamalis/plainlocation/sample/fragment/SampleFragmentActivity.java).
- To use your own activity base class, construct [PlainLocation](library/src/main/java/io/github/theofiloschamalis/plainlocation/PlainLocation.java) with its builder and forward callbacks as in [LocationBaseActivity](library/src/main/java/io/github/theofiloschamalis/plainlocation/base/LocationBaseActivity.java). Call `get()` to start and `cancel()` to stop.
- Logging is off by default. Call `PlainLocation.enableLog(true)` during development only.

## Migrating from LocationManager

Replace the dependency and change imports from `com.yayandroid.locationmanager` to `io.github.theofiloschamalis.plainlocation`. The library's entry point is now `PlainLocation` and the protected accessor is `getPlainLocation()`. Keep references to Android's own `android.location.LocationManager` unchanged.

## License and releases

Plain Location is distributed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE) for the original copyright and changes. Maintainers can follow the [release guide](PUBLISHING.md).
