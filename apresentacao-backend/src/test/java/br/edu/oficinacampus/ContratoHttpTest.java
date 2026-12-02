package br.edu.oficinacampus;

import br.edu.oficinacampus.apresentacao.metadados.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Contrato HTTP das 20 telas e regras entre agregados. A data atual é fixada em 20/10/2026, 12h.
 * As requisições saem com login (ver {@link PerfisDeTeste}): Marina na organização e a conta da comunidade nos envios do portal.
 */
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={"spring.datasource.url=jdbc:h2:mem:contratos;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop", "campus.agora=2026-10-20T12:00", "campus.acesso.contas-de-exemplo=true"})
class ContratoHttpTest {
    @Autowired TestRestTemplate http;
    @Autowired CatalogoFormularios catalogo;
    @BeforeEach void entrar() { PerfisDeTeste.aplicar(http); }
    /** Nas inscrições, nome, e-mail, telefone e profissão vêm da conta da comunidade. */
    private static final Set<String> DA_CONTA = Set.of("nome", "email", "telefone", "profissao");
    private String url(Formulario f) { return "/api/registros/"+f.id(); }
    /** Fichas que a organização não cadastra (inscrições) chegam pelo portal. */
    private String envio(Formulario f) { return f.create() ? url(f) : "/api/public/"+f.id(); }
    /** Exemplo do formulário com cada "@modulo:N" trocado pela identidade de uma ficha criada agora. */
    private Map<String,Object> exemplo(Formulario f) {
        var dados = resolver(f.seeds().get(0));
        // Contas de acesso não repetem o e-mail.
        if (f.id().equals("usuarios")) dados.put("email", "conta." + UUID.randomUUID() + "@example.com");
        return dados;
    }
    private Map<String,Object> resolver(Map<String,Object> exemplo) {
        Map<String,Object> dados = new LinkedHashMap<>();
        exemplo.forEach((campo, valor) -> dados.put(campo, referencia(valor)));
        return dados;
    }
    private Object referencia(Object valor) {
        if (valor instanceof List<?> lista) return lista.stream().map(this::referencia).toList();
        if (!(valor instanceof String s) || !s.matches("@\\w+:\\d+")) return valor;
        String[] partes = s.substring(1).split(":");
        Formulario alvo = catalogo.obter(partes[0]);
        Map criada = http.postForObject(envio(alvo), Map.of("dados", resolver(alvo.seeds().get(Integer.parseInt(partes[1])))), Map.class);
        return criada.get("id");
    }
    private String novaOficina() { return (String) referencia("@oficinas:0"); }
    private Map<String,Object> arquivar(String modulo, Map registro) {
        return http.postForObject("/api/registros/"+modulo+"/"+registro.get("id")+"/arquivar", Map.of("versao", registro.get("versao")), Map.class);
    }
    private Map consultar(String modulo, Object id) { return http.getForObject("/api/registros/"+modulo+"/"+id, Map.class); }
    private ResponseEntity<Map> criar(String modulo, Map<String,Object> dados) { return http.postForEntity("/api/registros/"+modulo, Map.of("dados", dados), Map.class); }
    private ResponseEntity<Map> editar(String modulo, Map registro, Map<String,Object> dados) {
        return http.exchange("/api/registros/"+modulo+"/"+registro.get("id"), HttpMethod.PUT, new HttpEntity<>(Map.of("dados", dados, "versao", registro.get("versao"))), Map.class);
    }
    private ResponseEntity<Map> acao(String modulo, Map registro, String acao) {
        return http.postForEntity("/api/registros/"+modulo+"/"+registro.get("id")+"/"+acao, Map.of("versao", registro.get("versao")), Map.class);
    }
    private String espaco(int capacidade) {
        return (String) criar("espacos", Map.of("nome", "Sala de teste", "localizacao", "Bloco T", "descricao", "", "capacidade", capacidade)).getBody().get("id");
    }
    private String instrutor() {
        return (String) criar("instrutores", Map.of("nome", "Instrutor de teste", "apresentacao", "Apresentação.", "especialidade", "Testes", "contato", "")).getBody().get("id");
    }
    private Map<String,Object> oficina(String data, int duracao, String espaco, String instrutor, int limite) {
        Map<String,Object> d = new LinkedHashMap<>();
        d.put("titulo", "Oficina " + data); d.put("apresentacao", "Oficina de teste."); d.put("modalidade", espaco.isEmpty() ? "Online" : "Presencial");
        d.put("duracao", duracao); d.put("limite", limite); d.put("data", data); d.put("espaco", espaco); d.put("instrutores", List.of(instrutor));
        d.put("link", espaco.isEmpty() ? "https://meet.google.com/abc-defg-hij" : "");
        return d;
    }
    private Map<String,Object> pessoa(String oficina, String nome) {
        Map<String,Object> d = new LinkedHashMap<>();
        d.put("nome", nome); d.put("email", nome.toLowerCase().replace(' ', '.') + ".teste@example.com"); d.put("telefone", "(81) 99999-0000"); d.put("profissao", "Estudante");
        d.put("oficina", oficina);
        return d;
    }
    private Map<String,Object> participante(String oficina, String nome) { var d = pessoa(oficina, nome); d.put("observacoes", ""); return d; }
    private void rejeitar(Formulario f, String campo, Object valor) {
        Map<String,Object> dados = exemplo(f); dados.put(campo, valor);
        var resposta = http.postForEntity(envio(f), Map.of("dados", dados), Map.class);
        assertEquals(400, resposta.getStatusCode().value(), () -> f.id()+"/"+campo+": "+resposta.getBody());
    }
    @TestFactory Stream<DynamicTest> interfaceEApiCompartilhamContratoSemCoercao() {
        List<DynamicTest> testes = new ArrayList<>();
        for (var f : catalogo.todos()) {
            testes.add(DynamicTest.dynamicTest(f.id()+": exemplo via HTTP e consulta", () -> {
                var dados = exemplo(f);
                var resposta = http.postForEntity(envio(f), Map.of("dados", dados), Map.class);
                assertEquals(201, resposta.getStatusCode().value(), () -> String.valueOf(resposta.getBody()));
                var salvo = resposta.getBody();
                var consultado = http.getForEntity(url(f)+"/"+salvo.get("id"), Map.class);
                assertEquals(salvo, consultado.getBody());
                assertEquals(dados, salvo.get("dados"));
            }));
            testes.add(DynamicTest.dynamicTest(f.id()+": campo desconhecido", () -> rejeitar(f, "inexistente", "valor")));
            for (var campo : f.fields()) {
                if (f.id().equals("inscricoes") && DA_CONTA.contains(campo.key())) continue;
                testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": tipo inválido", () -> rejeitar(f, campo.key(), Map.of("errado", true))));
                if (campo.kind().equals("number")) for (Object v : List.of(campo.min()-1, campo.max()+1, 1.5, "2"))
                    testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": rejeitar "+v, () -> rejeitar(f, campo.key(), v)));
                if (campo.required()) testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": obrigatório", () -> rejeitar(f, campo.key(), null)));
                if (campo.kind().equals("tel")) testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": formato", () -> rejeitar(f, campo.key(), "telefone")));
                if (campo.kind().equals("ref")) testes.add(DynamicTest.dynamicTest(f.id()+"/"+campo.key()+": referência inexistente", () -> rejeitar(f, campo.key(), campo.multiple() ? List.of("registro-inexistente") : "registro-inexistente")));
            }
            testes.add(DynamicTest.dynamicTest(f.id()+": perfis, persona e lugar na interface", () -> {
                assertTrue(f.profiles().contains("organizacao"));
                assertTrue(Set.of("Marina", "Beatriz").contains(f.persona()));
                assertEquals(f.community(), !f.communityStory().isBlank());
                assertTrue(f.profiles().containsAll(f.menu()), "menu fora dos perfis");
                if (f.tab() != null) {
                    assertTrue(Set.of("Pessoas", "Recursos", "Preparação", "Execução").contains(f.tab()));
                    assertTrue(f.fields().stream().anyMatch(c -> "oficinas".equals(c.ref())), "aba da oficina sem vínculo");
                }
                else assertFalse(f.menu().isEmpty(), "tela sem lugar na interface");
            }));
        }
        return testes.stream();
    }
    @Test void vinculoExigeOficinaAtivaSomenteAoCriarOuTrocar() {
        var vinculados = catalogo.todos().stream().filter(f -> f.fields().stream().anyMatch(c -> c.kind().equals("ref") && "oficinas".equals(c.ref()) && !c.multiple())).toList();
        assertEquals(10, vinculados.size());
        for (var f : vinculados) {
            var dados = exemplo(f);
            String oficina = (String) dados.get("oficina");
            Map criado = http.postForObject(envio(f), Map.of("dados", dados), Map.class);
            var porOficina = (List<Map>) http.getForObject(url(f)+"?oficina={o}", Map.class, oficina).get("items");
            assertEquals(List.of(criado.get("id")), porOficina.stream().map(r -> r.get("id")).toList(), f.id());
            arquivar("oficinas", consultar("oficinas", oficina));
            // Ficha já vinculada continua editável; vínculo novo com oficina arquivada é recusado.
            if (f.edit()) {
                var edicao = editar(f.id(), criado, dados);
                assertEquals(200, edicao.getStatusCode().value(), () -> f.id()+": "+edicao.getBody());
            }
            assertEquals(409, http.postForEntity(envio(f), Map.of("dados", dados), Map.class).getStatusCode().value(), f.id());
        }
    }
    @Test void equipamentosEParceirasSeRelacionamComVariasOficinas() {
        for (String modulo : List.of("equipamentos", "parceiras")) {
            var dados = exemplo(catalogo.obter(modulo));
            dados.put("oficinas", List.of());
            Map geral = criar(modulo, dados).getBody();
            assertNotNull(geral.get("id"), modulo + " sem oficinas");
            String a = novaOficina(), b = (String) referencia("@oficinas:2");
            dados.put("oficinas", List.of(a, b));
            Map ligado = criar(modulo, dados).getBody();
            var porOficina = (List<Map>) http.getForObject("/api/registros/"+modulo+"?oficina={o}", Map.class, b).get("items");
            assertEquals(List.of(ligado.get("id")), porOficina.stream().map(r -> r.get("id")).toList(), modulo);
            arquivar("oficinas", consultar("oficinas", b));
            assertEquals(200, editar(modulo, ligado, dados).getStatusCode().value(), modulo);
            assertEquals(409, criar(modulo, dados).getStatusCode().value(), modulo);
        }
    }
    @Test void agendaRecusaEspacoOuInstrutorNoMesmoHorario() {
        String sala = espaco(30), outraSala = espaco(30), ana = instrutor(), bruno = instrutor();
        Map a = criar("oficinas", oficina("2027-03-01T14:00", 120, sala, ana, 20)).getBody();
        var mesmoEspaco = criar("oficinas", oficina("2027-03-01T15:00", 60, sala, bruno, 20));
        assertEquals(409, mesmoEspaco.getStatusCode().value());
        assertTrue(String.valueOf(mesmoEspaco.getBody().get("mensagem")).startsWith("Conflito de agenda"));
        assertEquals(409, criar("oficinas", oficina("2027-03-01T15:59", 30, outraSala, ana, 20)).getStatusCode().value());
        assertEquals(409, criar("oficinas", oficina("2027-03-01T13:00", 90, "", ana, 20)).getStatusCode().value(), "online também ocupa o instrutor");
        assertEquals(201, criar("oficinas", oficina("2027-03-01T16:00", 60, sala, ana, 20)).getStatusCode().value(), "termina às 16h");
        assertEquals(201, criar("oficinas", oficina("2027-03-01T14:30", 60, outraSala, bruno, 20)).getStatusCode().value());
        Map arquivada = arquivar("oficinas", a);
        Map ocupa = criar("oficinas", oficina("2027-03-01T14:00", 60, sala, instrutor(), 20)).getBody();
        assertNotNull(ocupa.get("id"));
        assertEquals(409, acao("oficinas", arquivada, "restaurar").getStatusCode().value(), "restaurar também confere a agenda");
        Map remarcar = consultar("oficinas", ocupa.get("id"));
        var dados = new LinkedHashMap<String,Object>((Map) remarcar.get("dados"));
        dados.put("data", "2027-03-02T14:00");
        assertEquals(200, editar("oficinas", remarcar, dados).getStatusCode().value());
        assertEquals(200, acao("oficinas", arquivada, "restaurar").getStatusCode().value());
    }
    @Test void limiteRespeitaCapacidadeDoEspaco() {
        String sala = espaco(10), ana = instrutor();
        assertEquals(400, criar("oficinas", oficina("2027-04-01T09:00", 60, sala, ana, 11)).getStatusCode().value());
        var hibrida = oficina("2027-04-01T09:00", 60, sala, ana, 11); hibrida.put("modalidade", "Híbrida");
        assertEquals(400, criar("oficinas", hibrida).getStatusCode().value());
        assertEquals(201, criar("oficinas", oficina("2027-04-02T09:00", 60, "", ana, 500)).getStatusCode().value(), "online não depende de espaço");
        Map ok = criar("oficinas", oficina("2027-04-03T09:00", 60, sala, ana, 10)).getBody();
        // Reduzir a capacidade do espaço é aceito; a interface avisa as oficinas acima do novo limite.
        Map esp = consultar("espacos", sala);
        var d = new LinkedHashMap<String,Object>((Map) esp.get("dados")); d.put("capacidade", 5);
        assertEquals(200, editar("espacos", esp, d).getStatusCode().value());
        Map of = consultar("oficinas", ok.get("id"));
        assertEquals(400, editar("oficinas", of, new LinkedHashMap<>((Map) of.get("dados"))).getStatusCode().value(), "ao editar, o limite precisa caber no espaço");
    }
    @Test void vagasLimitamParticipantesEInscricoes() {
        String sala = espaco(30), ana = instrutor();
        Map oficina = criar("oficinas", oficina("2027-05-01T09:00", 60, sala, ana, 2)).getBody();
        String id = (String) oficina.get("id");
        Map luiza = criar("participantes", participante(id, "Luiza Santos")).getBody();
        assertEquals(201, criar("participantes", participante(id, "Rafael Souza")).getStatusCode().value());
        var lotada = criar("participantes", participante(id, "Gabriel Costa"));
        assertEquals(409, lotada.getStatusCode().value());
        assertTrue(String.valueOf(lotada.getBody().get("mensagem")).startsWith("Vagas esgotadas"));
        assertEquals(409, http.postForEntity("/api/public/inscricoes", Map.of("dados", pessoa(id, "Ana Lima")), Map.class).getStatusCode().value());
        assertEquals(2, ((Number) http.getForObject("/api/public/vagas", Map.class).get(id)).intValue());
        Map dados = new LinkedHashMap<>((Map) consultar("oficinas", id).get("dados")); dados.put("limite", 1);
        assertEquals(409, editar("oficinas", consultar("oficinas", id), dados).getStatusCode().value(), "limite abaixo dos participantes");
        Map arquivado = arquivar("participantes", luiza);
        assertEquals(1, ((Number) http.getForObject("/api/public/vagas", Map.class).get(id)).intValue());
        assertEquals(201, criar("participantes", participante(id, "Gabriel Costa")).getStatusCode().value(), "arquivar libera a vaga");
        assertEquals(409, acao("participantes", arquivado, "restaurar").getStatusCode().value(), "restaurar exige vaga");
    }
    private ResponseEntity<Map> inscrever(String oficina, String nome) {
        return http.postForEntity("/api/public/inscricoes", Map.of("dados", pessoa(oficina, nome)), Map.class);
    }
    private int vagasOcupadas(String oficina) {
        Object n = http.getForObject("/api/public/vagas", Map.class).get(oficina);
        return n == null ? 0 : ((Number) n).intValue();
    }
    @Test void inscricaoPeloPortalOcupaAVagaEPodeSerCancelada() {
        String oficina = novaOficina();
        assertEquals(409, criar("inscricoes", pessoa(oficina, "Ana Lima")).getStatusCode().value(), "a organização não cadastra inscrições");
        var comSituacao = pessoa(oficina, "Ana Lima"); comSituacao.put("situacao", "Cancelada");
        assertEquals(400, http.postForEntity("/api/public/inscricoes", Map.of("dados", comSituacao), Map.class).getStatusCode().value());
        Map ana = inscrever(oficina, "Ana Lima").getBody();
        assertEquals("Confirmada", ((Map) ana.get("dados")).get("situacao"));
        assertEquals(1, vagasOcupadas(oficina));
        var participantes = (List<Map>) http.getForObject("/api/registros/participantes?oficina={o}", Map.class, oficina).get("items");
        assertEquals(1, participantes.size());
        Map p = (Map) participantes.get(0).get("dados");
        assertEquals(List.of("Ana Lima", "ana.lima.teste@example.com", "(81) 99999-0000", "Estudante"), List.of(p.get("nome"), p.get("email"), p.get("telefone"), p.get("profissao")));
        assertEquals(409, editar("inscricoes", ana, new LinkedHashMap<>((Map) ana.get("dados"))).getStatusCode().value(), "não há edição");
        assertEquals(409, acao("inscricoes", ana, "arquivar").getStatusCode().value(), "não há arquivamento");
        assertEquals(409, inscrever(oficina, "Ana Lima").getStatusCode().value(), "inscrição repetida");
        var cancelada = acao("inscricoes", ana, "cancelar");
        assertEquals(200, cancelada.getStatusCode().value(), () -> String.valueOf(cancelada.getBody()));
        assertEquals("Cancelada", ((Map) cancelada.getBody().get("dados")).get("situacao"));
        assertEquals(0, vagasOcupadas(oficina), "cancelar libera a vaga");
        assertEquals(409, acao("inscricoes", cancelada.getBody(), "cancelar").getStatusCode().value(), "já cancelada");
        assertEquals(201, inscrever(oficina, "Ana Lima").getStatusCode().value(), "depois de cancelar, pode se inscrever de novo");
        String realizada = (String) referencia("@oficinas:3");
        assertEquals(409, inscrever(realizada, "Ana Lima").getStatusCode().value(), "oficina realizada");
    }
    @Test void inscricaoRespeitaAsVagas() {
        String id = (String) criar("oficinas", oficina("2027-06-01T09:00", 60, espaco(30), instrutor(), 1)).getBody().get("id");
        Map ana = inscrever(id, "Ana Lima").getBody();
        var lotada = inscrever(id, "Gabriel Costa");
        assertEquals(409, lotada.getStatusCode().value());
        assertTrue(String.valueOf(lotada.getBody().get("mensagem")).startsWith("Vagas esgotadas"));
        assertEquals(200, acao("inscricoes", ana, "cancelar").getStatusCode().value());
        assertEquals(201, inscrever(id, "Gabriel Costa").getStatusCode().value(), "a vaga liberada pode ser ocupada por outra pessoa");
    }
    @Test void linkDaReuniaoSoAparecePraQuemEstaInscrito() {
        String sala = espaco(30);
        var online = oficina("2027-08-01T19:00", 60, "", instrutor(), 30);
        online.put("link", "");
        assertEquals(400, criar("oficinas", online).getStatusCode().value(), "online exige o link");
        online.put("link", "meet.google.com/abc");
        assertEquals(400, criar("oficinas", online).getStatusCode().value(), "link precisa de https://");
        var presencial = oficina("2027-08-02T19:00", 60, sala, instrutor(), 30);
        assertEquals(201, criar("oficinas", presencial).getStatusCode().value(), "presencial dispensa o link");
        online.put("link", "https://meet.google.com/abc-defg-hij");
        String id = (String) criar("oficinas", online).getBody().get("id");
        Map publica = ((List<Map>) http.getForObject("/api/public/oficinas", List.class)).stream().filter(o -> o.get("id").equals(id)).findFirst().orElseThrow();
        assertFalse(((Map) publica.get("dados")).containsKey("link"));
        var lucas = PerfisDeTeste.como("lucas");
        assertEquals(404, http.exchange("/api/public/minhas/oficinas/" + id, HttpMethod.GET, new HttpEntity<>(lucas), Map.class).getStatusCode().value());
        var dados = new LinkedHashMap<String, Object>(); dados.put("oficina", id);
        assertEquals(201, http.exchange("/api/public/inscricoes", HttpMethod.POST, PerfisDeTeste.como("lucas", Map.of("dados", dados)), Map.class).getStatusCode().value());
        Map menu = http.exchange("/api/public/minhas/oficinas/" + id, HttpMethod.GET, new HttpEntity<>(lucas), Map.class).getBody();
        assertEquals("https://meet.google.com/abc-defg-hij", ((Map) ((Map) menu.get("oficina")).get("dados")).get("link"));
    }
    /** Lucas (lucas@example.com) como participante da oficina. */
    private void lucasParticipa(String oficina) {
        var p = participante(oficina, "Lucas Costa"); p.put("email", "lucas@example.com");
        assertEquals(201, criar("participantes", p).getStatusCode().value());
    }
    @Test void avaliacaoSomenteDepoisDaOficinaEPorQuemParticipou() {
        var dados = exemplo(catalogo.obter("avaliacoes"));
        var semParticipar = http.postForEntity("/api/public/avaliacoes", Map.of("dados", dados), Map.class);
        assertEquals(409, semParticipar.getStatusCode().value());
        assertTrue(String.valueOf(semParticipar.getBody().get("mensagem")).startsWith("Somente quem participou"));
        lucasParticipa((String) dados.get("oficina"));
        assertEquals(201, http.postForEntity("/api/public/avaliacoes", Map.of("dados", dados), Map.class).getStatusCode().value());
        assertEquals(409, http.postForEntity("/api/public/avaliacoes", Map.of("dados", dados), Map.class).getStatusCode().value(), "uma avaliação por oficina");
        dados.put("oficina", novaOficina());
        lucasParticipa((String) dados.get("oficina"));
        var futura = http.postForEntity("/api/public/avaliacoes", Map.of("dados", dados), Map.class);
        assertEquals(409, futura.getStatusCode().value());
        assertTrue(String.valueOf(futura.getBody().get("mensagem")).contains("ainda não aconteceu"));
    }
    @Test void equipamentoNaoTemDoisUsosNoMesmoHorario() {
        String a = (String) criar("oficinas", oficina("2027-07-01T14:00", 120, espaco(30), instrutor(), 10)).getBody().get("id");
        String b = (String) criar("oficinas", oficina("2027-07-01T15:00", 60, espaco(30), instrutor(), 10)).getBody().get("id");
        String c = (String) criar("oficinas", oficina("2027-07-02T15:00", 60, espaco(30), instrutor(), 10)).getBody().get("id");
        var dados = exemplo(catalogo.obter("equipamentos"));
        dados.put("oficinas", List.of(a, b));
        var conflito = criar("equipamentos", dados);
        assertEquals(409, conflito.getStatusCode().value());
        assertTrue(String.valueOf(conflito.getBody().get("mensagem")).startsWith("Conflito de agenda"));
        dados.put("oficinas", List.of(a, c));
        assertEquals(201, criar("equipamentos", dados).getStatusCode().value());
        Map remarcar = consultar("oficinas", c);
        var d = new LinkedHashMap<String,Object>((Map) remarcar.get("dados")); d.put("data", "2027-07-01T13:30");
        assertEquals(409, editar("oficinas", remarcar, d).getStatusCode().value(), "remarcar sobre outra reserva do equipamento");
    }
    @Test void portalDaComunidadeRecebeSomenteOQueEPublico() {
        Map oficina = consultar("oficinas", novaOficina());
        List<Map> ativas = http.getForObject("/api/public/oficinas", List.class);
        assertTrue(ativas.stream().anyMatch(o -> o.get("id").equals(oficina.get("id"))));
        arquivar("oficinas", oficina);
        ativas = http.getForObject("/api/public/oficinas", List.class);
        assertFalse(ativas.stream().anyMatch(o -> o.get("id").equals(oficina.get("id"))));
        for (var f : catalogo.todos()) {
            var dados = exemplo(f);
            if (f.id().equals("avaliacoes")) lucasParticipa((String) dados.get("oficina"));
            var resposta = http.postForEntity("/api/public/"+f.id(), Map.of("dados", dados), Map.class);
            if (f.community()) assertEquals(201, resposta.getStatusCode().value(), () -> f.id()+": "+resposta.getBody());
            else assertTrue(Set.of(404, 405).contains(resposta.getStatusCode().value()), () -> f.id()+" não deveria aceitar envio público: "+resposta.getStatusCode());
        }
        assertEquals(200, http.getForEntity("/api/public/faq", List.class).getStatusCode().value());
        assertEquals("2026-10-20T12:00", http.getForObject("/api/meta", Map.class).get("agora"));
    }
    @Test void oficinaExigeEspacoEInstrutoresAtivosSomenteParaVinculosNovos() {
        var dados = exemplo(catalogo.obter("oficinas"));
        Map criada = criar("oficinas", dados).getBody();
        String instrutor = (String) ((List) dados.get("instrutores")).get(0);
        arquivar("instrutores", consultar("instrutores", instrutor));
        arquivar("espacos", consultar("espacos", dados.get("espaco")));
        var edicao = editar("oficinas", criada, dados);
        assertEquals(200, edicao.getStatusCode().value(), () -> String.valueOf(edicao.getBody()));
        assertEquals(409, criar("oficinas", dados).getStatusCode().value());
        var online = new LinkedHashMap<>(exemplo(catalogo.obter("oficinas")));
        online.put("modalidade", "Online"); online.put("espaco", ""); online.put("link", "https://meet.google.com/abc-defg-hij");
        assertEquals(201, criar("oficinas", online).getStatusCode().value());
        online.put("modalidade", "Presencial");
        assertEquals(400, criar("oficinas", online).getStatusCode().value());
    }
    @Test void consultasEIsolamentoDaEdicao() {
        assertEquals(400, http.getForEntity("/api/registros/oficinas?limite=101", Map.class).getStatusCode().value());
        assertEquals(400, http.getForEntity("/api/registros/oficinas?estado=INVALIDO", Map.class).getStatusCode().value());
        assertEquals(404, http.getForEntity("/api/registros/oficinas/inexistente", Map.class).getStatusCode().value());
        if (catalogo.todos().size()==3) {
            for (String exclusivo : List.of("participantes","equipamentos","materiais","tarefas"))
                assertEquals(404, http.getForEntity("/api/registros/"+exclusivo, Map.class).getStatusCode().value());
        } else assertEquals(20, catalogo.todos().size());
    }
    @Test void tiposEscalaresNaoSaoTransformadosEmTexto() {
        var oficina = catalogo.obter("oficinas");
        rejeitar(oficina, "titulo", 123);
        rejeitar(oficina, "titulo", true);
        rejeitar(oficina, "limite", "20");
        if (catalogo.todos().size()==20) {
            rejeitar(catalogo.obter("kits"), "componentes", List.of(123));
            rejeitar(catalogo.obter("kits"), "oficina", 42);
        }
    }
    @Test void buscaIgnoraNulosENaoCombinaCamposDistintos() {
        var dados = new LinkedHashMap<String,Object>();
        dados.put("nome", "Nome de pesquisa"); dados.put("localizacao", "Bloco de teste");
        dados.put("descricao", null); dados.put("capacidade", 10);
        Map salvo = criar("espacos", dados).getBody();
        for (String query : List.of("null", "pesquisa Bloco")) {
            Map pagina = http.getForObject("/api/registros/espacos?q={q}", Map.class, query);
            assertFalse(((List<Map>) pagina.get("items")).stream().anyMatch(r -> r.get("id").equals(salvo.get("id"))));
        }
        Map pagina = http.getForObject("/api/registros/espacos?q=pesquisa", Map.class);
        assertTrue(((List<Map>) pagina.get("items")).stream().anyMatch(r -> r.get("id").equals(salvo.get("id"))));
    }
    @Test void frontendEmpacotadoDisponivelNaMesmaOrigem() {
        var pagina = http.getForEntity("/", String.class);
        assertEquals(200, pagina.getStatusCode().value());
        assertTrue(pagina.getBody().contains("app.js"));
        assertEquals(200, http.getForEntity("/app.js", String.class).getStatusCode().value());
    }
}
