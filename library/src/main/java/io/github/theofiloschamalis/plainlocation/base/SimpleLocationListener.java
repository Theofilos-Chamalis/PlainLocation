// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.base;

import io.github.theofiloschamalis.plainlocation.listener.LocationListener;

/**
 * Kept for source and binary compatibility. {@linkplain LocationListener} now has empty defaults for its optional
 * callbacks, so new code can implement it directly.
 */
public abstract class SimpleLocationListener implements LocationListener {
}
