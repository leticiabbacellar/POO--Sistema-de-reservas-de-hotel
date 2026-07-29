/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.Hospede;
import java.sql.ResultSet;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author letbu
 */
public class daoHospedeJDBC implements daoHospede{
    @Override
    public int inserir(Hospede h) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("INSERT INTO Hospede (nome_hospede, cpf, email, telefone, endereco, data_nascimento) ")
                .append("VALUES (?, ?, ?, ?, ?, ?)");
     
        String insert = sqlBuilder.toString();
        int linha = 0;
        try {  
            linha = daoGenerico.executarComando(insert, h.getNome(), h.getCpf() , h.getEmail(), h.getTelefone(), h.getEndereco(), h.getDataNascimento());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return linha;
    }

    @Override
    public int editar(Hospede h) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("UPDATE Hospede SET ")
                .append("nome_hospede = ?, cpf= ?, email = ?, telefone= ?, endereco = ?, data_nasciemnto= ? ")
                .append("WHERE id_hospede= ?");
        
        String update = sqlBuilder.toString();
        int linha = 0;
        try { 
            linha = daoGenerico.executarComando(update, h.getNome(), h.getCpf(), h.getEmail(), h.getEndereco(), h.getDataNascimento(), h.getIdHospede()) ;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return linha;
    }

    @Override
    public int apagar(int codigo) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("DELETE FROM hospede ")
                .append("WHERE id_hospede = ?");
        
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
    public List<Hospede> listar() {
       String select = "SELECT * FROM Hospede";

        List<Hospede> hospedes = new ArrayList<Hospede>();

        try {        
            ResultSet rset = daoGenerico.executarConsulta(select);


            while (rset.next()) {

                Hospede h = new Hospede();
                h.setIdHospede(rset.getInt("IdHospede"));
                h.setNome(rset.getString("nome_hospede"));
                h.setCpf(rset.getString("CPF"));
                h.setEmail(rset.getString("Email"));
                h.setEndereco(rset.getString("Endereco"));
                h.setDataNascimento(rset.getDate("data_nascimento"));

                hospedes.add(h);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return hospedes;
    }
    
}
