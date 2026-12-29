// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.configuration;

import io.github.theofiloschamalis.plainlocation.constants.ProviderType;
import io.github.theofiloschamalis.plainlocation.providers.dialogprovider.SimpleMessageDialogProvider;
import io.github.theofiloschamalis.plainlocation.fakes.MockDialogProvider;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class DefaultProviderConfigurationTest {

    private static final int SECOND = 1000;
    private static final int MINUTE = 60 * SECOND;

    @Test public void checkDefaultValues() {
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder().build();

        assertThat(configuration.requiredTimeInterval()).isEqualTo(5 * MINUTE);
        assertThat(configuration.requiredDistanceInterval()).isEqualTo(0);
        assertThat(configuration.acceptableAccuracy()).isEqualTo(5.0f);
        assertThat(configuration.acceptableTimePeriod()).isEqualTo(5 * MINUTE);
        assertThat(configuration.gpsWaitPeriod()).isEqualTo(20 * SECOND);
        assertThat(configuration.networkWaitPeriod()).isEqualTo(20 * SECOND);
        assertThat(configuration.gpsDialogProvider()).isNull();
    }

    @Test public void requiredTimeIntervalShouldThrowExceptionWhenNegative() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().requiredTimeInterval(-1))
              .isInstanceOf(IllegalArgumentException.class)
              .hasMessageStartingWith("requiredTimeInterval");
    }

    @Test public void requiredDistanceIntervalShouldThrowExceptionWhenNegative() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().requiredDistanceInterval(-1))
              .isInstanceOf(IllegalArgumentException.class)
              .hasMessageStartingWith("requiredDistanceInterval");
    }

    @Test public void acceptableAccuracyShouldThrowExceptionWhenNegative() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().acceptableAccuracy(-1))
              .isInstanceOf(IllegalArgumentException.class)
              .hasMessageStartingWith("acceptableAccuracy");
    }

    @Test public void acceptableTimePeriodShouldThrowExceptionWhenNegative() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().acceptableTimePeriod(-1))
              .isInstanceOf(IllegalArgumentException.class)
              .hasMessageStartingWith("acceptableTimePeriod");
    }

    @Test public void setWaitPeriodShouldThrowExceptionWhenNetworkWaitPeriodIsNegative() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().setWaitPeriod(ProviderType.NETWORK, -1))
              .isInstanceOf(IllegalArgumentException.class)
              .hasMessageStartingWith("waitPeriod");
    }

    @Test public void setWaitPeriodShouldThrowExceptionWhenGPSWaitPeriodIsNegative() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().setWaitPeriod(ProviderType.GPS, -1))
              .isInstanceOf(IllegalArgumentException.class)
              .hasMessageStartingWith("waitPeriod");
    }

    @Test public void setWaitPeriodShouldThrowExceptionWhenDefaultProvidersWaitPeriodIsNegative() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().setWaitPeriod(ProviderType.DEFAULT_PROVIDERS, -1))
              .isInstanceOf(IllegalArgumentException.class)
              .hasMessageStartingWith("waitPeriod");
    }

    @Test public void setWaitPeriodShouldThrowExceptionWhenGooglePlayServicesWaitPeriodIsSet() {
        assertThatThrownBy(() -> new DefaultProviderConfiguration.Builder().setWaitPeriod(ProviderType.GOOGLE_PLAY_SERVICES, 1))
              .isInstanceOf(IllegalStateException.class)
              .hasMessageStartingWith("GooglePlayServices");
    }

    @Test public void setWaitPeriodShouldSetPeriodsWhenDefaultProvidersIsSet() {
        DefaultProviderConfiguration providerConfiguration = new DefaultProviderConfiguration.Builder().setWaitPeriod(ProviderType.DEFAULT_PROVIDERS, 1).build();

        assertThat(providerConfiguration.gpsWaitPeriod()).isEqualTo(1);
        assertThat(providerConfiguration.networkWaitPeriod()).isEqualTo(1);
    }

    @Test public void whenGpsMessageAndDialogProviderNotSetAskForGPSEnableShouldReturnFalse() {
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder().build();
        assertThat(configuration.askForEnableGPS()).isFalse();
    }

    @Test public void whenGpsMessageSetAskForGPSEnableShouldReturnTrue() {
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder()
              .gpsMessage("some_text")
              .build();
        assertThat(configuration.askForEnableGPS()).isTrue();
    }

    @Test public void whenDialogProviderSetAskForGPSEnableShouldReturnTrue() {
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder()
              .gpsDialogProvider(new MockDialogProvider("some_text"))
              .build();
        assertThat(configuration.askForEnableGPS()).isTrue();
    }

    @Test public void whenGpsMessageIsEmptyAndDialogProviderIsNotSetThenDialogProviderShouldBeNull() {
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder().build();
        assertThat(configuration.gpsDialogProvider()).isNull();
    }

    @Test public void whenGpsMessageIsNotEmptyDefaultDialogProviderShouldBeSimple() {
        final String GPS_MESSAGE = "some_text";
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder()
              .gpsMessage(GPS_MESSAGE)
              .build();

        assertThat(configuration.gpsDialogProvider())
              .isNotNull()
              .isExactlyInstanceOf(SimpleMessageDialogProvider.class);
        assertThat(((SimpleMessageDialogProvider) configuration.gpsDialogProvider()).message()).isEqualTo(GPS_MESSAGE);
    }

    @Test public void whenDialogProviderIsSetMessageShouldBeIgnored() {
        final String GPS_MESSAGE = "some_text";
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder()
              .gpsMessage("ignored_message")
              .gpsDialogProvider(new MockDialogProvider(GPS_MESSAGE))
              .build();

        assertThat(configuration.gpsDialogProvider())
              .isNotNull()
              .isExactlyInstanceOf(MockDialogProvider.class);
        assertThat(((MockDialogProvider) configuration.gpsDialogProvider()).message()).isEqualTo(GPS_MESSAGE);
    }

    @Test public void clonesShouldShareSameInstances() {
        DefaultProviderConfiguration configuration = new DefaultProviderConfiguration.Builder()
              .gpsDialogProvider(new MockDialogProvider("some_text"))
              .build();

        DefaultProviderConfiguration firstClone = configuration.newBuilder().build();
        DefaultProviderConfiguration secondClone = configuration.newBuilder().build();

        assertThat(firstClone.requiredTimeInterval())
              .isEqualTo(secondClone.requiredTimeInterval())
              .isEqualTo(5 * MINUTE);
        assertThat(firstClone.requiredDistanceInterval())
              .isEqualTo(secondClone.requiredDistanceInterval())
              .isEqualTo(0);
        assertThat(firstClone.acceptableAccuracy())
              .isEqualTo(secondClone.acceptableAccuracy())
              .isEqualTo(5.0f);
        assertThat(firstClone.acceptableTimePeriod())
              .isEqualTo(secondClone.acceptableTimePeriod())
              .isEqualTo(5 * MINUTE);
        assertThat(firstClone.gpsWaitPeriod())
              .isEqualTo(secondClone.gpsWaitPeriod())
              .isEqualTo(20 * SECOND);
        assertThat(firstClone.networkWaitPeriod())
              .isEqualTo(secondClone.networkWaitPeriod())
              .isEqualTo(20 * SECOND);
        assertThat(firstClone.gpsDialogProvider())
              .isEqualTo(secondClone.gpsDialogProvider())
              .isNotNull()
              .isExactlyInstanceOf(MockDialogProvider.class);
    }

}
