package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Hospede;
import com.mycompany.reserva_hotel.service.HospedeService;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaHospede extends JFrame {

    private final HospedeService service = new HospedeService();
    private final SimpleDateFormat formatoData = new SimpleDateFormat("dd/MM/yyyy");

    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JTextField txtEndereco;
    private JTextField txtDataNascimento; // formato dd/MM/yyyy

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private Integer idSelecionado = null;

    public TelaHospede() {
        setTitle("Hóspedes");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridLayout(6, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painel.add(new JLabel("Nome:"));
        txtNome = new JTextField();
        painel.add(txtNome);

        painel.add(new JLabel("CPF (só números ou com pontuação):"));
        txtCpf = new JTextField();
        painel.add(txtCpf);

        painel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        painel.add(txtEmail);

        painel.add(new JLabel("Telefone:"));
        txtTelefone = new JTextField();
        painel.add(txtTelefone);

        painel.add(new JLabel("Endereço:"));
        txtEndereco = new JTextField();
        painel.add(txtEndereco);

        painel.add(new JLabel("Data de nascimento (dd/mm/aaaa):"));
        txtDataNascimento = new JTextField();
        painel.add(txtDataNascimento);

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        modeloTabela = new DefaultTableModel(
                new Object[]{"ID", "Nome", "CPF", "Email", "Telefone", "Nascimento"}, 0) {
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
            Hospede h = new Hospede();
            h.setNome(txtNome.getText().trim());
            h.setCpf(txtCpf.getText().trim());
            h.setEmail(txtEmail.getText().trim());
            h.setTelefone(txtTelefone.getText().trim());
            h.setEndereco(txtEndereco.getText().trim());

            String dataTexto = txtDataNascimento.getText().trim();
            if (!dataTexto.isEmpty()) {
                formatoData.setLenient(false); // rejeita datas impossíveis tipo 31/02
                h.setDataNascimento(formatoData.parse(dataTexto));
            }

            if (idSelecionado == null) {
                service.cadastrar(h);
                JOptionPane.showMessageDialog(this, "Hóspede cadastrado com sucesso!");
            } else {
                h.setIdHospede(idSelecionado);
                service.editar(h);
                JOptionPane.showMessageDialog(this, "Hóspede atualizado com sucesso!");
            }

            limparFormulario();
            carregarTabela();

        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Data de nascimento inválida. Use o formato dd/mm/aaaa.",
                    "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            // Cai aqui, por exemplo, se o CPF já existir (UNIQUE) ou o email já existir (UNIQUE)
            JOptionPane.showMessageDialog(this,
                    "Não foi possível salvar. Verifique se o CPF ou email já não estão cadastrados.\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um hóspede na tabela primeiro.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este hóspede?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                service.apagar(idSelecionado);
                JOptionPane.showMessageDialog(this, "Excluído com sucesso!");
                limparFormulario();
                carregarTabela();
            } catch (Exception e) {
                // Vai falhar se o hóspede já tiver reservas (foreign key)
                JOptionPane.showMessageDialog(this,
                        "Não foi possível excluir. Esse hóspede pode ter reservas registradas.\n" + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparFormulario() {
        idSelecionado = null;
        txtNome.setText("");
        txtCpf.setText("");
        txtEmail.setText("");
        txtTelefone.setText("");
        txtEndereco.setText("");
        txtDataNascimento.setText("");
        tabela.clearSelection();
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        List<Hospede> lista = service.listarTodos();
        for (Hospede h : lista) {
            String dataFormatada = (h.getDataNascimento() != null)
                    ? formatoData.format(h.getDataNascimento())
                    : "";
            modeloTabela.addRow(new Object[]{
                    h.getIdHospede(),
                    h.getNome(),
                    h.getCpf(),
                    h.getEmail(),
                    h.getTelefone(),
                    dataFormatada
            });
        }
    }

    private void preencherFormularioComLinhaSelecionada() {
        int linha = tabela.getSelectedRow();
        idSelecionado = (Integer) modeloTabela.getValueAt(linha, 0);
        txtNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtCpf.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        txtEmail.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
        txtTelefone.setText(String.valueOf(modeloTabela.getValueAt(linha, 4)));
        txtDataNascimento.setText(String.valueOf(modeloTabela.getValueAt(linha, 5)));
        // Endereço não está na tabela pra não poluir a visão -- deixamos em branco ao selecionar.
        // Se quiser trazer também, adicione uma coluna "Endereço" na tabela.
        txtEndereco.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaHospede().setVisible(true));
    }
}
