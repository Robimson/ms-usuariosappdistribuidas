package ec.edu.uteq.microservicios.msusuarios.service.impl;

import ec.edu.uteq.microservicios.msusuarios.model.Cliente;
import ec.edu.uteq.microservicios.msusuarios.repository.ClienteRepository;
import ec.edu.uteq.microservicios.msusuarios.service.ClienteService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository repository;

    public ClienteServiceImpl(ClienteRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Cliente> listarTodos() {
        return repository.findAll();
    }

    @Override
    public Cliente guardar(Cliente cliente) {
        return repository.save(cliente);
    }

    @Override
    public Optional<Cliente> buscarPorId(Long id) {
        return repository.findById(id);
    }

    @Override
    public Optional<Cliente> buscarPorCedula(String cedula) {
        return repository.findByCedula(cedula);
    }

    @Override
    public void eliminar(Long id) {
        repository.deleteById(id);
    }
}