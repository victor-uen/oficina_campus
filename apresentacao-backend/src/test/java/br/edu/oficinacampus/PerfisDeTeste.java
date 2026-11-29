package br.edu.oficinacampus;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.http.client.*;
import org.springframework.web.client.RestTemplate;
import java.io.IOException;
import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sessões de teste para a API com login. Cada requisição sai com o cookie de sessão e o token CSRF
 * de um perfil:
 * <ul>
 *   <li>o cabeçalho {@value #CABECALHO} escolhe o perfil: "marina", "beatriz", "lucas", "anonimo" ou uma
 *       sessão aberta com {@link #entrar};</li>
 *   <li>sem o cabeçalho, envios ao portal (/api/public) saem com a conta da comunidade da pessoa do exemplo
 *       (o e-mail dos dados; a conta é criada na primeira vez) ou com a conta do Lucas;</li>
 *   <li>as demais requisições saem com a conta da Marina (organização).</li>
 * </ul>
 * As contas de exemplo vêm de {@code campus.acesso.contas-de-exemplo=true}.
 */
public final class PerfisDeTeste implements ClientHttpRequestInterceptor {
    public static final String CABECALHO = "X-Teste-Perfil";
    /** Com este cabeçalho, a requisição sai sem o token CSRF (para testar a proteção). */
    public static final String SEM_CSRF = "X-Teste-Sem-Csrf";
    public static final String SENHA_COMUNIDADE = "campus2026";
    private static final Map<String, String[]> CONTAS = Map.of(
        "marina", new String[]{"marina@example.com", "marina123"},
        "beatriz", new String[]{"beatriz@example.com", "beatriz123"},
        "lucas", new String[]{"lucas@example.com", "lucas123"});
    private static final ObjectMapper JSON = new ObjectMapper();
    private final RestTemplate bruto;
    private final Map<String, Map<String, String>> sessoes = new ConcurrentHashMap<>();

    private PerfisDeTeste(TestRestTemplate http) {
        bruto = new RestTemplate(new JdkClientHttpRequestFactory());
        bruto.setUriTemplateHandler(http.getRestTemplate().getUriTemplateHandler());
        bruto.setErrorHandler(new org.springframework.web.client.DefaultResponseErrorHandler() { public boolean hasError(ClientHttpResponse r) { return false; } });
    }
    /** Instala o roteador de perfis no cliente (uma vez por cliente) e o devolve. */
    public static PerfisDeTeste aplicar(TestRestTemplate http) {
        var interceptadores = http.getRestTemplate().getInterceptors();
        for (var i : interceptadores) if (i instanceof PerfisDeTeste p) return p;
        PerfisDeTeste p = new PerfisDeTeste(http);
        var novos = new ArrayList<>(interceptadores);
        novos.add(p);
        http.getRestTemplate().setInterceptors(novos);
        return p;
    }
    /** Cabeçalhos para escolher o perfil de uma requisição. */
    public static HttpHeaders como(String perfil) { HttpHeaders h = new HttpHeaders(); h.set(CABECALHO, perfil); return h; }
    public static <T> HttpEntity<T> como(String perfil, T corpo) { return new HttpEntity<>(corpo, como(perfil)); }

    /** Tenta entrar com e-mail e senha; se der certo, a sessão fica disponível pelo nome {@code perfil}. */
    public ResponseEntity<Map> entrar(String perfil, String email, String senha) {
        Map<String, String> jar = new ConcurrentHashMap<>();
        preparar(jar);
        var resposta = postar(jar, "/api/acesso/entrar", Map.of("email", email, "senha", senha));
        if (resposta.getStatusCode().is2xxSuccessful()) sessoes.put(perfil, jar);
        return resposta;
    }
    /** Cria a conta da comunidade pelo portal; se der certo, a sessão fica disponível pelo nome {@code perfil}. */
    public ResponseEntity<Map> cadastrar(String perfil, Map<String, Object> conta) {
        Map<String, String> jar = new ConcurrentHashMap<>();
        preparar(jar);
        var resposta = postar(jar, "/api/acesso/cadastro", conta);
        if (resposta.getStatusCode().is2xxSuccessful()) sessoes.put(perfil, jar);
        return resposta;
    }
    /** Esquece uma sessão (por exemplo, para entrar de novo depois de trocar a senha). */
    public void esquecer(String perfil) { sessoes.remove(perfil); }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        String perfil = request.getHeaders().getFirst(CABECALHO);
        boolean semCsrf = request.getHeaders().containsKey(SEM_CSRF);
        request.getHeaders().remove(CABECALHO);
        request.getHeaders().remove(SEM_CSRF);
        String caminho = request.getURI().getPath();
        if (perfil == null) perfil = caminho.startsWith("/api/public/") && (request.getMethod() != HttpMethod.GET || caminho.equals("/api/public/minhas")) ? comunidade(body) : "marina";
        Map<String, String> jar = sessao(perfil);
        if (!jar.isEmpty()) request.getHeaders().set(HttpHeaders.COOKIE, cookies(jar));
        if (!semCsrf && request.getMethod() != HttpMethod.GET && jar.containsKey("XSRF-TOKEN")) request.getHeaders().set("X-XSRF-TOKEN", jar.get("XSRF-TOKEN"));
        ClientHttpResponse resposta = execution.execute(request, body);
        guardar(jar, resposta.getHeaders());
        return resposta;
    }

    /** Conta da comunidade para um envio ao portal: a pessoa do exemplo (pelo e-mail) ou o Lucas. */
    private String comunidade(byte[] corpo) {
        try {
            Map<?, ?> dados = (Map<?, ?>) JSON.readValue(corpo, Map.class).get("dados");
            Object email = dados == null ? null : dados.get("email");
            if (email instanceof String e && e.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                String chave = "comunidade:" + e.toLowerCase(Locale.ROOT);
                if (sessoes.containsKey(chave)) return chave;
                synchronized (this) {
                    if (sessoes.containsKey(chave)) return chave;
                    if (entrar(chave, e, SENHA_COMUNIDADE).getStatusCode().is2xxSuccessful()) return chave;
                    Map<String, String> jar = new ConcurrentHashMap<>();
                    preparar(jar);
                    Map<String, Object> conta = new LinkedHashMap<>();
                    conta.put("nome", dados.get("nome")); conta.put("email", e); conta.put("telefone", dados.get("telefone"));
                    conta.put("profissao", dados.get("profissao")); conta.put("senha", SENHA_COMUNIDADE);
                    if (postar(jar, "/api/acesso/cadastro", conta).getStatusCode().value() == 201) { sessoes.put(chave, jar); return chave; }
                }
            }
        } catch (Exception ignorada) { }
        return "lucas";
    }
    private Map<String, String> sessao(String perfil) {
        Map<String, String> jar = sessoes.get(perfil);
        if (jar != null) return jar;
        synchronized (this) {
            jar = sessoes.get(perfil);
            if (jar != null) return jar;
            if ("anonimo".equals(perfil)) { jar = new ConcurrentHashMap<>(); preparar(jar); sessoes.put(perfil, jar); return jar; }
            String[] conta = CONTAS.get(perfil);
            if (conta == null) throw new IllegalArgumentException("Perfil de teste desconhecido: " + perfil);
            var resposta = entrar(perfil, conta[0], conta[1]);
            if (!resposta.getStatusCode().is2xxSuccessful()) throw new IllegalStateException("Não foi possível entrar como " + perfil + ": " + resposta.getBody());
            return sessoes.get(perfil);
        }
    }
    /** Primeira visita: recebe o cookie XSRF-TOKEN. */
    private void preparar(Map<String, String> jar) {
        guardar(jar, bruto.exchange("/api/acesso/sessao", HttpMethod.GET, null, String.class).getHeaders());
    }
    private ResponseEntity<Map> postar(Map<String, String> jar, String caminho, Object corpo) {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.set(HttpHeaders.COOKIE, cookies(jar));
        h.set("X-XSRF-TOKEN", jar.getOrDefault("XSRF-TOKEN", ""));
        var resposta = bruto.exchange(caminho, HttpMethod.POST, new HttpEntity<>(corpo, h), Map.class);
        guardar(jar, resposta.getHeaders());
        return resposta;
    }
    private static String cookies(Map<String, String> jar) {
        StringJoiner s = new StringJoiner("; ");
        jar.forEach((k, v) -> s.add(k + "=" + v));
        return s.toString();
    }
    private static void guardar(Map<String, String> jar, HttpHeaders cabecalhos) {
        for (String c : cabecalhos.getOrDefault(HttpHeaders.SET_COOKIE, List.of())) {
            String par = c.split(";", 2)[0];
            int i = par.indexOf('=');
            if (i < 0) continue;
            String nome = par.substring(0, i).trim(), valor = par.substring(i + 1).trim();
            boolean apagar = valor.isEmpty() || c.toLowerCase(Locale.ROOT).contains("max-age=0");
            if (apagar) jar.remove(nome); else jar.put(nome, valor);
        }
    }
}
