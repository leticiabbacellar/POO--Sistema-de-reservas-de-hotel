package com.mycompany.reserva_hotel.service;

import com.mycompany.reserva_hotel.dao.daoQuarto;
import com.mycompany.reserva_hotel.dao.daoQuartoJDBC;
import com.mycompany.reserva_hotel.model.Quarto;
import java.util.List;

public class QuartoService {

    private final daoQuarto dao = new daoQuartoJDBC();

    public void cadastrar(Quarto q) {
        validar(q);
        if (q.getStatus() == null) {
            q.setStatus("DISPONIVEL");
        }
        int linhas = dao.inserir(q);
        if (linhas == 0) {
            throw new RuntimeException("Não foi possível cadastrar o quarto.");
        }
    }

    public void editar(Quarto q) {
        validar(q);
        dao.editar(q);
    }

    public void apagar(int idQuarto) {
        dao.apagar(idQuarto);
    }

    public void atualizarStatus(int idQuarto, String status) {
        dao.atualizarStatus(idQuarto, status);
    }

    public List<Quarto> listarTodos() {
        return dao.listar();
    }

    private void validar(Quarto q) {
        if (q.getNumero() <= 0) {
            throw new IllegalArgumentException("Número do quarto inválido.");
        }
        if (q.getTipoQuarto() == null) {
            throw new IllegalArgumentException("Selecione o tipo do quarto.");
        }
    }
}