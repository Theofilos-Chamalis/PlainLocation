// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.sample.fragment;

import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import io.github.theofiloschamalis.plainlocation.base.LocationBaseFragment;
import io.github.theofiloschamalis.plainlocation.configuration.Configurations;
import io.github.theofiloschamalis.plainlocation.configuration.LocationConfiguration;
import io.github.theofiloschamalis.plainlocation.constants.FailType;
import io.github.theofiloschamalis.plainlocation.constants.ProcessType;
import io.github.theofiloschamalis.plainlocation.sample.LocationDisplay;
import io.github.theofiloschamalis.plainlocation.sample.R;

public class SampleFragment extends LocationBaseFragment {

    private LocationDisplay display;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
          @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.location_display_layout, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        display = new LocationDisplay(view);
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
