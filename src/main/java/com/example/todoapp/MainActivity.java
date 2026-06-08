package com.example.todoapp;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {
    private RecyclerView recyclerView;
    private TaskAdapter adapter;
    private List<Task> taskList;
    private TaskDatabase database;
    private int sortMode = 0;
    private FloatingActionButton fabAdd;

    private long selectedDueDate = 0;
    private TextView textDueDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_theme", false);
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        database = TaskDatabase.getInstance(this);
        taskList = new ArrayList<>();
        loadTasks();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(taskList, this);
        recyclerView.setAdapter(adapter);

        fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> showAddTaskDialog());

        ImageButton buttonSort = findViewById(R.id.buttonSort);
        buttonSort.setOnClickListener(v -> showSortDialog());
    }

    private void loadTasks() {
        new Thread(() -> {
            taskList.clear();
            taskList.addAll(database.taskDao().getAllTasks());
            runOnUiThread(() -> {
                sortTasks();
                adapter.updateTasks(taskList);
            });
        }).start();
    }

    private void showDatePickerDialog() {
        final Calendar calendar = Calendar.getInstance();
        if (selectedDueDate != 0) {
            calendar.setTimeInMillis(selectedDueDate);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    showTimePickerDialog(calendar);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePickerDialog(final Calendar calendar) {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    selectedDueDate = calendar.getTimeInMillis();
                    
                    SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
                    textDueDate.setText(sdf.format(calendar.getTime()));
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true);
        timePickerDialog.show();
    }

    private void showAddTaskDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Новая задача");

        View view = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        EditText editTitle = view.findViewById(R.id.editTitle);
        EditText editDescription = view.findViewById(R.id.editDescription);
        LinearLayout priorityLow = view.findViewById(R.id.priorityLow);
        LinearLayout priorityMedium = view.findViewById(R.id.priorityMedium);
        LinearLayout priorityHigh = view.findViewById(R.id.priorityHigh);
        textDueDate = view.findViewById(R.id.textDueDate);
        Button buttonSetDueDate = view.findViewById(R.id.buttonSetDueDate);

        final int[] selectedPriority = {1};
        selectedDueDate = 0;
        textDueDate.setText("Не установлен");

        buttonSetDueDate.setOnClickListener(v -> showDatePickerDialog());

        priorityLow.setOnClickListener(v -> {
            selectedPriority[0] = 0;
            priorityLow.setBackgroundResource(R.drawable.priority_selected);
            priorityMedium.setBackgroundResource(android.R.color.transparent);
            priorityHigh.setBackgroundResource(android.R.color.transparent);
        });
        priorityMedium.setOnClickListener(v -> {
            selectedPriority[0] = 1;
            priorityMedium.setBackgroundResource(R.drawable.priority_selected);
            priorityLow.setBackgroundResource(android.R.color.transparent);
            priorityHigh.setBackgroundResource(android.R.color.transparent);
        });
        priorityHigh.setOnClickListener(v -> {
            selectedPriority[0] = 2;
            priorityHigh.setBackgroundResource(R.drawable.priority_selected);
            priorityLow.setBackgroundResource(android.R.color.transparent);
            priorityMedium.setBackgroundResource(android.R.color.transparent);
        });
        priorityMedium.performClick();

        builder.setView(view);
        builder.setPositiveButton("Добавить", (dialog, which) -> {
            String title = editTitle.getText().toString().trim();
            if (!title.isEmpty()) {
                Task newTask = new Task(title, editDescription.getText().toString(),
                        selectedPriority[0], System.currentTimeMillis(), selectedDueDate);
                new Thread(() -> {
                    database.taskDao().insert(newTask);
                    runOnUiThread(() -> {
                        loadTasks();
                        Toast.makeText(this, "Задача добавлена", Toast.LENGTH_SHORT).show();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showEditTaskDialog(Task task) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Редактировать задачу");

        View view = getLayoutInflater().inflate(R.layout.dialog_add_task, null);
        EditText editTitle = view.findViewById(R.id.editTitle);
        EditText editDescription = view.findViewById(R.id.editDescription);
        LinearLayout priorityLow = view.findViewById(R.id.priorityLow);
        LinearLayout priorityMedium = view.findViewById(R.id.priorityMedium);
        LinearLayout priorityHigh = view.findViewById(R.id.priorityHigh);
        textDueDate = view.findViewById(R.id.textDueDate);
        Button buttonSetDueDate = view.findViewById(R.id.buttonSetDueDate);

        editTitle.setText(task.getTitle());
        editDescription.setText(task.getDescription());

        selectedDueDate = task.getDueDate();
        if (selectedDueDate != 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            textDueDate.setText(sdf.format(selectedDueDate));
        } else {
            textDueDate.setText("Не установлен");
        }

        buttonSetDueDate.setOnClickListener(v -> showDatePickerDialog());

        final int[] selectedPriority = {task.getPriority()};

        if (task.getPriority() == 0) priorityLow.performClick();
        else if (task.getPriority() == 1) priorityMedium.performClick();
        else priorityHigh.performClick();

        priorityLow.setOnClickListener(v -> {
            selectedPriority[0] = 0;
            priorityLow.setBackgroundResource(R.drawable.priority_selected);
            priorityMedium.setBackgroundResource(android.R.color.transparent);
            priorityHigh.setBackgroundResource(android.R.color.transparent);
        });
        priorityMedium.setOnClickListener(v -> {
            selectedPriority[0] = 1;
            priorityMedium.setBackgroundResource(R.drawable.priority_selected);
            priorityLow.setBackgroundResource(android.R.color.transparent);
            priorityHigh.setBackgroundResource(android.R.color.transparent);
        });
        priorityHigh.setOnClickListener(v -> {
            selectedPriority[0] = 2;
            priorityHigh.setBackgroundResource(R.drawable.priority_selected);
            priorityLow.setBackgroundResource(android.R.color.transparent);
            priorityMedium.setBackgroundResource(android.R.color.transparent);
        });

        builder.setView(view);
        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String title = editTitle.getText().toString().trim();
            if (!title.isEmpty()) {
                task.setTitle(title);
                task.setDescription(editDescription.getText().toString());
                task.setPriority(selectedPriority[0]);
                task.setDueDate(selectedDueDate);
                new Thread(() -> {
                    database.taskDao().update(task);
                    runOnUiThread(() -> {
                        loadTasks();
                        Toast.makeText(this, "Задача обновлена", Toast.LENGTH_SHORT).show();
                    });
                }).start();
            } else {
                Toast.makeText(this, "Введите название задачи", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Отмена", null);
        builder.show();
    }

    private void showSortDialog() {
        String[] options = {"По умолчанию", "По приоритету", "По дате создания", "По статусу", "По дедлайну"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Сортировка")
                .setItems(options, (dialog, which) -> {
                    sortMode = which;
                    sortTasks();
                })
                .show();
    }

    private void sortTasks() {
        switch (sortMode) {
            case 1:
                taskList.sort((t1, t2) -> Integer.compare(t2.getPriority(), t1.getPriority()));
                break;
            case 2:
                taskList.sort((t1, t2) -> Long.compare(t2.getCreatedAt(), t1.getCreatedAt()));
                break;
            case 3:
                taskList.sort((t1, t2) -> Boolean.compare(t1.isCompleted(), t2.isCompleted()));
                break;
            case 4:
                taskList.sort((t1, t2) -> {
                    if (t1.getDueDate() == 0 && t2.getDueDate() == 0) return 0;
                    if (t1.getDueDate() == 0) return 1;
                    if (t2.getDueDate() == 0) return -1;
                    return Long.compare(t1.getDueDate(), t2.getDueDate());
                });
                break;
            default:
                taskList.sort((t1, t2) -> Integer.compare(t2.getId(), t1.getId()));
                break;
        }
        adapter.updateTasks(taskList);
    }

    @Override
    public void onTaskCompleted(Task task, boolean isChecked) {
        task.setCompleted(isChecked);
        new Thread(() -> {
            database.taskDao().update(task);
            runOnUiThread(this::loadTasks);
        }).start();
    }

    @Override
    public void onTaskDelete(Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Удалить задачу")
                .setMessage("Вы уверены?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    new Thread(() -> {
                        database.taskDao().delete(task);
                        runOnUiThread(() -> {
                            loadTasks();
                            Toast.makeText(this, "Задача удалена", Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    @Override
    public void onTaskEdit(Task task) {
        showEditTaskDialog(task);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_stats) {
            startActivity(new Intent(this, StatsActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_theme) {
            SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
            boolean isDark = prefs.getBoolean("dark_theme", false);
            AppCompatDelegate.setDefaultNightMode(isDark ?
                    AppCompatDelegate.MODE_NIGHT_NO : AppCompatDelegate.MODE_NIGHT_YES);
            prefs.edit().putBoolean("dark_theme", !isDark).apply();
            recreate();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}