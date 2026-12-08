package br.edu.oficinacampus.bdd;

import br.edu.oficinacampus.PerfisDeTeste;
import io.cucumber.java.Before;
import io.cucumber.java.pt.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Passos escritos na linguagem do domínio, usados pelas histórias de agenda e de inscrição.
 * Cada passo age como uma persona (Marina, Beatriz, Lucas ou outra pessoa da comunidade) e chama a mesma
 * API REST que a interface usa, com login e permissões reais.
 * A data atual dos testes é 20/10/2026 (ver {@link PassosCadastro}).
 */
public class PassosHistorias {
    @Autowired TestRestTemplate http;
    private PerfisDeTeste perfis;
    private final Map<String, String> espacos = new HashMap<>(), instrutores = new HashMap<>(), oficinas = new HashMap<>();
    private ResponseEntity<Map> resposta;

    @Before public void entrar() { perfis = PerfisDeTeste.aplicar(http); }

    /* ---------- Apoio ---------- */
    private ResponseEntity<Map> como(String pessoa, HttpMethod metodo, String caminho, Object corpo) {
        return http.exchange(caminho, metodo, PerfisDeTeste.como(perfil(pessoa), corpo), Map.class);
    }
    private static String perfil(String pessoa) {
        String p = pessoa.toLowerCase(Locale.ROOT);
        return List.of("marina", "beatriz", "lucas").contains(p) ? p : "pessoa:" + p;
    }
    private String criar(String modulo, Map<String, Object> dados) {
        var r = como("Marina", HttpMethod.POST, "/api/registros/" + modulo, Map.of("dados", dados));
        assertEquals(201, r.getStatusCode().value(), () -> String.valueOf(r.getBody()));
        return (String) r.getBody().get("id");
    }
    private String instrutorPadrao() {
        return instrutores.computeIfAbsent("padrão", n -> criar("instrutores", Map.of("nome", "Instrutor da oficina", "apresentacao", "Educador da instituição.", "especialidade", "Tecnologia", "contato", "")));
    }
    private String espacoPadrao(int capacidade) {
        return criar("espacos", Map.of("nome", "Sala " + UUID.randomUUID().toString().substring(0, 4), "localizacao", "Bloco A", "descricao", "", "capacidade", capacidade));
    }
    private Map<String, Object> oficina(String titulo, String modalidade, String espaco, String instrutor, String data, int duracao, int limite, String link) {
        var d = new LinkedHashMap<String, Object>();
        d.put("titulo", titulo); d.put("apresentacao", "Oficina " + titulo + "."); d.put("modalidade", modalidade);
        d.put("duracao", duracao); d.put("limite", limite); d.put("data", data);
        d.put("espaco", espaco); d.put("instrutores", List.of(instrutor)); d.put("link", link);
        return d;
    }
    private String idDa(String titulo) { return Objects.requireNonNull(oficinas.get(titulo), "Oficina não preparada: " + titulo); }
    private Map inscricaoDe(String pessoa, String titulo) {
        var minhas = como(pessoa, HttpMethod.GET, "/api/public/minhas", null).getBody();
        return ((List<Map>) minhas.get("inscricoes")).stream()
            .filter(i -> idDa(titulo).equals(((Map) i.get("dados")).get("oficina")))
            .findFirst().orElseThrow(() -> new AssertionError(pessoa + " não tem inscrição em " + titulo));
    }
    private int vagasOcupadas(String titulo) {
        Object n = como("Lucas", HttpMethod.GET, "/api/public/vagas", null).getBody().get(idDa(titulo));
        return n == null ? 0 : ((Number) n).intValue();
    }

    /* ---------- Agenda ---------- */
    @Dado("o espaço {string} para {int} pessoas")
    public void espaco(String nome, int capacidade) {
        espacos.put(nome, criar("espacos", Map.of("nome", nome, "localizacao", "Bloco A", "descricao", "", "capacidade", capacidade)));
    }
    @Dado("o instrutor {string}")
    public void instrutor(String nome) {
        instrutores.put(nome, criar("instrutores", Map.of("nome", nome, "apresentacao", "Educador da instituição.", "especialidade", "Tecnologia", "contato", "")));
    }
    @Dado("a oficina presencial {string} no {string} com {string} em {string} por {int} minutos")
    public void oficinaAgendada(String titulo, String espaco, String instrutor, String data, int duracao) {
        oficinas.put(titulo, criar("oficinas", oficina(titulo, "Presencial", espacos.get(espaco), instrutores.get(instrutor), data, duracao, 20, "")));
    }
    @Quando("Marina agenda a oficina presencial {string} no {string} com {string} em {string} por {int} minutos")
    public void agendar(String titulo, String espaco, String instrutor, String data, int duracao) {
        agendarCom(titulo, "Presencial", espacos.get(espaco), instrutores.get(instrutor), data, duracao, 20, "");
    }
    @Quando("Marina agenda a oficina presencial {string} no {string} com {string} para {int} participantes")
    public void agendarComLimite(String titulo, String espaco, String instrutor, int limite) {
        agendarCom(titulo, "Presencial", espacos.get(espaco), instrutores.get(instrutor), "2027-04-01T09:00", 60, limite, "");
    }
    @Quando("Marina agenda a oficina {word} {string} com o link {string}")
    public void agendarComLink(String modalidade, String titulo, String link) {
        String m = modalidade.equalsIgnoreCase("online") ? "Online" : "Híbrida";
        agendarCom(titulo, m, m.equals("Online") ? "" : espacoPadrao(30), instrutorPadrao(), "2027-05-02T19:00", 90, 30, link);
    }
    private void agendarCom(String titulo, String modalidade, String espaco, String instrutor, String data, int duracao, int limite, String link) {
        resposta = como("Marina", HttpMethod.POST, "/api/registros/oficinas", Map.of("dados", oficina(titulo, modalidade, espaco, instrutor, data, duracao, limite, link)));
        if (resposta.getStatusCode().value() == 201) oficinas.put(titulo, (String) resposta.getBody().get("id"));
    }
    @Entao("a oficina é agendada")
    public void agendada() { assertEquals(201, resposta.getStatusCode().value(), () -> String.valueOf(resposta.getBody())); }
    @Entao("o sistema recusa com a mensagem {string}")
    public void recusada(String mensagem) {
        assertTrue(resposta.getStatusCode().is4xxClientError(), () -> "Esperava recusa, veio " + resposta.getStatusCode());
        assertTrue(String.valueOf(resposta.getBody().get("mensagem")).startsWith(mensagem), () -> String.valueOf(resposta.getBody()));
    }

    /* ---------- Inscrição ---------- */
    @Dado("a oficina {string} com {int} vagas")
    public void oficinaComVagas(String titulo, int vagas) {
        oficinas.put(titulo, criar("oficinas", oficina(titulo, "Presencial", espacoPadrao(30), instrutorPadrao(), "2027-03-10T14:00", 120, vagas, "")));
    }
    @Dado("a oficina online {string} com o link {string}")
    public void oficinaOnline(String titulo, String link) {
        oficinas.put(titulo, criar("oficinas", oficina(titulo, "Online", "", instrutorPadrao(), "2027-03-11T19:00", 90, 30, link)));
    }
    @Dado("a oficina {string}, que já aconteceu")
    public void oficinaRealizada(String titulo) {
        oficinas.put(titulo, criar("oficinas", oficina(titulo, "Presencial", espacoPadrao(30), instrutorPadrao(), "2026-09-10T14:00", 90, 20, "")));
    }
    @Dado("que {word} tem conta na comunidade")
    public void contaDaComunidade(String pessoa) {
        if (perfil(pessoa).equals("lucas")) return;
        var conta = new LinkedHashMap<String, Object>();
        conta.put("nome", pessoa + " Teste"); conta.put("email", pessoa.toLowerCase(Locale.ROOT) + "." + UUID.randomUUID() + "@example.com");
        conta.put("telefone", "(81) 99999-0000"); conta.put("profissao", "Estudante"); conta.put("senha", PerfisDeTeste.SENHA_COMUNIDADE);
        assertEquals(201, perfis.cadastrar(perfil(pessoa), conta).getStatusCode().value());
    }
    @Dado("que {word} se inscreveu na oficina {string}")
    public void inscrito(String pessoa, String titulo) {
        contaDaComunidade(pessoa);
        participar(pessoa, titulo);
        assertEquals(201, resposta.getStatusCode().value(), () -> String.valueOf(resposta.getBody()));
    }
    @Quando("{word} clica em Participar na oficina {string}")
    public void participar(String pessoa, String titulo) {
        resposta = como(pessoa, HttpMethod.POST, "/api/public/inscricoes", Map.of("dados", Map.of("oficina", idDa(titulo))));
    }
    @Quando("um visitante sem conta clica em Participar na oficina {string}")
    public void visitante(String titulo) {
        resposta = http.exchange("/api/public/inscricoes", HttpMethod.POST, PerfisDeTeste.como("anonimo", Map.of("dados", Map.of("oficina", idDa(titulo)))), Map.class);
    }
    @Quando("{word} cancela a própria inscrição na oficina {string}")
    public void cancelarPropria(String pessoa, String titulo) {
        Map i = inscricaoDe(pessoa, titulo);
        resposta = como(pessoa, HttpMethod.POST, "/api/public/inscricoes/" + i.get("id") + "/cancelar", Map.of("versao", i.get("versao")));
    }
    @Quando("{word} cancela a inscrição de {word} na oficina {string}")
    public void cancelarPelaEquipe(String quem, String pessoa, String titulo) {
        Map i = inscricaoDe(pessoa, titulo);
        resposta = como(quem, HttpMethod.POST, "/api/registros/inscricoes/" + i.get("id") + "/cancelar", Map.of("versao", i.get("versao")));
    }
    @Quando("Marina arquiva o participante {word} da oficina {string}")
    public void arquivarParticipante(String pessoa, String titulo) {
        String email = (String) ((Map) inscricaoDe(pessoa, titulo).get("dados")).get("email");
        List<Map> itens = (List<Map>) como("Marina", HttpMethod.GET, "/api/registros/participantes?oficina=" + idDa(titulo), null).getBody().get("items");
        Map p = itens.stream().filter(x -> email.equals(((Map) x.get("dados")).get("email"))).findFirst().orElseThrow();
        resposta = como("Marina", HttpMethod.POST, "/api/registros/participantes/" + p.get("id") + "/arquivar", Map.of("versao", p.get("versao")));
    }
    @Quando("{word} abre o menu da oficina {string}")
    public void abrirMenu(String pessoa, String titulo) {
        resposta = como(pessoa, HttpMethod.GET, "/api/public/minhas/oficinas/" + idDa(titulo), null);
    }
    @Entao("a inscrição de {word} na oficina {string} fica {string}")
    public void situacao(String pessoa, String titulo, String situacao) {
        assertEquals(situacao, ((Map) inscricaoDe(pessoa, titulo).get("dados")).get("situacao"));
    }
    @Entao("a oficina {string} fica com {int} de {int} vagas ocupadas")
    public void vagas(String titulo, int ocupadas, int limite) {
        assertEquals(ocupadas, vagasOcupadas(titulo));
        Map publica = ((List<Map>) http.getForObject("/api/public/oficinas", List.class)).stream()
            .filter(o -> idDa(titulo).equals(o.get("id"))).findFirst().orElseThrow();
        assertEquals(limite, ((Number) ((Map) publica.get("dados")).get("limite")).intValue());
    }
    @Entao("{word} aparece entre os participantes da oficina {string}")
    public void participante(String pessoa, String titulo) {
        String email = (String) ((Map) inscricaoDe(pessoa, titulo).get("dados")).get("email");
        List<Map> itens = (List<Map>) como("Marina", HttpMethod.GET, "/api/registros/participantes?oficina=" + idDa(titulo), null).getBody().get("items");
        assertTrue(itens.stream().anyMatch(p -> "ATIVO".equals(p.get("estado")) && email.equals(((Map) p.get("dados")).get("email"))));
    }
    @Entao("{word} vê a mensagem {string}")
    public void mensagem(String pessoa, String mensagem) {
        assertTrue(resposta.getStatusCode().is4xxClientError(), () -> "Esperava recusa, veio " + resposta.getStatusCode());
        assertTrue(String.valueOf(resposta.getBody().get("mensagem")).startsWith(mensagem), () -> String.valueOf(resposta.getBody()));
    }
    @Entao("{word} não tem permissão")
    public void semPermissao(String pessoa) { assertEquals(403, resposta.getStatusCode().value()); }
    @Entao("o portal pede para entrar")
    public void pedeLogin() { assertEquals(401, resposta.getStatusCode().value()); }
    @Entao("o menu não abre")
    public void menuNaoAbre() { assertEquals(404, resposta.getStatusCode().value()); }
    @Entao("{word} vê o link {string} no menu")
    public void verLink(String pessoa, String link) {
        assertEquals(200, resposta.getStatusCode().value(), () -> String.valueOf(resposta.getBody()));
        assertEquals(link, ((Map) ((Map) resposta.getBody().get("oficina")).get("dados")).get("link"));
    }
    @Entao("o portal aberto não mostra o link da oficina {string}")
    public void semLink(String titulo) {
        Map publica = ((List<Map>) http.getForObject("/api/public/oficinas", List.class)).stream()
            .filter(o -> idDa(titulo).equals(o.get("id"))).findFirst().orElseThrow();
        assertFalse(((Map) publica.get("dados")).containsKey("link"));
    }
}
