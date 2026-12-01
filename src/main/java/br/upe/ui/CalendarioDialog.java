package br.upe.ui;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Calendário para escolher o prazo de uma tarefa (Swing + java.time, sem bibliotecas).
 * É modal: bloqueia a janela principal até o usuário escolher ou fechar.
 */
public class CalendarioDialog extends JDialog {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final String[] DIAS = {"D", "S", "T", "Q", "Q", "S", "S"};

    private YearMonth mes;                 // mês exibido
    private LocalDate selecionada;         // data escolhida (null = sem prazo)
    private boolean confirmado = false;    // false se fechar a janela sem escolher

    private final JLabel lblMes = new JLabel("", SwingConstants.CENTER);
    private final JPanel pnlDias = new JPanel(new GridLayout(0, 7, 2, 2));

    public CalendarioDialog(Window pai, LocalDate dataAtual) {
        super(pai, "Prazo da tarefa", ModalityType.APPLICATION_MODAL);
        this.selecionada = dataAtual;
        // Abre no mês do prazo atual, ou no mês de hoje se não houver prazo
        this.mes = YearMonth.from(dataAtual != null ? dataAtual : LocalDate.now());

        JButton btnAnterior = new JButton("<");
        JButton btnProximo = new JButton(">");
        btnAnterior.addActionListener(e -> { mes = mes.minusMonths(1); montarMes(); });
        btnProximo.addActionListener(e -> { mes = mes.plusMonths(1); montarMes(); });

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(btnAnterior, BorderLayout.WEST);
        topo.add(lblMes, BorderLayout.CENTER);
        topo.add(btnProximo, BorderLayout.EAST);

        JButton btnHoje = new JButton("Hoje");
        btnHoje.addActionListener(e -> escolher(LocalDate.now()));
        JButton btnRemover = new JButton("Remover prazo");
        btnRemover.addActionListener(e -> escolher(null));

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.CENTER));
        rodape.add(btnHoje);
        rodape.add(btnRemover);

        JPanel conteudo = new JPanel(new BorderLayout(5, 5));
        conteudo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(pnlDias, BorderLayout.CENTER);
        conteudo.add(rodape, BorderLayout.SOUTH);

        setContentPane(conteudo);
        montarMes();
        setSize(340, 320);
        setLocationRelativeTo(pai);
    }

    // Redesenha o mês: título, dias da semana, espaços vazios e um botão por dia
    private void montarMes() {
        pnlDias.removeAll();
        String nome = mes.getMonth().getDisplayName(TextStyle.FULL, PT_BR);
        lblMes.setText(Character.toUpperCase(nome.charAt(0)) + nome.substring(1) + " de " + mes.getYear());

        for (String d : DIAS) {
            pnlDias.add(new JLabel(d, SwingConstants.CENTER));
        }

        // Dias vazios antes do dia 1, para ele cair na coluna certa (domingo = 0)
        int deslocamento = mes.atDay(1).getDayOfWeek().getValue() % 7;
        for (int i = 0; i < deslocamento; i++) {
            pnlDias.add(new JLabel(""));
        }

        LocalDate hoje = LocalDate.now();
        // lengthOfMonth() já considera meses de 28, 29, 30 ou 31 dias
        for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
            LocalDate data = mes.atDay(dia);
            JButton btn = new JButton(String.valueOf(dia));
            btn.setMargin(new Insets(2, 2, 2, 2));
            if (data.equals(selecionada)) {
                btn.setBackground(new Color(100, 149, 237)); // azul: data escolhida
                btn.setOpaque(true);
            } else if (data.equals(hoje)) {
                btn.setBackground(new Color(255, 235, 150)); // amarelo: hoje
                btn.setOpaque(true);
            }
            btn.addActionListener(e -> escolher(data));
            pnlDias.add(btn);
        }
        pnlDias.revalidate();
        pnlDias.repaint();
    }

    // Guarda a escolha e fecha (null = sem prazo)
    private void escolher(LocalDate data) {
        this.selecionada = data;
        this.confirmado = true;
        dispose();
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    public LocalDate getDataSelecionada() {
        return selecionada;
    }
}