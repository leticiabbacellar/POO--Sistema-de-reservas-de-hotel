package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.TipoQuarto;
import com.mycompany.reserva_hotel.service.TipoQuartoService;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class TelaTipoQuarto extends JFrame {

    private final TipoQuartoService service = new TipoQuartoService();

    private JTextField txtNome;
    private JTextField txtDescricao;
    private JTextField txtCapacidade;
    private JTextField txtPrecoDiaria;
    private JTable tabela;
    private DefaultTableModel modeloTabela;

    // Guarda o id do registro selecionado na tabela (null = nenhum selecionado = modo "novo cadastro")
    private Integer idSelecionado = null;

    public TelaTipoQuarto() {
        setTitle("Tipos de Quarto");
        setSize(600, 450);
        setLocationRelativeTo(null); // abre centralizado na tela
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarPainelFormulario(), BorderLayout.NORTH);
        add(criarPainelTabela(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        carregarTabela();
    }

    private JPanel criarPainelFormulario() {
        JPanel painel = new JPanel(new GridLayout(4, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painel.add(new JLabel("Nome:"));
        txtNome = new JTextField();
        painel.add(txtNome);

        painel.add(new JLabel("Descrição:"));
        txtDescricao = new JTextField();
        painel.add(txtDescricao);

        painel.add(new JLabel("Capacidade (pessoas):"));
        txtCapacidade = new JTextField();
        painel.add(txtCapacidade);

        painel.add(new JLabel("Preço da diária (R$):"));
        txtPrecoDiaria = new JTextField();
        painel.add(txtPrecoDiaria);

        return painel;
    }

    private JScrollPane criarPainelTabela() {
        modeloTabela = new DefaultTableModel(
                new Object[]{"ID", "Nome", "Descrição", "Capacidade", "Preço Diária"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // ninguém edita direto na tabela, só pelo formulário
            }
        };
        tabela = new JTable(modeloTabela);

        // Ao clicar numa linha, preenche o formulário com os dados dela (pra editar)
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
            TipoQuarto tq = new TipoQuarto();
            tq.setNome(txtNome.getText().trim());
            tq.setDescricao(txtDescricao.getText().trim());
            tq.setCapacidade(Integer.parseInt(txtCapacidade.getText().trim()));
            tq.setPrecoDiaria(Double.parseDouble(txtPrecoDiaria.getText().trim().replace(",", ".")));

            if (idSelecionado == null) {
                service.cadastrar(tq);
                JOptionPane.showMessageDialog(this, "Tipo de quarto cadastrado com sucesso!");
            } else {
                tq.setIdTipoQ(idSelecionado);
                service.editar(tq);
                JOptionPane.showMessageDialog(this, "Tipo de quarto atualizado com sucesso!");
            }

            limparFormulario();
            carregarTabela();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Capacidade e preço precisam ser números válidos.",
                    "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluir() {
        if (idSelecionado == null) {
            JOptionPane.showMessageDialog(this, "Selecione um tipo de quarto na tabela primeiro.");
            return;
        }

        int confirmacao = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja excluir este tipo de quarto?",
                "Confirmar exclusão", JOptionPane.YES_NO_OPTION);

        if (confirmacao == JOptionPane.YES_OPTION) {
            try {
                service.apagar(idSelecionado);
                JOptionPane.showMessageDialog(this, "Excluído com sucesso!");
                limparFormulario();
                carregarTabela();
            } catch (Exception e) {
                // Provavelmente vai falhar se algum quarto já usa esse tipo (foreign key)
                JOptionPane.showMessageDialog(this,
                        "Não foi possível excluir. Pode haver quartos cadastrados com esse tipo.\n" + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limparFormulario() {
        idSelecionado = null;
        txtNome.setText("");
        txtDescricao.setText("");
        txtCapacidade.setText("");
        txtPrecoDiaria.setText("");
        tabela.clearSelection();
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0); // limpa a tabela antes de recarregar
        List<TipoQuarto> lista = service.listarTodos();
        for (TipoQuarto tq : lista) {
            modeloTabela.addRow(new Object[]{
                    tq.getIdTipoQ(),
                    tq.getNome(),
                    tq.getDescricao(),
                    tq.getCapacidade(),
                    tq.getPrecoDiaria()
            });
        }
    }

    private void preencherFormularioComLinhaSelecionada() {
        int linha = tabela.getSelectedRow();
        idSelecionado = (Integer) modeloTabela.getValueAt(linha, 0);
        txtNome.setText(String.valueOf(modeloTabela.getValueAt(linha, 1)));
        txtDescricao.setText(String.valueOf(modeloTabela.getValueAt(linha, 2)));
        txtCapacidade.setText(String.valueOf(modeloTabela.getValueAt(linha, 3)));
        txtPrecoDiaria.setText(String.valueOf(modeloTabela.getValueAt(linha, 4)));
    }

    // Permite testar essa tela isoladamente, sem precisar da TelaPrincipal ainda
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaTipoQuarto().setVisible(true));
    }
}
