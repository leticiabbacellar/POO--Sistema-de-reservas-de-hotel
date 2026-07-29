/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.Reserva;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author letbu
 */
public class daoReservaJDBC implements daoReserva{
    @Override
    public int inserir(Reserva r) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("INSERT INTO Reserva (id_hospede, id_quarto, id_funcionario, data_checkin, data_checkout, valor_total, status, data_criada) ")
                .append("VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
     
        String insert = sqlBuilder.toString();
        int linha = 0;
        try {  
            linha = daoGenerico.executarComando(insert, r.getHospede().getIdHospede(), r.getQuarto().getIdQuarto(), r.getFuncionario().getIdFuncionario(), r.getDataCheckin(), r.getDataCheckout(), r.getValorTotal(), 
                    r.getStatus(), r.getDataCriada());
                    
                   
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return linha;
    }

    @Override
    public int editar(Reserva r) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("UPDATE Reserva SET ")
                .append("id_hospede = ? , id_quarto = ?, id_funcionario= ?, data_checkin = ? , data_checkout= ? , valor_total= ?, status= ?, data_criada = ?")
                .append("WHERE id_reserva = ?");
        
        String update = sqlBuilder.toString();
        int linha = 0;
        try { 
            linha = daoGenerico.executarComando(update, r.getHospede().getIdHospede(), r.getQuarto().getIdQuarto(), r.getFuncionario().getIdFuncionario(), r.getDataCheckin(), r.getDataCheckout(), r.getValorTotal(), 
                    r.getStatus(), r.getDataCriada(), r.getIdReserva()) ;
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
                .append("WHERE id_reserva = ?");
        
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
    public List<Reserva> listar() {
       String select = "SELECT * FROM Reserva"+"JOIN Hospede h ON r.id_hospede = h.id_hospede " +
                     "JOIN Quarto q ON r.id_quarto = q.id_quarto " +
                     "JOIN tipo_quarto t ON q.id_tipo_q = t.id_tipo_q " +
                     "LEFT JOIN Funcionario f ON r.id_funcionario = f.id_funcionario";;

        List<Reserva> reservas = new ArrayList<Reserva>();

        try {        
            ResultSet rset = daoGenerico.executarConsulta(select);

            while (rset.next()) {

                Reserva r= new Reserva();
                r.setIdReserva(rset.getInt("id_reserva"));
                r.setDataCheckin(rset.getDate("data_checkin"));
                r.setDataCheckout(rset.getDate("aata_checkout"));       
                r.setValorTotal(rset.getDouble("valor_total"));
                r.setStatus(rset.getString("status"));

                reservas.add(r);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return reservas;
    }
}
