// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.permissionprovider;

import java.util.Collections;
import java.util.Arrays;
import io.github.theofiloschamalis.plainlocation.listener.PermissionListener;
import android.content.pm.PackageManager;
import android.Manifest;
import android.content.Context;

import io.github.theofiloschamalis.plainlocation.fakes.FakePermissionProvider;
import io.github.theofiloschamalis.plainlocation.view.ContextProcessor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.mock;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

public class PermissionProviderTest {

    private static final String COARSE = Manifest.permission.ACCESS_COARSE_LOCATION;
    private static final String FINE = Manifest.permission.ACCESS_FINE_LOCATION;
    private static final String[] REQUIRED_PERMISSIONS = new String[]{"really_important_permission"};

    @Mock ContextProcessor contextProcessor;
    @Mock Context context;

    private FakePermissionProvider permissionProvider;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);

        permissionProvider = new FakePermissionProvider(REQUIRED_PERMISSIONS, null);
        permissionProvider.setContextProcessor(contextProcessor);
    }

    @Test
    public void creatingInstanceWithNoRequiredPermissionShouldThrowException() {
        assertThatThrownBy(() -> new FakePermissionProvider(new String[]{}, null))
              .isInstanceOf(IllegalStateException.class);
    }

    @Test
    public void whenThereIsNoContextHasPermissionShouldReturnFalse() {
        assertThat(permissionProvider.hasPermission()).isFalse();
    }

    @Test
    public void whenThereIsContextHasPermissionShouldReturnTrue() {
        when(contextProcessor.getContext()).thenReturn(context);
        permissionProvider.grantPermission(true);

        assertThat(permissionProvider.hasPermission()).isTrue();
    }

    @Test
    public void eitherLocationPermissionShouldBeEnoughWhenBothAreRequired() {
        PermissionProvider provider = new FakePermissionProvider(new String[]{COARSE, FINE, "other"}, null);

        assertThat(provider.isSufficient(Arrays.asList(COARSE, "other"))).isTrue();
        assertThat(provider.isSufficient(Arrays.asList(FINE, "other"))).isTrue();
        assertThat(provider.isSufficient(Collections.singletonList(COARSE))).isFalse();
        assertThat(provider.isSufficient(Collections.singletonList("other"))).isFalse();
        assertThat(provider.isSufficient(Collections.emptyList())).isFalse();
    }

    @Test
    public void approximateLocationShouldNotBeEnoughWhenOnlyPreciseIsRequired() {
        permissionProvider = new FakePermissionProvider(new String[]{FINE}, null) {
            @Override
            protected int checkSelfPermission(String permission) {
                return COARSE.equals(permission)
                      ? PackageManager.PERMISSION_GRANTED : PackageManager.PERMISSION_DENIED;
            }
        };
        permissionProvider.setContextProcessor(contextProcessor);
        when(contextProcessor.getContext()).thenReturn(context);

        assertThat(permissionProvider.hasPermission()).isFalse();
    }

    @Test
    public void requiredPermissionsShouldNotFollowChangesToTheCallersArray() {
        String[] permissions = {COARSE};
        permissionProvider = new FakePermissionProvider(permissions, null);

        permissions[0] = "changed";

        assertThat(permissionProvider.getRequiredPermissions()).containsExactly(COARSE);
    }

    @Test
    public void listenerShouldBeEmptyUntilSetAndAfterDestroy() {
        assertThat(permissionProvider.getPermissionListener()).isNull();

        permissionProvider.setPermissionListener(mock(PermissionListener.class));
        assertThat(permissionProvider.getPermissionListener()).isNotNull();

        permissionProvider.onDestroy();
        assertThat(permissionProvider.getPermissionListener()).isNull();
    }
}
