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
import com.example.still.MainActivity;
import com.example.still.R;
import com.example.still.services.AuthService;

public class LoginFragment extends Fragment {

    private EditText editEmail;
    private EditText editPassword;
    private Button buttonLogin;
    private TextView textRegister;
    private TextView textForgotPassword;
    private ProgressBar progressBar;
    private MainActivity mainActivity;

    // Для определения, откуда пришли
    private String source = "";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);

        initViews(view);
        setupListeners();

        // Получаем источник, откуда пришли (если есть)
        if (getArguments() != null) {
            source = getArguments().getString("source", "");
        }

        return view;
    }

    private void initViews(View view) {
        editEmail = view.findViewById(R.id.edit_email);
        editPassword = view.findViewById(R.id.edit_password);
        buttonLogin = view.findViewById(R.id.button_login);
        textRegister = view.findViewById(R.id.text_register);
        textForgotPassword = view.findViewById(R.id.text_forgot_password);
        progressBar = view.findViewById(R.id.progress_bar);

        if (getActivity() instanceof MainActivity) {
            mainActivity = (MainActivity) getActivity();
        }
    }

    private void setupListeners() {
        buttonLogin.setOnClickListener(v -> performLogin());

        textRegister.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_login_to_register);
        });

        textForgotPassword.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Функция восстановления пароля будет доступна позже", Toast.LENGTH_SHORT).show();
        });
    }

    private void performLogin() {
        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(getContext(), "Заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        new Thread(() -> {
            AuthService.Result result = AuthService.login(email, password);

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    setLoading(false);

                    if (result.isSuccess()) {
                        if (mainActivity != null) {
                            mainActivity.setLoggedIn(true, email);
                        }

                        Toast.makeText(getContext(), "✅ Вход выполнен успешно!", Toast.LENGTH_SHORT).show();

                        // Возвращаемся назад (на предыдущий экран)
                        if (getView() != null) {
                            Navigation.findNavController(getView()).popBackStack();
                        }
                    } else {
                        Toast.makeText(getContext(), "❌ " + result.getError(), Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }).start();
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        buttonLogin.setEnabled(!loading);
        buttonLogin.setText(loading ? "" : "ВОЙТИ");
    }
}