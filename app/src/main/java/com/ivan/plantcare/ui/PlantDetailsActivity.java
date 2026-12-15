package com.ivan.plantcare.ui;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ivan.plantcare.R;
import com.ivan.plantcare.adapter.CareLogAdapter;
import com.ivan.plantcare.db.CareLogDao;
import com.ivan.plantcare.db.DbHelper;
import com.ivan.plantcare.db.PlantDao;
import com.ivan.plantcare.model.CareLog;
import com.ivan.plantcare.model.Plant;

import java.util.ArrayList;
import java.util.List;

public class PlantDetailsActivity extends AppCompatActivity {
    public static final String PLANT_ID = "PLANT_ID";
    private int plantId;
    private Plant currentPlant;

    private PlantDao plantDao;
    private CareLogDao careLogDao;
    private CareLogAdapter logAdapter;

    private TextView tvName;
    private TextView tvLocation;
    private TextView tvInterval;
    private TextView tvStatus;
    private ProgressBar pbMoisture;
    private EditText etCareInput;
    private ListView lvCareLogs;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_plant_details);

        plantId = getIntent().getIntExtra(PLANT_ID, -1);
        if (plantId == -1) {
            finish();
            return;
        }

        plantDao = new PlantDao(this);
        careLogDao = new CareLogDao(this);

        tvName = findViewById(R.id.tvDetailName);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvInterval = findViewById(R.id.tvDetailInterval);
        tvStatus = findViewById(R.id.tvDetailStatus);
        pbMoisture = findViewById(R.id.pbDetailMoisture);
        etCareInput = findViewById(R.id.etCareActionInput);
        lvCareLogs = findViewById(R.id.lvCareLogs);

        Button btnWater = findViewById(R.id.btnDetailWater);
        Button btnAddLog = findViewById(R.id.btnAddCareLog);

        logAdapter = new CareLogAdapter(this, new ArrayList<>());
        lvCareLogs.setAdapter(logAdapter);

        btnWater.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            String action = getString(R.string.action_watering);
            String note = getString(R.string.note_planned_watering);
            DbHelper.getInstance(this).runInTransaction(() -> {
                plantDao.updateLastWatered(plantId, now);
                careLogDao.insert(new CareLog(plantId, action, note, now));
            });

            Toast.makeText(this, getString(R.string.toast_plant_watered),Toast.LENGTH_SHORT).show();
            loadPlantAndLogs();
        });

        btnAddLog.setOnClickListener(v->addCustomCareLog());


        loadPlantAndLogs();
    }

    private void loadPlantAndLogs(){
        currentPlant = plantDao.getById(plantId);
        if (currentPlant == null) {
            finish();
            return;
        }

        tvName.setText(currentPlant.getName());
        tvLocation.setText(currentPlant.getLocation());
        tvInterval.setText(getString(R.string.label_watering_interval_days, currentPlant.getWateringIntervalDays()));
        tvStatus.setText(currentPlant.getStatusText(this));
        pbMoisture.setProgress(currentPlant.getMoisturePercent());

        int daysLeft = currentPlant.getDaysLeft();
        int statusColor;
        if (daysLeft < 0) {
            statusColor = Color.parseColor("#D32F2F");
        } else if (daysLeft == 0) {
            statusColor = Color.parseColor("#F57C00");
        } else {
            statusColor = Color.parseColor("#388E3C");
        }
        tvStatus.setTextColor(statusColor);
        pbMoisture.setProgressTintList(ColorStateList.valueOf(statusColor));

        List<CareLog> logs = careLogDao.getByPlantId(plantId);
        logAdapter.updateData(logs);
    }
    private void addCustomCareLog() {
        String actionText = etCareInput.getText().toString().trim();
        if (TextUtils.isEmpty(actionText)) {
            etCareInput.setError(getString(R.string.err_empty_care_action));
            etCareInput.requestFocus();
            return;
        }

        long now = System.currentTimeMillis();


        DbHelper.getInstance(this).runInTransaction(() -> {
            careLogDao.insert(new CareLog(plantId, actionText, "", now));
        });

        etCareInput.setText("");
        Toast.makeText(this, getString(R.string.toast_care_log_added), Toast.LENGTH_SHORT).show();
        loadPlantAndLogs();
    }
}