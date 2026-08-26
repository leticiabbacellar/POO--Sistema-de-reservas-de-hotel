package com.mycompany.reserva_hotel.view;

import com.mycompany.reserva_hotel.model.Hospede;
import java.awt.*;
import javax.swing.*;

public class TelaPrincipalHospede extends JFrame {

    private final Hospede hospedeLogado;

    public TelaPrincipalHospede(Hospede hospedeLogado) {
        this.hospedeLogado = hospedeLogado;

        setTitle("Área do Hóspede - " + hospedeLogado.getNome());
        setSize(350, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JLabel titulo = new JLabel("Olá, " + hospedeLogado.getNome() + "!", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        add(titulo, BorderLayout.NORTH);

        JPanel painelBotoes = new JPanel(new GridLayout(3, 1, 10, 10));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));

        JButton btnMeuCadastro = new JButton("Meu Cadastro");
        btnMeuCadastro.addActionListener(e -> new TelaMeuCadastro(hospedeLogado).setVisible(true));

        JButton btnReservas = new JButton("Minhas Reservas / Fazer Reserva");
        btnReservas.addActionListener(e -> new TelaReservaHospede(hospedeLogado).setVisible(true));

        JButton btnSair = new JButton("Sair (voltar ao Login)");
        btnSair.addActionListener(e -> {
            dispose();
            new TelaLogin().setVisible(true);
        });

        painelBotoes.add(btnMeuCadastro);
        painelBotoes.add(btnReservas);
        painelBotoes.add(btnSair);

        add(painelBotoes, BorderLayout.CENTER);
    }
}
