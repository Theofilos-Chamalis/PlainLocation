// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.configuration;

import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.Priority;
import io.github.theofiloschamalis.plainlocation.configuration.GooglePlayServicesConfiguration.Builder;

import org.hamcrest.CoreMatchers;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;

import static org.assertj.core.api.Assertions.assertThat;

public class GooglePlayServicesConfigurationTest {

    private static final int SECOND = 1000;
    private static final int MINUTE = 60 * SECOND;

    @Rule public ExpectedException expectedException = ExpectedException.none();

    @Test public void checkDefaultValues() {
        GooglePlayServicesConfiguration configuration = new GooglePlayServicesConfiguration.Builder().build();
        LocationRequest request = configuration.locationRequest();
        assertThat(request.getPriority()).isEqualTo(Priority.PRIORITY_BALANCED_POWER_ACCURACY);
        assertThat(request.getIntervalMillis()).isEqualTo(5 * MINUTE);
        assertThat(request.getMinUpdateIntervalMillis()).isEqualTo(MINUTE);
        assertThat(configuration.fallbackToDefault()).isTrue();
        assertThat(configuration.askForGooglePlayServices()).isFalse();
        assertThat(configuration.askForSettingsApi()).isTrue();
        assertThat(configuration.failOnSettingsApiSuspended()).isFalse();
        assertThat(configuration.ignoreLastKnowLocation()).isFalse();
        assertThat(configuration.googlePlayServicesWaitPeriod()).isEqualTo(20 * SECOND);
    }

    @Test public void setWaitPeriodShouldThrowExceptionWhenGooglePlayServicesWaitPeriodIsSet() {
        expectedException.expect(IllegalArgumentException.class);
        expectedException.expectMessage(CoreMatchers.startsWith("waitPeriod"));

        new GooglePlayServicesConfiguration.Builder().setWaitPeriod(-1);
    }

    @Test public void clonesShouldShareSameInstances() {
        GooglePlayServicesConfiguration configuration = new Builder().build();

        GooglePlayServicesConfiguration firstClone = configuration.newBuilder().build();
        GooglePlayServicesConfiguration secondClone = configuration.newBuilder().build();

        assertThat(firstClone.locationRequest())
              .isSameAs(secondClone.locationRequest())
              .isSameAs(configuration.locationRequest());
        assertThat(firstClone.askForGooglePlayServices())
              .isEqualTo(secondClone.askForGooglePlayServices())
              .isFalse();
        assertThat(firstClone.askForSettingsApi())
              .isEqualTo(secondClone.askForSettingsApi())
              .isTrue();
        assertThat(firstClone.failOnSettingsApiSuspended())
              .isEqualTo(secondClone.failOnSettingsApiSuspended())
              .isFalse();
        assertThat(firstClone.ignoreLastKnowLocation())
              .isEqualTo(secondClone.ignoreLastKnowLocation())
              .isFalse();
        assertThat(firstClone.googlePlayServicesWaitPeriod())
              .isEqualTo(secondClone.googlePlayServicesWaitPeriod())
              .isEqualTo(20 * SECOND);
    }
}
