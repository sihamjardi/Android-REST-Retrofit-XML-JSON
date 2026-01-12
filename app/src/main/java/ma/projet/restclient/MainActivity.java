package ma.projet.restclient;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import ma.projet.restclient.adapter.CompteAdapter;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.repository.CompteRepository;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity
        implements CompteAdapter.OnDeleteClickListener, CompteAdapter.OnUpdateClickListener {

    private RecyclerView recyclerView;
    private CompteAdapter adapter;
    private RadioGroup formatGroup;
    private FloatingActionButton fabAdd;

    // Format courant sélectionné par user
    private String currentFormat = "JSON";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupRecycler();
        setupFormatSwitch();
        setupFab();

        // Charge au démarrage
        loadComptes();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        formatGroup = findViewById(R.id.formatGroup);
        fabAdd = findViewById(R.id.fabAdd);
    }

    private void setupRecycler() {
        adapter = new CompteAdapter(this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupFormatSwitch() {
        formatGroup.setOnCheckedChangeListener((group, checkedId) -> {
            currentFormat = (checkedId == R.id.radioXml) ? "XML" : "JSON";
            loadComptes();
        });
    }

    private void setupFab() {
        fabAdd.setOnClickListener(v -> showAddDialog());
    }

    // -------------------- LOAD --------------------
    private void loadComptes() {
        // Important: pour GET, on choisit le converter selon currentFormat
        CompteRepository repo = new CompteRepository(currentFormat);

        repo.getAll(currentFormat, new Callback<List<Compte>>() {
            @Override
            public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.updateData(response.body());
                } else {
                    showToast("Erreur chargement (réponse vide)");
                }
            }

            @Override
            public void onFailure(Call<List<Compte>> call, Throwable t) {
                showToast("Erreur réseau: " + t.getMessage());
            }
        });
    }

    // -------------------- ADD --------------------
    private void showAddDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        new AlertDialog.Builder(this)
                .setTitle("Ajouter un compte")
                .setView(dialogView)
                .setPositiveButton("Ajouter", (d, w) -> {

                    String soldeStr = etSolde.getText().toString().trim();
                    if (soldeStr.isEmpty()) {
                        showToast("Solde obligatoire");
                        return;
                    }

                    double solde = Double.parseDouble(soldeStr);
                    String type = (typeGroup.getCheckedRadioButtonId() == R.id.radioCourant)
                            ? "COURANT" : "EPARGNE";

                    Compte c = new Compte(null, solde, type, getCurrentDate());
                    addCompte(c);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void addCompte(Compte compte) {
        // Pour POST/PUT : JSON est généralement supporté par le serveur
        // Astuce changeable: si ton serveur accepte XML en POST, on peut adapter.
        CompteRepository repo = new CompteRepository("JSON");

        repo.create(compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte ajouté ✅");
                    loadComptes();
                } else {
                    showToast("Ajout échoué ❌");
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur ajout: " + t.getMessage());
            }
        });
    }

    // -------------------- UPDATE --------------------
    @Override
    public void onUpdateClick(Compte compte) {
        showUpdateDialog(compte);
    }

    private void showUpdateDialog(Compte compte) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_compte, null);
        EditText etSolde = dialogView.findViewById(R.id.etSolde);
        RadioGroup typeGroup = dialogView.findViewById(R.id.typeGroup);

        etSolde.setText(String.valueOf(compte.getSolde()));
        if ("EPARGNE".equalsIgnoreCase(compte.getType())) {
            typeGroup.check(R.id.radioEpargne);
        } else {
            typeGroup.check(R.id.radioCourant);
        }

        new AlertDialog.Builder(this)
                .setTitle("Modifier un compte")
                .setView(dialogView)
                .setPositiveButton("Modifier", (d, w) -> {
                    String soldeStr = etSolde.getText().toString().trim();
                    if (soldeStr.isEmpty()) {
                        showToast("Solde obligatoire");
                        return;
                    }

                    compte.setSolde(Double.parseDouble(soldeStr));
                    compte.setType(typeGroup.getCheckedRadioButtonId() == R.id.radioCourant
                            ? "COURANT" : "EPARGNE");

                    updateCompte(compte);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void updateCompte(Compte compte) {
        CompteRepository repo = new CompteRepository("JSON");

        repo.update(compte.getId(), compte, new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    showToast("Compte modifié ✅");
                    loadComptes();
                } else {
                    showToast("Modification échouée ❌");
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                showToast("Erreur modification: " + t.getMessage());
            }
        });
    }

    // -------------------- DELETE --------------------
    @Override
    public void onDeleteClick(Compte compte) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmation")
                .setMessage("Supprimer le compte ID=" + compte.getId() + " ?")
                .setPositiveButton("Oui", (d, w) -> deleteCompte(compte.getId()))
                .setNegativeButton("Non", null)
                .show();
    }

    private void deleteCompte(Long id) {
        CompteRepository repo = new CompteRepository("JSON");

        repo.delete(id, new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    showToast("Compte supprimé ✅");
                    loadComptes();
                } else {
                    showToast("Suppression échouée ❌");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                showToast("Erreur suppression: " + t.getMessage());
            }
        });
    }

    // -------------------- Utils --------------------
    private String getCurrentDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return sdf.format(Calendar.getInstance().getTime());
    }

    private void showToast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }
}
