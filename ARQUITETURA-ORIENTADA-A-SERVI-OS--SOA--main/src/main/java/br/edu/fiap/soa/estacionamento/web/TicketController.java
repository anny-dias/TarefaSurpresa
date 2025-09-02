package br.edu.fiap.soa.estacionamento.web;
import br.edu.fiap.soa.estacionamento.domain.Ticket; import br.edu.fiap.soa.estacionamento.service.TicketService;
import br.edu.fiap.soa.estacionamento.web.dto.CheckInRequest;
import br.edu.fiap.soa.estacionamento.web.dto.TicketResponse;
import br.edu.fiap.soa.estacionamento.web.dto.ReservaRequest;
import br.edu.fiap.soa.estacionamento.web.dto.LotacaoResponse;
import io.swagger.v3.oas.annotations.Operation; import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/tickets")
@Tag(name = "Tickets", description = "Fluxo de entrada/saída e reservas")
public class TicketController {
    private final TicketService service;
    public TicketController(TicketService service){ this.service = service; }
    @GetMapping("{id}") @Operation(summary="Obter ticket por ID")
    public TicketResponse obter(@PathVariable Long id){
        Ticket t = service.obter(id);
        return TicketResponse.builder().id(t.getId()).placa(t.getVeiculo().getPlaca()).vaga(t.getVaga()).entrada(t.getEntrada()).saida(t.getSaida()).valor(t.getValor()).status(t.getStatus()).build();
    }
    @GetMapping("abertos") @Operation(summary="Listar tickets abertos") public List<Ticket> abertos(){ return service.listarAbertos(); }
    @PostMapping("checkin") @Operation(summary="Realizar check-in")
    public ResponseEntity<TicketResponse> checkIn(@RequestBody @Valid CheckInRequest req){
        Ticket t = service.checkIn(req.getPlaca(), req.getModelo(), req.getCor(), req.getVaga());
        TicketResponse resp = TicketResponse.builder().id(t.getId()).placa(t.getVeiculo().getPlaca()).vaga(t.getVaga()).entrada(t.getEntrada()).status(t.getStatus()).build();
        return ResponseEntity.ok(resp);
    }
    @PostMapping("{id}/checkout") @Operation(summary="Realizar check-out")
    public TicketResponse checkOut(@PathVariable Long id){
        Ticket t = service.checkOut(id);
        return TicketResponse.builder().id(t.getId()).placa(t.getVeiculo().getPlaca()).vaga(t.getVaga()).entrada(t.getEntrada()).saida(t.getSaida()).valor(t.getValor()).status(t.getStatus()).build();
    }


    @PostMapping("reservar")
    @Operation(summary = "Reservar vaga")
    public ResponseEntity<TicketResponse> reservar(@RequestBody @Valid ReservaRequest req) {
        Ticket t = service.reservar(req.getPlaca(), req.getModelo(), req.getCor(), req.getVaga(), req.getDataReserva());
        TicketResponse resp = TicketResponse.builder()
                .id(t.getId())
                .placa(t.getVeiculo().getPlaca())
                .vaga(t.getVaga())
                .entrada(t.getEntrada())
                .status(t.getStatus())
                .build();
        return ResponseEntity.ok(resp);
    }

    
    @GetMapping("lotacao")
    @Operation(summary = "Obter lotação do pátio")
    public LotacaoResponse lotacao() {
        long ocupadas = service.contarVagasOcupadasOuReservadas();
        long reservas = 0;
        long abertas = 0;
 
        for (Ticket t : service.listarAbertos()) {
          
            abertas++;
        }

        List<Ticket> reservados = service.listarReservados();
        reservas = reservados.size();
   
        Integer total = service.getParkingProperties().getTotalSpots();
        long livres = total != null ? total - (reservas + abertas) : 0;
        return LotacaoResponse.builder()
                .totalVagas(total)
                .vagasOcupadas(abertas)
                .vagasReservadas(reservas)
                .vagasDisponiveis(livres)
                .build();
    }
}
