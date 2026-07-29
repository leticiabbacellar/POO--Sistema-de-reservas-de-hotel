/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.Reserva;
import java.util.List;

/**
 *
 * @author letbu
 */
public interface daoReserva {
    public int inserir(Reserva r);
    public int editar(Reserva r);
    public int apagar(int codigo);
    public List<Reserva> listar();
}
