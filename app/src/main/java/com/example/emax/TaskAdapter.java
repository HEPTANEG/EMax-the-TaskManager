package com.example.emax;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.ArrayList;


public class TaskAdapter extends ArrayAdapter<Task> {

    private ArrayList<Task> Tasks;
    private Context mContext;

    public TaskAdapter(Context context, ArrayList<Task> taskList) {
        super(context, 0, taskList);
        this.Tasks = taskList;
        this.mContext = context;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View listItemView = convertView;
        if (listItemView == null) {
            listItemView = LayoutInflater.from(getContext()).inflate(R.layout.task_item, parent, false);
        }

        Task thisTask = Tasks.get(position);

        TextView taskNameTextView = listItemView.findViewById(R.id.taskNameTextView);
        taskNameTextView.setText(thisTask.taskName);

        switch(thisTask.priority){
            case 1: listItemView.setBackgroundColor(Color.parseColor("#055A5B"));break;
            case 2: listItemView.setBackgroundColor(Color.parseColor("#2C4260"));break;
            case 3: listItemView.setBackgroundColor(Color.parseColor("#1C477F"));break;
            case 4: listItemView.setBackgroundColor(Color.parseColor("#005397"));break;
            case 5: listItemView.setBackgroundColor(Color.parseColor("#376787"));break;//4F3A4B 3C225F
            case 6: listItemView.setBackgroundColor(Color.parseColor("#555555"));break;
            case 7: listItemView.setBackgroundColor(Color.parseColor("#8E4F5A"));break;//FF6B61
            case 8: listItemView.setBackgroundColor(Color.parseColor("#B54040"));break;
            case 9: listItemView.setBackgroundColor(Color.parseColor("#A80000"));break;
        }

        return listItemView;
    }
}
