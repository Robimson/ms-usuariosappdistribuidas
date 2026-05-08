package ec.edu.uteq.microservicios.msusuarios.service;

import ec.edu.uteq.microservicios.msusuarios.model.Cliente;
import java.util.List;
import java.util.Optional;

public interface ClienteService {
    List<Cliente> listarTodos();
    Cliente guardar(Cliente cliente);
    Optional<Cliente> buscarPorId(Long id);
    Optional<Cliente> buscarPorCedula(String cedula);
    void eliminar(Long id);
}