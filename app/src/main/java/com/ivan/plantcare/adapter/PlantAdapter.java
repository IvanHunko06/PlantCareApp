package com.ivan.plantcare.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.ivan.plantcare.R;
import com.ivan.plantcare.model.Plant;

import java.util.List;

public class PlantAdapter extends BaseAdapter {

    public interface OnWaterClickListener {
        void onWaterClick(Plant plant);
    }
    private final Context context;
    private List<Plant> plants;
    private final OnWaterClickListener waterClickListener;
    public PlantAdapter(Context context, List<Plant> plants, OnWaterClickListener waterClickListener) {
        this.context = context;
        this.plants = plants;
        this.waterClickListener = waterClickListener;
    }

    public void updateData(List<Plant> newPlants) {
        this.plants = newPlants;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return plants.size();
    }

    @Override
    public Plant getItem(int position) {
        return plants.get(position);
    }

    @Override
    public long getItemId(int position) {
        return plants.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_plant, parent, false);

            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tvPlantName);
            holder.tvLocation = convertView.findViewById(R.id.tvPlantLocation);
            holder.tvStatus = convertView.findViewById(R.id.tvWateringStatus);
            holder.pbMoisture = convertView.findViewById(R.id.pbMoisture);
            holder.btnWater = convertView.findViewById(R.id.btnWaterQuick);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Plant plant = getItem(position);
        holder.tvName.setText(plant.getName());
        holder.tvLocation.setText(plant.getLocation());
        holder.tvStatus.setText(plant.getStatusText(context));

        int percent = plant.getMoisturePercent();
        holder.pbMoisture.setProgress(percent);

        int daysLeft = plant.getDaysLeft();
        int statusColor;
        if (daysLeft < 0) {
            statusColor = Color.parseColor("#D32F2F"); // Красный: просрочено
        } else if (daysLeft == 0) {
            statusColor = Color.parseColor("#F57C00"); // Оранжевый: полить сегодня
        } else {
            statusColor = Color.parseColor("#388E3C"); // Зеленый: всё в порядке
        }
        holder.tvStatus.setTextColor(statusColor);
        holder.pbMoisture.setProgressTintList(ColorStateList.valueOf(statusColor));

        holder.btnWater.setOnClickListener(v -> {
            if (waterClickListener != null) {
                waterClickListener.onWaterClick(plant);
            }
        });

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName;
        TextView tvLocation;
        TextView tvStatus;
        ProgressBar pbMoisture;
        Button btnWater;
    }
}
