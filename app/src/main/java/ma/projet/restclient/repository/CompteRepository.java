package ma.projet.restclient.repository;

import android.util.Log;

import java.util.List;

import ma.projet.restclient.api.CompteService;
import ma.projet.restclient.config.RetrofitClient;
import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Couche intermédiaire: UI <-> API
 * Changeable: ajouter caching, LiveData, ViewModel, etc.
 */
public class CompteRepository {

    private final CompteService service;

    public CompteRepository(String formatForGet) {
        service = RetrofitClient.getClient(formatForGet).create(CompteService.class);
    }

    // --------- GET ALL (JSON/XML) ----------
    public void getAll(String format, Callback<List<Compte>> callback) {
        if ("XML".equalsIgnoreCase(format)) {
            service.getAllXml().enqueue(new Callback<CompteList>() {
                @Override
                public void onResponse(Call<CompteList> call, Response<CompteList> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        callback.onResponse(null, Response.success(response.body().getComptes()));
                    } else {
                        callback.onFailure(null, new Exception("Réponse XML invalide"));
                    }
                }

                @Override
                public void onFailure(Call<CompteList> call, Throwable t) {
                    callback.onFailure(null, t);
                }
            });
        } else {
            service.getAllJson().enqueue(callback);
        }
    }

    // --------- CREATE / UPDATE / DELETE ----------
    // Ici on utilise service (même client) mais c’est OK car POST/PUT renvoient JSON généralement.
    public void create(Compte compte, Callback<Compte> callback) {
        service.create(compte).enqueue(callback);
    }

    public void update(Long id, Compte compte, Callback<Compte> callback) {
        service.update(id, compte).enqueue(callback);
    }

    public void delete(Long id, Callback<Void> callback) {
        service.delete(id).enqueue(callback);
    }
}
