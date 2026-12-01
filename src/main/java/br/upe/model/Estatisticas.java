package br.upe.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 *Calcula os indicadores de desempenho a partir de uma lista de tarefas.
 * Contém só regra de negócio, sem dependencia de tela. Cada indicador tem seu metodo.
 */
public class Estatisticas {

    private final List<Tarefa> tarefas;
    private final LocalDate hoje;

    public Estatisticas(List<Tarefa> tarefas) {
        this(tarefas, LocalDate.now());
    }

    // Recebe "hoje" como parâmetro para permitir testes com datas fixas
    public Estatisticas(List<Tarefa> tarefas, LocalDate hoje) {
        this.tarefas = new ArrayList<>(tarefas); // cópia da lista (as tarefas continuam compartilhadas)
        this.hoje = hoje;
    }

    /** Total de tarefas cadastradas (concluídas + pendentes). */
    public int getTotal() {
        return tarefas.size();
    }

    /** Tarefas marcadas como finalizadas. */
    public int getConcluidas() {
        int cont = 0;
        for (Tarefa t : tarefas) {
            if (estaConcluida(t)) {
                cont++;
            }
        }
        return cont;
    }

    /** Tarefas ainda não finalizadas (total - concluídas, sem duplicar lógica). */
    public int getPendentes() {
        return getTotal() - getConcluidas();
    }

    /** Porcentagem de conclusão, de 0 a 100. */
    public double getPercentualConclusao() {
        // Sem tarefas, dividir por getTotal() seria divisão por zero
        if (getTotal() == 0) {
            return 0.0;
        }
        // 100.0 (double) evita a divisão inteira, que descartaria os decimais
        return (getConcluidas() * 100.0) / getTotal();
    }

    /** Atrasada = não concluida, com prazo definido e prazo anterior a hoje. */
    public int getAtrasadas() {
        int cont = 0;
        for (Tarefa t : tarefas) {
            // O teste de null evita NullPointerException em tarefas sem prazo
            if (!estaConcluida(t) && t.getDataVencimento() != null
                    && t.getDataVencimento().isBefore(hoje)) {
                cont++;
            }
        }
        return cont;
    }

    /** Concluidas em data igual ou anterior ao prazo (concluir no dia do prazo conta como no prazo). */
    public int getConcluidasNoPrazo() {
        int cont = 0;
        for (Tarefa t : tarefas) {
            if (temPrazoEFinalizacao(t) && !t.getDataFinalizacao().isAfter(t.getDataVencimento())) {
                cont++;
            }
        }
        return cont;
    }

    /** Concluidas depois do prazo. */
    public int getConcluidasForaDoPrazo() {
        int cont = 0;
        for (Tarefa t : tarefas) {
            if (temPrazoEFinalizacao(t) && t.getDataFinalizacao().isAfter(t.getDataVencimento())) {
                cont++;
            }
        }
        return cont;
    }

    /** Quantidade de tarefas em cada prioridade (BAIXA, MEDIA, ALTA). */
    public Map<Prioridade, Integer> getDistribuicaoPorPrioridade() {
        Map<Prioridade, Integer> mapa = new EnumMap<>(Prioridade.class);
        // Começa com 0 para que prioridades sem tarefas também apareçam
        for (Prioridade p : Prioridade.values()) {
            mapa.put(p, 0);
        }
        for (Tarefa t : tarefas) {
            if (t.getPrioridade() != null) {
                mapa.merge(t.getPrioridade(), 1, Integer::sum); // soma 1 à prioridade da tarefa
            }
        }
        return mapa;
    }

    // Seguro mesmo que "finalizada" seja null
    private boolean estaConcluida(Tarefa t) {
        return Boolean.TRUE.equals(t.isFinalizada());
    }

    // Tarefas sem prazo ficam fora dos indicadores de prazo: não há como avaliar
    private boolean temPrazoEFinalizacao(Tarefa t) {
        return estaConcluida(t) && t.getDataVencimento() != null && t.getDataFinalizacao() != null;
    }
}