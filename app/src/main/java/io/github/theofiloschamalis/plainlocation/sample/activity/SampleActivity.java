// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.sample.activity;

import android.location.Location;
import android.os.Bundle;

import io.github.theofiloschamalis.plainlocation.base.LocationBaseActivity;
import io.github.theofiloschamalis.plainlocation.configuration.Configurations;
import io.github.theofiloschamalis.plainlocation.configuration.LocationConfiguration;
import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.ProcessType;
import io.github.theofiloschamalis.plainlocation.sample.LocationDisplay;
import io.github.theofiloschamalis.plainlocation.sample.R;

public class SampleActivity extends LocationBaseActivity {

    private LocationDisplay display;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.location_display_layout);
        display = new LocationDisplay(findViewById(android.R.id.content));
        getLocation();
    }

    @Override
    public LocationConfiguration getLocationConfiguration() {
        return Configurations.defaultConfiguration(
              getString(R.string.location_rationale), getString(R.string.enable_gps));
    }

    @Override
    public void onLocationChanged(Location location) {
        display.onLocationChanged(location);
    }

    @Override
    public void onLocationFailed(@FailType int failType) {
        display.onLocationFailed(failType);
    }

    @Override
    public void onProcessTypeChanged(@ProcessType int processType) {
        display.onProcessTypeChanged(processType);
    }
}
