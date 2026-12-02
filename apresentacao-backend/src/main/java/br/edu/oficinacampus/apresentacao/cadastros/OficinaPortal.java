package br.edu.oficinacampus.apresentacao.cadastros;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Oficina como o portal da comunidade mostra: o local e os instrutores já vêm com os nomes.
 * O link da reunião só é preenchido no menu da oficina, para quem está inscrito; no portal aberto ele não vai na resposta.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OficinaPortal(String titulo, String apresentacao, String modalidade, Integer duracao, Integer limite, String data,
                            String local, List<String> nomesInstrutores, String link) { }
