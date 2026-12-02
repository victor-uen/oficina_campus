package br.edu.oficinacampus;

import br.edu.oficinacampus.apresentacao.metadados.CatalogoFormularios;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"spring.datasource.url=jdbc:h2:mem:concorrencia;DB_CLOSE_DELAY=-1",
                "spring.jpa.hibernate.ddl-auto=create-drop", "campus.acesso.contas-de-exemplo=true"})
class ConcorrenciaHttpTest {
    @Autowired TestRestTemplate http;
    @Autowired CatalogoFormularios catalogo;
    PerfisDeTeste perfis;
    @org.junit.jupiter.api.BeforeEach void entrar() { perfis = PerfisDeTeste.aplicar(http); }

    private String criar(String modulo) {
        Map criado = http.postForObject("/api/registros/" + modulo, Map.of("dados", catalogo.obter(modulo).seeds().get(0)), Map.class);
        return (String) criado.get("id");
    }

    @ParameterizedTest
    @ValueSource(ints = {2, 20})
    void somenteUmaEdicaoDaMesmaVersaoEConfirmada(int clientes) throws Exception {
        var exemplo = new LinkedHashMap<String, Object>(catalogo.obter("oficinas").seeds().get(0));
        // A oficina do exemplo aponta para um espaço e um instrutor: cria os dois primeiro.
        exemplo.put("espaco", criar("espacos"));
        exemplo.put("instrutores", List.of(criar("instrutores")));
        Map salvo = http.postForObject("/api/registros/oficinas", Map.of("dados", exemplo), Map.class);
        assertNotNull(salvo);
        String endereco = "/api/registros/oficinas/" + salvo.get("id");
        var preparados = new CountDownLatch(clientes);
        var inicio = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(clientes);
        var tentativas = new ArrayList<Future<ResponseEntity<Map>>>();
        try {
            for (int i = 0; i < clientes; i++) {
                var dados = new LinkedHashMap<String, Object>(exemplo);
                dados.put("titulo", "Oficina concorrente " + i);
                tentativas.add(pool.submit(() -> {
                    preparados.countDown();
                    if (!inicio.await(20, TimeUnit.SECONDS)) throw new TimeoutException("Início não liberado");
                    return http.exchange(endereco, HttpMethod.PUT,
                            new HttpEntity<>(Map.of("dados", dados, "versao", salvo.get("versao"))), Map.class);
                }));
            }
            assertTrue(preparados.await(20, TimeUnit.SECONDS), "Clientes devem estar prontos antes da largada");
            inicio.countDown();
            int aceitas = 0;
            int conflitos = 0;
            Map vencedora = null;
            for (var tentativa : tentativas) {
                var resposta = tentativa.get(30, TimeUnit.SECONDS);
                if (resposta.getStatusCode().value() == 200) {
                    aceitas++;
                    vencedora = resposta.getBody();
                } else {
                    assertEquals(409, resposta.getStatusCode().value(), () -> String.valueOf(resposta.getBody()));
                    conflitos++;
                }
            }
            assertEquals(1, aceitas);
            assertEquals(clientes - 1, conflitos);
            Map atual = http.getForObject(endereco, Map.class);
            assertEquals(vencedora, atual, "O banco deve preservar a edição que venceu");
            assertEquals(((Number) salvo.get("versao")).longValue() + 1,
                    ((Number) atual.get("versao")).longValue());
        } finally {
            inicio.countDown();
            pool.shutdownNow();
        }
    }

    /**
     * Vinte pessoas clicam em "Participar" ao mesmo tempo numa oficina com cinco vagas.
     * O bloqueio (synchronized) do serviço de participantes garante exatamente cinco inscrições
     * confirmadas; as demais recebem 409 "Vagas esgotadas" e nada passa do limite.
     */
    @org.junit.jupiter.api.Test
    void inscricoesSimultaneasNuncaPassamDoLimiteDeVagas() throws Exception {
        int vagas = 5, clientes = 20;
        var exemplo = new LinkedHashMap<String, Object>(catalogo.obter("oficinas").seeds().get(0));
        exemplo.put("espaco", criar("espacos"));
        exemplo.put("instrutores", List.of(criar("instrutores")));
        exemplo.put("limite", vagas);
        exemplo.put("data", "2099-01-10T14:00");
        Map oficina = http.postForObject("/api/registros/oficinas", Map.of("dados", exemplo), Map.class);
        String id = (String) oficina.get("id");
        // Cada pessoa tem a própria conta da comunidade, criada antes da largada.
        String rodada = UUID.randomUUID().toString().substring(0, 8);
        for (int i = 0; i < clientes; i++) {
            var conta = new LinkedHashMap<String, Object>();
            conta.put("nome", "Pessoa " + i); conta.put("email", "pessoa" + i + "." + rodada + "@example.com");
            conta.put("telefone", "(81) 99999-0000"); conta.put("profissao", "Estudante"); conta.put("senha", "campus2026");
            assertEquals(201, perfis.cadastrar("pessoa" + i, conta).getStatusCode().value());
        }
        var preparados = new CountDownLatch(clientes);
        var inicio = new CountDownLatch(1);
        var pool = Executors.newFixedThreadPool(clientes);
        var tentativas = new ArrayList<Future<ResponseEntity<Map>>>();
        try {
            for (int i = 0; i < clientes; i++) {
                String perfil = "pessoa" + i;
                tentativas.add(pool.submit(() -> {
                    preparados.countDown();
                    if (!inicio.await(20, TimeUnit.SECONDS)) throw new TimeoutException("Início não liberado");
                    return http.exchange("/api/public/inscricoes", HttpMethod.POST, PerfisDeTeste.como(perfil, Map.of("dados", Map.of("oficina", id))), Map.class);
                }));
            }
            assertTrue(preparados.await(20, TimeUnit.SECONDS), "Clientes devem estar prontos antes da largada");
            inicio.countDown();
            int confirmadas = 0, esgotadas = 0;
            for (var tentativa : tentativas) {
                var resposta = tentativa.get(30, TimeUnit.SECONDS);
                if (resposta.getStatusCode().value() == 201) confirmadas++;
                else {
                    assertEquals(409, resposta.getStatusCode().value(), () -> String.valueOf(resposta.getBody()));
                    assertTrue(String.valueOf(resposta.getBody().get("mensagem")).startsWith("Vagas esgotadas"), () -> String.valueOf(resposta.getBody()));
                    esgotadas++;
                }
            }
            assertEquals(vagas, confirmadas);
            assertEquals(clientes - vagas, esgotadas);
            assertEquals(vagas, ((Number) http.getForObject("/api/public/vagas", Map.class).get(id)).intValue());
            var participantes = (List<Map>) http.getForObject("/api/registros/participantes?oficina={o}", Map.class, id).get("items");
            assertEquals(vagas, participantes.size(), "nenhum participante além do limite");
            var inscricoes = (List<Map>) http.getForObject("/api/registros/inscricoes?oficina={o}", Map.class, id).get("items");
            assertEquals(vagas, inscricoes.size(), "nenhuma inscrição sem vaga fica gravada");
        } finally {
            inicio.countDown();
            pool.shutdownNow();
        }
    }
}
