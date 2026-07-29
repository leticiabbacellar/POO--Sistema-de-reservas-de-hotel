/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.Funcionario;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author letbu
 */
public class daoFuncionarioJDBC implements daoFuncionario{
    @Override
    public int inserir(Funcionario f) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("INSERT INTO Funcionário (nome_funcionario, cargo, email) ")
                .append("VALUES (?, ?, ?)");
     
        String insert = sqlBuilder.toString();
        int linha = 0;
        try {  
            linha = daoGenerico.executarComando(insert, f.getNome(), f.getCargo(), f.getEmail());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return linha;
    }

    @Override
    public int editar(Funcionario f) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("UPDATE Funcionário SET ")
                .append("nome_funcionario = ?, cargo= ?, email = ? ")
                .append("WHERE id_funcionario = ?");
        
        String update = sqlBuilder.toString();
        int linha = 0;
        try { 
            linha = daoGenerico.executarComando(update, f.getNome(), f.getCargo(), f.getEmail(), f.getIdFuncionario()) ;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return linha;
    }

    @Override
    public int apagar(int codigo) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("DELETE FROM funcionario ")
                .append("WHERE id_funcionario = ?");
        
        String delete = sqlBuilder.toString();
        int linha = 0;         
        try {
            linha = daoGenerico.executarComando(delete, codigo);
        } catch (Exception e) {
            e.printStackTrace();
        } 
    
        return linha;
      }

    @Override
    public List<Funcionario> listar() {
       String select = "SELECT * FROM Funcionario";

        List<Funcionario> funcionarios = new ArrayList<Funcionario>();

        try {        
            ResultSet rset = daoGenerico.executarConsulta(select);


            while (rset.next()) {

                Funcionario f = new Funcionario();
                f.setIdFuncionario(rset.getInt("IdFuncionario"));
                f.setNome(rset.getString("nome_funcionario"));
                f.setCargo(rset.getString("Cargo"));
                f.setEmail(rset.getString("Email"));

                funcionarios.add(f);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return funcionarios;
    }
}
