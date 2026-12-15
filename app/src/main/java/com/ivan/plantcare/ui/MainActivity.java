package com.ivan.plantcare.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.ivan.plantcare.R;
import com.ivan.plantcare.adapter.PlantAdapter;
import com.ivan.plantcare.db.CareLogDao;
import com.ivan.plantcare.db.DbHelper;
import com.ivan.plantcare.db.PlantDao;
import com.ivan.plantcare.model.CareLog;
import com.ivan.plantcare.model.Plant;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private PlantDao plantDao;
    private CareLogDao careLogDao;
    private PlantAdapter adapter;

    private TextView tvSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        plantDao = new PlantDao(this);
        careLogDao = new CareLogDao(this);

        tvSummary = findViewById(R.id.tvSummary);
        ListView lvPlants = findViewById(R.id.lvPlants);
        Button btnAddPlant = findViewById(R.id.btnAddPlant);
        Button btnExport = findViewById(R.id.btnExport);

        adapter = new PlantAdapter(this, new ArrayList<>(), this::waterPlant);
        lvPlants.setAdapter(adapter);

        btnAddPlant.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddPlantActivity.class);
            startActivity(intent);
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void waterPlant(Plant plant){
        long now = System.currentTimeMillis();
        String action = getString(R.string.action_watering);
        String note = getString(R.string.note_planned_watering);

        DbHelper.getInstance(this).runInTransaction(()->{
            plantDao.updateLastWatered(plant.getId(), now);
            careLogDao.insert(new CareLog(plant.getId(), action, note, now));
        });

        String toastMessage = getString(R.string.toast_watered, plant.getName());
        Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();
        refreshList();
    }

    private void refreshList(){
        List<Plant> allPlants = plantDao.getAll();
        int needWaterCount = 0;
        for (Plant p : allPlants) {
            if (p.needsWatering()) {
                needWaterCount++;
            }
        }

        String summaryString = getString(R.string.summary_need_water, needWaterCount, allPlants.size());
        tvSummary.setText(summaryString);

        adapter.updateData(allPlants);
    }

}