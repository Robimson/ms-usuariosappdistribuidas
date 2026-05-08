package ec.edu.uteq.microservicios.msusuarios.repository;

import ec.edu.uteq.microservicios.msusuarios.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByCedula(String cedula);
}