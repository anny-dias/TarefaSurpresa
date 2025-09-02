package br.edu.fiap.soa.estacionamento.service;
import br.edu.fiap.soa.estacionamento.domain.*;
import br.edu.fiap.soa.estacionamento.repository.*;
import br.edu.fiap.soa.estacionamento.config.ParkingProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
@Service
public class TicketService {
    private final TicketRepository ticketRepo;
    private final VeiculoRepository veiculoRepo;
    private final ParkingProperties parkingProperties;

    public void setHourlyRate(BigDecimal rate) {
        
        this.parkingProperties.setHourlyRate(rate);
    }

    public TicketService(TicketRepository t, VeiculoRepository v, ParkingProperties props) {
        this.ticketRepo = t;
        this.veiculoRepo = v;
        this.parkingProperties = props;
    }

   
    public TicketService(TicketRepository t, VeiculoRepository v) {
        this(t, v, new ParkingProperties());
    }
    public Ticket obter(Long id){ return ticketRepo.findById(id).orElseThrow(()-> new RuntimeException("Ticket não encontrado")); }
    public List<Ticket> listarAbertos(){ return ticketRepo.findByStatus(TicketStatus.ABERTO); }

     @return 
     
    public List<Ticket> listarReservados() {
        return ticketRepo.findByStatus(TicketStatus.RESERVADO);
    }

    
     @return
     
    public ParkingProperties getParkingProperties() {
        return this.parkingProperties;
    }

   
        @param placa  
        @param modelo 
        @param cor    
        @param vaga   
        @return 
     
    @Transactional
    public Ticket checkIn(String placa, String modelo, String cor, String vaga) {
        
        long ocupados = ticketRepo.countByStatusIn(Arrays.asList(TicketStatus.ABERTO, TicketStatus.RESERVADO));
        if (parkingProperties.getTotalSpots() != null && ocupados >= parkingProperties.getTotalSpots()) {
            throw new RuntimeException("Pátio lotado. Não é possível realizar novo check‑in.");
        }

  
        Veiculo veiculo = veiculoRepo.findByPlaca(placa).orElseGet(() -> {
            Veiculo nv = new Veiculo();
            nv.setPlaca(placa);
            nv.setModelo(modelo);
            nv.setCor(cor);
            return veiculoRepo.save(nv);
        });

   
        Ticket reserva = null;

        List<Ticket> ticketsReservados = ticketRepo.findByStatus(TicketStatus.RESERVADO);
        for (Ticket tk : ticketsReservados) {
            if (tk.getVeiculo().getPlaca().equalsIgnoreCase(placa)) {
                reserva = tk;
                break;
            }
        }
        if (ticketRepo.existsByVeiculoIdAndStatus(veiculo.getId(), TicketStatus.ABERTO)) {
            throw new RuntimeException("Já existe um ticket ABERTO para este veículo");
        }

 
        if (reserva != null) {
            
            reserva.setVaga(reserva.getVaga() != null ? reserva.getVaga() : vaga);
            reserva.setEntrada(LocalDateTime.now());
            reserva.setStatus(TicketStatus.ABERTO);
            return ticketRepo.save(reserva);
        }

       
        boolean vagaEmUso = ticketRepo.existsByVagaAndStatusIn(vaga, Arrays.asList(TicketStatus.ABERTO, TicketStatus.RESERVADO));
        if (vagaEmUso) {
            throw new RuntimeException("Vaga ocupada ou reservada");
        }

  
        Ticket t = Ticket.builder()
                .veiculo(veiculo)
                .vaga(vaga)
                .entrada(LocalDateTime.now())
                .status(TicketStatus.ABERTO)
                .build();
        return ticketRepo.save(t);
    }

  
     @param ticketId 
     @return
     
    @Transactional
    public Ticket checkOut(Long ticketId) {
        Ticket t = obter(ticketId);
        if (t.getStatus() == TicketStatus.FECHADO) throw new RuntimeException("Ticket já está fechado");
        t.setSaida(LocalDateTime.now());
        t.setValor(calcularValor(t.getEntrada(), t.getSaida()));
        t.setStatus(TicketStatus.FECHADO);
        return ticketRepo.save(t);
    }

  
     @param placa       
     @param modelo     
     @param cor        
     @param vaga       
     @param dataReserva 
     @return 
     
    @Transactional
    public Ticket reservar(String placa, String modelo, String cor, String vaga, LocalDateTime dataReserva) {
       
        long ocupados = ticketRepo.countByStatusIn(Arrays.asList(TicketStatus.ABERTO, TicketStatus.RESERVADO));
        if (parkingProperties.getTotalSpots() != null && ocupados >= parkingProperties.getTotalSpots()) {
            throw new RuntimeException("Pátio lotado. Não é possível reservar nova vaga.");
        }
      
        boolean vagaEmUso = ticketRepo.existsByVagaAndStatusIn(vaga, Arrays.asList(TicketStatus.ABERTO, TicketStatus.RESERVADO));
        if (vagaEmUso) {
            throw new RuntimeException("Vaga ocupada ou reservada");
        }
       
        Veiculo veiculo = veiculoRepo.findByPlaca(placa).orElseGet(() -> {
            Veiculo nv = new Veiculo();
            nv.setPlaca(placa);
            nv.setModelo(modelo);
            nv.setCor(cor);
            return veiculoRepo.save(nv);
        });
    
        if (ticketRepo.existsByVeiculoIdAndStatus(veiculo.getId(), TicketStatus.RESERVADO)) {
            throw new RuntimeException("Já existe uma reserva para este veículo");
        }
        Ticket ticket = Ticket.builder()
                .veiculo(veiculo)
                .vaga(vaga)
                .entrada(dataReserva != null ? dataReserva : LocalDateTime.now())
                .status(TicketStatus.RESERVADO)
                .build();
        return ticketRepo.save(ticket);
    }

    
     @param entrada 
     @param saida  
     @return
    public BigDecimal calcularValor(LocalDateTime entrada, LocalDateTime saida) {
        if (entrada == null || saida == null || !saida.isAfter(entrada)) {
            // se os parâmetros forem inválidos, retorna zero
            return BigDecimal.ZERO;
        }
        long totalMinutes = Duration.between(entrada, saida).toMinutes();
        // calcula diárias
        long minutesPerDay = 24 * 60;
        long fullDays = totalMinutes / minutesPerDay;
        BigDecimal dailyRate = parkingProperties.getDailyRate() != null ? parkingProperties.getDailyRate()
                : parkingProperties.getHourlyRate().multiply(BigDecimal.valueOf(24));
        BigDecimal total = dailyRate.multiply(BigDecimal.valueOf(fullDays));

        // calcula frações do restante
        long remainingMinutes = totalMinutes % minutesPerDay;
        int fractionMinutes = parkingProperties.getFractionMinutes() != null ? parkingProperties.getFractionMinutes() : 60;
        BigDecimal fractionRate = parkingProperties.getFractionRate();
        if (fractionRate == null) {
            // calcula valor proporcional (horas fracionárias)
            fractionRate = parkingProperties.getHourlyRate()
                    .multiply(BigDecimal.valueOf(fractionMinutes))
                    .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        }
        long numberOfFractions = (remainingMinutes + fractionMinutes - 1) / fractionMinutes;
        if (numberOfFractions <= 0) {
            numberOfFractions = 1; // mínimo uma fração
        }
        total = total.add(fractionRate.multiply(BigDecimal.valueOf(numberOfFractions)));
        return total.setScale(2, RoundingMode.HALF_UP);
    }

   
    @return
     
    public long contarVagasOcupadasOuReservadas() {
        return ticketRepo.countByStatusIn(Arrays.asList(TicketStatus.ABERTO, TicketStatus.RESERVADO));
    }
}
