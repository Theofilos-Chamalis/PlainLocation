// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.permissionprovider;

import android.app.Dialog;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.theofiloschamalis.plainlocation.constants.RequestCode;
import io.github.theofiloschamalis.plainlocation.helper.LogUtils;
import io.github.theofiloschamalis.plainlocation.listener.DialogListener;
import io.github.theofiloschamalis.plainlocation.providers.dialogprovider.DialogProvider;

import java.util.ArrayList;
import java.util.List;

public class DefaultPermissionProvider extends PermissionProvider implements DialogListener {

    private PermissionCompatSource permissionCompatSource;
    private Dialog rationaleDialog;

    public DefaultPermissionProvider(String[] requiredPermissions, @Nullable DialogProvider dialogProvider) {
        super(requiredPermissions, dialogProvider);
    }

    @Override
    public boolean requestPermissions() {
        if (getActivity() == null) {
            LogUtils.logI("Cannot ask for permissions, "
                  + "because DefaultPermissionProvider doesn't contain an Activity instance.");
            return false;
        }

        if (shouldShowRequestPermissionRationale()) {
            dismissRationaleDialog();
            getDialogProvider().setDialogListener(this);
            rationaleDialog = getDialogProvider().getDialog(getActivity());
            rationaleDialog.show();
        } else {
            executePermissionsRequest();
        }

        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == RequestCode.RUNTIME_PERMISSION) {
            List<String> granted = new ArrayList<>();
            // A cancelled request can return empty arrays.
            if (permissions != null && permissions.length == grantResults.length) {
                for (int i = 0; i < permissions.length; i++) {
                    if (grantResults[i] == PackageManager.PERMISSION_GRANTED) granted.add(permissions[i]);
                }
            }

            if (!isSufficient(granted)) {
                LogUtils.logI("User denied some of required permissions, task will be aborted!");
                if (getPermissionListener() != null) getPermissionListener().onPermissionsDenied();
            } else {
                LogUtils.logI("We got all required permission!");
                if (getPermissionListener() != null) getPermissionListener().onPermissionsGranted();
            }
        }
    }

    @Override
    public boolean isDialogShowing() {
        return rationaleDialog != null && rationaleDialog.isShowing();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        dismissRationaleDialog();
    }

    private void dismissRationaleDialog() {
        if (isDialogShowing()) rationaleDialog.dismiss();
        rationaleDialog = null;
    }

    @Override
    public void onPositiveButtonClick() {
        executePermissionsRequest();
    }

    @Override
    public void onNegativeButtonClick() {
        LogUtils.logI("User didn't even let us to ask for permission!");
        if (getPermissionListener() != null) getPermissionListener().onPermissionsDenied();
    }

    boolean shouldShowRequestPermissionRationale() {
        boolean shouldShowRationale = false;
        for (String permission : getRequiredPermissions()) {
            shouldShowRationale = shouldShowRationale || checkRationaleForPermission(permission);
        }

        LogUtils.logI(shouldShowRationale
              ? "Required permissions need a rationale." : "Required permissions need no rationale.");

        return shouldShowRationale && getActivity() != null && getDialogProvider() != null;
    }

    boolean checkRationaleForPermission(String permission) {
        if (getFragment() != null) {
            return getPermissionCompatSource().shouldShowRequestPermissionRationale(getFragment(), permission);
        } else if (getActivity() != null) {
            return getPermissionCompatSource().shouldShowRequestPermissionRationale(getActivity(), permission);
        } else {
            return false;
        }
    }

    void executePermissionsRequest() {
        LogUtils.logI("Asking for Runtime Permissions...");
        if (getFragment() != null) {
            getPermissionCompatSource().requestPermissions(getFragment(),
                  getRequiredPermissions(), RequestCode.RUNTIME_PERMISSION);
        } else if (getActivity() != null) {
            getPermissionCompatSource().requestPermissions(getActivity(),
                  getRequiredPermissions(), RequestCode.RUNTIME_PERMISSION);
        } else {
            LogUtils.logE("Something went wrong requesting for permissions.");
            if (getPermissionListener() != null) getPermissionListener().onPermissionsDenied();
        }
    }

    // For test purposes
    void setPermissionCompatSource(PermissionCompatSource permissionCompatSource) {
        this.permissionCompatSource = permissionCompatSource;
    }

    protected PermissionCompatSource getPermissionCompatSource() {
        if (permissionCompatSource == null) {
            permissionCompatSource = new PermissionCompatSource();
        }
        return permissionCompatSource;
    }

}
