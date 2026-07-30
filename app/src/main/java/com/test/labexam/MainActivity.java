package com.test.labexam;

import android.os.Bundle;
import android.view.View;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import com.test.labexam.ui.DetailFragment;
import com.test.labexam.ui.ExpenseViewModel;
import com.test.labexam.ui.ListFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Adjust padding for system bars
        View mainLayout = findViewById(R.id.main_container);
        if (mainLayout == null) mainLayout = findViewById(android.R.id.content);
        
        ViewCompat.setOnApplyWindowInsetsListener(mainLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize ViewModel
        new ViewModelProvider(this).get(ExpenseViewModel.class);

        boolean isTwoPane = findViewById(R.id.detail_container) != null;

        if (savedInstanceState == null) {
            if (isTwoPane) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.list_container, new ListFragment())
                        .replace(R.id.detail_container, new DetailFragment())
                        .commit();
            } else {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.main_container, new ListFragment())
                        .commit();
            }
        }
    }
}
