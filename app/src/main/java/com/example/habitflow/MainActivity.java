package com.example.habitflow;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements HabitAdapter.OnHabitClickListener {

    private RecyclerView rvHabits;
    private HabitAdapter adapter;
    private List<Habit> habitList = new ArrayList<>();
    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;
    private ProgressBar progressBar;
    private TextView tvProgressPercent, tvCompletedText;
    private ImageView btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String userId = mAuth.getCurrentUser().getUid();
        mDatabase = FirebaseDatabase.getInstance().getReference("users").child(userId).child("habits");

        rvHabits = findViewById(R.id.rv_habits);
        progressBar = findViewById(R.id.progress_bar);
        tvProgressPercent = findViewById(R.id.tv_progress_percent);
        tvCompletedText = findViewById(R.id.tv_completed_text);
        btnLogout = findViewById(R.id.btn_logout);
        FloatingActionButton fabAdd = findViewById(R.id.fab_add);

        rvHabits.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HabitAdapter(habitList, this);
        rvHabits.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddHabitActivity.class)));

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        loadHabits();
    }

    private void loadHabits() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                habitList.clear();
                int completedCount = 0;
                
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                String today = sdf.format(new Date());
                
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DATE, -1);
                String yesterday = sdf.format(cal.getTime());

                for (DataSnapshot data : snapshot.getChildren()) {
                    Habit habit = data.getValue(Habit.class);
                    if (habit != null) {
                        // Logic to reset completion for new day
                        if (habit.getLastCompletedDate() != null && !habit.getLastCompletedDate().equals(today)) {
                            // If it's a new day, we locally show it as not completed
                            // but we don't necessarily push to DB immediately here to avoid loops
                            habit.setCompleted(false);
                            
                            // Reset streak if yesterday was missed
                            if (!habit.getLastCompletedDate().equals(yesterday) && !habit.getLastCompletedDate().isEmpty()) {
                                habit.setStreak(0);
                            }
                        }
                        
                        habitList.add(habit);
                        if (habit.isCompleted()) {
                            completedCount++;
                        }
                    }
                }
                adapter.setHabits(habitList);
                updateProgress(completedCount, habitList.size());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if (error.getCode() != DatabaseError.PERMISSION_DENIED) {
                   Toast.makeText(MainActivity.this, "Failed to load habits", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void updateProgress(int completed, int total) {
        tvCompletedText.setText(completed + "/" + total + " Completed");
        if (total == 0) {
            progressBar.setProgress(0);
            tvProgressPercent.setText("0%");
            return;
        }
        int percent = (completed * 100) / total;
        progressBar.setProgress(percent);
        tvProgressPercent.setText(percent + "%");
    }

    @Override
    public void onHabitClick(Habit habit) {
    }

    @Override
    public void onHabitStatusChanged(Habit habit, boolean isCompleted) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        
        if (isCompleted) {
            habit.setStreak(habit.getStreak() + 1);
            habit.setLastCompletedDate(today);
            Toast.makeText(this, "Streak increased! 🔥", Toast.LENGTH_SHORT).show();
        } else {
            if (habit.getStreak() > 0) {
                habit.setStreak(habit.getStreak() - 1);
            }
            habit.setLastCompletedDate("");
        }
        
        habit.setCompleted(isCompleted);
        mDatabase.child(habit.getId()).setValue(habit);
    }

    @Override
    public void onHabitLongClick(Habit habit) {
    }

    @Override
    public void onDeleteClick(Habit habit) {
        mDatabase.child(habit.getId()).removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(MainActivity.this, "Habit deleted", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
