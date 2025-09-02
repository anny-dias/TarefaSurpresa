package br.edu.fiap.soa.estacionamento.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;


@Component
@ConfigurationProperties(prefix = "parking")
@Data
public class ParkingProperties {
    
    private BigDecimal hourlyRate = new BigDecimal("8.00");
    
    private BigDecimal dailyRate;
    
    private Integer fractionMinutes = 60;
    
    private BigDecimal fractionRate;
    
    private Integer totalSpots = 100;
}