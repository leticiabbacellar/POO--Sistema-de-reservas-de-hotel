/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.Funcionario;
import java.util.List;

/**
 *
 * @author letbu
 */
public interface daoFuncionario {
    public int inserir(Funcionario f);
    public int editar(Funcionario f);
    public int apagar(int codigo);
    public List<Funcionario> listar();
    
}
