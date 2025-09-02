package br.edu.fiap.soa.estacionamento.web.dto;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class LotacaoResponse {
   
    private Integer totalVagas;
 
    private Long vagasOcupadas;
  
    private Long vagasReservadas;
   
    private Long vagasDisponiveis;
}