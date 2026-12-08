package br.edu.oficinacampus.infraestrutura.persistencia.cadastros;

import br.edu.oficinacampus.aplicacao.compartilhada.RepositorioEmCache;
import br.edu.oficinacampus.dominio.cadastros.*;

/**
 * Padrão Proxy aplicado às oficinas: as oficinas são consultadas a todo momento (portal, calendário,
 * conferência de agenda e de vagas), então o proxy evita ler o banco a cada consulta.
 * É o {@link OficinaRepositorio} que os serviços recebem; o {@link OficinaRepositorioJpa} fica atrás dele.
 */
public class OficinaRepositorioEmCache extends RepositorioEmCache<Oficina> implements OficinaRepositorio {
    public OficinaRepositorioEmCache(OficinaRepositorioJpa real) { super(real); }
}
