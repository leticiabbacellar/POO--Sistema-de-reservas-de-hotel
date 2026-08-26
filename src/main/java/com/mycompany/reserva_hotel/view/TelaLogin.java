package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Funcionario;
import com.mycompany.reserva_hotel.model.Hospede;
import com.mycompany.reserva_hotel.service.FuncionarioService;
import com.mycompany.reserva_hotel.service.HospedeService;
import java.awt.*;
import javax.swing.*;

public class TelaLogin extends JFrame {

    private final FuncionarioService funcionarioService = new FuncionarioService();
    private final HospedeService hospedeService = new HospedeService();

    // Aba Funcionário
    private JTextField txtEmailFunc;
    private JPasswordField txtSenhaFunc;

    // Aba Hóspede
    private JTextField txtCpfHospede;
    private JTextField txtEmailHospede;

    public TelaLogin() {
        setTitle("Login - Sistema de Reservas");
        setSize(420, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Sou Funcionário", criarPainelFuncionario());
        abas.addTab("Sou Hóspede", criarPainelHospede());

        add(abas, BorderLayout.CENTER);

        JButton btnCadastrarHospede = new JButton("Ainda não tenho cadastro de hóspede");
        btnCadastrarHospede.addActionListener(e -> {
            dispose();
            new TelaCadastroHospede().setVisible(true);
        });
        add(btnCadastrarHospede, BorderLayout.SOUTH);
    }

    private JPanel criarPainelFuncionario() {
        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        painel.add(new JLabel("Email:"), c);
        c.gridx = 1;
        txtEmailFunc = new JTextField(15);
        painel.add(txtEmailFunc, c);

        c.gridx = 0; c.gridy = 1;
        painel.add(new JLabel("Senha:"), c);
        c.gridx = 1;
        txtSenhaFunc = new JPasswordField(15);
        painel.add(txtSenhaFunc, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        JButton btnEntrar = new JButton("Entrar como Funcionário");
        btnEntrar.addActionListener(e -> loginFuncionario());
        painel.add(btnEntrar, c);

        return painel;
    }

    private JPanel criarPainelHospede() {
        JPanel painel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0;
        painel.add(new JLabel("CPF:"), c);
        c.gridx = 1;
        txtCpfHospede = new JTextField(15);
        painel.add(txtCpfHospede, c);

        c.gridx = 0; c.gridy = 1;
        painel.add(new JLabel("Email:"), c);
        c.gridx = 1;
        txtEmailHospede = new JTextField(15);
        painel.add(txtEmailHospede, c);

        c.gridx = 0; c.gridy = 2; c.gridwidth = 2;
        JButton btnEntrar = new JButton("Entrar como Hóspede");
        btnEntrar.addActionListener(e -> loginHospede());
        painel.add(btnEntrar, c);

        return painel;
    }

    private void loginFuncionario() {
        try {
            String email = txtEmailFunc.getText().trim();
            String senha = new String(txtSenhaFunc.getPassword());

            Funcionario funcionario = funcionarioService.autenticar(email, senha);

            JOptionPane.showMessageDialog(this, "Bem-vindo(a), " + funcionario.getNome() + "!");

            TelaPrincipal telaPrincipal = new TelaPrincipal(); // se isso falhar, o catch abaixo pega o erro
            telaPrincipal.setVisible(true);
            dispose(); // só fecha o login DEPOIS de confirmar que a próxima tela abriu

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de login", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loginHospede() {
        try {
            String cpf = txtCpfHospede.getText().trim();
            String email = txtEmailHospede.getText().trim();

            Hospede hospede = hospedeService.autenticar(cpf, email);

            JOptionPane.showMessageDialog(this, "Bem-vindo(a), " + hospede.getNome() + "!");

            TelaPrincipalHospede telaPrincipal = new TelaPrincipalHospede(hospede);
            telaPrincipal.setVisible(true);
            dispose();

        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de login", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro inesperado: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}