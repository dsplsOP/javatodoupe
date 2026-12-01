package br.upe.controller;

import br.upe.model.Estatisticas;
import br.upe.model.Tarefa;
import br.upe.model.TarefaTableModel;
import br.upe.persistence.TarefaRepositorio;

import javax.swing.event.TableModelEvent;

public class TarefaControlador {

    // Atributos
    private TarefaTableModel tarefaTableModel;
    private final TarefaRepositorio repositorio;

    // Construtor
    public TarefaControlador() {
        tarefaTableModel = new TarefaTableModel();
        repositorio = new TarefaRepositorio();

        // 1) Carrega as tarefas salvas na última execução.
        // Carrega ANTES de ligar o salvamento, para o carregamento não disparar uma gravação.
        tarefaTableModel.setTarefas(repositorio.carregar());

        // 2) A partir daqui, qualquer mudança nos dados é salva automaticamente
        ativarSalvamentoAutomatico();
    }

    private void ativarSalvamentoAutomatico() {
        // Todo fireTableDataChanged vira um salvamento:
        // por isso nada se perde, mesmo sem "salvar ao fechar".
        tarefaTableModel.addTableModelListener((TableModelEvent e) -> {
            TarefaTableModel modelo = (TarefaTableModel) e.getSource();
            repositorio.salvar(modelo.getTodasTarefas());
        });
    }

    // Métodos de negócio
    public void adicionarTarefa(Tarefa tarefa) {
        this.tarefaTableModel.adicionarTarefa(tarefa);
    }

    public void excluirTarefas(int[] linhasModelo) {
        tarefaTableModel.removerTarefas(linhasModelo);
    }

    public void exibirFinalizadas(boolean exibir) {
        tarefaTableModel.setExibirFinalizadas(exibir);
    }

    public void filtrarPorCategoria(String categoria) {
        tarefaTableModel.setFiltroCategoria(categoria);
    }

    /**
     * Cria as estatísticas sobre TODAS as tarefas, ignorando os filtros da tela.
     * Um objeto novo a cada chamada: os números refletem sempre o estado atual.
     */
    public Estatisticas getEstatisticas() {
        return new Estatisticas(tarefaTableModel.getTodasTarefas());
    }

    // Getters e Setters
    public TarefaTableModel getTarefaTableModel() {
        return tarefaTableModel;
    }

    public void setTarefaTableModel(TarefaTableModel tarefaTableModel) {
        this.tarefaTableModel = tarefaTableModel;
        ativarSalvamentoAutomatico();
    }
}