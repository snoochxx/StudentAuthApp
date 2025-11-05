package com.example.studentauthapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Экран регистрации нового пользователя.
 * Использует Firebase Authentication для создания аккаунта
 * и Firebase Realtime Database для сохранения имени и даты регистрации.
 */
public class RegisterActivity extends AppCompatActivity {

    private EditText editTextName, editTextEmail, editTextPassword;
    private Button buttonRegister;
    private FirebaseAuth mAuth;

    private static final String DATABASE_URL =
            "https://studentauthapp-5407d-default-rtdb.europe-west1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegister = findViewById(R.id.buttonRegister);

        mAuth = FirebaseAuth.getInstance();

        buttonRegister.setOnClickListener(v -> registerUser());
    }

    /**
     * Регистрация нового пользователя через FirebaseAuth.
     * После успешной регистрации данные пользователя записываются в Realtime Database.
     */
    private void registerUser() {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Пароль должен содержать минимум 6 символов", Toast.LENGTH_SHORT).show();
            return;
        }

        // Создаем пользователя через Firebase Authentication
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser == null) {
                            Toast.makeText(this, "Ошибка регистрации пользователя", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Дата регистрации
                        String registrationDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

                        // Создание объекта User для базы
                        User user = new User(name, email, registrationDate);

                        // Запись данных в Realtime Database
                        FirebaseDatabase database = FirebaseDatabase.getInstance(DATABASE_URL);
                        database.getReference("Users")
                                .child(firebaseUser.getUid())
                                .setValue(user)
                                .addOnCompleteListener(dbTask -> {
                                    if (dbTask.isSuccessful()) {
                                        Toast.makeText(this, "Регистрация прошла успешно", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(this, MainActivity.class));
                                        finish();
                                    } else {
                                        Toast.makeText(this, "Ошибка записи данных: " +
                                                        (dbTask.getException() != null ? dbTask.getException().getMessage() : "неизвестная ошибка"),
                                                Toast.LENGTH_LONG).show();
                                    }
                                });

                    } else {
                        Toast.makeText(this, "Ошибка регистрации: " +
                                        (task.getException() != null ? task.getException().getMessage() : "неизвестная ошибка"),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
