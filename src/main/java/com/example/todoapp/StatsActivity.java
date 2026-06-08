package com.example.todoapp;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.List;

public class StatsActivity extends AppCompatActivity {
    private TextView totalTasks, completedTasks, pendingTasks;
    private TextView highPriorityTasks, mediumPriorityTasks, lowPriorityTasks;
    private TextView overdueTasks;
    private TaskDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setTitle("Статистика");

        totalTasks = findViewById(R.id.totalTasks);
        completedTasks = findViewById(R.id.completedTasks);
        pendingTasks = findViewById(R.id.pendingTasks);
        highPriorityTasks = findViewById(R.id.highPriorityTasks);
        mediumPriorityTasks = findViewById(R.id.mediumPriorityTasks);
        lowPriorityTasks = findViewById(R.id.lowPriorityTasks);
        overdueTasks = findViewById(R.id.overdueTasks);

        database = TaskDatabase.getInstance(this);
        loadStats();
    }

    private void loadStats() {
        new Thread(() -> {
            List<Task> tasks = database.taskDao().getAllTasks();
            runOnUiThread(() -> {
                int total = tasks.size();
                int completed = 0;
                int high = 0, medium = 0, low = 0;
                long currentTime = System.currentTimeMillis();
                int overdue = 0;

                for (Task task : tasks) {
                    if (task.isCompleted()) completed++;
                    
                    switch (task.getPriority()) {
                        case 2: high++; break;
                        case 1: medium++; break;
                        default: low++; break;
                    }
                    
                    if (task.getDueDate() != 0 && task.getDueDate() < currentTime && !task.isCompleted()) {
                        overdue++;
                    }
                }

                totalTasks.setText("Всего задач: " + total);
                completedTasks.setText("Выполнено: " + completed);
                pendingTasks.setText("Осталось: " + (total - completed));
                highPriorityTasks.setText("Высокий приоритет: " + high);
                mediumPriorityTasks.setText("Средний приоритет: " + medium);
                lowPriorityTasks.setText("Низкий приоритет: " + low);
                overdueTasks.setText("Просрочено: " + overdue);
            });
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}