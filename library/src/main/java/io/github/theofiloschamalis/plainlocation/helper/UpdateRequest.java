// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.helper;

import android.Manifest;
import android.location.LocationListener;
import android.location.LocationManager;

import androidx.annotation.RequiresPermission;

public class UpdateRequest {

    private final LocationManager locationManager;
    private final LocationListener locationListener;

    private String provider;
    private long minTime;
    private float minDistance;
    private boolean active;

    public UpdateRequest(LocationManager locationManager, LocationListener locationListener) {
        this.locationManager = locationManager;
        this.locationListener = locationListener;
    }

    @RequiresPermission(anyOf = {Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void run(String provider, long minTime, float minDistance) {
        release();
        this.provider = provider;
        this.minTime = minTime;
        this.minDistance = minDistance;
        run();
    }

    @RequiresPermission(anyOf = {Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void run() {
        if (!active && StringUtils.isNotEmpty(provider)) {
            locationManager.requestLocationUpdates(provider, minTime, minDistance, locationListener);
            active = true;
        }
    }

    public void release() {
        if (!active) return;
        active = false;
        try {
            locationManager.removeUpdates(locationListener);
        } catch (SecurityException ignored) {
            // Older Android versions require location permission even during cleanup.
        }
    }
}
