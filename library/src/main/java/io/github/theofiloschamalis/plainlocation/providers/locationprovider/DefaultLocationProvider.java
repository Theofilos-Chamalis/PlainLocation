// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.locationprovider;

import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;

import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.ProcessType;
import io.github.theofiloschamalis.plainlocation.constants.RequestCode;
import io.github.theofiloschamalis.plainlocation.helper.LogUtils;
import io.github.theofiloschamalis.plainlocation.helper.continuoustask.ContinuousTask.ContinuousTaskRunner;
import io.github.theofiloschamalis.plainlocation.listener.DialogListener;
import io.github.theofiloschamalis.plainlocation.providers.dialogprovider.DialogProvider;

@SuppressWarnings("ResourceType")
public class DefaultLocationProvider extends LocationProvider
      implements ContinuousTaskRunner, LocationListener, DialogListener {

    private DefaultLocationSource defaultLocationSource;

    private String provider;
    private Dialog gpsDialog;
    private boolean stopped;

    @Override
    public void onDestroy() {
        super.onDestroy();
        cancel();
    }

    @Override
    public void cancel() {
        stopped = true;
        setWaiting(false);
        if (isDialogShowing()) gpsDialog.dismiss();
        gpsDialog = null;
        if (defaultLocationSource != null) {
            defaultLocationSource.getUpdateRequest().release();
            defaultLocationSource.getProviderSwitchTask().stop();
        }
    }

    @Override
    public void onPause() {
        super.onPause();

        if (defaultLocationSource != null) {
            defaultLocationSource.getUpdateRequest().release();
            defaultLocationSource.getProviderSwitchTask().pause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (stopped || defaultLocationSource == null) return;

        if (isWaiting() || getConfiguration().keepTracking()) {
            try {
                getSourceProvider().getUpdateRequest().run();
            } catch (SecurityException denied) {
                onLocationFailed(FailType.PERMISSION_DENIED);
                return;
            }
        }

        if (isWaiting()) {
            getSourceProvider().getProviderSwitchTask().resume();
        }

        if (isDialogShowing() && isGPSProviderEnabled()) {
            // User activated GPS by going settings manually
            gpsDialog.dismiss();
            onGPSActivated();
        }
    }

    @Override
    public boolean isDialogShowing() {
        return gpsDialog != null && gpsDialog.isShowing();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RequestCode.GPS_ENABLE && !stopped) {
            if (isGPSProviderEnabled()) {
                onGPSActivated();
            } else {
                LogUtils.logI("User didn't activate GPS, so continue with Network Provider");
                getLocationByNetwork();
            }
        }
    }

    @Override
    public void get() {
        stopped = false;
        setWaiting(true);

        // First check for GPS
        if (isGPSProviderEnabled()) {
            LogUtils.logI("GPS is already enabled, getting location...");
            askForLocation(LocationManager.GPS_PROVIDER);
        } else {
            // GPS is not enabled,
            if (getConfiguration().defaultProviderConfiguration().askForEnableGPS() && getActivity() != null) {
                LogUtils.logI("GPS is not enabled, asking user to enable it...");
                askForEnableGPS();
            } else {
                LogUtils.logI("GPS is not enabled, moving on with Network...");
                getLocationByNetwork();
            }
        }
    }

    void askForEnableGPS() {
        DialogProvider gpsDialogProvider = getConfiguration().defaultProviderConfiguration().gpsDialogProvider();
        gpsDialogProvider.setDialogListener(this);

        gpsDialog = gpsDialogProvider.getDialog(getActivity());
        gpsDialog.show();
    }

    void onGPSActivated() {
        LogUtils.logI("User activated GPS, listen for location");
        askForLocation(LocationManager.GPS_PROVIDER);
    }

    void getLocationByNetwork() {
        if (isNetworkProviderEnabled()) {
            LogUtils.logI("Network is enabled, getting location...");
            askForLocation(LocationManager.NETWORK_PROVIDER);
        } else {
            LogUtils.logI("Network is not enabled, calling fail...");
            onLocationFailed(FailType.NETWORK_NOT_AVAILABLE);
        }
    }

    void askForLocation(String provider) {
        getSourceProvider().getProviderSwitchTask().stop();
        setCurrentProvider(provider);

        boolean locationIsAlreadyAvailable;
        try {
            locationIsAlreadyAvailable = checkForLastKnowLocation();
        } catch (SecurityException denied) {
            onLocationFailed(FailType.PERMISSION_DENIED);
            return;
        }
        if (stopped) return; // The listener may cancel or destroy when it receives the last known location.

        if (getConfiguration().keepTracking() || !locationIsAlreadyAvailable) {
            LogUtils.logI("Ask for location update...");
            notifyProcessChange();
            if (stopped) return;

            if (!locationIsAlreadyAvailable) {
                getSourceProvider().getProviderSwitchTask().delayed(getWaitPeriod());
            }

            requestUpdateLocation();
        } else {
            LogUtils.logI("We got location, no need to ask for location updates.");
        }
    }

    @RequiresPermission(anyOf = {Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    boolean checkForLastKnowLocation() {
        Location lastKnownLocation = getSourceProvider().getLastKnownLocation(provider);

        if (getSourceProvider().isLocationSufficient(lastKnownLocation,
              getConfiguration().defaultProviderConfiguration().acceptableTimePeriod(),
              getConfiguration().defaultProviderConfiguration().acceptableAccuracy())) {
            LogUtils.logI("LastKnowLocation is usable.");
            onLocationReceived(lastKnownLocation);
            return true;
        } else {
            LogUtils.logI("LastKnowLocation is not usable.");
        }

        return false;
    }

    void setCurrentProvider(String provider) {
        this.provider = provider;
    }

    void notifyProcessChange() {
        if (getListener() != null) {
            getListener().onProcessTypeChanged(LocationManager.GPS_PROVIDER.equals(provider)
                  ? ProcessType.GETTING_LOCATION_FROM_GPS_PROVIDER
                  : ProcessType.GETTING_LOCATION_FROM_NETWORK_PROVIDER);
        }
    }

    void requestUpdateLocation() {
        long timeInterval = getConfiguration().defaultProviderConfiguration().requiredTimeInterval();
        long distanceInterval = getConfiguration().defaultProviderConfiguration().requiredDistanceInterval();
        try {
            getSourceProvider().getUpdateRequest().run(provider, timeInterval, distanceInterval);
        } catch (SecurityException denied) {
            onLocationFailed(FailType.PERMISSION_DENIED);
        }
    }

    long getWaitPeriod() {
        return LocationManager.GPS_PROVIDER.equals(provider)
              ? getConfiguration().defaultProviderConfiguration().gpsWaitPeriod()
              : getConfiguration().defaultProviderConfiguration().networkWaitPeriod();
    }

    private boolean isNetworkProviderEnabled() {
        return getSourceProvider().isProviderEnabled(LocationManager.NETWORK_PROVIDER);
    }

    private boolean isGPSProviderEnabled() {
        return getSourceProvider().isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    void onLocationReceived(Location location) {
        setWaiting(false);
        if (getListener() != null) {
            getListener().onLocationChanged(location);
        }
    }

    void onLocationFailed(@FailType int type) {
        cancel(); // A failed request must not restart when the host resumes.
        if (getListener() != null) {
            getListener().onLocationFailed(type);
        }
    }

    @Override
    public void onLocationChanged(Location location) {
        // Already queued callbacks can still arrive after the updates are removed.
        if (stopped) return;

        if (getConfiguration().keepTracking()) {
            // We already found a location, so there is no need to switch provider or fail.
            getSourceProvider().getProviderSwitchTask().stop();
        } else {
            cancel();
        }

        onLocationReceived(location);
    }

    /**
     * This callback will never be invoked on Android Q and above, and providers can be considered as always in the LocationProvider#AVAILABLE state.
     *
     * @see <a href="https://developer.android.com/reference/android/location/LocationListener#onStatusChanged(java.lang.String,%20int,%20android.os.Bundle)">LocationListener#onStatusChanged</a>
     */
    @Deprecated
    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        if (!stopped && getListener() != null) {
            getListener().onStatusChanged(provider, status, extras);
        }
    }

    @Override
    public void onProviderEnabled(String provider) {
        if (!stopped && getListener() != null) {
            getListener().onProviderEnabled(provider);
        }
    }

    @Override
    public void onProviderDisabled(String provider) {
        if (!stopped && getListener() != null) {
            getListener().onProviderDisabled(provider);
        }
    }

    @Override
    public void runScheduledTask(@NonNull String taskId) {
        if (taskId.equals(DefaultLocationSource.PROVIDER_SWITCH_TASK)) {
            if (LocationManager.GPS_PROVIDER.equals(provider)) {
                LogUtils.logI("We waited enough for GPS, switching to Network provider...");
                getSourceProvider().getUpdateRequest().release();
                getLocationByNetwork();
            } else {
                LogUtils.logI("Network Provider is not provide location in required period, calling fail...");
                onLocationFailed(FailType.TIMEOUT);
            }
        }
    }

    @Override
    public void onPositiveButtonClick() {
        boolean activityStarted = startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS),
              RequestCode.GPS_ENABLE);
        if (!activityStarted) {
            onLocationFailed(FailType.VIEW_NOT_REQUIRED_TYPE);
        }
    }

    @Override
    public void onNegativeButtonClick() {
        LogUtils.logI("User didn't want to enable GPS, so continue with Network Provider");
        getLocationByNetwork();
    }

    // For test purposes
    void setDefaultLocationSource(DefaultLocationSource defaultLocationSource) {
        this.defaultLocationSource = defaultLocationSource;
    }

    private DefaultLocationSource getSourceProvider() {
        if (defaultLocationSource == null) {
            defaultLocationSource = new DefaultLocationSource(getContext(), this, this);
        }
        return defaultLocationSource;
    }

}
