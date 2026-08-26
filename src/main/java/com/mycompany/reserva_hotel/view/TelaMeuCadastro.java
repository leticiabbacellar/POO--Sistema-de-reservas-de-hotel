package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Hospede;
import com.mycompany.reserva_hotel.service.HospedeService;
import java.awt.*;
import java.text.SimpleDateFormat;
import javax.swing.*;

public class TelaMeuCadastro extends JFrame {

    private final HospedeService service = new HospedeService();
    private final SimpleDateFormat formatoData = new SimpleDateFormat("dd/MM/yyyy");
    private final Hospede hospede;

    private JTextField txtNome;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JTextField txtEndereco;
    private JTextField txtDataNascimento;

    public TelaMeuCadastro(Hospede hospede) {
        this.hospede = hospede;

        setTitle("Meu Cadastro");
        setSize(450, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarFormulario(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);

        preencherComDadosAtuais();
    }

    private JPanel criarFormulario() {
        JPanel painel = new JPanel(new GridLayout(6, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        painel.add(new JLabel("Nome:"));
        txtNome = new JTextField();
        painel.add(txtNome);

        painel.add(new JLabel("CPF:"));
        JLabel lblCpf = new JLabel(hospede.getCpf()); // CPF não é editável (é o identificador de login)
        painel.add(lblCpf);

        painel.add(new JLabel("Email:"));
        txtEmail = new JTextField();
        painel.add(txtEmail);

        painel.add(new JLabel("Telefone:"));
        txtTelefone = new JTextField();
        painel.add(txtTelefone);

        painel.add(new JLabel("Endereço:"));
        txtEndereco = new JTextField();
        painel.add(txtEndereco);

        painel.add(new JLabel("Nascimento (dd/mm/aaaa):"));
        txtDataNascimento = new JTextField();
        painel.add(txtDataNascimento);

        return painel;
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnSalvar = new JButton("Salvar alterações");
        btnSalvar.addActionListener(e -> salvar());

        JButton btnVoltar = new JButton("Voltar ao Menu");
        btnVoltar.addActionListener(e -> dispose());

        painel.add(btnSalvar);
        painel.add(btnVoltar);
        return painel;
    }

    private void preencherComDadosAtuais() {
        txtNome.setText(hospede.getNome());
        txtEmail.setText(hospede.getEmail());
        txtTelefone.setText(hospede.getTelefone());
        txtEndereco.setText(hospede.getEndereco());
        if (hospede.getDataNascimento() != null) {
            txtDataNascimento.setText(formatoData.format(hospede.getDataNascimento()));
        }
    }

    private void salvar() {
        try {
            hospede.setNome(txtNome.getText().trim());
            hospede.setEmail(txtEmail.getText().trim());
            hospede.setTelefone(txtTelefone.getText().trim());
            hospede.setEndereco(txtEndereco.getText().trim());

            String dataTexto = txtDataNascimento.getText().trim();
            if (!dataTexto.isEmpty()) {
                formatoData.setLenient(false);
                hospede.setDataNascimento(formatoData.parse(dataTexto));
            }

            service.editar(hospede);
            JOptionPane.showMessageDialog(this, "Dados atualizados com sucesso!");

        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Data inválida. Use dd/mm/aaaa.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
