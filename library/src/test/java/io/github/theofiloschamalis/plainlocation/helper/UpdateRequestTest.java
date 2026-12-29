// Copyright 2026 Theofilos Chamalis. Licensed under the Apache License 2.0. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.helper;

import android.location.LocationListener;
import android.location.LocationManager;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

public class UpdateRequestTest {

    private final LocationManager locationManager = mock(LocationManager.class);
    private final LocationListener listener = mock(LocationListener.class);
    private final UpdateRequest request = new UpdateRequest(locationManager, listener);

    @Test
    public void unusedRequestShouldNotCallTheSystem() {
        request.run();
        request.release();

        verifyNoInteractions(locationManager);
    }

    @Test
    public void activeRequestShouldBeRegisteredAndRemovedOnce() {
        request.run(LocationManager.GPS_PROVIDER, 1, 2);
        request.run();
        request.release();
        request.release();

        verify(locationManager).requestLocationUpdates(LocationManager.GPS_PROVIDER, 1L, 2F, listener);
        verify(locationManager).removeUpdates(listener);
    }

    @Test
    public void releasedRequestShouldRunAgain() {
        request.run(LocationManager.GPS_PROVIDER, 1, 2);
        request.release();
        request.run();

        verify(locationManager, times(2)).requestLocationUpdates(LocationManager.GPS_PROVIDER, 1L, 2F, listener);
    }
}
