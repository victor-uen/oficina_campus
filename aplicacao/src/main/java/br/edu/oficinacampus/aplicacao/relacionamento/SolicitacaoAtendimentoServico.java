package br.edu.oficinacampus.aplicacao.relacionamento;

import br.edu.oficinacampus.dominio.relacionamento.*;
import br.edu.oficinacampus.aplicacao.compartilhada.*;
import br.edu.oficinacampus.dominio.compartilhado.*;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * Atendimentos: Lucas envia pelo portal com a própria conta; a organização responde, encerra,
 * arquiva e restaura. O texto enviado por Lucas não é editado pela organização.
 */
public final class SolicitacaoAtendimentoServico extends ServicoCadastro<SolicitacaoAtendimento> {
    public SolicitacaoAtendimentoServico(SolicitacaoAtendimentoRepositorio repositorio, Eventos eventos) {
        super(repositorio, eventos, "atendimentos", new PoliticaCiclo.Padrao());
    }
    /** Envio pelo portal: o atendimento começa "Aberto", sem resposta, ligado à conta de quem enviou. */
    public SolicitacaoAtendimento enviar(String usuario, Function<Controle, SolicitacaoAtendimento> fabrica) {
        return criar(c -> {
            var novo = fabrica.apply(c);
            if (!SolicitacaoAtendimento.ABERTO.equals(novo.situacao()) || !novo.resposta().isEmpty()) throw ErroDominio.validacao("Um novo atendimento começa aberto e sem resposta.");
            return novo.comUsuario(usuario);
        });
    }
    @Override
    public SolicitacaoAtendimento editar(String id, Long versao, Function<Controle, SolicitacaoAtendimento> fabrica) {
        throw ErroDominio.conflito("O atendimento enviado pela comunidade não é editado: responda ou encerre.");
    }
    /** Resposta da organização, que muda a situação para "Respondido" ou "Encerrado". */
    public SolicitacaoAtendimento responder(String id, Long versao, String situacao, String resposta) {
        return alterar(id, versao, atual -> {
            if (atual.controle().estado() != Estado.ATIVO) throw ErroDominio.conflito("Restaure o atendimento antes de responder.");
            return atual.responder(situacao, resposta).comControle(atual.controle().atualizar(atual.controle().estado()));
        });
    }
    /** Atendimentos enviados por uma conta, do mais recente ao mais antigo. */
    public List<SolicitacaoAtendimento> daConta(String usuario) { return listar().stream().filter(a -> a.usuario().equals(usuario)).toList(); }
    protected List<String> valoresPesquisa(SolicitacaoAtendimento agregado) {
        return List.of(Objects.toString(agregado.assunto(), ""), Objects.toString(agregado.descricao(), ""), Objects.toString(agregado.categoria(), ""),
            Objects.toString(agregado.situacao(), ""), Objects.toString(agregado.resposta(), ""));
    }
}
