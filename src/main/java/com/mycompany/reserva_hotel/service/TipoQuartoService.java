package com.mycompany.reserva_hotel.service;

import com.mycompany.reserva_hotel.dao.daoTipoQuarto;
import com.mycompany.reserva_hotel.dao.daoTipoQuartoJDBC;
import com.mycompany.reserva_hotel.model.TipoQuarto;
import java.util.List;

public class TipoQuartoService {

    private final daoTipoQuarto dao = new daoTipoQuartoJDBC();

    public void cadastrar(TipoQuarto t) {
        validar(t);
        int linhas = dao.inserir(t);
        if (linhas == 0) {
            throw new RuntimeException("Não foi possível cadastrar o tipo de quarto.");
        }
    }

    public void editar(TipoQuarto t) {
        validar(t);
        dao.editar(t);
    }

    public void apagar(int idTipoQ) {
        dao.apagar(idTipoQ);
    }

    public List<TipoQuarto> listarTodos() {
        return dao.listar();
    }

    private void validar(TipoQuarto t) {
        if (t.getNome() == null || t.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do tipo de quarto é obrigatório.");
        }
        if (t.getPrecoDiaria() <= 0) {
            throw new IllegalArgumentException("O preço da diária deve ser maior que zero.");
        }
        if (t.getCapacidade() <= 0) {
            throw new IllegalArgumentException("A capacidade deve ser maior que zero.");
        }
    }
}