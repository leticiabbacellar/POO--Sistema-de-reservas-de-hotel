package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Hospede;
import com.mycompany.reserva_hotel.model.Quarto;
import com.mycompany.reserva_hotel.model.Reserva;
import com.mycompany.reserva_hotel.service.QuartoService;
import com.mycompany.reserva_hotel.service.ReservaService;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaReservaHospede extends JFrame {

    private final ReservaService reservaService = new ReservaService();
    private final QuartoService quartoService = new QuartoService();
    private final SimpleDateFormat formatoData = new SimpleDateFormat("dd/MM/yyyy");

    private final Hospede hospedeLogado;

    private JComboBox<Quarto> comboQuarto;
    private JTextField txtCheckin;
    private JTextField txtCheckout;

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private List<Reserva> reservasAtuais = new ArrayList<>();

    public TelaReservaHospede(Hospede hospedeLogado) {
        this.hospedeLogado = hospedeLogado;

        setTitle("Minhas Reservas - " + hospedeLogado.getNome());
        setSize(750, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        carregarComboQuarto();
        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridLayout(3, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painel.add(new JLabel("Quarto:"));
        comboQuarto = new JComboBox<>();
        painel.add(comboQuarto);

        painel.add(new JLabel("Check-in (dd/mm/aaaa):"));
        txtCheckin = new JTextField();
        painel.add(txtCheckin);

        painel.add(new JLabel("Check-out (dd/mm/aaaa):"));
        txtCheckout = new JTextField();
        painel.add(txtCheckout);

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        modeloTabela = new DefaultTableModel(
                new Object[]{"ID", "Quarto", "Check-in", "Check-out", "Valor Total", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);
        return new JScrollPane(tabela);
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnCriar = new JButton("Fazer Reserva");
        btnCriar.addActionListener(e -> criarReserva());

        JButton btnCancelar = new JButton("Cancelar Reserva Selecionada");
        btnCancelar.addActionListener(e -> cancelarReserva());

        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.addActionListener(e -> dispose());

        painel.add(btnCriar);
        painel.add(btnCancelar);
        painel.add(btnVoltar);

        return painel;
    }

    private void criarReserva() {
        try {
            Quarto quarto = (Quarto) comboQuarto.getSelectedItem();
            if (quarto == null) {
                JOptionPane.showMessageDialog(this, "Nenhum quarto disponível no momento.");
                return;
            }

            formatoData.setLenient(false);
            java.util.Date checkin = formatoData.parse(txtCheckin.getText().trim());
            java.util.Date checkout = formatoData.parse(txtCheckout.getText().trim());

            Reserva reserva = new Reserva();
            reserva.setHospede(hospedeLogado); // sempre o próprio hóspede logado
            reserva.setQuarto(quarto);
            reserva.setDataCheckin(checkin);
            reserva.setDataCheckout(checkout);

            reservaService.criarReserva(reserva);

            JOptionPane.showMessageDialog(this,
                    "Reserva confirmada! Valor total: R$" + reserva.getValorTotal());

            txtCheckin.setText("");
            txtCheckout.setText("");
            carregarTabela();

        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Datas inválidas. Use dd/mm/aaaa.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarReserva() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma reserva na tabela.");
            return;
        }

        Reserva reserva = reservasAtuais.get(linha);

        if ("cancelada".equalsIgnoreCase(reserva.getStatus())) {
            JOptionPane.showMessageDialog(this, "Essa reserva já está cancelada.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Cancelar a reserva #" + reserva.getIdReserva() + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                reservaService.cancelarReserva(reserva);
                JOptionPane.showMessageDialog(this, "Reserva cancelada.");
                carregarTabela();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erro: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void carregarComboQuarto() {
        comboQuarto.removeAllItems();
        for (Quarto q : quartoService.listarTodos()) {
            comboQuarto.addItem(q);
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        // Só as reservas do hóspede logado - nunca mostra dados de outros hóspedes
        reservasAtuais = reservaService.listarPorHospede(hospedeLogado.getIdHospede());

        for (Reserva r : reservasAtuais) {
            modeloTabela.addRow(new Object[]{
                    r.getIdReserva(),
                    
                    (r.getQuarto() != null) ? r.getQuarto().getNumero() : "?",
                    (r.getDataCheckin() != null) ? formatoData.format(r.getDataCheckin()) : "",
                    (r.getDataCheckout() != null) ? formatoData.format(r.getDataCheckout()) : "",
                    "R$" + r.getValorTotal(),
                    r.getStatus()
            });
        }
    }
}
