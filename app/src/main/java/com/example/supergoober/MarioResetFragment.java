package com.example.supergoober;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class MarioResetFragment extends Fragment {

    private FirebaseAuth mAuth;
    private TextInputEditText etResetEmail;
    private MaterialButton btnSendReset;
    private Button btnResetBackToLogin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mario_reset, container, false);

        mAuth = FirebaseAuth.getInstance();

        etResetEmail = view.findViewById(R.id.etResetEmail);
        btnSendReset = view.findViewById(R.id.btnSendReset);
        btnResetBackToLogin = view.findViewById(R.id.btnResetBackToLogin);

        btnSendReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetPassword();
            }
        });

        btnResetBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                    getParentFragmentManager().popBackStack();
                } else {
                    getParentFragmentManager()
                            .beginTransaction()
                            .replace(R.id.fragmentContainer, new MarioLoginFragment())
                            .commit();
                }
            }
        });

        return view;
    }

    private void resetPassword() {
        String email = etResetEmail.getText() != null ? etResetEmail.getText().toString().trim() : "";

        if (TextUtils.isEmpty(email)) {
            etResetEmail.setError("Enter your email to reset password");
            etResetEmail.requestFocus();
            return;
        }

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(getContext(), "Password reset email sent!", Toast.LENGTH_SHORT).show();
                            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                                getParentFragmentManager().popBackStack();
                            } else {
                                getParentFragmentManager()
                                        .beginTransaction()
                                        .replace(R.id.fragmentContainer, new MarioLoginFragment())
                                        .commit();
                            }
                        } else {
                            Toast.makeText(getContext(), "Failed to send reset email: " +
                                    (task.getException() != null ? task.getException().getMessage() : "Unknown error"),
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}
