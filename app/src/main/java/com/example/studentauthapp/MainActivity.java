package com.example.studentauthapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

/**
 * Главный экран приложения после входа пользователя.
 * Отображает имя, email и дату регистрации.
 * Использует Firebase Realtime Database для чтения данных пользователя.
 */
public class MainActivity extends AppCompatActivity {

    private TextView textViewName, textViewEmail, textViewDate;
    private Button buttonLogout;
    private FirebaseAuth mAuth;

    // URL базы данных в регионе europe-west1
    private static final String DATABASE_URL =
            "https://studentauthapp-5407d-default-rtdb.europe-west1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textViewName = findViewById(R.id.textViewName);
        textViewEmail = findViewById(R.id.textViewEmail);
        textViewDate = findViewById(R.id.textViewDate);
        buttonLogout = findViewById(R.id.buttonLogout);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        // Проверка, что пользователь авторизован
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String uid = currentUser.getUid();

        // Получение данных пользователя из Realtime Database
        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
        database.getReference("Users").child(uid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            User user = snapshot.getValue(User.class);
                            if (user != null) {
                                textViewName.setText("Имя: " + user.getName());
                                textViewEmail.setText("Email: " + user.getEmail());
                                textViewDate.setText("Дата регистрации: " + user.getRegistrationDate());
                            }
                        } else {
                            Toast.makeText(MainActivity.this, "Данные пользователя не найдены", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(MainActivity.this, "Ошибка базы: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

        // Кнопка выхода из аккаунта
        buttonLogout.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(MainActivity.this, "Вы вышли из системы", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });
    }
}
