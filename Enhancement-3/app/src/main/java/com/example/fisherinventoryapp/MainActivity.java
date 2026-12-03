package com.example.fisherinventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;
    private Button loginButton;
    private Button createAccountButton;

    private DatabaseHelper databaseHelper;

    // Run database and password operations off the UI thread
    private final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        usernameInput = findViewById(R.id.usernameInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        createAccountButton = findViewById(
                R.id.createAccountButton
        );

        databaseHelper = new DatabaseHelper(this);

        loginButton.setOnClickListener(v -> loginUser());

        createAccountButton.setOnClickListener(
                v -> createAccount()
        );
    }

    // Prevent repeated requests while processing
    private void setButtonsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        createAccountButton.setEnabled(enabled);
    }

    private void loginUser() {

        String username =
                usernameInput.getText().toString().trim();

        String password =
                passwordInput.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter a username and password.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        setButtonsEnabled(false);

        databaseExecutor.execute(() -> {

            boolean validUser = false;
            boolean errorOccurred = false;

            try {
                validUser = databaseHelper.checkUser(
                        username, password
                );
            } catch (Exception e) {
                Log.e("MainActivity", "Login failed", e);
                errorOccurred = true;
            }

            final boolean loginSuccessful = validUser;
            final boolean loginError = errorOccurred;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                setButtonsEnabled(true);

                if (loginError) {
                    Toast.makeText(
                            this,
                            "Login could not be completed.",
                            Toast.LENGTH_SHORT
                    ).show();

                } else if (loginSuccessful) {

                    Toast.makeText(
                            this,
                            "Login successful.",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent intent = new Intent(
                            MainActivity.this,
                            InventoryActivity.class
                    );

                    startActivity(intent);

                } else {
                    Toast.makeText(
                            this,
                            "Incorrect username or password.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });
    }

    private void createAccount() {

        String username =
                usernameInput.getText().toString().trim();

        String password =
                passwordInput.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter a username and password.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        setButtonsEnabled(false);

        databaseExecutor.execute(() -> {

            // 1 = duplicate, 2 = created,
            // 3 = failed, 4 = error
            int result;

            try {
                if (databaseHelper.userExists(username)) {
                    result = 1;
                } else if (databaseHelper.addUser(
                        username, password)) {
                    result = 2;
                } else {
                    result = 3;
                }

            } catch (Exception e) {
                Log.e(
                        "MainActivity",
                        "Account creation failed",
                        e
                );
                result = 4;
            }

            final int accountResult = result;

            runOnUiThread(() -> {

                if (isFinishing() || isDestroyed()) {
                    return;
                }

                setButtonsEnabled(true);

                if (accountResult == 1) {

                    Toast.makeText(
                            this,
                            "That username already exists.",
                            Toast.LENGTH_SHORT
                    ).show();

                } else if (accountResult == 2) {

                    Toast.makeText(
                            this,
                            "Account created. You can now log in.",
                            Toast.LENGTH_SHORT
                    ).show();

                    passwordInput.setText("");

                } else {

                    Toast.makeText(
                            this,
                            "Account could not be created.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        databaseExecutor.shutdown();
        super.onDestroy();
    }
}