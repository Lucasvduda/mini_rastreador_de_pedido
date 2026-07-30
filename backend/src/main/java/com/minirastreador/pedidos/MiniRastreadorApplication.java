package com.minirastreador.pedidos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

/**
 * Ponto de entrada da aplicacao Mini Rastreador de Pedidos.
 *
 * <p>API REST responsavel por autenticacao de usuarios e gerenciamento
 * (criacao, atualizacao de status e consulta) de pedidos de delivery.</p>
 */
@SpringBootApplication
public class MiniRastreadorApplication {

    public static void main(String[] args) {
        garantirDiretorioDoBancoDeDados();
        SpringApplication.run(MiniRastreadorApplication.class, args);
    }

    /**
     * O driver JDBC do SQLite nao cria automaticamente os diretorios do
     * caminho informado, entao criamos a pasta (ex: "./data") antes de o
     * Spring tentar abrir a conexao — evitando um erro na primeira
     * execucao em uma maquina/clone novo do repositorio.
     */
    private static void garantirDiretorioDoBancoDeDados() {
        String caminhoBanco = System.getenv().getOrDefault("PEDIDOS_DB_PATH", "./data/pedidos.db");
        if (caminhoBanco.contains(":memory:")) {
            return;
        }
        File diretorioPai = new File(caminhoBanco).getAbsoluteFile().getParentFile();
        if (diretorioPai != null && !diretorioPai.exists()) {
            diretorioPai.mkdirs();
        }
    }
}
