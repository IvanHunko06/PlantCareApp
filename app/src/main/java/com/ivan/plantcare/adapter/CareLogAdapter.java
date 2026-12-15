package com.ivan.plantcare.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.ivan.plantcare.R;
import com.ivan.plantcare.model.CareLog;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CareLogAdapter extends BaseAdapter {
    private final Context context;
    private List<CareLog> logs;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public CareLogAdapter(Context context, List<CareLog> logs) {
        this.context = context;
        this.logs = logs;
    }

    public void updateData(List<CareLog> newLogs) {
        this.logs = newLogs;
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return logs.size();
    }

    @Override
    public CareLog getItem(int position) {
        return logs.get(position);
    }

    @Override
    public long getItemId(int position) {
        return logs.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_care_log, parent, false);
            holder = new ViewHolder();
            holder.tvAction = convertView.findViewById(R.id.tvLogAction);
            holder.tvDate = convertView.findViewById(R.id.tvLogDate);
            holder.tvNote = convertView.findViewById(R.id.tvLogNote);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        CareLog log = getItem(position);
        holder.tvAction.setText(log.getActionType());
        holder.tvDate.setText(dateFormat.format(new Date(log.getCreatedAt())));

        String note = log.getNote();
        if (note == null || note.trim().isEmpty()) {
            holder.tvNote.setVisibility(View.GONE);
        } else {
            holder.tvNote.setVisibility(View.VISIBLE);
            holder.tvNote.setText(note);
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView tvAction;
        TextView tvDate;
        TextView tvNote;
    }
}
