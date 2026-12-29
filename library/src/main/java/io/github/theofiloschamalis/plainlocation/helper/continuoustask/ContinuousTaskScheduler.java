// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.helper.continuoustask;

class ContinuousTaskScheduler {

    private final static long NONE = Long.MIN_VALUE;

    private final ContinuousTask task;

    private long startTime = NONE;
    private long remainingTime = NONE;
    private boolean isSet = false;

    ContinuousTaskScheduler(ContinuousTask task) {
        this.task = task;
    }

    boolean isSet() {
        return isSet;
    }

    void delayed(long delay) {
        if (isSet) release();
        remainingTime = delay;
        set(delay);
    }

    void onPause() {
        if (isSet) {
            release();
            remainingTime = Math.max(0, remainingTime - (task.getCurrentTime() - startTime));
        }
    }

    void onResume() {
        if (remainingTime != NONE) {
            set(remainingTime);
        }
    }

    void onStop() {
        release();
        clean();
    }

    void set(long delay) {
        if (!isSet) {
            startTime = task.getCurrentTime();
            task.schedule(delay);
            isSet = true;
        }
    }

    void release() {
        task.unregister();
        isSet = false;
    }

    void clean() {
        startTime = NONE;
        remainingTime = NONE;
        isSet = false;
    }
}
