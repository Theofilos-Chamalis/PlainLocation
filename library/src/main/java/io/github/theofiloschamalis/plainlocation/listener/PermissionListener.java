// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.listener;

public interface PermissionListener {

    /**
     * Notify when user is granted all required permissions
     */
    void onPermissionsGranted();

    /**
     * Notify when user is denied any one of required permissions
     */
    void onPermissionsDenied();
}
