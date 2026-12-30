
package com.example.marca_tento.utils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class GeradorID {

    private static String gerarId(String prefixo) {

        String codigo = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase(Locale.ROOT);

        return prefixo + "_" + codigo;
    }

    // ID do jogador
    public static String gerarJogadorId() {
        return gerarId("JOG");
    }

    // ID da partida com data, horário e código aleatório
    public static String gerarPartidaId() {

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy_HH:mm",
                Locale.ROOT
        );

        String dataHora = formato.format(new Date());

        String codigo = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 6)
                .toUpperCase(Locale.ROOT);

        return "PAR_" + dataHora + "_" + codigo;
    }

    // ID do grupo
    public static String gerarGrupoId() {
        return gerarId("GRU");
    }

    // Código curto para identificar uma partida
    public static String gerarCodigoPartida() {

        String codigo = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase(Locale.ROOT);

        return "MT-" + codigo;
    }
}
