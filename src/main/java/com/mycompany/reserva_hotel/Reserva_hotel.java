package com.mycompany.reserva_hotel;

import com.mycompany.reserva_hotel.view.TelaLogin;
import javax.swing.SwingUtilities;

public class Reserva_hotel {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
    }
}
