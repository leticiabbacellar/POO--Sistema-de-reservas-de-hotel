/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.TipoQuarto;
import java.util.List;

/**
 *
 * @author letbu
 */
public interface daoTipoQuarto {
    public int inserir(TipoQuarto tq);
    public int editar(TipoQuarto tq);
    public int apagar(int codigo);
    public List<TipoQuarto> listar();
    
}
