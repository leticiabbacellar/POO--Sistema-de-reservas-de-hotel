package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Funcionario;
import com.mycompany.reserva_hotel.service.FuncionarioService;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaFuncionario extends JFrame {

    private final FuncionarioService service = new FuncionarioService();

    private JTextField txtNome;
    private JTextField txtCargo;
    private JTextField txtEmail;

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private Integer idSelecionado = null;

    public TelaFuncionario() {
        setTitle("Funcionários");
        setSize(600, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridLayout(3, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painel.add(new JLabel("Nome:"));
        txtNome = new JTextField();
        painel.add(txtNome);

        painel.add(new JLabel("Cargo:"));
        txtCargo = new JTextField();
        painel.add(txtCargo);

        painel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        painel.add(txtEmail);

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        modeloTabela = new DefaultTableModel(
                new Object[]{"ID", "Nome", "Cargo", "Email"}, 0) {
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
            Funcionario f = new Funcionario();
            f.setNome(txtNome.getText().trim());
            f.setCargo(txtCargo.getText().trim());
            f.setEmail(txtEmail.getText().trim());

            if (idSelecionado == null) {
                service.cadastrar(f);
                JOptionPane.showMessageDialog(this, "Funcionário cadastrado com sucesso!");
            } else {
                f.setIdFuncionario(idSelecionado);
                service.editar(f);
                JOptionPane.showMessageDialog(this, "Funcionário atualizado com sucesso!");
            }

            limparFormulario();
            carregarTabela();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            // Cai aqui, por exemplo, se o email já existir (UNIQUE)
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar. Verifique se o email já não está cadastrado.\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um funcionário na tabela primeiro.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este funcionário?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                service.apagar(idSelecionado);
                JOptionPane.showMessageDialog(this, "Excluído com sucesso!");
                limparFormulario();
                carregarTabela();
            } catch (Exception e) {
                // Vai falhar se o funcionário já estiver associado a alguma reserva (foreign key)
                JOptionPane.showMessageDialog(this,
                        "Não foi possível excluir. Esse funcionário pode ter reservas associadas.\n" + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparFormulario() {
        idSelecionado = null;
        txtNome.setText("");
        txtCargo.setText("");
        txtEmail.setText("");
        tabela.clearSelection();
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        List<Funcionario> lista = service.listarTodos();
        for (Funcionario f : lista) {
            modeloTabela.addRow(new Object[]{
                    f.getIdFuncionario(),
                    f.getNome(),
                    f.getCargo(),
                    f.getEmail()
            });
        }
    }

    private void preencherFormularioComLinhaSelecionada() {
        int linha = tabela.getSelectedRow();
        idSelecionado = (Integer) modeloTabela.getValueAt(linha, 0);
        txtNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtCargo.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        txtEmail.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaFuncionario().setVisible(true));
    }
}
