package com.mycompany.reserva_hotel.service;

import com.mycompany.reserva_hotel.dao.daoReserva;
import com.mycompany.reserva_hotel.dao.daoReservaJDBC;
import com.mycompany.reserva_hotel.model.Reserva;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Camada de regras de negócio da Reserva.
 * A tela (view) nunca deve falar direto com o DAO — sempre passa por aqui.
 */
public class ReservaService {

    
    private final daoReserva dao = new daoReservaJDBC();

    // Usado para sincronizar o status do quarto (disponivel/ocupado)
    // automaticamente quando uma reserva é criada ou cancelada.
    private final QuartoService quartoService = new QuartoService();

    public void criarReserva(Reserva reserva) {
        validarDatas(reserva);
        validarDisponibilidade(reserva);

        long noites = calcularNoites(reserva);
        double valorDiaria = reserva.getQuarto().getTipoQuarto().getPrecoDiaria();
        reserva.setValorTotal(noites * valorDiaria);

        reserva.setStatus("confirmada");
        reserva.setDataCriada(LocalDateTime.now());

        int linhasAfetadas = dao.inserir(reserva);
        if (linhasAfetadas == 0) {
            throw new RuntimeException("Não foi possível salvar a reserva.");
        }

        // Marca o quarto como ocupado automaticamente
        quartoService.atualizarStatus(reserva.getQuarto().getIdQuarto(), "ocupado");
    }

    public void cancelarReserva(Reserva reserva) {
        reserva.setStatus("cancelada");
        dao.editar(reserva);

        // Libera o quarto automaticamente
        quartoService.atualizarStatus(reserva.getQuarto().getIdQuarto(), "disponivel");
    }

    public void editarReserva(Reserva reserva) {
        validarDatas(reserva);
        long noites = calcularNoites(reserva);
        double valorDiaria = reserva.getQuarto().getTipoQuarto().getPrecoDiaria();
        reserva.setValorTotal(noites * valorDiaria);
        dao.editar(reserva);
    }

    public void apagarReserva(int idReserva) {
        dao.apagar(idReserva);
    }

    public List<Reserva> listarTodas() {
        return dao.listar();
    }

    // Usado na tela do hóspede, pra ele ver só as próprias reservas
    public List<Reserva> listarPorHospede(int idHospede) {
        return dao.listar().stream()
                .filter(r -> r.getHospede() != null && r.getHospede().getIdHospede() == idHospede)
                .collect(java.util.stream.Collectors.toList());
    }

    // ---- Regras privadas (detalhes de implementação escondidos = encapsulamento) ----

    private void validarDatas(Reserva reserva) {
        if (reserva.getHospede() == null) {
            throw new IllegalArgumentException("Selecione um hóspede.");
        }
        if (reserva.getQuarto() == null) {
            throw new IllegalArgumentException("Selecione um quarto.");
        }
        if (reserva.getDataCheckin() == null || reserva.getDataCheckout() == null) {
            throw new IllegalArgumentException("Informe as datas de check-in e check-out.");
        }
        if (!reserva.getDataCheckin().before(reserva.getDataCheckout())) {
            throw new IllegalArgumentException("A data de check-in deve ser anterior ao check-out.");
        }
    }

    private void validarDisponibilidade(Reserva reserva) {
        List<Reserva> todas = dao.listar();
        for (Reserva r : todas) {
            boolean mesmoQuarto = r.getQuarto().getIdQuarto() == reserva.getQuarto().getIdQuarto();
            boolean statusAtiva = !"cancelada".equalsIgnoreCase(r.getStatus());
            boolean sobrepoe = reserva.getDataCheckin().before(r.getDataCheckout())
                    && r.getDataCheckin().before(reserva.getDataCheckout());

            if (mesmoQuarto && statusAtiva && sobrepoe) {
                throw new IllegalStateException(
                    "Quarto " + r.getQuarto().getNumero() + " já reservado nesse período.");
            }
        }
    }

    private long calcularNoites(Reserva reserva) {
        long diffMillis = reserva.getDataCheckout().getTime() - reserva.getDataCheckin().getTime();
        long noites = diffMillis / (1000 * 60 * 60 * 24);
        return Math.max(noites, 1); // mínimo 1 diária
    }
}