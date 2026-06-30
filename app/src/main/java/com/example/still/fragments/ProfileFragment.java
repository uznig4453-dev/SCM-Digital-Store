package com.example.still.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.still.MainActivity;
import com.example.still.R;

public class ProfileFragment extends Fragment {

    private TextView textUserName;
    private TextView textUserEmail;
    private TextView textOrderCount;
    private TextView textOrderHistory;
    private Button buttonEditProfile;
    private Button buttonLogout;
    private Button buttonLogin;
    private Button buttonRegister;
    private LinearLayout userInfoLayout;
    private LinearLayout guestInfoLayout;
    private ImageView imageAvatar;

    private MainActivity mainActivity;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        initViews(view);
        setupListeners();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        updateUI();
    }

    private void initViews(View view) {
        textUserName = view.findViewById(R.id.text_user_name);
        textUserEmail = view.findViewById(R.id.text_user_email);
        textOrderCount = view.findViewById(R.id.text_order_count);
        textOrderHistory = view.findViewById(R.id.text_order_history);
        buttonEditProfile = view.findViewById(R.id.button_edit_profile);
        buttonLogout = view.findViewById(R.id.button_logout);
        buttonLogin = view.findViewById(R.id.button_login);
        buttonRegister = view.findViewById(R.id.button_register);
        userInfoLayout = view.findViewById(R.id.user_info_layout);
        guestInfoLayout = view.findViewById(R.id.guest_info_layout);
        imageAvatar = view.findViewById(R.id.image_avatar);

        if (getActivity() instanceof MainActivity) {
            mainActivity = (MainActivity) getActivity();
        }

        updateUI();
    }

    private void setupListeners() {
        buttonLogout.setOnClickListener(v -> showLogoutDialog());

        buttonLogin.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_profile_to_login);
        });

        buttonRegister.setOnClickListener(v -> {
            Navigation.findNavController(v).navigate(R.id.action_profile_to_register);
        });

        buttonEditProfile.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Редактирование профиля будет доступно позже", Toast.LENGTH_SHORT).show();
        });

        textOrderHistory.setOnClickListener(v -> {
            if (mainActivity != null && mainActivity.isLoggedIn()) {
                Toast.makeText(getContext(), "История заказов", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Войдите в аккаунт для просмотра заказов", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateUI() {
        if (getActivity() == null) return;

        if (mainActivity == null) {
            if (getActivity() instanceof MainActivity) {
                mainActivity = (MainActivity) getActivity();
            }
        }

        if (mainActivity == null) return;

        boolean isLoggedIn = mainActivity.isLoggedIn();

        if (isLoggedIn) {
            userInfoLayout.setVisibility(View.VISIBLE);
            guestInfoLayout.setVisibility(View.GONE);

            String email = mainActivity.getCurrentUserEmail();
            if (email != null && !email.isEmpty()) {
                textUserEmail.setText(email);
                String name = email.substring(0, email.indexOf('@'));
                textUserName.setText(name);
            } else {
                textUserEmail.setText("user@example.com");
                textUserName.setText("Пользователь");
            }

            textOrderCount.setText("0");

        } else {
            userInfoLayout.setVisibility(View.GONE);
            guestInfoLayout.setVisibility(View.VISIBLE);
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Выход из аккаунта")
                .setMessage("Вы уверены, что хотите выйти?")
                .setPositiveButton("ВЫЙТИ", (dialog, which) -> performLogout())
                .setNegativeButton("ОТМЕНА", null)
                .show();
    }

    private void performLogout() {
        Toast.makeText(getContext(), "Выход...", Toast.LENGTH_SHORT).show();

        if (mainActivity != null) {
            mainActivity.setLoggedIn(false, null);
            updateUI();
            Toast.makeText(getContext(), "✅ Выход выполнен успешно", Toast.LENGTH_SHORT).show();
        }
    }
}