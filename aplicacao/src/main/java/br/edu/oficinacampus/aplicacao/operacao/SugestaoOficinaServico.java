package br.edu.oficinacampus.aplicacao.operacao;

import br.edu.oficinacampus.dominio.operacao.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Sugestões: Lucas envia pelo portal com a própria conta; a organização responde com a situação
 * (em análise, aprovada ou não aprovada), arquiva e restaura. O texto da sugestão não é editado.
 */
public final class SugestaoOficinaServico extends ServicoCadastro<SugestaoOficina> {
    public SugestaoOficinaServico(SugestaoOficinaRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "sugestoes", new PoliticaCiclo.Padrao());
    }
    /** Envio pelo portal: a sugestão começa "Recebida", sem resposta, ligada à conta de quem enviou. */
    public SugestaoOficina enviar(String usuario, Function<Controle, SugestaoOficina> fabrica) {
        return criar(c -> {
            var nova = fabrica.apply(c);
            if (!SugestaoOficina.RECEBIDA.equals(nova.situacao()) || !nova.resposta().isEmpty()) throw ErroDominio.validacao("Uma nova sugestão começa recebida e sem resposta.");
            return nova.comUsuario(usuario);
        });
    }
    @Override
    public SugestaoOficina editar(String id, Long versao, Function<Controle, SugestaoOficina> fabrica) {
        throw ErroDominio.conflito("A sugestão enviada pela comunidade não é editada: responda com a situação.");
    }
    /** Resposta da organização, com a nova situação. */
    public SugestaoOficina responder(String id, Long versao, String situacao, String resposta) {
        return alterar(id, versao, atual -> {
            if (atual.controle().estado() != Estado.ATIVO) throw ErroDominio.conflito("Restaure a sugestão antes de responder.");
            return atual.responder(situacao, resposta).comControle(atual.controle().atualizar(atual.controle().estado()));
        });
    }
    /** Sugestões enviadas por uma conta. */
    public List<SugestaoOficina> daConta(String usuario) { return listar().stream().filter(s -> s.usuario().equals(usuario)).toList(); }
    protected List<String> valoresPesquisa(SugestaoOficina agregado) {
        return List.of(Objects.toString(agregado.titulo(), ""), Objects.toString(agregado.descricao(), ""), Objects.toString(agregado.justificativa(), ""),
            Objects.toString(agregado.publico(), ""), Objects.toString(agregado.situacao(), ""), Objects.toString(agregado.resposta(), ""));
    }
}
