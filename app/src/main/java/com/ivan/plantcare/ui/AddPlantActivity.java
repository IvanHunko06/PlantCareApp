package com.ivan.plantcare.ui;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.ivan.plantcare.R;
import com.ivan.plantcare.db.CareLogDao;
import com.ivan.plantcare.db.DbHelper;
import com.ivan.plantcare.db.PlantDao;
import com.ivan.plantcare.model.CareLog;
import com.ivan.plantcare.model.Plant;

import java.util.concurrent.TimeUnit;

public class AddPlantActivity extends AppCompatActivity {
    public static final String EDITING_PLANT = "PLANT_ID";

    private EditText etName;
    private EditText etLocation;
    private TextView tvIntervalLabel;
    private SeekBar sbInterval;
    private CheckBox cbAlreadyWatered;

    private PlantDao plantDao;
    private CareLogDao careLogDao;

    private int editPlantId = -1;
    private Plant editingPlant;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_add_plant);

        plantDao = new PlantDao(this);
        careLogDao = new CareLogDao(this);

        etName = findViewById(R.id.etPlantName);
        etLocation = findViewById(R.id.etPlantLocation);
        tvIntervalLabel = findViewById(R.id.tvIntervalLabel);
        sbInterval = findViewById(R.id.sbWateringInterval);
        cbAlreadyWatered = findViewById(R.id.cbAlreadyWatered);
        Button btnSave = findViewById(R.id.btnSavePlant);

        updateIntervalLabel(sbInterval.getProgress() + 1);
        sbInterval.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateIntervalLabel(progress + 1);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnSave.setOnClickListener(v->savePlant());

        editPlantId = getIntent().getIntExtra(EDITING_PLANT, -1);
        if (editPlantId != -1) {
            editingPlant = plantDao.getById(editPlantId);
            if (editingPlant != null) {
                etName.setText(editingPlant.getName());
                etLocation.setText(editingPlant.getLocation());
                sbInterval.setProgress(Math.max(0, editingPlant.getWateringIntervalDays() - 1));
                cbAlreadyWatered.setVisibility(View.GONE);

                TextView tvTitle = findViewById(R.id.tvAddPlantTitle);
                tvTitle.setText(R.string.title_edit_plant);
            }
        }
    }

    private void updateIntervalLabel(int days) {
        tvIntervalLabel.setText(getString(R.string.label_watering_interval_days, days));
    }

    private void savePlant(){
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        boolean hasError = false;
        if (TextUtils.isEmpty(name)) {
            etName.setError(getString(R.string.err_empty_name));
            hasError = true;
        }

        if (TextUtils.isEmpty(location)) {
            etLocation.setError(getString(R.string.err_empty_location));
            hasError = true;
        }

        if (hasError) return;

        int intervalDays = sbInterval.getProgress() + 1;

        if (editingPlant != null){
            editingPlant.setName(name);
            editingPlant.setLocation(location);
            editingPlant.setWateringIntervalDays(intervalDays);
            plantDao.update(editingPlant);
        }
        else{
            long now = System.currentTimeMillis();
            long lastWateredAt = cbAlreadyWatered.isChecked()
                    ? now
                    : now - TimeUnit.DAYS.toMillis(intervalDays);

            Plant newPlant = new Plant(name, location, intervalDays, lastWateredAt);
            DbHelper.getInstance(this).runInTransaction(() -> {
                long newPlantId = plantDao.insert(newPlant);
                if (newPlantId != -1) {
                    String action = getString(R.string.action_added);
                    String note = getString(R.string.note_plant_added, location);
                    careLogDao.insert(new CareLog((int) newPlantId, action, note, now));
                }
            });
        }

        Toast.makeText(this, getString(R.string.toast_plant_saved), Toast.LENGTH_SHORT).show();
        finish();
    }


}