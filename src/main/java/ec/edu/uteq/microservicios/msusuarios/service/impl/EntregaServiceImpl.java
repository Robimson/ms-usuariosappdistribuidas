package ec.edu.uteq.microservicios.msusuarios.service.impl;

import ec.edu.uteq.microservicios.msusuarios.model.Cliente;
import ec.edu.uteq.microservicios.msusuarios.model.Entrega;
import ec.edu.uteq.microservicios.msusuarios.repository.ClienteRepository;
import ec.edu.uteq.microservicios.msusuarios.repository.EntregaRepository;
import ec.edu.uteq.microservicios.msusuarios.service.EntregaService;
import ec.edu.uteq.microservicios.msusuarios.service.EmailService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EntregaServiceImpl implements EntregaService {

    private final EntregaRepository repo;
    private final ClienteRepository repoCliente;
    private final EmailService emailService;

    public EntregaServiceImpl(EntregaRepository repo, ClienteRepository repoCliente, EmailService emailService) {
        this.repo = repo;
        this.repoCliente = repoCliente;
        this.emailService = emailService;
    }

    @Override
    public List<Entrega> listar() {
        return repo.findAll();
    }

    @Override
    public Entrega crear(Entrega entrega) {
        if (entrega == null || entrega.getCliente() == null) {
            throw new RuntimeException("Datos de entrega o cliente nulos");
        }

        Long clienteId = entrega.getCliente().getId();
        Cliente clienteExistente = repoCliente.findById(clienteId)
                .orElseThrow(() -> new RuntimeException("Error: El cliente no existe."));

        entrega.setCliente(clienteExistente);

        if (entrega.getTrackingNumber() == null || entrega.getTrackingNumber().isEmpty()) {
            entrega.setTrackingNumber("TRK-" + System.currentTimeMillis() % 1000000);
        }

        if (repo.existsByOrderId(entrega.getOrderId())) {
            throw new RuntimeException("Error: Ya existe la Orden #" + entrega.getOrderId());
        }

        if (entrega.getStatus() == null) {
            entrega.setStatus(Entrega.Estado.PENDIENTE);
        }

        return repo.save(entrega);
    }

    @Override
    public Entrega actualizar(Long id, Entrega entrega) {
        return repo.findById(id).map(existente -> {

            Optional<Entrega> otraConMismoId = repo.findByOrderId(entrega.getOrderId());
            if (otraConMismoId.isPresent() && !otraConMismoId.get().getId().equals(id)) {
                throw new RuntimeException("Error: El ID de Orden #" + entrega.getOrderId() + " ya está en uso.");
            }

            validarCambioEstado(existente.getStatus(), entrega.getStatus());

            existente.setOrderId(entrega.getOrderId());
            existente.setAddress(entrega.getAddress());

            boolean cambioEstado = existente.getStatus() != entrega.getStatus();
            existente.setStatus(entrega.getStatus());
            existente.setTrackingNumber(entrega.getTrackingNumber());

            Entrega actualizada = repo.save(existente);

            if (cambioEstado) {
                String titulo = "Actualización de tu pedido #" + actualizada.getOrderId();
                String nota = switch (actualizada.getStatus()) {
                    case ENVIADO -> "¡Tu paquete está en camino! 🚚";
                    case ENTREGADO -> "¡Pedido entregado con éxito! ✅";
                    case CANCELADO -> "Tu orden ha sido cancelada ❌";
                    default -> "Hay novedades en tu entrega.";
                };

                String cuerpo = construirMensaje(actualizada, titulo, nota);
                enviarNotificacion(actualizada, titulo, cuerpo);
            }
            return actualizada;
        }).orElseThrow(() -> new RuntimeException("Entrega no encontrada con ID: " + id));
    }

    private String construirMensaje(Entrega e, String saludo, String notaEstado) {
        return saludo + "\n\n" +
                "Detalles:\n" +
                "📦 Orden: #" + e.getOrderId() + "\n" +
                "📍 Estado: " + e.getStatus() + "\n" +
                "🏠 Dirección: " + e.getAddress() + "\n" +
                "--------------------------------------\n\n" +
                notaEstado;
    }

    @Override
    public void eliminar(Long id) { repo.deleteById(id); }

    @Override
    public Optional<Entrega> buscarPorTracking(String trackingNumber) {
        return repo.findByTrackingNumber(trackingNumber);
    }

    @Override
    public Map<String, Long> obtenerEstadisticas() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("PENDIENTE", repo.countByStatus(Entrega.Estado.PENDIENTE));
        stats.put("ENVIADO", repo.countByStatus(Entrega.Estado.ENVIADO));
        stats.put("ENTREGADO", repo.countByStatus(Entrega.Estado.ENTREGADO));
        stats.put("CANCELADO", repo.countByStatus(Entrega.Estado.CANCELADO));
        return stats;
    }

    private void validarCambioEstado(Entrega.Estado actual, Entrega.Estado nuevo) {
        if (actual == nuevo) return;
        boolean esValido = switch (actual) {
            case PENDIENTE -> nuevo == Entrega.Estado.ENVIADO || nuevo == Entrega.Estado.CANCELADO;
            case ENVIADO   -> nuevo == Entrega.Estado.ENTREGADO || nuevo == Entrega.Estado.CANCELADO;
            default -> false;
        };
        if (!esValido) throw new RuntimeException("Transición de estado de " + actual + " a " + nuevo + " no permitida.");
    }

    private void enviarNotificacion(Entrega entrega, String asunto, String cuerpo) {
        if (entrega.getCliente() != null && entrega.getCliente().getEmail() != null) {
            emailService.enviarNotificacion(entrega.getCliente().getEmail(), asunto, cuerpo);
        }
    }
}