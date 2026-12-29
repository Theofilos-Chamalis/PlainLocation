// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation;

import android.content.Intent;

import io.github.theofiloschamalis.plainlocation.PlainLocation.Builder;
import io.github.theofiloschamalis.plainlocation.configuration.LocationConfiguration;
import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.ProcessType;
import io.github.theofiloschamalis.plainlocation.listener.LocationListener;
import io.github.theofiloschamalis.plainlocation.providers.locationprovider.DispatcherLocationProvider;
import io.github.theofiloschamalis.plainlocation.providers.locationprovider.LocationProvider;
import io.github.theofiloschamalis.plainlocation.providers.permissionprovider.PermissionProvider;
import io.github.theofiloschamalis.plainlocation.view.ContextProcessor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.never;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PlainLocationTest {

    @Mock ContextProcessor contextProcessor;
    @Mock LocationListener locationListener;
    @Mock LocationProvider locationProvider;
    @Mock PermissionProvider permissionProvider;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    LocationConfiguration locationConfiguration;

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        when(locationConfiguration.permissionConfiguration().permissionProvider()).thenReturn(permissionProvider);
    }

    @Test public void buildingWithoutContextProcessorShouldThrowException() {
        assertThatThrownBy(() -> new Builder(((ContextProcessor) null))
                .locationProvider(locationProvider)
                .notify(locationListener)
                .build())
              .isInstanceOf(IllegalStateException.class);
    }

    // region Build Tests
    @Test public void buildingWithoutConfigurationShouldThrowException() {
        assertThatThrownBy(() -> new PlainLocation.Builder(contextProcessor)
              .locationProvider(locationProvider)
              .notify(locationListener)
              .build())
              .isInstanceOf(IllegalStateException.class);
    }

    @Test public void buildingWithoutProviderShouldUseDispatcherLocationProvider() {
        PlainLocation plainLocation = new Builder(contextProcessor)
              .configuration(locationConfiguration)
              .notify(locationListener)
              .build();

        assertThat(plainLocation.activeProvider())
              .isNotNull()
              .isExactlyInstanceOf(DispatcherLocationProvider.class);
    }

    @Test public void buildingShouldCallConfigureAndSetListenerOnProvider() {
        buildPlainLocation();

        verify(locationProvider).configure(contextProcessor, locationConfiguration, locationListener);
    }

    @Test public void buildingShouldSetContextProcessorAndListenerToPermissionListener() {
        PlainLocation plainLocation = buildPlainLocation();

        verify(permissionProvider).setContextProcessor(contextProcessor);
        verify(permissionProvider).setPermissionListener(plainLocation);
    }
    // endregion

    // region Redirect Tests
    @Test public void whenOnPauseShouldRedirectToLocationProvider() {
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.onPause();

        verify(locationProvider).onPause();
    }

    @Test public void whenOnResumeShouldRedirectToLocationProvider() {
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.onResume();

        verify(locationProvider).onResume();
    }

    @Test public void whenOnDestroyShouldRedirectToLocationProvider() {
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.onDestroy();

        verify(locationProvider).onDestroy();
    }

    @Test public void whenCancelShouldRedirectToLocationProvider() {
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.cancel();

        verify(locationProvider).cancel();
    }

    @Test public void whenOnActivityResultShouldRedirectToLocationProvider() {
        PlainLocation plainLocation = buildPlainLocation();
        int requestCode = 1;
        int resultCode = 2;
        Intent data = new Intent();

        plainLocation.onActivityResult(requestCode, resultCode, data);

        verify(locationProvider).onActivityResult(eq(requestCode), eq(resultCode), eq(data));
    }

    @Test public void whenOnRequestPermissionsResultShouldRedirectToPermissionProvider() {
        PlainLocation plainLocation = buildPlainLocation();
        int requestCode = 1;
        String[] permissions = new String[1];
        int[] grantResults = new int[1];

        plainLocation.onRequestPermissionsResult(requestCode, permissions, grantResults);

        verify(permissionProvider).onRequestPermissionsResult(eq(requestCode), eq(permissions), eq(grantResults));
    }

    @Test public void whenGetShouldRedirectToLocationProviderWhenPermissionIsGranted() {
        when(permissionProvider.hasPermission()).thenReturn(true);
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.get();

        verify(locationProvider).get();
    }
    // endregion

    // region Retrieve Tests
    @Test public void isWaitingForLocationShouldRetrieveFromLocationProvider() {
        when(locationProvider.isWaiting()).thenReturn(true);
        PlainLocation plainLocation = buildPlainLocation();

        assertThat(plainLocation.isWaitingForLocation()).isTrue();
        verify(locationProvider).isWaiting();
    }

    @Test public void isAnyDialogShowingShouldRetrieveFromLocationProvider() {
        when(locationProvider.isDialogShowing()).thenReturn(true);
        PlainLocation plainLocation = buildPlainLocation();

        assertThat(plainLocation.isAnyDialogShowing()).isTrue();
        verify(locationProvider).isDialogShowing();
    }
    // endregion

    @Test public void whenGetCalledShouldStartPermissionRequest() {
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.get();

        verify(permissionProvider).hasPermission();
        verify(permissionProvider).requestPermissions();
    }

    @Test public void whenRequestPermissionsAreAlreadyGrantedShouldNotifyListenerWithTrue() {
        when(permissionProvider.hasPermission()).thenReturn(true);
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.askForPermission();

        verify(locationListener).onPermissionGranted(eq(true));
    }

    @Test public void whenRequestedPermissionsAreGrantedShouldNotifyListenerWithFalse() {
        PlainLocation plainLocation = buildPlainLocation();
        when(permissionProvider.getPermissionListener()).thenReturn(plainLocation);

        permissionProvider.getPermissionListener().onPermissionsGranted();

        verify(locationListener).onPermissionGranted(eq(false));
    }

    @Test public void whenRequestedPermissionsAreDeniedShouldCallFailOnListener() {
        PlainLocation plainLocation = buildPlainLocation();
        when(permissionProvider.getPermissionListener()).thenReturn(plainLocation);

        permissionProvider.getPermissionListener().onPermissionsDenied();

        //noinspection WrongConstant
        verify(locationListener).onLocationFailed(eq(FailType.PERMISSION_DENIED));
    }

    @Test public void whenAskForPermissionShouldNotifyListenerWithProcessTypeChanged() {
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.askForPermission();

        //noinspection WrongConstant
        verify(locationListener).onProcessTypeChanged(eq(ProcessType.ASKING_PERMISSIONS));
    }

    @Test public void whenRequestingPermissionIsNotPossibleThenItShouldFail() {
        when(permissionProvider.requestPermissions()).thenReturn(false);
        PlainLocation plainLocation = buildPlainLocation();

        plainLocation.askForPermission();

        //noinspection WrongConstant
        verify(locationListener).onLocationFailed(eq(FailType.PERMISSION_DENIED));
    }

    private PlainLocation buildPlainLocation() {
        return new Builder(contextProcessor)
              .locationProvider(locationProvider)
              .configuration(locationConfiguration)
              .notify(locationListener)
              .build();
    }

    @Test public void whenOnDestroyShouldReleaseOnlyItsOwnPermissionProvider() {
        PlainLocation first = buildPlainLocation();
        PlainLocation second = buildPlainLocation();
        when(permissionProvider.getPermissionListener()).thenReturn(second);

        first.onDestroy();
        verify(permissionProvider, never()).onDestroy();

        second.onDestroy();
        verify(permissionProvider).onDestroy();
    }

    @Test public void isAnyDialogShowingShouldIncludeThePermissionRationale() {
        when(permissionProvider.isDialogShowing()).thenReturn(true);

        assertThat(buildPlainLocation().isAnyDialogShowing()).isTrue();
    }
}
