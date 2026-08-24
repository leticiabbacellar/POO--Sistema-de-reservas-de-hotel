/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.reserva_hotel;



import com.mycompany.reserva_hotel.model.*;
import com.mycompany.reserva_hotel.service.*;
import java.util.Date;
import java.util.List;


public class Reserva_hotel {


    public static void main(String[] args) {

        HospedeService hospedeService = new HospedeService();
        QuartoService quartoService = new QuartoService();
        ReservaService reservaService = new ReservaService();

        try {
            // 1) Cadastrar um hóspede de teste
            Hospede hospede = new Hospede();
            hospede.setNome("clara Teste");
            hospede.setCpf("476.476.789-00");
            hospede.setEmail("claraA@teste.com");
            hospede.setTelefone("71999999967");
            hospedeService.cadastrar(hospede);
            System.out.println("Hóspede cadastrado com sucesso.");

            // 2) Listar hóspedes pra pegar o ID gerado
            List<Hospede> hospedes = hospedeService.listarTodos();
            Hospede hospedeSalvo = hospedes.get(hospedes.size() - 1);
            System.out.println("Hóspede salvo: " + hospedeSalvo.getNome() + " (id=" + hospedeSalvo.getIdHospede() + ")");

            // 3) Listar quartos existentes (assumindo que já tem algum cadastrado no banco)
            List<Quarto> quartos = quartoService.listarTodos();
            if (quartos.isEmpty()) {
                System.out.println("Nenhum quarto cadastrado. Cadastre um quarto.");
                return;
            }
            Quarto quarto = quartos.get(0);
            System.out.println("Usando quarto número: " + quarto.getNumero());

            // 4) Criar uma reserva de teste
            Reserva reserva = new Reserva();
            reserva.setHospede(hospedeSalvo);
            reserva.setQuarto(quarto);
            reserva.setDataCheckin(new Date());
            reserva.setDataCheckout(new Date(System.currentTimeMillis() + 3L * 24 * 60 * 60 * 1000)); // +3 dias

            reservaService.criarReserva(reserva);
            System.out.println("Reserva criada com sucesso! Valor total: R$" + reserva.getValorTotal());

            // 5) Listar todas as reservas
            List<Reserva> reservas = reservaService.listarTodas();
            System.out.println("Total de reservas no banco: " + reservas.size());
            for (Reserva r : reservas) {
                System.out.println(" - Reserva #" + r.getIdReserva()
                        + " | Hóspede: " + r.getHospede().getNome()
                        + " | Quarto: " + r.getQuarto().getNumero()
                        + " | Status: " + r.getStatus());
            }

        } catch (Exception e) {
            System.out.println("ERRO: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

