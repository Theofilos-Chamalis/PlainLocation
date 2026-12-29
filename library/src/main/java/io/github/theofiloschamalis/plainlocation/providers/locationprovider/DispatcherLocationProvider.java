// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.locationprovider;

import android.app.Dialog;
import android.content.Intent;

import androidx.annotation.NonNull;

import com.google.android.gms.common.ConnectionResult;
import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.RequestCode;
import io.github.theofiloschamalis.plainlocation.helper.LogUtils;
import io.github.theofiloschamalis.plainlocation.helper.continuoustask.ContinuousTask.ContinuousTaskRunner;
import io.github.theofiloschamalis.plainlocation.listener.FallbackListener;

public class DispatcherLocationProvider extends LocationProvider implements ContinuousTaskRunner, FallbackListener {

    private Dialog gpServicesDialog;
    private LocationProvider activeProvider;
    private DispatcherLocationSource dispatcherLocationSource;

    @Override
    public void onPause() {
        super.onPause();

        if (activeProvider != null) {
            activeProvider.onPause();
        }

        if (dispatcherLocationSource != null) {
            dispatcherLocationSource.gpServicesSwitchTask().pause();
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (activeProvider != null) {
            activeProvider.onResume();
        }

        if (dispatcherLocationSource != null) {
            dispatcherLocationSource.gpServicesSwitchTask().resume();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (activeProvider != null) {
            activeProvider.onDestroy();
        }

        stopSwitchTask();
        dismissGpServicesDialog();
    }

    @Override
    public void cancel() {
        if (activeProvider != null) {
            activeProvider.cancel();
        }

        stopSwitchTask();
        dismissGpServicesDialog();
    }

    @Override
    public boolean isWaiting() {
        return activeProvider != null && activeProvider.isWaiting();
    }

    @Override
    public boolean isDialogShowing() {
        boolean gpServicesDialogShown = gpServicesDialog != null && gpServicesDialog.isShowing();
        boolean anyProviderDialogShown = activeProvider != null && activeProvider.isDialogShowing();
        return gpServicesDialogShown || anyProviderDialogShown;
    }

    @Override
    public void runScheduledTask(@NonNull String taskId) {
        if (taskId.equals(DispatcherLocationSource.GOOGLE_PLAY_SERVICE_SWITCH_TASK)) {
            if (activeProvider instanceof GooglePlayServicesLocationProvider && activeProvider.isWaiting()) {
                LogUtils.logI("We couldn't receive location from GooglePlayServices, so switching default providers...");
                cancel();
                continueWithDefaultProviders();
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RequestCode.GOOGLE_PLAY_SERVICES) {
            // The dialog is gone when the request was cancelled or destroyed, or when the result is not ours.
            if (gpServicesDialog != null) {
                gpServicesDialog = null;
                // Check whether do we have gpServices now or still not!
                checkGooglePlayServicesAvailability(false);
            }
        } else {
            if (activeProvider != null) {
                activeProvider.onActivityResult(requestCode, resultCode, data);
            }
        }
    }

    @Override
    public void get() {
        // Otherwise a second call would leave the previous provider subscribed with nothing able to stop it.
        cancel();

        if (getConfiguration().googlePlayServicesConfiguration() != null) {
            checkGooglePlayServicesAvailability(true);
        } else {
            LogUtils.logI("Configuration requires not to use Google Play Services, "
                  + "so skipping that step to Default Location Providers");
            continueWithDefaultProviders();
        }
    }

    @Override
    public void onFallback() {
        // This is called from GooglePlayServicesLocationProvider when it fails to before its scheduled time
        cancel();
        continueWithDefaultProviders();
    }

    @Override
    public void onWaitingEnded() {
        stopSwitchTask();
    }

    private void stopSwitchTask() {
        if (dispatcherLocationSource != null) {
            dispatcherLocationSource.gpServicesSwitchTask().stop();
        }
    }

    void checkGooglePlayServicesAvailability(boolean askForGooglePlayServices) {
        int gpServicesAvailability = getSourceProvider().isGoogleApiAvailable(getContext());

        if (gpServicesAvailability == ConnectionResult.SUCCESS) {
            LogUtils.logI("GooglePlayServices is available on device.");
            getLocationFromGooglePlayServices();
        } else {
            LogUtils.logI("GooglePlayServices is NOT available on device.");
            if (askForGooglePlayServices) {
                askForGooglePlayServices(gpServicesAvailability);
            } else {
                LogUtils.logI("GooglePlayServices is NOT available and even though we ask user to handle error, "
                      + "it is still NOT available.");

                // This means get method is called by onActivityResult
                // which we already ask user to handle with gpServices error
                continueWithDefaultProviders();
            }
        }
    }

    void askForGooglePlayServices(int gpServicesAvailability) {
        if (getConfiguration().googlePlayServicesConfiguration().askForGooglePlayServices() &&
              getSourceProvider().isGoogleApiErrorUserResolvable(gpServicesAvailability)) {

            resolveGooglePlayServices(gpServicesAvailability);
        } else {
            LogUtils.logI("Either GooglePlayServices error is not resolvable "
                  + "or the configuration doesn't wants us to bother user.");
            continueWithDefaultProviders();
        }
    }

    /**
     * Handle GooglePlayServices error. Try showing a dialog that maybe can fix the error by user action.
     * If error cannot be resolved or user cancelled dialog or dialog cannot be displayed, then {@link #continueWithDefaultProviders()} is called.
     * <p>
     * The {@link com.google.android.gms.common.GoogleApiAvailability#isGooglePlayServicesAvailable(android.content.Context)} returns one of following in {@link ConnectionResult}:
     * SUCCESS, SERVICE_MISSING, SERVICE_UPDATING, SERVICE_VERSION_UPDATE_REQUIRED, SERVICE_DISABLED, SERVICE_INVALID.
     * <p>
     * See https://developers.google.com/android/reference/com/google/android/gms/common/GoogleApiAvailability#public-int-isgoogleplayservicesavailable-context-context
     */
    void resolveGooglePlayServices(int gpServicesAvailability) {
        LogUtils.logI("Asking user to handle GooglePlayServices error...");
        gpServicesDialog = getSourceProvider().getGoogleApiErrorDialog(getActivity(), gpServicesAvailability,
              RequestCode.GOOGLE_PLAY_SERVICES, dialog -> {
                  LogUtils.logI("GooglePlayServices error could've been resolved, but user canceled it.");
                  continueWithDefaultProviders();
              });

        if (gpServicesDialog != null) {
            /*
            The SERVICE_INVALID, SERVICE_UPDATING errors cannot be resolved via user action.
            In these cases, when user closes dialog by clicking OK button, OnCancelListener is not called.
            So, to handle these errors, we attach a dismiss event listener that calls continueWithDefaultProviders(), when dialog is closed.
             */
            switch (gpServicesAvailability) {
                // The version of the Google Play services installed on this device is not authentic.
                case ConnectionResult.SERVICE_INVALID:
                // Google Play service is currently being updated on this device.
                case ConnectionResult.SERVICE_UPDATING:
                    // Canceling also dismisses, so handle it only once.
                    gpServicesDialog.setOnCancelListener(null);
                    gpServicesDialog.setOnDismissListener(dialog -> {
                        LogUtils.logI("GooglePlayServices error could not have been resolved");
                        continueWithDefaultProviders();
                    });
                    break;
            }

            gpServicesDialog.show();
        } else {
            LogUtils.logI("GooglePlayServices error could've been resolved, but since PlainLocation "
                  + "is not running on an Activity, dialog cannot be displayed.");
            continueWithDefaultProviders();
        }
    }

    private void dismissGpServicesDialog() {
        if (gpServicesDialog != null) {
            gpServicesDialog.setOnDismissListener(null); // Closing it from here must not start another provider.
            gpServicesDialog.dismiss();
            gpServicesDialog = null;
        }
    }

    void getLocationFromGooglePlayServices() {
        LogUtils.logI("Attempting to get location from Google Play Services providers...");
        setLocationProvider(getSourceProvider().createGooglePlayServicesLocationProvider(this));
        getSourceProvider().gpServicesSwitchTask().delayed(getConfiguration()
              .googlePlayServicesConfiguration().googlePlayServicesWaitPeriod());
        activeProvider.get();
    }

    /**
     * Called in case of Google Play Services failed to retrieve location,
     * or GooglePlayServicesConfiguration doesn't provided by developer
     */
    void continueWithDefaultProviders() {
        if (getConfiguration().defaultProviderConfiguration() == null) {
            LogUtils.logI("Configuration requires not to use default providers, abort!");
            if (getListener() != null) {
                getListener().onLocationFailed(FailType.GOOGLE_PLAY_SERVICES_NOT_AVAILABLE);
            }
        } else {
            LogUtils.logI("Attempting to get location from default providers...");
            setLocationProvider(getSourceProvider().createDefaultLocationProvider());
            activeProvider.get();
        }
    }

    void setLocationProvider(LocationProvider provider) {
        // A pending Play services call can outlive the previous provider, so make it release the listener now.
        if (activeProvider != null) {
            activeProvider.onDestroy();
        }
        this.activeProvider = provider;
        activeProvider.configure(this);
    }

    // For test purposes
    void setDispatcherLocationSource(DispatcherLocationSource dispatcherLocationSource) {
        this.dispatcherLocationSource = dispatcherLocationSource;
    }

    private DispatcherLocationSource getSourceProvider() {
        if (dispatcherLocationSource == null) {
            dispatcherLocationSource = new DispatcherLocationSource(this);
        }
        return dispatcherLocationSource;
    }
}
