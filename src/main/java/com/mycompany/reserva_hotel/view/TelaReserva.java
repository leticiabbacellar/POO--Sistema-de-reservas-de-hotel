package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Hospede;
import com.mycompany.reserva_hotel.model.Quarto;
import com.mycompany.reserva_hotel.model.Reserva;
import com.mycompany.reserva_hotel.service.HospedeService;
import com.mycompany.reserva_hotel.service.QuartoService;
import com.mycompany.reserva_hotel.service.ReservaService;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaReserva extends JFrame {

    private final ReservaService reservaService = new ReservaService();
    private final HospedeService hospedeService = new HospedeService();
    private final QuartoService quartoService = new QuartoService();

    private final SimpleDateFormat formatoData = new SimpleDateFormat("dd/MM/yyyy");

    private JComboBox<Hospede> comboHospede;
    private JComboBox<Quarto> comboQuarto;
    private JTextField txtCheckin;
    private JTextField txtCheckout;

    private JTable tabela;
    private DefaultTableModel modeloTabela;

    // Guarda a lista de reservas na MESMA ORDEM que foi colocada na tabela,
    // pra saber exatamente qual objeto Reserva corresponde à linha selecionada.
    private List<Reserva> reservasAtuais = new ArrayList<>();

    public TelaReserva() {
        setTitle("Reservas");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        carregarCombos();
        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridLayout(4, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painel.add(new JLabel("Hóspede:"));
        comboHospede = new JComboBox<>();
        painel.add(comboHospede);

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
                new Object[]{"ID", "Hóspede", "Quarto", "Check-in", "Check-out", "Valor Total", "Status"}, 0) {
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

        JButton btnCriar = new JButton("Criar Reserva");
        btnCriar.addActionListener(e -> criarReserva());

        JButton btnCancelar = new JButton("Cancelar Reserva Selecionada");
        btnCancelar.addActionListener(e -> cancelarReserva());

        JButton btnAtualizar = new JButton("Atualizar Lista");
        btnAtualizar.addActionListener(e -> {
            carregarCombos(); // caso um quarto/hóspede novo tenha sido cadastrado em outra tela
            carregarTabela();
        });

        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.addActionListener(e -> dispose());

        painel.add(btnCriar);
        painel.add(btnCancelar);
        painel.add(btnAtualizar);
        painel.add(btnVoltar);

        return painel;
    }

    // ---------- Ações ----------

    private void criarReserva() {
        try {
            Hospede hospede = (Hospede) comboHospede.getSelectedItem();
            Quarto quarto = (Quarto) comboQuarto.getSelectedItem();

            if (hospede == null || quarto == null) {
                JOptionPane.showMessageDialog(this,
                        "Cadastre pelo menos um hóspede e um quarto antes de criar uma reserva.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            formatoData.setLenient(false);
            java.util.Date checkin = formatoData.parse(txtCheckin.getText().trim());
            java.util.Date checkout = formatoData.parse(txtCheckout.getText().trim());

            Reserva reserva = new Reserva();
            reserva.setHospede(hospede);
            reserva.setQuarto(quarto);
            reserva.setDataCheckin(checkin);
            reserva.setDataCheckout(checkout);
            // funcionário fica nulo por enquanto - futuramente pode vir do usuário logado no sistema

            reservaService.criarReserva(reserva);

            JOptionPane.showMessageDialog(this,
                    "Reserva criada com sucesso! Valor total: R$" + reserva.getValorTotal());

            limparFormulario();
            carregarTabela();

        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Datas inválidas. Use o formato dd/mm/aaaa.",
                    "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Erros de regra de negócio do ReservaService (datas erradas, quarto ocupado etc.)
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarReserva() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma reserva na tabela primeiro.");
            return;
        }

        Reserva reserva = reservasAtuais.get(linha);

        if ("cancelada".equalsIgnoreCase(reserva.getStatus())) {
            JOptionPane.showMessageDialog(this, "Essa reserva já está cancelada.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Cancelar a reserva #" + reserva.getIdReserva() + "?",
                "Confirmar cancelamento", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                reservaService.cancelarReserva(reserva);
                JOptionPane.showMessageDialog(this, "Reserva cancelada. Quarto liberado.");
                carregarTabela();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Erro ao cancelar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparFormulario() {
        txtCheckin.setText("");
        txtCheckout.setText("");
        if (comboHospede.getItemCount() > 0) comboHospede.setSelectedIndex(0);
        if (comboQuarto.getItemCount() > 0) comboQuarto.setSelectedIndex(0);
    }

    private void carregarCombos() {
        comboHospede.removeAllItems();
        for (Hospede h : hospedeService.listarTodos()) {
            comboHospede.addItem(h);
        }

        comboQuarto.removeAllItems();
        for (Quarto q : quartoService.listarTodos()) {
            comboQuarto.addItem(q);
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        reservasAtuais = reservaService.listarTodas();

        for (Reserva r : reservasAtuais) {
            modeloTabela.addRow(new Object[]{
                    r.getIdReserva(),
                    (r.getHospede() != null) ? r.getHospede().getNome() : "?",
                    (r.getQuarto() != null) ? r.getQuarto().getNumero() : "?",
                    (r.getDataCheckin() != null) ? formatoData.format(r.getDataCheckin()) : "",
                    (r.getDataCheckout() != null) ? formatoData.format(r.getDataCheckout()) : "",
                    "R$" + r.getValorTotal(),
                    r.getStatus()
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaReserva().setVisible(true));
    }
}
