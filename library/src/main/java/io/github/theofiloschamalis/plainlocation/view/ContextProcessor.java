// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.view;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.lang.ref.WeakReference;

public class ContextProcessor {

    private final Context applicationContext;
    private WeakReference<Activity> weakActivity;
    private WeakReference<Fragment> weakFragment;

    public ContextProcessor(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("ContextProcessor needs a context.");
        }

        // It is null only while the application itself is still being created.
        Context application = context.getApplicationContext();
        applicationContext = application != null ? application : context;
        weakActivity = new WeakReference<>(null);
        weakFragment = new WeakReference<>(null);
    }

    /**
     * In order to use in Activity or Service
     */
    public ContextProcessor setActivity(Activity activity) {
        weakActivity = new WeakReference<>(activity);
        weakFragment = new WeakReference<>(null);
        return this;
    }

    /**
     * In order to use in Fragment
     */
    public ContextProcessor setFragment(Fragment fragment) {
        weakActivity = new WeakReference<>(null);
        weakFragment = new WeakReference<>(fragment);
        return this;
    }

    @Nullable
    public Fragment getFragment() {
        return weakFragment.get();
    }

    @Nullable
    public Activity getActivity() {
        if (weakActivity.get() != null) return weakActivity.get();
        if (weakFragment.get() != null && weakFragment.get().getActivity() != null) return weakFragment.get().getActivity();
        return null;
    }

    public Context getContext() {
        return applicationContext;
    }
}
