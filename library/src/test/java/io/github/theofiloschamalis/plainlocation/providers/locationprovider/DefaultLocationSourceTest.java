// Copyright 2026 Theofilos Chamalis. Licensed under the Apache License 2.0. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.locationprovider;

import android.content.Context;
import android.location.Location;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class DefaultLocationSourceTest {

    private static final long NOW = TimeUnit.HOURS.toNanos(5);
    private static final long PERIOD = 1000;
    private static final float ACCURACY = 5;

    private final Location location = mock(Location.class);
    private final DefaultLocationSource source = new DefaultLocationSource(mock(Context.class), null, null) {
        @Override
        long getElapsedRealtimeNanos() {
            return NOW;
        }
    };

    @BeforeEach
    public void setUp() {
        when(location.hasAccuracy()).thenReturn(true);
        when(location.getAccuracy()).thenReturn(ACCURACY);
        when(location.getElapsedRealtimeNanos()).thenReturn(NOW - TimeUnit.MILLISECONDS.toNanos(PERIOD));
    }

    @Test
    public void recentAndAccurateLocationShouldBeSufficientWhateverTheWallClockSays() {
        when(location.getTime()).thenReturn(0L);

        assertThat(source.isLocationSufficient(location, PERIOD, ACCURACY)).isTrue();
        assertThat(source.isLocationSufficient(location, Long.MAX_VALUE, ACCURACY)).isTrue();
    }

    @Test
    public void oldLocationShouldNotBeSufficientWhateverTheWallClockSays() {
        when(location.getTime()).thenReturn(Long.MAX_VALUE);

        assertThat(source.isLocationSufficient(location, PERIOD - 1, ACCURACY)).isFalse();
    }

    @Test
    public void inaccurateLocationShouldNotBeSufficient() {
        assertThat(source.isLocationSufficient(location, PERIOD, ACCURACY - 1)).isFalse();
    }

    @Test
    public void missingLocationOrAccuracyShouldNotBeSufficient() {
        when(location.hasAccuracy()).thenReturn(false);
        when(location.getAccuracy()).thenReturn(0F);

        assertThat(source.isLocationSufficient(location, PERIOD, ACCURACY)).isFalse();
        assertThat(source.isLocationSufficient(null, PERIOD, ACCURACY)).isFalse();
    }
}
