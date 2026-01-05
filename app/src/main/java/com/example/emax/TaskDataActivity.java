package com.example.emax;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class TaskDataActivity extends AppCompatActivity {
    DataBaseHelper dbHelper;
    ListView lvCompleted;
    ListView lvDaily;
    FloatingActionButton flbtnDeleteAllTasks;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.all_tasks);

        dbHelper = new DataBaseHelper(TaskDataActivity.this);
        lvDaily = findViewById(R.id.lvDaily);
        lvCompleted = findViewById(R.id.lvCompleted);

        flbtnDeleteAllTasks = findViewById(R.id.deleteAllTasksButton);

        showTask(dbHelper);

        flbtnDeleteAllTasks.setOnLongClickListener(view -> {
            boolean success = dbHelper.dbDeleteAll();
            showTask(dbHelper);
            if(!success) Toast.makeText(this, "All deleted.", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Failed to delete.", Toast.LENGTH_SHORT).show();
            return true;
        });

        lvDaily.setOnItemLongClickListener((adapterView, view, position, l) -> {
            Task clickedTask = (Task) adapterView.getItemAtPosition(position);
            boolean success = dbHelper.dbRemoveFromDaily(clickedTask);
            showTask(dbHelper);
            if(success) Toast.makeText(this, "Removed from daily.", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Failed to remove", Toast.LENGTH_SHORT).show();
            return true;
        });

    }

    private void showTask(DataBaseHelper dbHelper) {
        TaskDataAdapter adapterCompleted = new TaskDataAdapter(TaskDataActivity.this, dbHelper.dbGetCompleted());
        TaskDataAdapter adapterDaily = new TaskDataAdapter(TaskDataActivity.this, dbHelper.dbGetDaily());
        lvCompleted.setAdapter(adapterCompleted);
        lvDaily.setAdapter(adapterDaily);
    }

}
