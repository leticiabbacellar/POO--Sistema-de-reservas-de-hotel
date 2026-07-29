/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;

import com.mycompany.reserva_hotel.model.TipoQuarto;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author letbu
 */
public class daoTipoQuartoJDBC implements daoTipoQuarto{
    @Override
    public int inserir(TipoQuarto tq) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("INSERT INTO TipoQuarto (nome_tq, descricao, capacidade, preco_diaria) ")
                .append("VALUES (?, ?, ?, ?)");
     
        String insert = sqlBuilder.toString();
        int linha = 0;
        try {  
            linha = daoGenerico.executarComando(insert, tq.getNome(), tq.getDescricao(), tq.getCapacidade(), tq.getPrecoDiaria() );
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return linha;
    }

    @Override
    public int editar(TipoQuarto tq) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("UPDATE TipoQuarto SET ")
                .append("nome_tq = ?, descricao= ?, capacidade = ?, preco_diaria= ?")
                .append("WHERE id_tipo_q= ?");
        
        String update = sqlBuilder.toString();
        int linha = 0;
        try { 
            linha = daoGenerico.executarComando(update, tq.getNome(), tq.getDescricao(), tq.getCapacidade(), tq.getPrecoDiaria() ) ;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return linha;
    }

    @Override
    public int apagar(int codigo) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("DELETE FROM TipoQuarto ")
                .append("WHERE id_tipo_q = ?");
        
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
    public List<TipoQuarto> listar() {
       String select = "SELECT * FROM TipoQuarto";

        List<TipoQuarto> tipos_quartos = new ArrayList<TipoQuarto>();

        try {        
            ResultSet rset = daoGenerico.executarConsulta(select);


            while (rset.next()) {

                TipoQuarto tq = new TipoQuarto();
                tq.setIdTipoQ(rset.getInt("id_tipo_q"));
                tq.setNome(rset.getString("nome_tq"));
                tq.setDescricao(rset.getString("descricao"));
                tq.setCapacidade(rset.getInt("capacidade"));
                tq.setPrecoDiaria(rset.getDouble("preco_diaria"));
              

                tipos_quartos.add(tq);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return tipos_quartos;
    }
}
