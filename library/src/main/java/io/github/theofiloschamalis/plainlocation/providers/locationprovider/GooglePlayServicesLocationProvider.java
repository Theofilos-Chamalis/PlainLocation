// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.locationprovider;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentSender;
import android.location.Location;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStatusCodes;
import com.google.android.gms.tasks.Task;
import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.ProcessType;
import io.github.theofiloschamalis.plainlocation.constants.RequestCode;
import io.github.theofiloschamalis.plainlocation.helper.LogUtils;
import io.github.theofiloschamalis.plainlocation.listener.FallbackListener;
import io.github.theofiloschamalis.plainlocation.providers.locationprovider.GooglePlayServicesLocationSource.SourceListener;

public class GooglePlayServicesLocationProvider extends LocationProvider implements SourceListener {

    private enum RequestState { PREPARING, READY, ACTIVE, FINISHED }

    private final FallbackListener fallbackListener;

    private boolean settingsDialogIsOn = false;
    private RequestState state = RequestState.READY;
    private boolean paused;

    private GooglePlayServicesLocationSource googlePlayServicesLocationSource;

    GooglePlayServicesLocationProvider(FallbackListener fallbackListener) {
        this.fallbackListener = fallbackListener;
    }

    @Override
    public void onResume() {
        paused = false;
        // A first resume can race the cache lookup, settings check or an existing subscription.
        if (state == RequestState.READY && !settingsDialogIsOn
              && (isWaiting() || getConfiguration().keepTracking())) {
            requestLocationUpdate();
        }
    }

    @Override
    public void onPause() {
        paused = true;
        // not getSourceProvider, because we don't want to create if it doesn't already exist
        if (!settingsDialogIsOn && googlePlayServicesLocationSource != null) {
            if (state == RequestState.ACTIVE) state = RequestState.READY;
            removeLocationUpdates();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        cancel();
    }

    @Override
    public boolean isDialogShowing() {
        return settingsDialogIsOn;
    }

    @Override
    public void get() {
        state = RequestState.PREPARING;
        setWaiting(true);

        if (getContext() != null) {
            LogUtils.logI("Start request location updates.");

            if (getConfiguration().googlePlayServicesConfiguration().ignoreLastKnowLocation()) {
                LogUtils.logI("Configuration requires to ignore last know location from GooglePlayServices Api.");

                // Request fresh location
                locationRequired();
            } else {
                // Try to get last location, if failed then request fresh location
                try {
                    getSourceProvider().requestLastLocation();
                } catch (SecurityException denied) {
                    failed(FailType.PERMISSION_DENIED);
                }
            }
        } else {
            failed(FailType.VIEW_DETACHED);
        }
    }

    @Override
    public void cancel() {
        state = RequestState.FINISHED;
        settingsDialogIsOn = false;
        setWaiting(false);
        removeLocationUpdates();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (state != RequestState.FINISHED && requestCode == RequestCode.SETTINGS_API) {
            settingsDialogIsOn = false;

            if (resultCode == Activity.RESULT_OK) {
                LogUtils.logI("We got settings changed, requesting location update...");
                requestLocationUpdate();
            } else {
                LogUtils.logI("User denied settingsApi dialog, GooglePlayServices SettingsApi failing...");
                settingsApiFail(FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DENIED);
            }
        }

    }

    public void onLocationChanged(@NonNull Location location) {
        if (state == RequestState.FINISHED) return;

        endWaiting();
        if (!getConfiguration().keepTracking()) {
            // Already queued callbacks can still arrive after removeLocationUpdates().
            state = RequestState.FINISHED;
            removeLocationUpdates();
        }
        if (getListener() != null) {
            getListener().onLocationChanged(location);
        }
    }

    @Override
    public void onLocationResult(@Nullable LocationResult locationResult) {
        if (state == RequestState.FINISHED || locationResult == null) return;

        if (!getConfiguration().keepTracking()) {
            Location latest = locationResult.getLastLocation();
            if (latest != null) onLocationChanged(latest);
            return;
        }
        for (Location location : locationResult.getLocations()) {
            onLocationChanged(location);
        }
    }

    @Override
    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
        if (state == RequestState.FINISHED) return;
        // All location settings are satisfied. The client can initialize location
        // requests here.
        LogUtils.logI("We got GPS, Wifi and/or Cell network providers enabled enough "
                + "to receive location as we needed. Requesting location update...");
        requestLocationUpdate();
    }

    @Override
    public void onFailure(@NonNull Exception exception) {
        if (state == RequestState.FINISHED) return;
        if (!(exception instanceof ApiException)) {
            settingsApiFail(FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DENIED);
            return;
        }
        int statusCode = ((ApiException) exception).getStatusCode();

        switch (statusCode) {
            case LocationSettingsStatusCodes.SETTINGS_CHANGE_UNAVAILABLE:
                // Location settings are not satisfied.
                // However, we have no way to fix the settings so we won't show the dialog.
                LogUtils.logE("Settings change is not available, SettingsApi failing...");
                settingsApiFail(FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DIALOG);

                break;
            case LocationSettingsStatusCodes.RESOLUTION_REQUIRED:
                // Location settings are not satisfied. But could be fixed by showing the user
                // a dialog.
                // Cast to a resolvable exception.
                if (exception instanceof ResolvableApiException) {
                    resolveSettingsApi((ResolvableApiException) exception);
                } else {
                    settingsApiFail(FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DIALOG);
                }

                break;
            default:
                // for other CommonStatusCodes values
                LogUtils.logE("LocationSettings failing, status: " + CommonStatusCodes.getStatusCodeString(statusCode));
                settingsApiFail(FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DENIED);

                break;
        }
    }

    void resolveSettingsApi(@NonNull ResolvableApiException resolvable) {
        try {
            // Show the dialog by calling startResolutionForResult(),
            // and check the result in onActivityResult().
            LogUtils.logI("We need settingsApi dialog to switch required settings on.");
            if (getActivity() != null) {
                LogUtils.logI("Displaying the dialog...");
                getSourceProvider().startSettingsApiResolutionForResult(resolvable, getActivity());
                settingsDialogIsOn = true;
            } else {
                LogUtils.logI("Settings Api cannot show dialog if PlainLocation is not running on an activity!");
                settingsApiFail(FailType.VIEW_NOT_REQUIRED_TYPE);
            }
        } catch (IntentSender.SendIntentException e) {
            LogUtils.logE("Error on displaying SettingsApi dialog, SettingsApi failing...");
            settingsApiFail(FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DIALOG);
        }
    }

    /**
     * Task result can be null in certain conditions
     * See: https://developers.google.com/android/reference/com/google/android/gms/location/FusedLocationProviderClient#getLastLocation()
     */
    @Override
    public void onLastKnowLocationTaskReceived(@NonNull Task<Location> task) {
        if (state == RequestState.FINISHED) return;
        if (task.isSuccessful() && task.getResult() != null) {
            Location lastKnownLocation = task.getResult();

            LogUtils.logI("LastKnowLocation is available.");
            onLocationChanged(lastKnownLocation);

            if (state != RequestState.FINISHED && getConfiguration().keepTracking()) {
                LogUtils.logI("Configuration requires keepTracking.");
                locationRequired();
            }
        } else {
            LogUtils.logI("LastKnowLocation is not available.");
            locationRequired();
        }
    }

    void locationRequired() {
        LogUtils.logI("Ask for location update...");
        if (getConfiguration().googlePlayServicesConfiguration().askForSettingsApi()) {
            LogUtils.logI("Asking for SettingsApi...");
            getSourceProvider().checkLocationSettings();
        } else {
            LogUtils.logI("SettingsApi is not enabled, requesting for location update...");
            requestLocationUpdate();
        }
    }

    void requestLocationUpdate() {
        if (state == RequestState.ACTIVE || state == RequestState.FINISHED) return;
        if (paused) {
            state = RequestState.READY;
            return;
        }

        state = RequestState.ACTIVE;
        if (getListener() != null) {
            getListener().onProcessTypeChanged(ProcessType.GETTING_LOCATION_FROM_GOOGLE_PLAY_SERVICES);
            if (state != RequestState.ACTIVE) return; // The listener may cancel or pause.
        }

        LogUtils.logI("Requesting location update...");
        try {
            getSourceProvider().requestLocationUpdate();
        } catch (SecurityException denied) {
            failed(FailType.PERMISSION_DENIED);
        }
    }

    void settingsApiFail(@FailType int failType) {
        if (getConfiguration().googlePlayServicesConfiguration().failOnSettingsApiSuspended()) {
            failed(failType);
        } else {
            LogUtils.logE("Even though settingsApi failed, configuration requires moving on. "
                  + "So requesting location update...");

            requestLocationUpdate();
        }
    }

    void failed(@FailType int type) {
        state = RequestState.FINISHED;
        endWaiting();
        if (type != FailType.PERMISSION_DENIED && getConfiguration().googlePlayServicesConfiguration().fallbackToDefault()
              && fallbackListener != null) {
            fallbackListener.onFallback();
        } else {
            if (getListener() != null) {
                getListener().onLocationFailed(type);
            }
        }
    }

    private void endWaiting() {
        if (isWaiting()) {
            setWaiting(false);
            if (fallbackListener != null) fallbackListener.onWaitingEnded();
        }
    }

    // For test purposes
    void setDispatcherLocationSource(GooglePlayServicesLocationSource googlePlayServicesLocationSource) {
        this.googlePlayServicesLocationSource = googlePlayServicesLocationSource;
    }

    private GooglePlayServicesLocationSource getSourceProvider() {
        if (googlePlayServicesLocationSource == null) {
            googlePlayServicesLocationSource = new GooglePlayServicesLocationSource(getContext(),
                  getConfiguration().googlePlayServicesConfiguration().locationRequest(), this);
        }
        return googlePlayServicesLocationSource;
    }

    private void removeLocationUpdates() {
        LogUtils.logI("Stop location updates...");

        // not getSourceProvider, because we don't want to create if it doesn't already exist
        if (googlePlayServicesLocationSource != null) {
            googlePlayServicesLocationSource.removeLocationUpdates();
        }
    }

}
