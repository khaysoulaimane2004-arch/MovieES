package com.example.moviesool;

import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * SettingsActivity — lets users configure:
 *  • Content Mask (blur / blackout adult images)
 *  • Safe Mode (hide adult content entirely)
 *  • Mask Level (blur vs blackout)
 */
public class SettingsActivity extends AppCompatActivity {

    private ContentMaskManager maskManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.settingsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("⚙️ Settings");
        }

        maskManager = new ContentMaskManager(this);

        // ── Content Mask switch ────────────────────────────────────────────
        MaterialSwitch maskSwitch = findViewById(R.id.switchContentMask);
        maskSwitch.setChecked(maskManager.isMaskEnabled());
        maskSwitch.setOnCheckedChangeListener((btn, isChecked) -> {
            maskManager.setMaskEnabled(isChecked);
            String msg = isChecked
                    ? "🛡️ Content mask enabled — bad scenes will be " + maskManager.getMaskLevelLabel() + "ed"
                    : "Content mask disabled";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        });

        // ── Safe Mode switch ───────────────────────────────────────────────
        MaterialSwitch safeModeSwitch = findViewById(R.id.switchSafeMode);
        safeModeSwitch.setChecked(maskManager.isSafeModeEnabled());
        safeModeSwitch.setOnCheckedChangeListener((btn, isChecked) -> {
            maskManager.setSafeModeEnabled(isChecked);
            Toast.makeText(this,
                    isChecked ? "✅ Safe Mode ON — adult movies hidden"
                              : "Safe Mode OFF",
                    Toast.LENGTH_SHORT).show();
        });

        // ── Mask level radio group ─────────────────────────────────────────
        RadioGroup maskLevelGroup = findViewById(R.id.radioMaskLevel);
        switch (maskManager.getMaskLevel()) {
            case ContentMaskManager.LEVEL_BLUR:
                maskLevelGroup.check(R.id.radioBlur); break;
            case ContentMaskManager.LEVEL_BLACKOUT:
                maskLevelGroup.check(R.id.radioBlackout); break;
            default:
                maskLevelGroup.check(R.id.radioOff); break;
        }
        maskLevelGroup.setOnCheckedChangeListener((group, checkedId) -> {
            int level;
            if (checkedId == R.id.radioBlur) {
                level = ContentMaskManager.LEVEL_BLUR;
            } else if (checkedId == R.id.radioBlackout) {
                level = ContentMaskManager.LEVEL_BLACKOUT;
            } else {
                level = ContentMaskManager.LEVEL_OFF;
            }
            maskManager.setMaskLevel(level);
            Toast.makeText(this, "Mask style: " + maskManager.getMaskLevelLabel(), Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
