package br.edu.oficinacampus.bdd;
import br.edu.oficinacampus.CampusApplication;
import br.edu.oficinacampus.PerfisDeTeste;
import br.edu.oficinacampus.apresentacao.metadados.CatalogoFormularios;
import br.edu.oficinacampus.apresentacao.metadados.Formulario;
import io.cucumber.java.pt.*;
import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
@CucumberContextConfiguration
@SpringBootTest(classes=CampusApplication.class,webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"spring.datasource.url=jdbc:h2:mem:bdd;DB_CLOSE_DELAY=-1","spring.jpa.hibernate.ddl-auto=create-drop","campus.agora=2026-10-20T12:00","campus.acesso.contas-de-exemplo=true"})
public class PassosCadastro {
 @Autowired TestRestTemplate http;
 @Autowired CatalogoFormularios catalogo;
 /** Login por perfil em cada requisição; ver {@link PerfisDeTeste}. */
 PerfisDeTeste perfis;
 @io.cucumber.java.Before public void entrar(){perfis=PerfisDeTeste.aplicar(http);}
 private Formulario modulo;
 private Map<String,Object> dados,registro,antes;
 private ResponseEntity<Map> resposta;
 private long quantidade;
 /** Os exemplos indicam outras fichas como "@modulo:N"; cada cenário cria a ficha correspondente. */
 private Map<String,Object> resolver(Map<String,Object> exemplo){
  var resolvido=new LinkedHashMap<String,Object>();
  exemplo.forEach((k,v)->resolvido.put(k,referencia(v)));
  return resolvido;
 }
 private Object referencia(Object valor){
  if(valor instanceof List<?> lista)return lista.stream().map(this::referencia).toList();
  if(!(valor instanceof String s)||!s.matches("@\\w+:\\d+"))return valor;
  String[] partes=s.substring(1).split(":");
  return criarExemplo(partes[0],Integer.parseInt(partes[1]));
 }
 private String criarExemplo(String modulo,int indice){
  Map criada=http.postForObject((catalogo.obter(modulo).create()?"/api/registros/":"/api/public/")+modulo,Map.of("dados",resolver(catalogo.obter(modulo).seeds().get(indice))),Map.class);
  return (String)criada.get("id");
 }
 private String novaOficina(int indice){return criarExemplo("oficinas",indice);}
 private void arquivar(String modulo,String id){
  Map atual=http.getForObject("/api/registros/"+modulo+"/"+id,Map.class);
  assertEquals(200,http.postForEntity("/api/registros/"+modulo+"/"+id+"/arquivar",Map.of("versao",atual.get("versao")),Map.class).getStatusCode().value());
 }
 private void arquivarOficina(String id){arquivar("oficinas",id);}
 @Dado("o cadastro de {string} com dados válidos")
 public void preparar(String nome){modulo=catalogo.obter(nome);dados=resolver(modulo.seeds().get(0));registro=null;antes=null;
  // Contas de acesso não repetem o e-mail: cada cenário usa um novo.
  if(nome.equals("usuarios"))dados.put("email","conta."+UUID.randomUUID()+"@example.com");}
 private String url(){return "/api/registros/"+modulo.id();}
 private void guardar(){
  if(resposta.getStatusCode().is2xxSuccessful())registro=new LinkedHashMap<>(resposta.getBody());
  // Contas de acesso: a senha provisória vem no cabeçalho ao criar e ao redefinir.
  String senha=resposta.getHeaders().getFirst("Senha-Provisoria");if(senha!=null){senhaAnterior=senhaProvisoria;senhaProvisoria=senha;}
 }
 @Quando("crio a ficha") public void criar(){resposta=http.postForEntity(url(),Map.of("dados",dados),Map.class);guardar();}
 @Quando("envio a ficha pelo portal da comunidade") public void enviarPeloPortal(){assertTrue(modulo.community(),modulo.id()+" não recebe fichas pelo portal");resposta=http.postForEntity("/api/public/"+modulo.id(),Map.of("dados",dados),Map.class);guardar();}
 @Entao("a resposta deve ter código {int}") public void codigo(int status){assertEquals(status,resposta.getStatusCode().value(),String.valueOf(resposta.getBody()));}
 @Entao("o estado deve ser {string}") public void estado(String esperado){assertEquals(esperado,registro.get("estado"));}
 @Entao("a ficha deve continuar disponível para consulta") public void consultar(){var consultada=http.getForEntity(url()+"/"+registro.get("id"),Map.class);assertEquals(200,consultada.getStatusCode().value());assertEquals(registro,consultada.getBody());}
 @Quando("altero um campo com informação válida") public void alterar(){var f=modulo.fields().get(0);dados.put(f.key(),f.kind().equals("number")?3:"Cadastro revisado para apresentação");resposta=http.exchange(url()+"/"+registro.get("id"),HttpMethod.PUT,new HttpEntity<>(Map.of("dados",dados,"versao",registro.get("versao"))),Map.class);guardar();}
 @Quando("solicito {string}") public void acao(String acao){resposta=http.postForEntity(url()+"/"+registro.get("id")+"/"+acao,Map.of("versao",registro.get("versao")),Map.class);guardar();}
 @Entao("os dados da ficha devem ser preservados") public void dadosPreservados(){assertEquals(dados,registro.get("dados"));}
 @Quando("deixo um campo obrigatório vazio") public void vazio(){var f=modulo.fields().stream().filter(x->x.required()).findFirst().orElseThrow();dados.put(f.key(),null);}
 @Dado("a quantidade de fichas antes da tentativa") public void contar(){quantidade=((Number)http.getForObject(url(),Map.class).get("total")).longValue();}
 @Entao("nenhuma ficha deve ser adicionada") public void semCriacao(){assertEquals(quantidade,((Number)http.getForObject(url(),Map.class).get("total")).longValue());}
 @Dado("uma cópia anterior da versão") public void copiar(){antes=new LinkedHashMap<>(registro);}
 @Quando("tento sobrescrever usando a versão anterior") public void antiga(){resposta=http.exchange(url()+"/"+registro.get("id"),HttpMethod.PUT,new HttpEntity<>(Map.of("dados",antes.get("dados"),"versao",antes.get("versao"))),Map.class);}
 @Entao("a ficha {string} aparecer na consulta pública") public void publico(String deve){var list=http.getForObject(modulo.id().equals("faq")?"/api/public/faq":"/api/public/conteudo",List.class);boolean existe=list.stream().anyMatch(x->((Map)x).get("id").equals(registro.get("id")));assertEquals(deve.equals("deve"),existe);}
 @Entao("a oficina {string} aparecer no portal da comunidade") public void oficinaNoPortal(String deve){var list=http.getForObject("/api/public/oficinas",List.class);boolean existe=list.stream().anyMatch(x->((Map)x).get("id").equals(registro.get("id")));assertEquals(deve.equals("deve"),existe);}
 @Quando("informo os componentes {string}") public void componentes(String tipo){dados.put("componentes",tipo.equals("vazios")?List.of():List.of("Papel","Caneta"));}
 @Quando("informo o campo {string} com {string}") public void campo(String campo,String valor){dados.put(campo,valor);}
 // Vínculo com a oficina do catálogo
 @Quando("deixo a oficina em branco") public void semOficina(){dados.put("oficina",null);}
 @Quando("informo uma oficina inexistente") public void oficinaInexistente(){dados.put("oficina","oficina-inexistente");}
 @Dado("que a oficina escolhida está arquivada") public void oficinaEscolhidaArquivada(){arquivarOficina((String)dados.get("oficina"));}
 @Quando("a oficina vinculada é arquivada") public void oficinaVinculadaArquivada(){arquivarOficina((String)((Map)registro.get("dados")).get("oficina"));}
 @Quando("vinculo a ficha a uma oficina arquivada") public void vincularArquivada(){String outra=novaOficina(1);arquivarOficina(outra);dados.put("oficina",outra);resposta=http.exchange(url()+"/"+registro.get("id"),HttpMethod.PUT,new HttpEntity<>(Map.of("dados",dados,"versao",registro.get("versao"))),Map.class);guardar();}
 // Oficina com espaço e instrutores do catálogo
 @Quando("informo um instrutor inexistente") public void instrutorInexistente(){dados.put("instrutores",List.of("instrutor-inexistente"));}
 @Dado("que o instrutor escolhido está arquivado") public void instrutorEscolhidoArquivado(){arquivar("instrutores",(String)((List)dados.get("instrutores")).get(0));}
 @Quando("o instrutor da oficina é arquivado") public void instrutorDaOficinaArquivado(){arquivar("instrutores",(String)((List)((Map)registro.get("dados")).get("instrutores")).get(0));}
 @Dado("que o espaço escolhido está arquivado") public void espacoEscolhidoArquivado(){arquivar("espacos",(String)dados.get("espaco"));}
 @Entao("a ficha deve aparecer na consulta da oficina") public void consultaDaOficina(){String oficina=(String)((Map)registro.get("dados")).get("oficina");Map pagina=http.getForObject(url()+"?oficina={o}",Map.class,oficina);List<Map> itens=(List<Map>)pagina.get("items");assertTrue(itens.stream().anyMatch(r->r.get("id").equals(registro.get("id"))));assertTrue(itens.stream().allMatch(r->oficina.equals(((Map)r.get("dados")).get("oficina"))));}
 // Regras de agenda, vagas e oficinas realizadas
 private Map dadosDe(Map ficha){return (Map)ficha.get("dados");}
 private Map consultarFicha(String modulo,String id){return http.getForObject("/api/registros/"+modulo+"/"+id,Map.class);}
 private void editarFicha(String modulo,Map ficha,Map novos){assertEquals(200,http.exchange("/api/registros/"+modulo+"/"+ficha.get("id"),HttpMethod.PUT,new HttpEntity<>(Map.of("dados",novos,"versao",ficha.get("versao"))),Map.class).getStatusCode().value());}
 @Quando("deixo o campo {string} vazio") public void campoVazio(String campo){dados.put(campo,null);}
 @Entao("a mensagem deve começar com {string}") public void mensagem(String inicio){String m=String.valueOf(resposta.getBody().get("mensagem"));assertTrue(m.startsWith(inicio),m);}
 @Quando("informo um limite acima da capacidade do espaço") public void acimaDaCapacidade(){Map espaco=consultarFicha("espacos",(String)dados.get("espaco"));dados.put("limite",((Number)dadosDe(espaco).get("capacidade")).intValue()+1);}
 @Dado("que já existe outra oficina {string} e horário") public void outraOficina(String igual){
  var outra=new LinkedHashMap<String,Object>(dados);
  if(igual.equals("no mesmo espaço"))outra.put("instrutores",List.of(criarExemplo("instrutores",1)));
  else outra.put("espaco",criarExemplo("espacos",0));
  outra.put("titulo","Outra oficina no mesmo horário");
  assertEquals(201,http.postForEntity(url(),Map.of("dados",outra),Map.class).getStatusCode().value());
 }
 @Quando("relaciono a ficha a {string}") public void relacionar(String caso){
  switch(caso){
   case "nenhuma oficina" -> dados.put("oficinas",List.of());
   case "oficinas em dias diferentes" -> dados.put("oficinas",List.of(novaOficina(0),novaOficina(2)));
   case "oficinas no mesmo horário" -> dados.put("oficinas",List.of(novaOficina(0),novaOficina(0)));
   case "uma oficina inexistente" -> dados.put("oficinas",List.of("oficina-inexistente"));
   case "uma oficina arquivada" -> {String id=novaOficina(1);arquivarOficina(id);dados.put("oficinas",List.of(id));}
   default -> throw new AssertionError(caso);
  }
 }
 @Entao("a ficha deve aparecer na consulta de cada oficina") public void consultaDeCadaOficina(){for(Object o:(List)dadosDe(registro).get("oficinas")){List<Map> itens=(List<Map>)http.getForObject(url()+"?oficina={o}",Map.class,o).get("items");assertTrue(itens.stream().anyMatch(r->r.get("id").equals(registro.get("id"))),String.valueOf(o));}}
 @Dado("que a oficina escolhida já está lotada") public void lotada(){
  String id=(String)dados.get("oficina");Map oficina=consultarFicha("oficinas",id);var novos=new LinkedHashMap<String,Object>(dadosDe(oficina));novos.put("limite",1);editarFicha("oficinas",oficina,novos);
  var p=new LinkedHashMap<String,Object>(resolver(catalogo.obter("participantes").seeds().get(0)));p.put("oficina",id);
  assertEquals(201,http.postForEntity("/api/registros/participantes",Map.of("dados",p),Map.class).getStatusCode().value());
 }
 @Dado("que a oficina escolhida já aconteceu") public void jaAconteceu(){dados.put("oficina",novaOficina(3));}
 @Dado("que a oficina escolhida ainda não aconteceu") public void aindaNaoAconteceu(){dados.put("oficina",novaOficina(0));}
 @Entao("a situação deve ser {string}") public void situacao(String esperada){assertEquals(esperada,dadosDe(registro).get("situacao"));}
 @Entao("a oficina deve ter {int} participantes") public void participantes(int n){List<Map> itens=(List<Map>)http.getForObject("/api/registros/participantes?oficina={o}",Map.class,dadosDe(registro).get("oficina")).get("items");assertEquals(n,itens.size());}
 @Entao("as vagas ocupadas da oficina devem ser {int}") public void vagas(int n){Object v=http.getForObject("/api/public/vagas",Map.class).get(dadosDe(registro).get("oficina"));assertEquals(n,v==null?0:((Number)v).intValue());}
 // Login e contas: envios do portal com a conta de Lucas e respostas da organização
 @Dado("que Lucas participou da oficina escolhida") public void lucasParticipou(){
  var p=new LinkedHashMap<String,Object>(resolver(catalogo.obter("participantes").seeds().get(0)));
  p.put("nome","Lucas Costa");p.put("email","lucas@example.com");p.put("oficina",dados.get("oficina"));
  assertEquals(201,http.postForEntity("/api/registros/participantes",Map.of("dados",p),Map.class).getStatusCode().value());
 }
 @Quando("envio como Lucas a inscrição com outro nome e outro e-mail") public void inscricaoComoLucas(){
  dados.put("nome","Outra Pessoa");dados.put("email","outra.pessoa@example.com");
  resposta=http.exchange("/api/public/"+modulo.id(),HttpMethod.POST,PerfisDeTeste.como("lucas",Map.of("dados",dados)),Map.class);guardar();
 }
 // Inscrições: cancelar, menu da oficina e o participante criado pela inscrição
 /** Sessão da pessoa do exemplo, aberta quando ela se inscreveu pelo portal (ver {@link PerfisDeTeste}). */
 private String pessoa(){return "comunidade:"+String.valueOf(dados.get("email")).toLowerCase();}
 private void cancelarComo(String perfil,String caminho){
  Map atual=http.getForObject(url()+"/"+registro.get("id"),Map.class);
  resposta=http.exchange(caminho,HttpMethod.POST,PerfisDeTeste.como(perfil,Map.of("versao",atual.get("versao"))),Map.class);guardar();
 }
 @Quando("a pessoa cancela a própria inscrição pelo portal") public void cancelarPeloPortal(){cancelarComo(pessoa(),"/api/public/inscricoes/"+registro.get("id")+"/cancelar");}
 @Quando("Lucas tenta cancelar a inscrição") public void lucasCancela(){cancelarComo("lucas","/api/public/inscricoes/"+registro.get("id")+"/cancelar");}
 @Quando("Beatriz tenta cancelar a inscrição") public void beatrizCancela(){cancelarComo("beatriz",url()+"/"+registro.get("id")+"/cancelar");}
 @Quando("arquivo o participante criado pela inscrição") public void arquivarParticipanteDaInscricao(){
  List<Map> itens=(List<Map>)http.getForObject("/api/registros/participantes?oficina={o}",Map.class,dadosDe(registro).get("oficina")).get("items");
  Map p=itens.get(0);
  resposta=http.postForEntity("/api/registros/participantes/"+p.get("id")+"/arquivar",Map.of("versao",p.get("versao")),Map.class);
 }
 @Quando("a pessoa consulta o menu da oficina") public void menuDaOficina(){
  // Antes da primeira inscrição a sessão da pessoa ainda não existe: usa a conta do Lucas, que também não está inscrito.
  String perfil=registro==null?"lucas":pessoa();
  resposta=http.exchange("/api/public/minhas/oficinas/"+dados.get("oficina"),HttpMethod.GET,new HttpEntity<>(PerfisDeTeste.como(perfil)),Map.class);
 }
 @Entao("o menu deve trazer a oficina e a inscrição") public void menuCompleto(){
  Map menu=resposta.getBody();
  assertEquals(registro.get("id"),((Map)menu.get("inscricao")).get("id"));
  Map oficina=(Map)((Map)menu.get("oficina")).get("dados");
  assertNotNull(oficina.get("titulo"));assertNotNull(oficina.get("local"));
  assertTrue(menu.get("preparacao") instanceof List && menu.get("recursos") instanceof List);
 }
 @Entao("o portal não deve mostrar o link da reunião") public void semLinkNoPortal(){
  List<Map> oficinas=http.getForObject("/api/public/oficinas",List.class);
  Map publica=oficinas.stream().filter(o->o.get("id").equals(registro.get("id"))).findFirst().orElseThrow();
  assertFalse(((Map)publica.get("dados")).containsKey("link"),"o link só aparece para quem está inscrito");
  assertEquals("Online",((Map)publica.get("dados")).get("local"));
 }
 @Entao("os contatos da ficha devem ser os da conta de Lucas") public void contatosDeLucas(){
  Map d=dadosDe(registro);
  assertEquals(List.of("Lucas Costa","lucas@example.com","(81) 98888-0001","Estudante de Sistemas"),List.of(d.get("nome"),d.get("email"),d.get("telefone"),d.get("profissao")));
 }
 @Quando("envio a ficha pelo portal sem entrar") public void enviarSemEntrar(){
  resposta=http.exchange("/api/public/"+modulo.id(),HttpMethod.POST,PerfisDeTeste.como("anonimo",Map.of("dados",dados)),Map.class);guardar();
 }
 private ResponseEntity<Map> responder(String perfil,String situacao,String texto){
  var d=new LinkedHashMap<String,Object>(dadosDe(registro));d.put("situacao",situacao);d.put("resposta",texto);
  return http.exchange(url()+"/"+registro.get("id")+"/responder",HttpMethod.POST,PerfisDeTeste.como(perfil,Map.of("dados",d,"versao",registro.get("versao"))),Map.class);
 }
 @Quando("respondo com a situação {string} e a resposta {string}") public void responderComo(String situacao,String texto){resposta=responder("marina",situacao,texto);guardar();}
 @Quando("Beatriz tenta responder com a situação {string}") public void beatrizResponde(String situacao){resposta=responder("beatriz",situacao,"Resposta da professora.");}
 @Entao("a resposta da ficha deve ser {string}") public void textoDaResposta(String esperado){assertEquals(esperado,dadosDe(registro).get("resposta"));}
 @Entao("Beatriz consegue consultar a ficha") public void beatrizConsulta(){
  assertEquals(200,http.exchange(url()+"/"+registro.get("id"),HttpMethod.GET,new HttpEntity<>(PerfisDeTeste.como("beatriz")),Map.class).getStatusCode().value());
 }
 @Entao("Lucas deve ver a resposta em Minhas inscrições") public void minhasInscricoes(){
  Map minhas=http.exchange("/api/public/minhas",HttpMethod.GET,new HttpEntity<>(PerfisDeTeste.como("lucas")),Map.class).getBody();
  List<Map> itens=(List<Map>)minhas.get(modulo.id());
  Map meu=itens.stream().filter(r->r.get("id").equals(registro.get("id"))).findFirst().orElseThrow(()->new AssertionError("ficha fora de Minhas inscrições"));
  assertEquals(dadosDe(registro).get("resposta"),dadosDe(meu).get("resposta"));
 }
 // Contas de acesso e login
 private String senhaProvisoria,senhaAnterior;
 private String emailDaConta(){return (String)dados.get("email");}
 @Entao("a resposta deve trazer uma senha provisória") public void senhaProvisoria(){
  String senha=resposta.getHeaders().getFirst("Senha-Provisoria");
  assertNotNull(senha,"sem senha provisória");assertEquals(10,senha.length());
  assertFalse(String.valueOf(resposta.getBody()).contains(senha),"a senha não aparece no corpo");
 }
 @Entao("a resposta deve trazer uma nova senha provisória") public void novaSenhaProvisoria(){senhaProvisoria();assertNotNull(senhaAnterior);assertNotEquals(senhaAnterior,senhaProvisoria);}
 private void guardarSenhaDaCriacao(){}
 @Quando("recarrego a ficha") public void recarregar(){registro=new LinkedHashMap<>(http.getForObject(url()+"/"+registro.get("id"),Map.class));}
 @Quando("entro com o e-mail da conta e a senha provisória") public void entrarProvisoria(){guardarSenhaDaCriacao();resposta=perfis.entrar("conta",emailDaConta(),senhaProvisoria);}
 @Quando("entro com o e-mail da conta e a senha anterior") public void entrarAnterior(){resposta=perfis.entrar("conta",emailDaConta(),senhaAnterior);}
 @Quando("entro com o e-mail da conta e a senha {string}") public void entrarCom(String senha){guardarSenhaDaCriacao();resposta=perfis.entrar("conta",emailDaConta(),senha);}
 @Entao("a sessão deve ser do perfil {string}") public void perfilDaSessao(String perfil){assertEquals(perfil,resposta.getBody().get("perfil"));assertEquals(true,resposta.getBody().get("autenticado"));}
 @Entao("a sessão deve exigir a troca de senha") public void exigeTroca(){assertEquals(true,resposta.getBody().get("trocarSenha"));}
 private String caminho(String alvo){return alvo.startsWith("/")?alvo:"/api/registros/"+alvo;}
 @Quando("como a conta, consulto {string}") public void contaConsulta(String alvo){consultarComo("conta",alvo);}
 @Quando("como a conta, troco a senha para {string}") public void trocarSenha(String nova){
  resposta=http.exchange("/api/acesso/senha",HttpMethod.POST,PerfisDeTeste.como("conta",Map.of("atual",senhaProvisoria,"nova",nova)),Map.class);
 }
 @Quando("Marina tenta desativar a própria conta") public void marinaSeDesativa(){
  String id=(String)http.exchange("/api/acesso/sessao",HttpMethod.GET,new HttpEntity<>(PerfisDeTeste.como("marina")),Map.class).getBody().get("id");
  Map conta=http.getForObject("/api/registros/usuarios/"+id,Map.class);
  resposta=http.postForEntity("/api/registros/usuarios/"+id+"/arquivar",Map.of("versao",conta.get("versao")),Map.class);
 }
 private Map<String,Object> contaComunidade(String nome,String email,String senha){
  var c=new LinkedHashMap<String,Object>();c.put("nome",nome);c.put("email",email);c.put("telefone","(81) 97777-0000");c.put("profissao","Estudante");c.put("senha",senha);return c;
 }
 @Quando("crio a conta da comunidade de {string} com a senha {string}") public void criarContaComunidade(String nome,String senha){
  String email=java.text.Normalizer.normalize(nome,java.text.Normalizer.Form.NFD).replaceAll("\\p{M}","").toLowerCase().replace(' ','.')+"."+UUID.randomUUID().toString().substring(0,8)+"@example.com";
  resposta=perfis.cadastrar("nova conta",contaComunidade(nome,email,senha));
 }
 @Quando("crio a conta da comunidade com o e-mail {string}") public void criarContaComEmail(String email){resposta=perfis.cadastrar("repetida",contaComunidade("Pessoa Repetida",email,"campus2026"));}
 private void consultarComo(String perfil,String alvo){resposta=http.exchange(caminho(alvo),HttpMethod.GET,new HttpEntity<>(PerfisDeTeste.como(perfil)),Map.class);}
 @Quando("sem entrar, consulto {string}") public void semEntrarConsulto(String alvo){
  var r=http.exchange(caminho(alvo),HttpMethod.GET,new HttpEntity<>(PerfisDeTeste.como("anonimo")),Object.class);
  resposta=new ResponseEntity<>(r.getBody() instanceof Map m?m:Map.of(),r.getStatusCode());
 }
 @Quando("como {string}, consulto {string}") public void comoConsulto(String perfil,String alvo){consultarComo(perfil,alvo);}
 private void cadastrarComo(String perfil,String alvo,boolean semCsrf){
  var h=PerfisDeTeste.como(perfil);if(semCsrf)h.set(PerfisDeTeste.SEM_CSRF,"1");
  resposta=http.exchange(caminho(alvo),HttpMethod.POST,new HttpEntity<>(Map.of("dados",resolver(catalogo.obter(alvo).seeds().get(0))),h),Map.class);
 }
 @Quando("como {string}, cadastro uma ficha de {string}") public void comoCadastro(String perfil,String alvo){cadastrarComo(perfil,alvo,false);}
 @Quando("como {string}, cadastro uma ficha de {string} sem o token CSRF") public void comoCadastroSemCsrf(String perfil,String alvo){cadastrarComo(perfil,alvo,true);}
 @Quando("como {string}, envio uma sugestão pelo portal") public void comoSugiro(String perfil){
  resposta=http.exchange("/api/public/sugestoes",HttpMethod.POST,PerfisDeTeste.como(perfil,Map.of("dados",resolver(catalogo.obter("sugestoes").seeds().get(0)))),Map.class);
 }
 @Quando("como {string}, saio") public void comoSaio(String perfil){resposta=http.exchange("/api/acesso/sair",HttpMethod.POST,new HttpEntity<>(PerfisDeTeste.como(perfil)),Map.class);}
}
