package com.example.emax;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;


public class TaskDataAdapter extends ArrayAdapter<Task> {

    private final ArrayList<Task> Tasks;

    public TaskDataAdapter(Context context, ArrayList<Task> taskList) {
        super(context, 0, taskList);
        this.Tasks = taskList;
    }

    @SuppressLint("SetTextI18n")
    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View listItemView = convertView;
        if (listItemView == null) {
            listItemView = LayoutInflater.from(getContext()).inflate(R.layout.task_data, parent, false);
        }

        Task thisTask = Tasks.get(position);

        TextView taskDataTextView = listItemView.findViewById(R.id.taskDataTextView);
        taskDataTextView.setText(thisTask.taskName + "\n"
                + "Importance: " + thisTask.importanceDegree
                + "      Created: " + convertTime(thisTask.timestamp));


        return listItemView;
    }

    public String convertTime(long timeMillis){
        Date date = new Date(timeMillis);
        @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat(" HH: mm / MM. dd");
        String formattedDateTime = sdf.format(date);
        return formattedDateTime;
    }





}



