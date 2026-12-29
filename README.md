# Plain Location

Plain Location is a Java library for Android 6.0 (API 23) and above. It handles runtime permission requests, checks device location settings and can fall back from Google Play services to Android's GPS and network providers.

Created and maintained by [Theofilos Chamalis](https://github.com/Theofilos-Chamalis).

## Build from source

Use JDK 21, the Android SDK platform for API 37 and Android SDK Build Tools 37.0.0. Set `ANDROID_HOME` or configure `sdk.dir` in `local.properties`.

```sh
./gradlew check :app:assembleDebug :library:publishToMavenLocal
```

Open the [sample app](app/src/main) in Android Studio to try the activity, fragment and service examples. Use the activity first to grant location permission. The service cannot show a permission prompt.

## Add the library to an Android app

Plain Location is available from Maven Central. Make sure your app's `settings.gradle` includes Google and Maven Central.

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}
```

Add the dependency to your app module's `build.gradle`.

```groovy
dependencies {
    implementation 'io.github.theofilos-chamalis:plain-location:1.0.2'
}
```

## Compatibility

AppCompat 1.8.0 and Google Play services Location 21.4.0 both require API 23. Apps targeting older devices must raise their minimum SDK to use this build.

Plain Location explicitly requests a five-minute interval and a one-minute minimum interval by default. When passing a custom `LocationRequest`, set the minimum interval explicitly if timing matters. [Play services Location 21.4.0](https://developers.google.com/android/guides/releases#june_25_2026) now uses half the requested interval as the implicit minimum.

## Request a location

The library manifest declares coarse location. The default configuration requests both coarse and fine permissions, so declare both in the host manifest. Either one is enough to continue, because people can choose to share only their approximate location on Android 12 and later. `FailType.PERMISSION_DENIED` is reported when neither is granted. If your app needs a precise position, check `ACCESS_FINE_LOCATION` yourself or the accuracy of each location.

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
- To use your own activity base class, construct [PlainLocation](library/src/main/java/io/github/theofiloschamalis/plainlocation/PlainLocation.java) with its builder and forward callbacks as in [LocationBaseActivity](library/src/main/java/io/github/theofiloschamalis/plainlocation/base/LocationBaseActivity.java). Call `get()` to start and `cancel()` to stop. Always forward `onDestroy()`, because Plain Location holds your listener until then.
- A `LocationBaseService` keeps one `PlainLocation` for its whole lifetime, however many times it is started. Calling `getLocation()` again replaces the active request.
- Apps that use R8 need no extra keep rules.
- Create and use `PlainLocation` on the main thread, or on a thread with a `Looper`.
- Logging is off by default. Call `PlainLocation.enableLog(true)` during development only.

## License and releases

Plain Location is distributed under the [Apache License 2.0](LICENSE). See [NOTICE](NOTICE) for the original copyright and changes. Maintainers can follow the [release guide](PUBLISHING.md).
