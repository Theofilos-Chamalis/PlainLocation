// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.configuration;

import io.github.theofiloschamalis.plainlocation.providers.permissionprovider.DefaultPermissionProvider;
import io.github.theofiloschamalis.plainlocation.providers.permissionprovider.StubPermissionProvider;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class LocationConfigurationTest {

    @Test public void whenNoProviderConfigurationIsSetBuildShouldThrowException() {
        assertThatThrownBy(() -> new LocationConfiguration.Builder().build())
              .isInstanceOf(IllegalStateException.class)
              .hasMessageContaining("GooglePlayServicesConfiguration and DefaultProviderConfiguration");
    }

    @Test public void checkDefaultValues() {
        LocationConfiguration configuration = getConfiguration();
        assertThat(configuration.keepTracking()).isFalse();
    }

    @Test public void whenNoPermissionConfigurationIsSetDefaultConfigurationShouldContainStubProvider() {
        LocationConfiguration configuration = getConfiguration();

        assertThat(configuration.permissionConfiguration()).isNotNull();
        assertThat(configuration.permissionConfiguration().permissionProvider())
              .isNotNull()
              .isExactlyInstanceOf(StubPermissionProvider.class);
    }

    @Test public void clonesShouldShareSameInstances() {
        LocationConfiguration configuration = getConfiguration();

        LocationConfiguration firstClone = configuration.newBuilder().build();
        LocationConfiguration secondClone = configuration.newBuilder().build();

        assertThat(firstClone.keepTracking())
              .isEqualTo(secondClone.keepTracking())
              .isFalse();
        assertThat(firstClone.permissionConfiguration())
              .isEqualTo(secondClone.permissionConfiguration())
              .isNotNull();
        assertThat(firstClone.defaultProviderConfiguration())
              .isEqualTo(secondClone.defaultProviderConfiguration())
              .isNotNull();
        assertThat(firstClone.googlePlayServicesConfiguration())
              .isEqualTo(secondClone.googlePlayServicesConfiguration())
              .isNotNull();
    }

    @Test public void clonedConfigurationIsIndependent() {
        LocationConfiguration configuration = getConfiguration();
        LocationConfiguration clone = configuration.newBuilder()
              .askForPermission(new PermissionConfiguration.Builder().build())
              .build();

        assertThat(configuration.permissionConfiguration())
              .isNotEqualTo(clone.permissionConfiguration());
        assertThat(configuration.permissionConfiguration().permissionProvider())
              .isNotNull()
              .isExactlyInstanceOf(StubPermissionProvider.class);
        assertThat(clone.permissionConfiguration().permissionProvider())
              .isNotNull()
              .isExactlyInstanceOf(DefaultPermissionProvider.class);
    }

    private LocationConfiguration getConfiguration() {
        return new LocationConfiguration.Builder()
              .useDefaultProviders(new DefaultProviderConfiguration.Builder().build())
              .useGooglePlayServices(new GooglePlayServicesConfiguration.Builder().build())
              .build();
    }

}
