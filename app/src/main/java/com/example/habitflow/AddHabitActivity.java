package com.example.habitflow;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.Locale;

public class AddHabitActivity extends AppCompatActivity {

    private EditText etHabitName;
    private TextView tvHour, tvMinute, tvAmPm;
    private String selectedTime = "07:30";
    private int selectedHour = 7, selectedMinute = 30;

    private DatabaseReference mDatabase;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_habit);

        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            mDatabase = FirebaseDatabase.getInstance().getReference("users").child(userId).child("habits");
        }

        etHabitName = findViewById(R.id.et_habit_name);
        tvHour = findViewById(R.id.tv_hour);
        tvMinute = findViewById(R.id.tv_minute);
        tvAmPm = findViewById(R.id.tv_am_pm);
        
        Button btnSelectTime = findViewById(R.id.btn_select_time);
        Button btnSave = findViewById(R.id.btn_save_habit);
        ImageView btnBack = findViewById(R.id.btn_back);

        btnSelectTime.setOnClickListener(v -> showTimePicker());
        btnSave.setOnClickListener(v -> saveHabit());
        btnBack.setOnClickListener(v -> finish());

        // Inspirations
        Chip chipDigitalDetox = findViewById(R.id.chip_digital_detox);
        Chip chipHydrate = findViewById(R.id.chip_hydrate);
        Chip chipRead = findViewById(R.id.chip_read);

        chipDigitalDetox.setOnClickListener(v -> etHabitName.setText("Digital Detox"));
        chipHydrate.setOnClickListener(v -> etHabitName.setText("Hydrate"));
        chipRead.setOnClickListener(v -> etHabitName.setText("Read 10 Pages"));
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minuteOfHour) -> {
            selectedHour = hourOfDay;
            selectedMinute = minuteOfHour;
            
            String amPm = (hourOfDay >= 12) ? "PM" : "AM";
            int displayHour = (hourOfDay > 12) ? hourOfDay - 12 : (hourOfDay == 0 ? 12 : hourOfDay);
            
            tvHour.setText(String.format(Locale.getDefault(), "%02d", displayHour));
            tvMinute.setText(String.format(Locale.getDefault(), "%02d", minuteOfHour));
            tvAmPm.setText(amPm);
            
            selectedTime = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfHour);
        }, selectedHour, selectedMinute, false);
        timePickerDialog.show();
    }

    private void saveHabit() {
        String name = etHabitName.getText().toString().trim();
        if (name.isEmpty()) {
            etHabitName.setError("Name is required");
            return;
        }

        if (mDatabase == null) return;

        String id = mDatabase.push().getKey();
        Habit habit = new Habit(id, name, selectedTime);

        if (id != null) {
            mDatabase.child(id).setValue(habit).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    scheduleReminder(habit);
                    Toast.makeText(AddHabitActivity.this, "Habit added!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }
    }

    private void scheduleReminder(Habit habit) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("habitName", habit.getName());
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, habit.getId().hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
        calendar.set(Calendar.MINUTE, selectedMinute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.before(Calendar.getInstance())) {
            calendar.add(Calendar.DATE, 1);
        }

        if (alarmManager != null) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            } catch (SecurityException e) {
                // For Android 12+, SCHEDULE_EXACT_ALARM permission might be needed or denied
                alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        }
    }
}
