package com.mycompany.reserva_hotel.service;

import com.mycompany.reserva_hotel.dao.daoFuncionario;
import com.mycompany.reserva_hotel.dao.daoFuncionarioJDBC;
import com.mycompany.reserva_hotel.model.Funcionario;
import java.util.List;

public class FuncionarioService {

    private final daoFuncionario dao = new daoFuncionarioJDBC();
    // Referência concreta só pra usar o buscarPorEmail (método que não está na interface)
    private final daoFuncionarioJDBC daoJdbc = new daoFuncionarioJDBC();

    public void cadastrar(Funcionario f) {
        validar(f);
        int linhas = dao.inserir(f);
        if (linhas == 0) {
            throw new RuntimeException("Não foi possível cadastrar o funcionário.");
        }
    }

    public void editar(Funcionario f) {
        validar(f);
        dao.editar(f);
    }

    public void apagar(int idFuncionario) {
        dao.apagar(idFuncionario);
    }

    public List<Funcionario> listarTodos() {
        return dao.listar();
    }

    /**
     * Autentica o funcionário por email + senha.
     * Lança exceção se não encontrar ou se a senha não bater.
     */
    public Funcionario autenticar(String email, String senha) {
        if (email == null || email.trim().isEmpty() || senha == null || senha.isEmpty()) {
            throw new IllegalArgumentException("Informe email e senha.");
        }
        Funcionario f = daoJdbc.buscarPorEmail(email.trim());
        if (f == null || !f.getSenha().equals(senha)) {
            throw new IllegalArgumentException("Email ou senha inválidos.");
        }
        return f;
    }

    private void validar(Funcionario f) {
        if (f.getNome() == null || f.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("Nome do funcionário é obrigatório.");
        }
        if (f.getEmail() == null || f.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email do funcionário é obrigatório.");
        }
        if (f.getSenha() == null || f.getSenha().trim().isEmpty()) {
            throw new IllegalArgumentException("Senha é obrigatória.");
        }
    }
}