// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.sample;

import android.location.Location;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.StringRes;

import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.ProcessType;

/** Shows the progress and results of a request in {@code location_display_layout}. */
public class LocationDisplay {

    private final TextView status;
    private final TextView locations;

    public LocationDisplay(View root) {
        status = root.findViewById(R.id.statusText);
        locations = root.findViewById(R.id.locationText);
    }

    public void onLocationChanged(Location location) {
        status.setText(R.string.status_received);
        locations.append(location.getLatitude() + ", " + location.getLongitude() + "\n");
    }

    public void onLocationFailed(@FailType int failType) {
        status.setText(failureMessage(failType));
    }

    public void onProcessTypeChanged(@ProcessType int processType) {
        switch (processType) {
            case ProcessType.GETTING_LOCATION_FROM_GOOGLE_PLAY_SERVICES:
                status.setText(R.string.status_play_services);
                break;
            case ProcessType.GETTING_LOCATION_FROM_GPS_PROVIDER:
                status.setText(R.string.status_gps);
                break;
            case ProcessType.GETTING_LOCATION_FROM_NETWORK_PROVIDER:
                status.setText(R.string.status_network);
                break;
            case ProcessType.ASKING_PERMISSIONS:
            case ProcessType.GETTING_LOCATION_FROM_CUSTOM_PROVIDER:
                break;
        }
    }

    @StringRes
    private static int failureMessage(@FailType int failType) {
        switch (failType) {
            case FailType.TIMEOUT:
                return R.string.failed_timeout;
            case FailType.PERMISSION_DENIED:
                return R.string.failed_permission_denied;
            case FailType.NETWORK_NOT_AVAILABLE:
                return R.string.failed_network;
            case FailType.GOOGLE_PLAY_SERVICES_NOT_AVAILABLE:
                return R.string.failed_play_services;
            case FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DIALOG:
                return R.string.failed_settings_dialog;
            case FailType.GOOGLE_PLAY_SERVICES_SETTINGS_DENIED:
                return R.string.failed_settings_denied;
            case FailType.VIEW_DETACHED:
            case FailType.VIEW_NOT_REQUIRED_TYPE:
                return R.string.failed_no_view;
            case FailType.UNKNOWN:
            default:
                return R.string.failed_unknown;
        }
    }
}
