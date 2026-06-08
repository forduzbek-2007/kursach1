package com.example.todoapp;

import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.ViewHolder> {
    private List<Task> tasks;
    private OnTaskClickListener listener;
    private int lastPosition = -1;

    public interface OnTaskClickListener {
        void onTaskCompleted(Task task, boolean isChecked);
        void onTaskDelete(Task task);
        void onTaskEdit(Task task);
    }

    public TaskAdapter(List<Task> tasks, OnTaskClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Task task = tasks.get(position);
        
        holder.checkBox.setText(task.getTitle());
        holder.checkBox.setChecked(task.isCompleted());

        if (task.isCompleted()) {
            holder.checkBox.setPaintFlags(holder.checkBox.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.checkBox.setPaintFlags(holder.checkBox.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        switch (task.getPriority()) {
            case 2:
                holder.imagePriority.setImageResource(R.drawable.ic_priority_high);
                break;
            case 1:
                holder.imagePriority.setImageResource(R.drawable.ic_priority_medium);
                break;
            default:
                holder.imagePriority.setImageResource(R.drawable.ic_priority_low);
                break;
        }

        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            holder.textDescription.setText(task.getDescription());
            holder.textDescription.setVisibility(View.VISIBLE);
        } else {
            holder.textDescription.setVisibility(View.GONE);
        }

        if (task.getDueDate() != 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
            holder.textDueDate.setText("⏰ " + sdf.format(task.getDueDate()));
            holder.textDueDate.setVisibility(View.VISIBLE);
            
            if (task.getDueDate() < System.currentTimeMillis() && !task.isCompleted()) {
                holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
                holder.textDueDate.setTextColor(Color.RED);
            } else {
                holder.cardView.setCardBackgroundColor(Color.TRANSPARENT);
                holder.textDueDate.setTextColor(Color.GRAY);
            }
        } else {
            holder.textDueDate.setVisibility(View.GONE);
            holder.cardView.setCardBackgroundColor(Color.TRANSPARENT);
        }

        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            listener.onTaskCompleted(task, isChecked);
        });

        holder.buttonDelete.setOnClickListener(v -> listener.onTaskDelete(task));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onTaskEdit(task);
            return true;
        });

        animateItem(holder.itemView, position);
    }

    private void animateItem(View view, int position) {
        if (position > lastPosition) {
            Animation animation = AnimationUtils.loadAnimation(view.getContext(), android.R.anim.slide_in_left);
            animation.setDuration(300);
            view.startAnimation(animation);
            lastPosition = position;
        }
    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    public void updateTasks(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
        lastPosition = -1;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkBox;
        ImageButton buttonDelete;
        ImageView imagePriority;
        TextView textDescription;
        TextView textDueDate;
        CardView cardView;

        ViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkBoxTask);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
            imagePriority = itemView.findViewById(R.id.imagePriority);
            textDescription = itemView.findViewById(R.id.textDescription);
            textDueDate = itemView.findViewById(R.id.textDueDate);
            cardView = (CardView) itemView;
        }
    }
}