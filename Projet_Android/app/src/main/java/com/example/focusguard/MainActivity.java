package com.example.focusguard;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.List;

/**
 * ============================================================
 * ACTIVITÉ 2 : MainActivity (Membre 2)
 * ============================================================
 * Tableau de bord 100% RÉEL :
 * - Lit le temps d'écran total de l'appareil aujourd'hui via UsageStatsManager
 * - Affiche le vrai top des applications utilisées sur l'émulateur
 * - Calcule le vrai pourcentage de l'objectif
 * ============================================================
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_APPS = 101;
    private static final int OBJECTIF_JOURNALIER_MINUTES = 240; // 4h00

    private TextView tvGreeting;
    private TextView tvScreenTime;
    private TextView tvGoalPercent;
    private TextView tvGoalLabel;
    private ProgressBar progressGoal;

    private TextView tvPickupsValue;
    private TextView tvLongestSessionValue;

    private View layoutTopApp1, layoutTopApp2, layoutTopApp3;
    private View dividerTopApp1, dividerTopApp2;
    private TextView tvTopApp1Name, tvTopApp1Time;
    private TextView tvTopApp2Name, tvTopApp2Time;
    private TextView tvTopApp3Name, tvTopApp3Time;

    private Button btnViewApps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Liaison des vues
        tvGreeting = findViewById(R.id.tvGreeting);
        tvScreenTime = findViewById(R.id.tvScreenTime);
        tvGoalPercent = findViewById(R.id.tvGoalPercent);
        tvGoalLabel = findViewById(R.id.tvGoalLabel);
        progressGoal = findViewById(R.id.progressGoal);

        tvPickupsValue = findViewById(R.id.tvPickupsValue);
        tvLongestSessionValue = findViewById(R.id.tvLongestSessionValue);

        layoutTopApp1 = findViewById(R.id.layoutTopApp1);
        layoutTopApp2 = findViewById(R.id.layoutTopApp2);
        layoutTopApp3 = findViewById(R.id.layoutTopApp3);
        dividerTopApp1 = findViewById(R.id.dividerTopApp1);
        dividerTopApp2 = findViewById(R.id.dividerTopApp2);

        tvTopApp1Name = findViewById(R.id.tvTopApp1Name);
        tvTopApp1Time = findViewById(R.id.tvTopApp1Time);
        tvTopApp2Name = findViewById(R.id.tvTopApp2Name);
        tvTopApp2Time = findViewById(R.id.tvTopApp2Time);
        tvTopApp3Name = findViewById(R.id.tvTopApp3Name);
        tvTopApp3Time = findViewById(R.id.tvTopApp3Time);

        btnViewApps = findViewById(R.id.btnViewApps);

        // Nom d'utilisateur (corrigé pour éviter l'affichage de %1$s)
        configurerSalutation();

        // Clic Voir toutes les applications
        btnViewApps.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AppUsageActivity.class);
            intent.putExtra("userCategory", "Aujourd'hui");
            startActivityForResult(intent, REQUEST_CODE_APPS);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Actualiser avec les vraies données à chaque retour sur l'écran
        chargerStatistiquesReelles();
    }

    private void configurerSalutation() {
        String username = getIntent().getStringExtra("username");
        if (username == null || username.trim().isEmpty()) {
            username = "Admin";
        }
        String nomFormate = username.substring(0, 1).toUpperCase() + username.substring(1);
        tvGreeting.setText(getString(R.string.greeting_user, nomFormate));
    }

    /**
     * Lit les vraies données depuis Android UsageStatsManager et met à jour le Dashboard en direct.
     */
    private void chargerStatistiquesReelles() {
        UsageStatsHelper.DashboardStats stats = UsageStatsHelper.getRealDashboardStats(this);

        // 1. Temps total réel
        tvScreenTime.setText(stats.getFormattedTotalTime());

        // 2. Objectif calculé
        int pourcentage = Math.min((stats.totalMinutes * 100) / OBJECTIF_JOURNALIER_MINUTES, 100);
        progressGoal.setProgress(pourcentage);
        tvGoalPercent.setText(pourcentage + "%");
        tvGoalLabel.setText(String.format("Objectif : 4h 00min (%d%% consommé)", pourcentage));

        // 3. Déverrouillages et session maximale réels
        tvPickupsValue.setText(stats.unlockCount + " fois");
        tvLongestSessionValue.setText(stats.longestSessionMinutes + " min");

        // 4. Vrai Top 3 des applications utilisées aujourd'hui
        List<UsageStatsHelper.AppUsageStat> topList = stats.topApps;

        // App 1
        if (topList.size() > 0) {
            layoutTopApp1.setVisibility(View.VISIBLE);
            tvTopApp1Name.setText(topList.get(0).name);
            tvTopApp1Time.setText(topList.get(0).getFormattedTime());
        } else {
            layoutTopApp1.setVisibility(View.GONE);
        }

        // App 2
        if (topList.size() > 1) {
            layoutTopApp2.setVisibility(View.VISIBLE);
            dividerTopApp1.setVisibility(View.VISIBLE);
            tvTopApp2Name.setText(topList.get(1).name);
            tvTopApp2Time.setText(topList.get(1).getFormattedTime());
        } else {
            layoutTopApp2.setVisibility(View.GONE);
            dividerTopApp1.setVisibility(View.GONE);
        }

        // App 3
        if (topList.size() > 2) {
            layoutTopApp3.setVisibility(View.VISIBLE);
            dividerTopApp2.setVisibility(View.VISIBLE);
            tvTopApp3Name.setText(topList.get(2).name);
            tvTopApp3Time.setText(topList.get(2).getFormattedTime());
        } else {
            layoutTopApp3.setVisibility(View.GONE);
            dividerTopApp2.setVisibility(View.GONE);
        }
    }

    // ===== MENU D'OPTIONS =====

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            confirmerDeconnexion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmerDeconnexion() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_logout_title))
                .setMessage(getString(R.string.dialog_logout_message))
                .setIcon(R.drawable.ic_lock)
                .setPositiveButton(getString(R.string.dialog_yes), (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(getString(R.string.dialog_no), null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_APPS && resultCode == RESULT_OK && data != null) {
            String message = data.getStringExtra("successMessage");
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            }
        }
    }
}
