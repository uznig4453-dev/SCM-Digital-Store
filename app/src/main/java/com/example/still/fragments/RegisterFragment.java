package com.example.still.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.still.R;
import com.example.still.services.AuthService;

public class RegisterFragment extends Fragment {

    private EditText editName;
    private EditText editEmail;
    private EditText editPassword;
    private EditText editConfirmPassword;
    private Button buttonRegister;
    private TextView textLogin;
    private ProgressBar progressBar;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_register, container, false);

        initViews(view);
        setupListeners();

        return view;
    }

    private void initViews(View view) {
        editName = view.findViewById(R.id.edit_name);
        editEmail = view.findViewById(R.id.edit_email);
        editPassword = view.findViewById(R.id.edit_password);
        editConfirmPassword = view.findViewById(R.id.edit_confirm_password);
        buttonRegister = view.findViewById(R.id.button_register);
        textLogin = view.findViewById(R.id.text_login);
        progressBar = view.findViewById(R.id.progress_bar);
    }

    private void setupListeners() {
        buttonRegister.setOnClickListener(v -> performRegistration());

        textLogin.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_register_to_login);
        });
    }

    private void performRegistration() {
        String name = editName.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();
        String confirmPassword = editConfirmPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(getContext(), "Пароли не совпадают", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(getContext(), "Пароль должен быть не менее 6 символов", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        new Thread(() -> {
            AuthService.Result result = AuthService.register(email, password);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    setLoading(false);

                    if (result.isSuccess()) {
                        Toast.makeText(getContext(), "✅ " + result.getData(), Toast.LENGTH_LONG).show();

                        if (getView() != null) {
                            Navigation.findNavController(getView()).navigate(R.id.action_register_to_login);
                        }
                    } else {
                        String error = result.getError();
                        if (error != null && error.contains("rate limit")) {
                            Toast.makeText(getContext(),
                                    "❌ Превышен лимит регистраций. Попробуйте через час",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(getContext(), "❌ " + error, Toast.LENGTH_LONG).show();
                        }
                    }
                });
            }
        }).start();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonRegister.setEnabled(!loading);
        buttonRegister.setText(loading ? "" : "ЗАРЕГИСТРИРОВАТЬСЯ");
    }
}