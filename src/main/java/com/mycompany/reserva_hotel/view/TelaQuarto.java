package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Quarto;
import com.mycompany.reserva_hotel.model.TipoQuarto;
import com.mycompany.reserva_hotel.service.QuartoService;
import com.mycompany.reserva_hotel.service.TipoQuartoService;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaQuarto extends JFrame {

    private final QuartoService service = new QuartoService();
    private final TipoQuartoService tipoQuartoService = new TipoQuartoService();

    private JTextField txtNumero;
    private JTextField txtAndar;
    private JComboBox<TipoQuarto> comboTipo;
    private JComboBox<String> comboStatus;

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private Integer idSelecionado = null;

    public TelaQuarto() {
        setTitle("Quartos");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        carregarComboTipo();
        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridLayout(4, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painel.add(new JLabel("Número do quarto:"));
        txtNumero = new JTextField();
        painel.add(txtNumero);

        painel.add(new JLabel("Andar:"));
        txtAndar = new JTextField();
        painel.add(txtAndar);

        painel.add(new JLabel("Tipo de quarto:"));
        comboTipo = new JComboBox<>();
        painel.add(comboTipo);

        painel.add(new JLabel("Status:"));
        comboStatus = new JComboBox<>(new String[]{"disponivel", "ocupado", "manutencao"});
        painel.add(comboStatus);

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        modeloTabela = new DefaultTableModel(
                new Object[]{"ID", "Número", "Andar", "Tipo", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabela = new JTable(modeloTabela);

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() != -1) {
                preencherFormularioComLinhaSelecionada();
            }
        });

        return new JScrollPane(tabela);
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(e -> salvar());

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(e -> excluir());

        JButton btnLimpar = new JButton("Limpar / Novo");
        btnLimpar.addActionListener(e -> limparFormulario());

        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.addActionListener(e -> dispose());

        painel.add(btnSalvar);
        painel.add(btnExcluir);
        painel.add(btnLimpar);
        painel.add(btnVoltar);

        return painel;
    }

    // ---------- Ações ----------

    private void salvar() {
        try {
            TipoQuarto tipo = (TipoQuarto) comboTipo.getSelectedItem();
            if (tipo == null) {
                JOptionPane.showMessageDialog(this,
                        "Cadastre pelo menos um tipo de quarto antes (aba Tipos de Quarto).",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Quarto q = new Quarto();
            q.setNumero(Integer.parseInt(txtNumero.getText().trim()));
            q.setAndar(Integer.parseInt(txtAndar.getText().trim()));
            q.setTipoQuarto(tipo);
            q.setStatus((String) comboStatus.getSelectedItem());

            if (idSelecionado == null) {
                service.cadastrar(q);
                JOptionPane.showMessageDialog(this, "Quarto cadastrado com sucesso!");
            } else {
                q.setIdQuarto(idSelecionado);
                service.editar(q);
                JOptionPane.showMessageDialog(this, "Quarto atualizado com sucesso!");
            }

            limparFormulario();
            carregarTabela();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Número e andar precisam ser números válidos.",
                    "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            // Cai aqui, por exemplo, se o número do quarto já existir (UNIQUE)
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar. Verifique se esse número de quarto já não existe.\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um quarto na tabela primeiro.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este quarto?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                service.apagar(idSelecionado);
                JOptionPane.showMessageDialog(this, "Excluído com sucesso!");
                limparFormulario();
                carregarTabela();
            } catch (Exception e) {
                // Vai falhar se o quarto já tiver reservas (foreign key)
                JOptionPane.showMessageDialog(this,
                        "Não foi possível excluir. Esse quarto pode ter reservas associadas.\n" + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparFormulario() {
        idSelecionado = null;
        txtNumero.setText("");
        txtAndar.setText("");
        if (comboTipo.getItemCount() > 0) comboTipo.setSelectedIndex(0);
        comboStatus.setSelectedItem("disponivel");
        tabela.clearSelection();
    }

    private void carregarComboTipo() {
        comboTipo.removeAllItems();
        List<TipoQuarto> tipos = tipoQuartoService.listarTodos();
        for (TipoQuarto t : tipos) {
            comboTipo.addItem(t);
        }
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        List<Quarto> lista = service.listarTodos();
        for (Quarto q : lista) {
            modeloTabela.addRow(new Object[]{
                    q.getIdQuarto(),
                    q.getNumero(),
                    q.getAndar(),
                    (q.getTipoQuarto() != null) ? q.getTipoQuarto().getNome() : "?",
                    q.getStatus()
            });
        }
    }

    private void preencherFormularioComLinhaSelecionada() {
        int linha = tabela.getSelectedRow();
        idSelecionado = (Integer) modeloTabela.getValueAt(linha, 0);
        txtNumero.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtAndar.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));

        String nomeTipo = String.valueOf(modeloTabela.getValueAt(linha, 3));
        for (int i = 0; i < comboTipo.getItemCount(); i++) {
            if (comboTipo.getItemAt(i).getNome().equals(nomeTipo)) {
                comboTipo.setSelectedIndex(i);
                break;
            }
        }

        comboStatus.setSelectedItem(String.valueOf(modeloTabela.getValueAt(linha, 4)));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaQuarto().setVisible(true));
    }
}
