// Copyright 2026 Theofilos Chamalis. Licensed under the Apache License 2.0. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.locationprovider;

import android.location.Location;

import io.github.theofiloschamalis.plainlocation.configuration.LocationConfiguration;
import io.github.theofiloschamalis.plainlocation.helper.continuoustask.ContinuousTask;
import io.github.theofiloschamalis.plainlocation.listener.LocationListener;
import io.github.theofiloschamalis.plainlocation.view.ContextProcessor;

import org.junit.jupiter.api.Test;

import java.lang.ref.WeakReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LocationProviderTest {

    private final DispatcherLocationProvider provider = new DispatcherLocationProvider();

    @Test
    public void listenerShouldSurviveGarbageCollectionUntilDestroyed() throws Exception {
        WeakReference<LocationListener> listener = configureWithUnreferencedListener();
        collectGarbage(listener);
        assertThat(listener.get()).isNotNull();

        provider.onDestroy();
        collectGarbage(listener);
        assertThat(listener.get()).isNull();
    }

    private WeakReference<LocationListener> configureWithUnreferencedListener() {
        LocationListener listener = new LocationListener() {
            @Override
            public void onLocationChanged(Location location) {
            }

            @Override
            public void onLocationFailed(int type) {
            }
        };
        DispatcherLocationSource source = mock(DispatcherLocationSource.class);
        when(source.gpServicesSwitchTask()).thenReturn(mock(ContinuousTask.class));
        provider.setDispatcherLocationSource(source);
        provider.configure(mock(ContextProcessor.class), mock(LocationConfiguration.class), listener);
        return new WeakReference<>(listener);
    }

    private static void collectGarbage(WeakReference<?> reference) throws InterruptedException {
        for (int i = 0; i < 20 && reference.get() != null; i++) {
            System.gc();
            Thread.sleep(10);
        }
    }
}
