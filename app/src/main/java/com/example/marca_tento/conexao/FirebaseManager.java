
package com.example.marca_tento.conexao;

import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class FirebaseManager {

    private static final String TAG = "FIREBASE_AUTH";

    private static FirebaseAuth auth;
    private static FirebaseFirestore firestore;

    public interface AuthCallback {
        void onSuccess(String uid);
        void onError(Exception erro);
    }

    private FirebaseManager() {
        // Impede criar instâncias desta classe.
    }

    public static FirebaseAuth getAuth() {
        if (auth == null) {
            auth = FirebaseAuth.getInstance();
        }

        return auth;
    }

    public static FirebaseFirestore getFirestore() {
        if (firestore == null) {
            firestore = FirebaseFirestore.getInstance();
        }

        return firestore;
    }

    public static String getUid() {
        FirebaseUser usuario = getAuth().getCurrentUser();

        if (usuario != null) {
            return usuario.getUid();
        }

        return null;
    }

    public static void autenticar(AuthCallback callback) {

        Log.d(TAG, "Iniciando autenticação Firebase...");

        FirebaseUser usuario = getAuth().getCurrentUser();

        // Se já estiver autenticado, não precisa fazer login novamente.
        if (usuario != null) {

            Log.d(TAG, "Usuário já autenticado. UID: " + usuario.getUid());

            callback.onSuccess(usuario.getUid());
            return;
        }

        // Realiza login anônimo.
        Log.d(TAG, "Realizando autenticação anônima...");

        getAuth().signInAnonymously()
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser novoUsuario =
                                getAuth().getCurrentUser();

                        if (novoUsuario != null) {

                            Log.d(TAG,
                                    "Autenticação realizada com sucesso. UID: "
                                            + novoUsuario.getUid());

                            callback.onSuccess(novoUsuario.getUid());

                        } else {

                            Exception erro = new Exception(
                                    "Não foi possível obter o UID."
                            );

                            Log.e(TAG, erro.getMessage(), erro);

                            callback.onError(erro);
                        }

                    } else {

                        Exception erro = task.getException();

                        if (erro == null) {
                            erro = new Exception(
                                    "Falha na autenticação Firebase."
                            );
                        }

                        Log.e(TAG,
                                "Erro ao autenticar no Firebase: "
                                        + erro.getMessage(),
                                erro);

                        callback.onError(erro);
                    }
                });
    }
}
