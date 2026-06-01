package com.example.habitflow;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    private List<Habit> habitList;
    private OnHabitClickListener listener;

    public interface OnHabitClickListener {
        void onHabitClick(Habit habit);
        void onHabitStatusChanged(Habit habit, boolean isCompleted);
        void onHabitLongClick(Habit habit);
        void onDeleteClick(Habit habit);
    }

    public HabitAdapter(List<Habit> habitList, OnHabitClickListener listener) {
        this.habitList = habitList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        Habit habit = habitList.get(position);
        holder.tvName.setText(habit.getName());
        holder.tvTime.setText(habit.getReminderTime());
        holder.tvStreak.setText(habit.getStreak() + "🔥");
        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(habit.isCompleted());

        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                listener.onHabitStatusChanged(habit, isChecked);
            }
        });

        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(habit));
        holder.itemView.setOnClickListener(v -> listener.onHabitClick(habit));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onHabitLongClick(habit);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return habitList.size();
    }

    public void setHabits(List<Habit> habits) {
        this.habitList = habits;
        notifyDataSetChanged();
    }

    static class HabitViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTime, tvStreak;
        CheckBox cbCompleted;
        ImageView btnDelete;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_habit_name);
            tvTime = itemView.findViewById(R.id.tv_reminder_time);
            tvStreak = itemView.findViewById(R.id.tv_streak);
            cbCompleted = itemView.findViewById(R.id.cb_completed);
            btnDelete = itemView.findViewById(R.id.btn_delete);
        }
    }
}
