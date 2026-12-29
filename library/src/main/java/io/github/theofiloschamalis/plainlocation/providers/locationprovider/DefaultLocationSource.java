// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.locationprovider;

import android.Manifest;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.SystemClock;

import androidx.annotation.RequiresPermission;

import io.github.theofiloschamalis.plainlocation.helper.UpdateRequest;
import io.github.theofiloschamalis.plainlocation.helper.continuoustask.ContinuousTask;
import io.github.theofiloschamalis.plainlocation.helper.continuoustask.ContinuousTask.ContinuousTaskRunner;

import java.util.concurrent.TimeUnit;

class DefaultLocationSource {

    static final String PROVIDER_SWITCH_TASK = "providerSwitchTask";

    private final LocationManager locationManager;
    private final UpdateRequest updateRequest;
    private final ContinuousTask switchTask;

    DefaultLocationSource(
            Context context,
            ContinuousTaskRunner continuousTaskRunner,
            LocationListener locationListener) {
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        updateRequest = new UpdateRequest(locationManager, locationListener);
        switchTask = new ContinuousTask(PROVIDER_SWITCH_TASK, continuousTaskRunner);
    }

    boolean isProviderEnabled(String provider) {
        return locationManager.isProviderEnabled(provider);
    }

    @RequiresPermission(anyOf = {Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    Location getLastKnownLocation(String provider) {
        return locationManager.getLastKnownLocation(provider);
    }

    ContinuousTask getProviderSwitchTask() {
        return switchTask;
    }

    UpdateRequest getUpdateRequest() {
        return updateRequest;
    }

    boolean isLocationSufficient(Location location, long acceptableTimePeriod, float acceptableAccuracy) {
        if (location == null || !location.hasAccuracy()) return false;

        // The wall clock can be wrong or change, so compare time since boot.
        long age = TimeUnit.NANOSECONDS.toMillis(getElapsedRealtimeNanos() - location.getElapsedRealtimeNanos());
        return age <= acceptableTimePeriod && location.getAccuracy() <= acceptableAccuracy;
    }

    // For test purposes
    long getElapsedRealtimeNanos() {
        return SystemClock.elapsedRealtimeNanos();
    }
}
