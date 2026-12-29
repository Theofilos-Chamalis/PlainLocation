// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.providers.dialogprovider;

import android.app.Dialog;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.theofiloschamalis.plainlocation.listener.DialogListener;
import io.github.theofiloschamalis.plainlocation.providers.permissionprovider.DefaultPermissionProvider;

import java.lang.ref.WeakReference;

public abstract class DialogProvider {

    private WeakReference<DialogListener> weakDialogListener = new WeakReference<>(null);

    /**
     * Create a dialog object on given context
     *
     * @param context in which the dialog should run
     * @return dialog object to display
     */
    public abstract Dialog getDialog(@NonNull Context context);

    /**
     * Sets a {@linkplain DialogListener} to provide pre-defined actions to the component which uses this dialog
     *
     * This method will be called by {@linkplain DefaultPermissionProvider} internally, if it is in use.
     *
     * @param dialogListener will be used to notify on specific actions
     */
    public void setDialogListener(@Nullable DialogListener dialogListener) {
        this.weakDialogListener = new WeakReference<>(dialogListener);
    }

    @Nullable public DialogListener getDialogListener() {
        return weakDialogListener.get();
    }
}
