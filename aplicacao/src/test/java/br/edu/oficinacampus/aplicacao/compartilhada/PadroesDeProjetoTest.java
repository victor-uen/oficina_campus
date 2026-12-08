package br.edu.oficinacampus.aplicacao.compartilhada;

import br.edu.oficinacampus.dominio.compartilhado.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/** Um grupo de testes para cada padrão de projeto adotado (ver docs/padroes.md). */
@DisplayName("Padrões de projeto")
class PadroesDeProjetoTest {
    record Ficha(Controle controle, String titulo) implements Cadastro<Ficha> {
        public Ficha comControle(Controle c) { return new Ficha(c, titulo); }
    }
    /** Repositório em memória que conta quantas vezes foi chamado. */
    static class Memoria implements Repositorio<Ficha> {
        final Map<String, Ficha> dados = new LinkedHashMap<>();
        int leituras, gravacoes;
        boolean falhar;
        public Optional<Ficha> buscar(String id) { leituras++; return Optional.ofNullable(dados.get(id)); }
        public List<Ficha> listar() { leituras++; return List.copyOf(dados.values()); }
        public Ficha salvar(Ficha f, boolean novo) {
            gravacoes++;
            if (falhar) throw new IllegalStateException("Falha simulada no banco");
            var c = f.controle();
            var salva = f.comControle(new Controle(c.id(), c.estado(), novo ? 0 : c.versao() + 1, c.criadoEm(), c.atualizadoEm()));
            dados.put(c.id(), salva);
            return salva;
        }
    }
    static class Servico extends ServicoCadastro<Ficha> {
        final List<String> ganchos = new ArrayList<>();
        Servico(Repositorio<Ficha> r, Eventos e, PoliticaCiclo ciclo) { super(r, e, "fichas", ciclo); }
        @Override protected void conferir(Ficha novo, Ficha anterior) { ganchos.add(anterior == null ? "conferir criação" : "conferir edição"); }
        @Override protected void conferirTransicao(Ficha novo, Ficha anterior) { ganchos.add("conferir " + novo.controle().estado()); }
        protected List<String> valoresPesquisa(Ficha f) { return List.of(f.titulo()); }
    }
    static Alteracao alteracao(String id) { return new Alteracao("fichas", id, "ATIVO", 0, Instant.now()); }

    @Nested @DisplayName("Strategy: PoliticaCiclo")
    class Strategy {
        @Test @DisplayName("o mesmo serviço muda de comportamento conforme a estratégia recebida")
        void estrategiaDefineOCiclo() {
            var comum = new Servico(new Memoria(), new Eventos(), new PoliticaCiclo.Padrao());
            var conteudo = new Servico(new Memoria(), new Eventos(), new PoliticaCiclo.Conteudo());
            assertEquals(Estado.ATIVO, comum.criar(c -> new Ficha(c, "Oficina")).controle().estado());
            var material = conteudo.criar(c -> new Ficha(c, "Material"));
            assertEquals(Estado.OCULTO, material.controle().estado(), "conteúdo começa oculto");
            assertEquals(Estado.VISIVEL, conteudo.transitar(material.controle().id(), 0L, "publicar").controle().estado());
        }
        @Test @DisplayName("a estratégia de operação permite editar uma ficha arquivada")
        void operacaoEditaArquivada() {
            var padrao = new Servico(new Memoria(), new Eventos(), new PoliticaCiclo.Padrao());
            var operacao = new Servico(new Memoria(), new Eventos(), new PoliticaCiclo.Operacao());
            var a = padrao.transitar(padrao.criar(c -> new Ficha(c, "A")).controle().id(), 0L, "arquivar");
            var b = operacao.transitar(operacao.criar(c -> new Ficha(c, "B")).controle().id(), 0L, "arquivar");
            assertThrows(ErroDominio.class, () -> padrao.editar(a.controle().id(), 1L, c -> new Ficha(c, "A2")));
            assertEquals("B2", operacao.editar(b.controle().id(), 1L, c -> new Ficha(c, "B2")).titulo());
        }
    }

    @Nested @DisplayName("Template Method: ServicoCadastro e MutacaoCadastro")
    class TemplateMethod {
        @Test @DisplayName("o fluxo é fixo e chama os ganchos da subclasse na ordem")
        void ganchosNaOrdem() {
            var servico = new Servico(new Memoria(), new Eventos(), new PoliticaCiclo.Padrao());
            var f = servico.criar(c -> new Ficha(c, "Oficina"));
            servico.editar(f.controle().id(), 0L, c -> new Ficha(c, "Oficina revisada"));
            servico.transitar(f.controle().id(), 1L, "arquivar");
            assertEquals(List.of("conferir criação", "conferir edição", "conferir ARQUIVADO"), servico.ganchos);
        }
        @Test @DisplayName("o método-modelo confere a versão antes do passo variável")
        void versaoAntesDeTransformar() {
            var memoria = new Memoria();
            var servico = new Servico(memoria, new Eventos(), new PoliticaCiclo.Padrao());
            var f = servico.criar(c -> new Ficha(c, "Oficina"));
            var transformou = new boolean[1];
            var mutacao = new MutacaoCadastro<Ficha>(memoria) {
                protected Ficha transformar(Ficha atual) { transformou[0] = true; return atual; }
            };
            assertThrows(ErroDominio.class, () -> mutacao.executar(f.controle().id(), 7L));
            assertFalse(transformou[0], "versão errada: o passo variável não roda");
            mutacao.executar(f.controle().id(), 0L);
            assertTrue(transformou[0]);
        }
    }

    @Nested @DisplayName("Decorator: RepositorioObservavel")
    class Decorator {
        @Test @DisplayName("acrescenta a publicação do evento e repassa a gravação ao repositório real")
        void publicaDepoisDeGravar() {
            var memoria = new Memoria(); var eventos = new Eventos(); var recebidas = new ArrayList<Alteracao>();
            eventos.observar(recebidas::add);
            Repositorio<Ficha> decorado = new RepositorioObservavel<>(memoria, eventos, "fichas");
            var f = decorado.salvar(new Ficha(Controle.novo(Estado.ATIVO), "Oficina"), true);
            assertEquals(1, memoria.gravacoes, "o real gravou");
            assertEquals(1, recebidas.size(), "o decorador publicou");
            assertEquals(f.controle().id(), recebidas.get(0).registroId());
            assertEquals(Optional.of(f), decorado.buscar(f.controle().id()), "consultas são repassadas sem mudança");
        }
        @Test @DisplayName("não publica nada quando a gravação falha")
        void naoPublicaFalha() {
            var memoria = new Memoria(); memoria.falhar = true;
            var eventos = new Eventos(); var recebidas = new ArrayList<Alteracao>();
            eventos.observar(recebidas::add);
            var decorado = new RepositorioObservavel<>(memoria, eventos, "fichas");
            assertThrows(IllegalStateException.class, () -> decorado.salvar(new Ficha(Controle.novo(Estado.ATIVO), "X"), true));
            assertTrue(recebidas.isEmpty());
        }
    }

    @Nested @DisplayName("Observer: Eventos e Historico")
    class Observer {
        @Test @DisplayName("todos os observadores inscritos recebem cada alteração")
        void todosRecebem() {
            var eventos = new Eventos(); var historico = new Historico(); var outro = new ArrayList<Alteracao>();
            eventos.observar(historico);
            eventos.observar(outro::add);
            eventos.publicar(alteracao("a"));
            eventos.publicar(alteracao("b"));
            assertEquals(List.of("b", "a"), historico.listar().stream().map(Alteracao::registroId).toList());
            assertEquals(2, outro.size());
        }
        @Test @DisplayName("o histórico guarda só as 100 alterações mais recentes")
        void limiteDoHistorico() {
            var historico = new Historico();
            for (int i = 0; i < 120; i++) historico.notificar(alteracao("r" + i));
            assertEquals(100, historico.listar().size());
            assertEquals("r119", historico.listar().get(0).registroId());
        }
    }

    @Nested @DisplayName("Iterator: Historico.Percurso")
    class Iterator {
        @Test @DisplayName("percorre do mais recente para o mais antigo e avisa quando acaba")
        void percorreEmOrdem() {
            var historico = new Historico();
            historico.notificar(alteracao("primeira"));
            historico.notificar(alteracao("segunda"));
            var percurso = historico.iterator();
            assertEquals("segunda", percurso.next().registroId());
            assertEquals("primeira", percurso.next().registroId());
            assertFalse(percurso.hasNext());
            assertThrows(NoSuchElementException.class, percurso::next);
        }
        @Test @DisplayName("alterações novas não atrapalham um percurso em andamento")
        void percursoSobreCopia() {
            var historico = new Historico();
            historico.notificar(alteracao("a"));
            var percurso = historico.iterator();
            historico.notificar(alteracao("b"));
            assertEquals("a", percurso.next().registroId());
            assertFalse(percurso.hasNext());
            int total = 0;
            for (Alteracao ignorada : historico) total++;
            assertEquals(2, total, "um novo percurso vê as duas");
        }
    }

    @Nested @DisplayName("Proxy: RepositorioEmCache")
    class Proxy {
        @Test @DisplayName("só a primeira consulta chega ao repositório real")
        void consultasDaMemoria() {
            var real = new Memoria();
            real.salvar(new Ficha(Controle.novo(Estado.ATIVO), "Oficina"), true);
            Repositorio<Ficha> proxy = new RepositorioEmCache<>(real);
            real.leituras = 0;
            String id = proxy.listar().get(0).controle().id();
            proxy.listar();
            proxy.buscar(id);
            assertEquals(1, real.leituras);
        }
        @Test @DisplayName("toda gravação vai ao real e a próxima consulta já vê o dado novo")
        void gravacaoDescartaCopia() {
            var real = new Memoria();
            Repositorio<Ficha> proxy = new RepositorioEmCache<>(real);
            assertTrue(proxy.listar().isEmpty());
            var f = proxy.salvar(new Ficha(Controle.novo(Estado.ATIVO), "Nova"), true);
            assertEquals(1, real.gravacoes);
            assertEquals(List.of(f), proxy.listar());
            assertEquals(Optional.of(f), proxy.buscar(f.controle().id()));
        }
        @Test @DisplayName("mesmo quando a gravação falha, a cópia é descartada")
        void falhaDescartaCopia() {
            var real = new Memoria();
            Repositorio<Ficha> proxy = new RepositorioEmCache<>(real);
            proxy.listar();
            real.falhar = true;
            assertThrows(IllegalStateException.class, () -> proxy.salvar(new Ficha(Controle.novo(Estado.ATIVO), "X"), true));
            real.falhar = false; real.leituras = 0;
            proxy.listar();
            assertEquals(1, real.leituras, "a consulta seguinte lê do real");
        }
    }
}
