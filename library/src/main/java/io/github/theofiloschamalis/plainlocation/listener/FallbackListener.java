// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.listener;

public interface FallbackListener {
    void onFallback();

    /**
     * Called when the provider has a result, so its timeout is no longer needed
     */
    default void onWaitingEnded() {
    }
}
