package com.ivan.plantcare.ui;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ivan.plantcare.R;
import com.ivan.plantcare.adapter.CareLogAdapter;
import com.ivan.plantcare.db.CareLogDao;
import com.ivan.plantcare.db.DbHelper;
import com.ivan.plantcare.db.PlantDao;
import com.ivan.plantcare.model.CareLog;
import com.ivan.plantcare.model.Plant;

import java.util.ArrayList;
import java.util.List;

public class PlantDetailsFragment extends Fragment {
    public static final String ARG_PLANT_ID = "PLANT_ID";
    private int plantId;

    private PlantDao plantDao;
    private CareLogDao careLogDao;
    private CareLogAdapter logAdapter;

    private TextView tvName;
    private TextView tvLocation;
    private TextView tvInterval;
    private TextView tvStatus;
    private ProgressBar pbMoisture;
    private EditText etCareInput;

    public static PlantDetailsFragment newInstance(int plantId) {
        PlantDetailsFragment fragment = new PlantDetailsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PLANT_ID, plantId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_plant_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        plantId = getArguments() != null ? getArguments().getInt(ARG_PLANT_ID, -1) : -1;
        plantDao = new PlantDao(requireContext());
        careLogDao = new CareLogDao(requireContext());

        tvName = view.findViewById(R.id.tvDetailName);
        tvLocation = view.findViewById(R.id.tvDetailLocation);
        tvInterval = view.findViewById(R.id.tvDetailInterval);
        tvStatus = view.findViewById(R.id.tvDetailStatus);
        pbMoisture = view.findViewById(R.id.pbDetailMoisture);
        etCareInput = view.findViewById(R.id.etCareActionInput);
        ListView lvCareLogs = view.findViewById(R.id.lvCareLogs);

        Button btnWater = view.findViewById(R.id.btnDetailWater);
        Button btnAddLog = view.findViewById(R.id.btnAddCareLog);

        logAdapter = new CareLogAdapter(requireContext(), new ArrayList<>());
        lvCareLogs.setAdapter(logAdapter);

        btnWater.setOnClickListener(v -> {
            long now = System.currentTimeMillis();
            String action = getString(R.string.action_watering);
            String note = getString(R.string.note_planned_watering);
            DbHelper.getInstance(requireContext()).runInTransaction(() -> {
                plantDao.updateLastWatered(plantId, now);
                careLogDao.insert(new CareLog(plantId, action, note, now));
            });

            Toast.makeText(requireContext(), getString(R.string.toast_plant_watered),Toast.LENGTH_SHORT).show();
            loadPlantAndLogs();
        });

        btnAddLog.setOnClickListener(v->addCustomCareLog());


        loadPlantAndLogs();
    }


    @Override
    public void onResume() {
        super.onResume();
        loadPlantAndLogs();
    }

    private void loadPlantAndLogs(){
        Plant currentPlant = plantDao.getById(plantId);
        if (currentPlant == null) {
            getParentFragmentManager().popBackStack();
            return;
        }

        tvName.setText(currentPlant.getName());
        tvLocation.setText(currentPlant.getLocation());
        tvInterval.setText(getString(R.string.label_watering_interval_days, currentPlant.getWateringIntervalDays()));
        tvStatus.setText(currentPlant.getStatusText(requireContext()));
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


        DbHelper.getInstance(requireContext()).runInTransaction(() -> {
            careLogDao.insert(new CareLog(plantId, actionText, "", now));
        });

        etCareInput.setText("");
        Toast.makeText(requireContext(), getString(R.string.toast_care_log_added), Toast.LENGTH_SHORT).show();
        loadPlantAndLogs();
    }
}