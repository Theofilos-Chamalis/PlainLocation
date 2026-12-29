// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.base;

import android.location.Location;
import android.os.Bundle;

import io.github.theofiloschamalis.plainlocation.constants.ProcessType;
import io.github.theofiloschamalis.plainlocation.listener.LocationListener;

/**
 * Empty Location Listener in case you need only some of the methods from {@linkplain LocationListener}
 * Only {@linkplain LocationListener#onLocationChanged(Location)} and {@linkplain LocationListener#onLocationFailed(int)}
 * need to be overridden.
 */
public abstract class SimpleLocationListener implements LocationListener {

    @Override
    public void onProcessTypeChanged(@ProcessType int processType) {

    }

    @Override
    public void onPermissionGranted(boolean alreadyHadPermission) {

    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {

    }

    @Override
    public void onProviderEnabled(String provider) {

    }

    @Override
    public void onProviderDisabled(String provider) {

    }

}
