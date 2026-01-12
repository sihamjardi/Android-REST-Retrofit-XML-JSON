package ma.projet.restclient.api;

import java.util.List;

import ma.projet.restclient.entities.Compte;
import ma.projet.restclient.entities.CompteList;
import retrofit2.Call;
import retrofit2.http.*;

public interface CompteService {

    // =========================
    // Récupération JSON
    // =========================
    @GET("banque/comptes")
    @Headers("Accept: application/json")
    Call<List<Compte>> getAllJson();

    // =========================
    // Récupération XML
    // =========================
    @GET("banque/comptes")
    @Headers("Accept: application/xml")
    Call<CompteList> getAllXml();
    // =========================
    // CRUD
    // =========================
    // ---------- GET BY ID ----------
    @GET("banque/comptes/{id}")
    @Headers("Accept: application/json")
    Call<Compte> getById(@Path("id") Long id);

    // ---------- CREATE / UPDATE / DELETE ----------
    // (On envoie JSON : stable + simple)
    @POST("banque/comptes")
    @Headers("Content-Type: application/json")
    Call<Compte> create(@Body Compte compte);

    @PUT("banque/comptes/{id}")
    @Headers("Content-Type: application/json")
    Call<Compte> update(@Path("id") Long id, @Body Compte compte);

    @DELETE("banque/comptes/{id}")
    Call<Void> delete(@Path("id") Long id);
}
