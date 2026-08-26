package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Hospede;
import com.mycompany.reserva_hotel.service.HospedeService;
import java.awt.*;
import javax.swing.*;

public class TelaCadastroHospede extends JFrame {

    private final HospedeService service = new HospedeService();

    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtEmail;
    private JTextField txtTelefone;
    private JTextField txtEndereco;

    public TelaCadastroHospede() {
        setTitle("Cadastro de Hóspede");
        setSize(420, 380);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        add(criarFormulario(), BorderLayout.CENTER);
        add(criarPainelBotoes(), BorderLayout.SOUTH);
    }

    private JPanel criarFormulario() {
        JPanel painel = new JPanel(new GridLayout(5, 2, 5, 5));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        painel.add(new JLabel("Nome:"));
        txtNome = new JTextField();
        painel.add(txtNome);

        painel.add(new JLabel("CPF:"));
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

        return painel;
    }

    private JPanel criarPainelBotoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        JButton btnCadastrar = new JButton("Cadastrar");
        btnCadastrar.addActionListener(e -> cadastrar());

        JButton btnVoltar = new JButton("Voltar ao Login");
        btnVoltar.addActionListener(e -> {
            dispose();
            new TelaLogin().setVisible(true);
        });

        painel.add(btnCadastrar);
        painel.add(btnVoltar);

        return painel;
    }

    private void cadastrar() {
        try {
            Hospede h = new Hospede();
            h.setNome(txtNome.getText().trim());
            h.setCpf(txtCpf.getText().trim());
            h.setEmail(txtEmail.getText().trim());
            h.setTelefone(txtTelefone.getText().trim());
            h.setEndereco(txtEndereco.getText().trim());

            service.cadastrar(h);

            JOptionPane.showMessageDialog(this,
                    "Cadastro realizado com sucesso! Agora você já pode fazer login.");
            dispose();
            new TelaLogin().setVisible(true);

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível cadastrar. Verifique se o CPF ou email já não estão em uso.\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
