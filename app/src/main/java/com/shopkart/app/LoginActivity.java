package com.shopkart.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

/** Demo login: sirf input validate hota hai, password kahin save nahi hota. */
public class LoginActivity extends BaseActivity {
    private boolean signup;
    private EditText name, user, password;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        name = findViewById(R.id.inputName);
        user = findViewById(R.id.inputUser);
        password = findViewById(R.id.inputPassword);
        if (savedInstanceState != null) signup = savedInstanceState.getBoolean("signup");

        findViewById(R.id.btnLogin).setOnClickListener(v -> submit());
        findViewById(R.id.btnSwitch).setOnClickListener(v -> {
            signup = !signup;
            applyMode();
        });
        findViewById(R.id.btnForgot).setOnClickListener(v -> Ui.info(this, getString(R.string.forgot),
                "Demo app: koi bhi 6+ character password chalega."));
        findViewById(R.id.btnGoogle).setOnClickListener(v -> demoLogin("Google"));
        findViewById(R.id.btnApple).setOnClickListener(v -> demoLogin("Apple"));
        applyMode();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putBoolean("signup", signup);
    }

    private void applyMode() {
        name.setVisibility(signup ? View.VISIBLE : View.GONE);
        ((TextView) findViewById(R.id.title)).setText(signup ? R.string.create_account : R.string.welcome);
        ((Button) findViewById(R.id.btnLogin)).setText(signup ? R.string.signup : R.string.login);
        ((TextView) findViewById(R.id.btnSwitch)).setText(signup ? R.string.have_account : R.string.no_account);
    }

    private void submit() {
        String id = user.getText().toString().trim();
        String pass = password.getText().toString();
        String fullName = name.getText().toString().trim();

        if (signup && fullName.length() < 2) {
            name.setError("Apna naam likhein");
            name.requestFocus();
            return;
        }
        boolean email = Patterns.EMAIL_ADDRESS.matcher(id).matches();
        boolean mobile = id.matches("[6-9]\\d{9}");
        if (!email && !mobile) {
            user.setError("Sahi email ya 10 digit mobile number daalein");
            user.requestFocus();
            return;
        }
        if (pass.length() < 6) {
            password.setError("Password kam se kam 6 characters ka ho");
            password.requestFocus();
            return;
        }
        if (!signup) {
            fullName = id.equals(store.getString("contact", "")) ? store.getString("name", "Akshay") : "Akshay";
        }
        enter(fullName, id);
    }

    private void demoLogin(String provider) {
        toast(provider + " demo login");
        enter("Akshay", "akshay@example.com");
    }

    private void enter(String fullName, String contact) {
        store.login(fullName, contact);
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
