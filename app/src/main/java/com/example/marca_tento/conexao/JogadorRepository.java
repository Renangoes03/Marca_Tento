
package com.example.marca_tento.conexao;

import com.example.marca_tento.model.Jogador;
import com.example.marca_tento.utils.GeradorID;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class JogadorRepository {

    private static final String COLECAO = "jogadores";

    private final FirebaseFirestore firestore;

    public JogadorRepository() {
        firestore = FirebaseManager.getFirestore();
    }

    // =====================================
    // CALLBACKS
    // =====================================

    public interface CadastroCallback {
        void sucesso(String jogadorId);
        void erro(String mensagem);
    }

    public interface ConsultaCallback {
        void sucesso(Jogador jogador);
        void erro(String mensagem);
    }

    public interface ListaCallback {
        void sucesso(List<Jogador> jogadores);
        void erro(String mensagem);
    }

    // =====================================
    // CADASTRAR JOGADOR
    // =====================================

    public void cadastrarJogador(
            String nome,
            String apelido,
            CadastroCallback callback) {

        if (nome == null || nome.trim().isEmpty()) {
            callback.erro("Informe o nome do jogador.");
            return;
        }

        String uid = FirebaseManager.getUid();

        if (uid == null || uid.isEmpty()) {
            callback.erro("Usuário não autenticado.");
            return;
        }

        String jogadorId = GeradorID.gerarJogadorId();

        String apelidoFinal = apelido == null
                ? ""
                : apelido.trim();

        Jogador jogador = new Jogador(
                nome.trim(),
                apelidoFinal,
                uid
        );

        jogador.setJogadorId(jogadorId);
        jogador.setCriadoEm(Timestamp.now());

        firestore.collection(COLECAO)
                .document(jogadorId)
                .set(jogador)
                .addOnSuccessListener(unused ->
                        callback.sucesso(jogadorId)
                )
                .addOnFailureListener(e ->
                        callback.erro(
                                "Erro ao cadastrar jogador: "
                                        + e.getMessage()
                        )
                );
    }

    // =====================================
    // BUSCAR JOGADOR PELO ID
    // =====================================

    public void buscarJogador(
            String jogadorId,
            ConsultaCallback callback) {

        if (jogadorId == null || jogadorId.trim().isEmpty()) {
            callback.erro("ID do jogador inválido.");
            return;
        }

        firestore.collection(COLECAO)
                .document(jogadorId)
                .get()
                .addOnSuccessListener(documento -> {

                    if (!documento.exists()) {
                        callback.erro("Jogador não encontrado.");
                        return;
                    }

                    Jogador jogador =
                            documento.toObject(Jogador.class);

                    if (jogador != null) {
                        jogador.setJogadorId(documento.getId());
                        callback.sucesso(jogador);
                    } else {
                        callback.erro(
                                "Não foi possível ler os dados do jogador."
                        );
                    }
                })
                .addOnFailureListener(e ->
                        callback.erro(
                                "Erro ao consultar jogador: "
                                        + e.getMessage()
                        )
                );
    }

    // =====================================
    // ATUALIZAR JOGADOR
    // =====================================

    public void atualizarJogador(
            String jogadorId,
            String nome,
            String apelido,
            CadastroCallback callback) {

        if (jogadorId == null || jogadorId.trim().isEmpty()) {
            callback.erro("ID do jogador inválido.");
            return;
        }

        if (nome == null || nome.trim().isEmpty()) {
            callback.erro("Informe o nome do jogador.");
            return;
        }

        String apelidoFinal = apelido == null
                ? ""
                : apelido.trim();

        firestore.collection(COLECAO)
                .document(jogadorId)
                .update(
                        "nome", nome.trim(),
                        "apelido", apelidoFinal
                )
                .addOnSuccessListener(unused ->
                        callback.sucesso(jogadorId)
                )
                .addOnFailureListener(e ->
                        callback.erro(
                                "Erro ao atualizar jogador: "
                                        + e.getMessage()
                        )
                );
    }

    // =====================================
    // LISTAR JOGADORES DO USUÁRIO
    // =====================================

    public void listarJogadores(ListaCallback callback) {

        String uid = FirebaseManager.getUid();

        if (uid == null || uid.isEmpty()) {
            callback.erro("Usuário não autenticado.");
            return;
        }

        firestore.collection(COLECAO)
                .whereEqualTo("criadoPorUid", uid)
                .get()
                .addOnSuccessListener(resultado -> {

                    List<Jogador> jogadores = new ArrayList<>();

                    for (DocumentSnapshot documento : resultado) {

                        Jogador jogador =
                                documento.toObject(Jogador.class);

                        if (jogador != null) {
                            jogador.setJogadorId(documento.getId());
                            jogadores.add(jogador);
                        }
                    }

                    callback.sucesso(jogadores);
                })
                .addOnFailureListener(e ->
                        callback.erro(
                                "Erro ao listar jogadores: "
                                        + e.getMessage()
                        )
                );
    }

    // =====================================
    // ALTERAR STATUS DO JOGADOR
    // =====================================

    public void alterarStatusJogador(
            String jogadorId,
            boolean ativo,
            CadastroCallback callback) {

        if (jogadorId == null || jogadorId.trim().isEmpty()) {
            callback.erro("ID do jogador inválido.");
            return;
        }

        firestore.collection(COLECAO)
                .document(jogadorId)
                .update("ativo", ativo)
                .addOnSuccessListener(unused ->
                        callback.sucesso(jogadorId)
                )
                .addOnFailureListener(e ->
                        callback.erro(
                                "Erro ao alterar status: "
                                        + e.getMessage()
                        )
                );
    }
}
