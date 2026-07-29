/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.Hospede;
import java.util.List;

/**
 *
 * @author letbu
 */
public interface daoHospede {
    public int inserir(Hospede h);
    public int editar(Hospede h);
    public int apagar(int codigo);
    public List<Hospede> listar();
}
