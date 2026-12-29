// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.sample.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;

import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.ProcessType;
import io.github.theofiloschamalis.plainlocation.sample.LocationDisplay;
import io.github.theofiloschamalis.plainlocation.sample.R;

public class SampleServiceActivity extends AppCompatActivity {

    private LocationDisplay display;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            switch (intent.getAction()) {
                case SampleService.ACTION_LOCATION_CHANGED:
                    display.onLocationChanged(
                          IntentCompat.getParcelableExtra(intent, SampleService.EXTRA_LOCATION, Location.class));
                    break;
                case SampleService.ACTION_LOCATION_FAILED:
                    display.onLocationFailed(intent.getIntExtra(SampleService.EXTRA_FAIL_TYPE, FailType.UNKNOWN));
                    break;
                case SampleService.ACTION_PROCESS_CHANGED:
                    display.onProcessTypeChanged(intent.getIntExtra(SampleService.EXTRA_PROCESS_TYPE,
                          ProcessType.GETTING_LOCATION_FROM_CUSTOM_PROVIDER));
                    break;
            }
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.location_display_layout);
        display = new LocationDisplay(findViewById(android.R.id.content));

        IntentFilter filter = new IntentFilter();
        filter.addAction(SampleService.ACTION_LOCATION_CHANGED);
        filter.addAction(SampleService.ACTION_LOCATION_FAILED);
        filter.addAction(SampleService.ACTION_PROCESS_CHANGED);
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED);

        startService(new Intent(this, SampleService.class));
    }

    @Override
    protected void onDestroy() {
        unregisterReceiver(receiver);
        super.onDestroy();
    }
}
