// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.base;

import android.app.Service;
import android.content.Intent;

import androidx.annotation.CallSuper;

import io.github.theofiloschamalis.plainlocation.PlainLocation;
import io.github.theofiloschamalis.plainlocation.configuration.LocationConfiguration;
import io.github.theofiloschamalis.plainlocation.listener.LocationListener;

public abstract class LocationBaseService extends Service implements LocationListener {

    private PlainLocation plainLocation;

    public abstract LocationConfiguration getLocationConfiguration();

    @CallSuper
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // A running service receives this for every startService() call. Keep the request that is already active.
        if (plainLocation == null) {
            plainLocation = new PlainLocation.Builder(getApplicationContext())
                  .configuration(getLocationConfiguration())
                  .notify(this)
                  .build();
        }
        return super.onStartCommand(intent, flags, startId);
    }

    @CallSuper
    @Override
    public void onDestroy() {
        if (plainLocation != null) {
            plainLocation.onDestroy();
        }
        super.onDestroy();
    }

    protected PlainLocation getPlainLocation() {
        return plainLocation;
    }

    protected void getLocation() {
        if (plainLocation != null) {
            plainLocation.get();
        } else {
            throw new IllegalStateException("plainLocation is null. "
                  + "Make sure you call super.onStartCommand before attempting to getLocation");
        }
    }
}
