package com.mycompany.reserva_hotel.service;

import com.mycompany.reserva_hotel.dao.daoHospede;
import com.mycompany.reserva_hotel.dao.daoHospedeJDBC;
import com.mycompany.reserva_hotel.model.Hospede;
import java.util.List;

public class HospedeService {

    private final daoHospede dao = new daoHospedeJDBC();

    public void cadastrar(Hospede h) {
        validar(h);
        h.setCpf(limparCpf(h.getCpf()));
        int linhas = dao.inserir(h);
        if (linhas == 0) {
            throw new RuntimeException("Não foi possível cadastrar o hóspede.");
        }
    }

    public void editar(Hospede h) {
        validar(h);
        h.setCpf(limparCpf(h.getCpf()));
        dao.editar(h);
    }

    public void apagar(int idHospede) {
        dao.apagar(idHospede);
    }

    public List<Hospede> listarTodos() {
        return dao.listar();
    }

    /**
     * "Login" do hóspede: identifica pela combinação CPF + email
     * (já que o hóspede não tem senha própria no sistema).
     */
    public Hospede autenticar(String cpf, String email) {
        if (cpf == null || cpf.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe CPF e email.");
        }
        String cpfLimpo = limparCpf(cpf);
        List<Hospede> todos = dao.listar();
        for (Hospede h : todos) {
            boolean cpfBate = cpfLimpo.equals(h.getCpf());
            boolean emailBate = h.getEmail() != null && h.getEmail().equalsIgnoreCase(email.trim());
            if (cpfBate && emailBate) {
                return h;
            }
        }
        throw new IllegalArgumentException("CPF ou email não encontrados. Verifique ou cadastre-se primeiro.");
    }

    private void validar(Hospede h) {
        if (h.getNome() == null || h.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do hóspede é obrigatório.");
        }
        if (h.getCpf() == null || h.getCpf().trim().isEmpty()) {
            throw new IllegalArgumentException("CPF do hóspede é obrigatório.");
        }
        String cpfLimpo = limparCpf(h.getCpf());
        if (cpfLimpo.length() != 11) {
            throw new IllegalArgumentException("CPF deve ter 11 dígitos.");
        }
    }

    private String limparCpf(String cpf) {
        return cpf.replaceAll("[^0-9]", "");
    }
}