// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.sample;

import android.app.Application;

import io.github.theofiloschamalis.plainlocation.PlainLocation;

public class SampleApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        PlainLocation.enableLog(BuildConfig.DEBUG);
    }
}
