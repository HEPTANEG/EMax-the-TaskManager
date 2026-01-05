package com.example.emax;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends AppCompatActivity{

    private EditText edttxtNewTask;
    private Button btnNewTask;
    private ListView lvTaskList;
    private int urgencyDegree = 1;
    private int importanceDegree = 1;
    private boolean daily = false;
    private final DataBaseHelper dbHelper = new DataBaseHelper(MainActivity.this);
    private TextView tvTime;
    private final Handler handler = new Handler();
    private final Runnable updateTimeRunnable = new Runnable() {
        @Override
        public void run() {
            tvTime.setText(getTimeHM());
            handler.postDelayed(this, 30000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        lvTaskList = findViewById(R.id.taskList);
        FloatingActionButton flbtnNewTask = findViewById(R.id.addNewTaskButton);
        BottomSheetDialog createNewTaskPage = new BottomSheetDialog(MainActivity.this);
        @SuppressLint("InflateParams") View bottomSheetView = getLayoutInflater().inflate(R.layout.add_new_page_task, null);
        edttxtNewTask = bottomSheetView.findViewById(R.id.enterNewTaskText);
        btnNewTask = bottomSheetView.findViewById(R.id.enterNewTaskButton);
        RadioGroup rdgrpUrgency = bottomSheetView.findViewById(R.id.urgencyButtonGroup);
        RadioGroup rdgrpImportance = bottomSheetView.findViewById(R.id.importanceButtonGroup);
        SwitchCompat swcDaily = bottomSheetView.findViewById(R.id.swcDaily);
        tvTime = findViewById(R.id.tvTime);
        TextView tvTimeMD = findViewById(R.id.tvTimeMD);


        startUpdatingTime();
        tvTimeMD.setText(getTimeDate());
        showTasksOnListView(dbHelper);

        rdgrpUrgency.setOnCheckedChangeListener((urgencyButtonGroup, checkedId) -> {
            RadioButton checkedRadioButton = urgencyButtonGroup.findViewById(checkedId);
            String urgencyDegreeString = checkedRadioButton.getText().toString();
            urgencyDegree = Integer.parseInt(urgencyDegreeString);
        });

        rdgrpImportance.setOnCheckedChangeListener((importanceButtonGroup, checkedId) -> {
            RadioButton checkedRadioButton = importanceButtonGroup.findViewById(checkedId);
            String importanceDegreeString = checkedRadioButton.getText().toString();
            importanceDegree = Integer.parseInt(importanceDegreeString);
        });

        swcDaily.setOnCheckedChangeListener((buttonView, isChecked) -> daily = isChecked);

        flbtnNewTask.setOnClickListener(view -> {
            createNewTaskPage.setContentView(bottomSheetView);
            createNewTaskPage.show();

            btnNewTask.setOnClickListener(view1 -> {
                add();
                tvTimeMD.setText(getTimeDate());
            });

            btnNewTask.setOnLongClickListener(view1 -> {autoAdd();return true;});

        });

        flbtnNewTask.setOnLongClickListener(view -> {
            Intent intent = new Intent(getApplicationContext(), TaskDataActivity.class);
            startActivity(intent);
            return true;
        });

        lvTaskList.setOnItemLongClickListener((adapterView, view, position, l) -> {
            complete(adapterView, position);
            tvTimeMD.setText(getTimeDate());
            return true;
        });

        lvTaskList.setOnItemClickListener((adapterView, view, position, l) -> {
            createNewTaskPage.setContentView((bottomSheetView));
            createNewTaskPage.show();

            Task clickedTask = (Task) adapterView.getItemAtPosition(position);
            edttxtNewTask.setText(clickedTask.taskName);

            btnNewTask.setOnClickListener(view12 -> {
                update(clickedTask, createNewTaskPage);
                tvTimeMD.setText(getTimeDate());
            });
        });
    }


    private void complete(AdapterView<?> adapterView, int position) {
        Task clickedTask = (Task) adapterView.getItemAtPosition(position);
        boolean success = dbHelper.dbComplete(clickedTask);
        showTasksOnListView(dbHelper);
        if(success) Toast.makeText(MainActivity.this, "\"" + clickedTask.taskName + "\" completed.", Toast.LENGTH_SHORT).show();
        else Toast.makeText(MainActivity.this, "Failed to complete.", Toast.LENGTH_SHORT).show();
    }

    private void autoAdd() {
        boolean success = dbHelper.dbAutoAdd();
        showTasksOnListView(dbHelper);
        if(success) Toast.makeText(MainActivity.this, "Daily tasks of the day auto added for you.", Toast.LENGTH_SHORT).show();
        else Toast.makeText(MainActivity.this, "Failed to add", Toast.LENGTH_SHORT).show();
    }

    private void add() {
        String taskName = edttxtNewTask.getText().toString();
        if (!(taskName.equals("")|taskName.equals("\n"))) {
            Task task = new Task(taskName, System.currentTimeMillis(), urgencyDegree, importanceDegree);
            boolean success = dbHelper.dbAddNewTask(task);
            if(success) Toast.makeText(this, "\"" + taskName + "\" added.", Toast.LENGTH_SHORT).show();
            else Toast.makeText(this, "Failed to add.", Toast.LENGTH_SHORT).show();
            if(daily){
                boolean success1 = dbHelper.dbAddToDaily(task);
                if(success1) Toast.makeText(this, "\"" + taskName + "\" set daily.", Toast.LENGTH_SHORT).show();
                else Toast.makeText(this, "Failed to set daily.", Toast.LENGTH_SHORT).show();
            }
            showTasksOnListView(dbHelper);
            edttxtNewTask.setText("");
        } else Toast.makeText(getApplicationContext(), "Enter a valid task to add", Toast.LENGTH_SHORT).show();
    }

    private void update(Task clickedTask, BottomSheetDialog createNewTaskPage) {
        String newTaskName = edttxtNewTask.getText().toString();
        if (!(newTaskName.equals("")|newTaskName.equals("\n"))){
            dbHelper.dbUpdate(newTaskName, clickedTask.timestamp, urgencyDegree, importanceDegree);
            if(daily){
                dbHelper.dbAddToDaily(clickedTask);
                Toast.makeText(this, "Added to daily.", Toast.LENGTH_SHORT).show();
            }
            else {
                dbHelper.dbRemoveFromDaily(clickedTask);
                Toast.makeText(this, "Removed from daily.", Toast.LENGTH_SHORT).show();
            }
            createNewTaskPage.cancel();
            Toast.makeText(MainActivity.this, "Task updated.", Toast.LENGTH_SHORT).show();
            showTasksOnListView(dbHelper);
            edttxtNewTask.setText("");
        }
        else{
            dbHelper.dbComplete(clickedTask);
            showTasksOnListView(dbHelper);
            Toast.makeText(MainActivity.this, "Task deleted.", Toast.LENGTH_SHORT).show();
        }
    }

    public String getTimeHM(){
        Date date = new Date(System.currentTimeMillis());
        @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        return sdf.format(date);
    }

    public String getTimeDate(){
        Date date = new Date(System.currentTimeMillis());
        TaskAdapter taskAdapter = new TaskAdapter(MainActivity.this, dbHelper.dbGetAlive());
        String taskNumber;
        if(taskAdapter.getCount()==0){
            taskNumber = "'No task'";
        } else if (taskAdapter.getCount()==1) {
            taskNumber = "'1 task to complete'";
        }
        else taskNumber = taskAdapter.getCount()+"' tasks to complete'";
        @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("MMMM, dd"+"\n"+"EEEE"+"\n"+taskNumber);
        return sdf.format(date);
    }

    private void startUpdatingTime() {handler.post(updateTimeRunnable);}

    private void stopUpdatingTime() {handler.removeCallbacks(updateTimeRunnable);}

    protected void onDestroy() {
        stopUpdatingTime();
        super.onDestroy();
    }

    public void showTasksOnListView(DataBaseHelper dbHelper){
        TaskAdapter taskAdapter = new TaskAdapter(MainActivity.this, dbHelper.dbGetAlive());
        lvTaskList.setAdapter(taskAdapter);

        TextView tvNoTask = findViewById(R.id.tvNoTask);
        if (taskAdapter.getCount() == 0) {
            tvNoTask.setVisibility(View.VISIBLE);
            lvTaskList.setVisibility(View.GONE);
        } else {
            tvNoTask.setVisibility(View.GONE);
            lvTaskList.setVisibility(View.VISIBLE);
        }

    }

}





























