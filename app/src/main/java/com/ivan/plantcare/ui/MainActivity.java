package com.ivan.plantcare.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.ivan.plantcare.R;
import com.ivan.plantcare.adapter.PlantAdapter;
import com.ivan.plantcare.db.CareLogDao;
import com.ivan.plantcare.db.DbHelper;
import com.ivan.plantcare.db.PlantDao;
import com.ivan.plantcare.model.CareLog;
import com.ivan.plantcare.model.Plant;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private PlantDao plantDao;
    private CareLogDao careLogDao;
    private PlantAdapter adapter;

    private TextView tvSummary;

    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/plain"), uri -> {
                if (uri != null) {
                    writeReportToUri(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        plantDao = new PlantDao(this);
        careLogDao = new CareLogDao(this);

        tvSummary = findViewById(R.id.tvSummary);
        ListView lvPlants = findViewById(R.id.lvPlants);
        registerForContextMenu(lvPlants);
        Button btnAddPlant = findViewById(R.id.btnAddPlant);
        Button btnExport = findViewById(R.id.btnExport);

        adapter = new PlantAdapter(this, new ArrayList<>(), this::waterPlant);
        lvPlants.setAdapter(adapter);

        btnAddPlant.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddPlantActivity.class);
            startActivity(intent);
        });

        btnExport.setOnClickListener(v -> {
            String fileName = "PlantCare_Report_" +
                    new SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault()).format(new Date()) + ".txt";
            exportLauncher.launch(fileName);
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


    private static final int MENU_VIEW_DETAILS = 1;
    private static final int MENU_DELETE_PLANT = 2;
    private static final int MENU_EDIT_PLANT = 3;
    @Override
    public void onCreateContextMenu(android.view.ContextMenu menu, View v, android.view.ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getId() == R.id.lvPlants) {
            android.widget.AdapterView.AdapterContextMenuInfo info =
                    (android.widget.AdapterView.AdapterContextMenuInfo) menuInfo;
            Plant selectedPlant = adapter.getItem(info.position);

            menu.setHeaderTitle(selectedPlant.getName());
            menu.add(0, MENU_VIEW_DETAILS, 0, R.string.menu_view_details);
            menu.add(0, MENU_EDIT_PLANT, 1, R.string.menu_edit);
            menu.add(0, MENU_DELETE_PLANT, 2, R.string.menu_delete);
        }
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null) return super.onContextItemSelected(item);

        Plant selectedPlant = adapter.getItem(info.position);

        if (item.getItemId() == MENU_VIEW_DETAILS) {
            openPlantDetails(selectedPlant);
            return true;
        } else if (item.getItemId() == MENU_DELETE_PLANT) {
            confirmAndDeletePlant(selectedPlant);
            return true;
        }
        else if(item.getItemId() == MENU_EDIT_PLANT){
            editPlantUi(selectedPlant);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void openPlantDetails(Plant plant) {
        Intent intent = new Intent(MainActivity.this, PlantDetailsActivity.class);
        intent.putExtra(PlantDetailsActivity.PLANT_ID, plant.getId());
        startActivity(intent);
    }
    private void editPlantUi(Plant plant){
        Intent intent = new Intent(MainActivity.this, AddPlantActivity.class);
        intent.putExtra(AddPlantActivity.EDITING_PLANT, plant.getId());
        startActivity(intent);
    }
    private void confirmAndDeletePlant(Plant plant) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_plant_title)
                .setMessage(getString(R.string.dialog_delete_plant_msg, plant.getName()))
                .setPositiveButton(R.string.menu_delete, (dialog, which) -> {
                    plantDao.delete(plant.getId());
                    Toast.makeText(this, R.string.toast_plant_deleted, Toast.LENGTH_SHORT).show();
                    refreshList();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void writeReportToUri(Uri uri) {
        List<Plant> allPlants = plantDao.getAll();
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.report_header)).append("\n");
        sb.append(getString(R.string.report_export_date, sdf.format(new Date()))).append("\n");
        sb.append(getString(R.string.report_total_plants, allPlants.size())).append("\n\n");

        for (Plant p : allPlants) {
            sb.append("----------------------------------------\n");
            sb.append(getString(R.string.report_plant_name, p.getName())).append("\n");
            sb.append(getString(R.string.report_plant_location, p.getLocation())).append("\n");
            sb.append(getString(R.string.report_plant_interval, p.getWateringIntervalDays())).append("\n");
            sb.append(getString(R.string.report_plant_status, p.getStatusText(this), p.getMoisturePercent())).append("\n");

            List<CareLog> logs = careLogDao.getByPlantId(p.getId());
            sb.append(getString(R.string.report_logs_header, logs.size())).append("\n");

            if (logs.isEmpty()) {
                sb.append(getString(R.string.report_logs_empty)).append("\n");
            } else {
                for (CareLog log : logs) {
                    String dateStr = sdf.format(new Date(log.getCreatedAt()));
                    String note = log.getNote();

                    if (note != null && !note.trim().isEmpty()) {
                        sb.append(getString(R.string.report_log_item_with_note, dateStr, log.getActionType(), note));
                    } else {
                        sb.append(getString(R.string.report_log_item, dateStr, log.getActionType()));
                    }
                    sb.append("\n");
                }
            }
            sb.append("\n");
        }

        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
            if (os != null) {
                os.write(sb.toString().getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, R.string.toast_export_success, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, R.string.toast_export_error, Toast.LENGTH_SHORT).show();
        }
    }
}