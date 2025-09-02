package br.edu.fiap.soa.estacionamento;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import br.edu.fiap.soa.estacionamento.config.ParkingProperties;

@SpringBootApplication
@EnableConfigurationProperties(ParkingProperties.class)
public class EstacionamentoApplication {
    public static void main(String[] args) {
        SpringApplication.run(EstacionamentoApplication.class, args);
    }
}
