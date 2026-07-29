/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.reserva_hotel.dao;


import com.mycompany.reserva_hotel.model.Quarto;
import com.mycompany.reserva_hotel.model.TipoQuarto;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 *
 * @author letbu
 */
public class daoQuartoJDBC implements daoQuarto {
    @Override
    public int inserir(Quarto q) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("INSERT INTO Quarto (numero, andar, id_tipo_q, status) ")
                .append("VALUES (?, ?, ?, ?)");
     
        String insert = sqlBuilder.toString();
        int linha = 0;
        try {  
            linha = daoGenerico.executarComando(insert, q.getNumero(), q.getAndar(), q.getTipoQuarto().getIdTipoQ(), q.getStatus() );
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        return linha;
    }

    @Override
    public int editar(Quarto q) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("UPDATE Quarto SET ")
                .append("numero = ?, andar= ?, tipo = ?, status= ?")
                .append("WHERE id_quarto= ?");
        
        String update = sqlBuilder.toString();
        int linha = 0;
        try { 
            linha = daoGenerico.executarComando(update, q.getNumero(), q.getAndar(), q.getTipoQuarto().getIdTipoQ(), q.getStatus(), q.getIdQuarto()) ;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return linha;
    }

    @Override
    public int apagar(int codigo) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder
                .append("DELETE FROM Quarto ")
                .append("WHERE id_quarto = ?");
        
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
    public List<Quarto> listar() {
       String select = "SELECT * FROM Quarto" + "\"JOIN tipo_quarto t ON q.id_tipo_q = t.id_tipo_q\"";
        List<Quarto> quartos = new ArrayList<Quarto>();

        try {        
            ResultSet rset = daoGenerico.executarConsulta(select);


            while (rset.next()) {
                
                Quarto q = new Quarto();
                q.setIdQuarto(rset.getInt("id_quarto"));
                q.setNumero(rset.getInt("numero"));
                q.setAndar(rset.getInt("andar"));
                q.setStatus(rset.getString("status"));
                
                TipoQuarto tq = new TipoQuarto();
                tq.setIdTipoQ(rset.getInt("tipo_id"));
                
 

                quartos.add(q);

            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return quartos;
    }
}
