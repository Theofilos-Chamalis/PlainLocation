// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.locationprovider;

import android.Manifest;
import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;

import androidx.annotation.RequiresPermission;

import io.github.theofiloschamalis.plainlocation.helper.UpdateRequest;
import io.github.theofiloschamalis.plainlocation.helper.continuoustask.ContinuousTask;
import io.github.theofiloschamalis.plainlocation.helper.continuoustask.ContinuousTask.ContinuousTaskRunner;

import java.util.Date;

class DefaultLocationSource {

    static final String PROVIDER_SWITCH_TASK = "providerSwitchTask";

    private LocationManager locationManager;
    private UpdateRequest updateRequest;
    private ContinuousTask cancelTask;

    DefaultLocationSource(
            Context context,
            ContinuousTaskRunner continuousTaskRunner,
            LocationListener locationListener) {
        locationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        updateRequest = new UpdateRequest(locationManager, locationListener);
        cancelTask = new ContinuousTask(PROVIDER_SWITCH_TASK, continuousTaskRunner);
    }

    boolean isProviderEnabled(String provider) {
        return locationManager.isProviderEnabled(provider);
    }

    @RequiresPermission(anyOf = {Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    Location getLastKnownLocation(String provider) {
        return locationManager.getLastKnownLocation(provider);
    }

    void removeLocationUpdates(LocationListener locationListener) {
        try {
            locationManager.removeUpdates(locationListener);
        } catch (SecurityException ignored) {
            // Older Android versions require location permission even during cleanup.
        }
    }

    void removeUpdateRequest() {
        updateRequest.release();
        updateRequest = null;
    }

    void removeSwitchTask() {
        cancelTask.stop();
        cancelTask = null;
    }

    boolean switchTaskIsRemoved() {
        return cancelTask == null;
    }

    boolean updateRequestIsRemoved() {
        return updateRequest == null;
    }

    ContinuousTask getProviderSwitchTask() {
        return cancelTask;
    }

    UpdateRequest getUpdateRequest() {
        return updateRequest;
    }

    boolean isLocationSufficient(Location location, long acceptableTimePeriod, float acceptableAccuracy) {
        if (location == null) return false;

        float givenAccuracy = location.getAccuracy();
        long givenTime = location.getTime();
        long minAcceptableTime = new Date().getTime() - acceptableTimePeriod;

        return minAcceptableTime <= givenTime && acceptableAccuracy >= givenAccuracy;
    }
}
