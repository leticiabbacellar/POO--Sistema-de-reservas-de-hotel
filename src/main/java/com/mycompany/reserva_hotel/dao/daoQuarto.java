/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.Quarto;
import java.util.List;

/**
 *
 * @author letbu
 */
public interface daoQuarto {
    public int inserir(Quarto q);
    public int editar(Quarto q);
    public int apagar(int codigo);
    public List<Quarto> listar();
}
