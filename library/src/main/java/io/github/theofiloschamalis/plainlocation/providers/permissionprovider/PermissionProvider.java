// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.permissionprovider;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.annotation.CallSuper;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import io.github.theofiloschamalis.plainlocation.PlainLocation;
import io.github.theofiloschamalis.plainlocation.helper.LogUtils;
import io.github.theofiloschamalis.plainlocation.listener.PermissionListener;
import io.github.theofiloschamalis.plainlocation.providers.dialogprovider.DialogProvider;
import io.github.theofiloschamalis.plainlocation.view.ContextProcessor;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

public abstract class PermissionProvider {

    @Nullable private ContextProcessor contextProcessor;
    private WeakReference<PermissionListener> weakPermissionListener = new WeakReference<>(null);
    private final String[] requiredPermissions;
    private final DialogProvider rationalDialogProvider;

    /**
     * This class is responsible to get required permissions, and notify {@linkplain PlainLocation}.
     *
     * @param requiredPermissions are required, setting this field empty will {@throws IllegalStateException}
     * @param rationaleDialogProvider will be used to display rationale dialog when it is necessary. If this field is set
     * to null, then rationale dialog will not be displayed to user at all.
     */
    public PermissionProvider(String[] requiredPermissions, @Nullable DialogProvider rationaleDialogProvider) {
        if (requiredPermissions == null || requiredPermissions.length == 0) {
            throw new IllegalStateException("You cannot create PermissionProvider without any permission required.");
        }

        this.requiredPermissions = requiredPermissions.clone();
        this.rationalDialogProvider = rationaleDialogProvider;
    }

    /**
     * Return true if it is possible to ask permission, false otherwise
     */
    public abstract boolean requestPermissions();

    /**
     * This method needs to be called when permission results are received
     */
    public abstract void onRequestPermissionsResult(int requestCode,
          @Nullable String[] permissions, @NonNull int[] grantResults);

    public String[] getRequiredPermissions() {
        return requiredPermissions;
    }

    @Nullable public DialogProvider getDialogProvider() {
        return rationalDialogProvider;
    }

    @Nullable public PermissionListener getPermissionListener() {
        return weakPermissionListener.get();
    }

    @Nullable protected Context getContext() {
        return contextProcessor == null ? null : contextProcessor.getContext();
    }

    @Nullable protected Activity getActivity() {
        return contextProcessor == null ? null : contextProcessor.getActivity();
    }

    @Nullable protected Fragment getFragment() {
        return contextProcessor == null ? null : contextProcessor.getFragment();
    }

    /**
     * This will be set internally by {@linkplain PlainLocation} before any call is executed on PermissionProvider
     */
    @CallSuper
    public void setContextProcessor(ContextProcessor contextProcessor) {
        this.contextProcessor = contextProcessor;
    }

    /**
     * This will be set internally by {@linkplain PlainLocation} before any call is executed on PermissionProvider
     */
    @CallSuper public void setPermissionListener(PermissionListener permissionListener) {
        this.weakPermissionListener = new WeakReference<>(permissionListener);
    }

    /**
     * Returns whether a dialog opened by this provider is currently visible
     */
    public boolean isDialogShowing() {
        return false;
    }

    /**
     * Called when the {@linkplain PlainLocation} using this provider is destroyed.
     * Override it to close anything that belongs to the host.
     */
    @CallSuper
    public void onDestroy() {
        weakPermissionListener.clear();
    }

    /**
     * Return true if the granted permissions are enough to request a location, false otherwise.
     * When both location permissions are required, either one is enough,
     * because people can choose to share only their approximate location.
     */
    public boolean hasPermission() {
        if (getContext() == null) {
            LogUtils.logE("Couldn't check whether permissions are granted or not "
                  + "because of PermissionProvider doesn't contain any context.");
            return false;
        }

        List<String> granted = new ArrayList<>();
        for (String permission : getRequiredPermissions()) {
            if (checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED) {
                granted.add(permission);
            }
        }
        return isSufficient(granted);
    }

    boolean isSufficient(List<String> granted) {
        boolean hasLocation = granted.contains(Manifest.permission.ACCESS_FINE_LOCATION)
              || granted.contains(Manifest.permission.ACCESS_COARSE_LOCATION);
        for (String permission : getRequiredPermissions()) {
            boolean isGranted = granted.contains(permission) || (hasLocation && isLocationPermission(permission));
            if (!isGranted) return false;
        }
        return true;
    }

    private static boolean isLocationPermission(String permission) {
        return Manifest.permission.ACCESS_FINE_LOCATION.equals(permission)
              || Manifest.permission.ACCESS_COARSE_LOCATION.equals(permission);
    }

    // For test purposes
    protected int checkSelfPermission(String permission) {
        return ContextCompat.checkSelfPermission(getContext(), permission);
    }
}
