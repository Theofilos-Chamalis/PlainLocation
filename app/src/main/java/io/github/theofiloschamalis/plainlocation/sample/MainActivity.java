// Modified for Plain Location by Theofilos Chamalis. See NOTICE and LICENSE.
package io.github.theofiloschamalis.plainlocation.sample;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import io.github.theofiloschamalis.plainlocation.sample.activity.SampleActivity;
import io.github.theofiloschamalis.plainlocation.sample.fragment.SampleFragmentActivity;
import io.github.theofiloschamalis.plainlocation.sample.service.SampleServiceActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        findViewById(R.id.inActivity).setOnClickListener(view ->
              startActivity(new Intent(this, SampleActivity.class)));
        findViewById(R.id.inFragment).setOnClickListener(view ->
              startActivity(new Intent(this, SampleFragmentActivity.class)));
        findViewById(R.id.inService).setOnClickListener(view ->
              startActivity(new Intent(this, SampleServiceActivity.class)));
    }
}
