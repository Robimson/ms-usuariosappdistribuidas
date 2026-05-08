package ec.edu.uteq.microservicios.msusuarios.mapper;

import ec.edu.uteq.microservicios.msusuarios.api.model.EntregaCreateRequest;
import ec.edu.uteq.microservicios.msusuarios.api.model.EntregaDto;
import ec.edu.uteq.microservicios.msusuarios.api.model.EntregaUpdateRequest;
import ec.edu.uteq.microservicios.msusuarios.model.Cliente;
import ec.edu.uteq.microservicios.msusuarios.model.Entrega;
import org.openapitools.jackson.nullable.JsonNullable;

public class EntregaMapper {

    private EntregaMapper() {}

    private static JsonNullable<String> toJsonNullable(String value) {
        return value == null ? JsonNullable.undefined() : JsonNullable.of(value);
    }

    private static String fromJsonNullable(JsonNullable<String> value) {
        if (value == null || !value.isPresent()) return null;
        return value.get();
    }

    public static EntregaDto toDto(Entrega e) {
        if (e == null) return null;

        EntregaDto dto = new EntregaDto();
        dto.setId(e.getId());
        dto.setOrderId(e.getOrderId());
        dto.setAddress(e.getAddress());
        dto.setTrackingNumber(toJsonNullable(e.getTrackingNumber()));

        if (e.getCliente() != null) {
            dto.setClienteId(e.getCliente().getId());
            dto.setClienteNombre(e.getCliente().getNombre());
        }

        if (e.getStatus() != null) {
            dto.setStatus(EntregaDto.StatusEnum.fromValue(e.getStatus().name()));
        }

        return dto;
    }

    public static Entrega toEntity(EntregaCreateRequest req) {
        if (req == null) return null;

        Entrega e = new Entrega();
        e.setOrderId(req.getOrderId());
        e.setAddress(req.getAddress());
        e.setTrackingNumber(fromJsonNullable(req.getTrackingNumber()));

        if (req.getClienteId() != null) {
            Cliente c = new Cliente();
            c.setId(req.getClienteId());
            e.setCliente(c);
        }

        if (req.getStatus() != null) {
            e.setStatus(Entrega.Estado.valueOf(req.getStatus().getValue()));
        }

        return e;
    }

    public static Entrega toEntity(EntregaUpdateRequest req) {
        if (req == null) return null;

        Entrega e = new Entrega();
        e.setOrderId(req.getOrderId());
        e.setAddress(req.getAddress());
        e.setTrackingNumber(fromJsonNullable(req.getTrackingNumber()));

        if (req.getClienteId() != null) {
            Cliente c = new Cliente();
            c.setId(req.getClienteId());
            e.setCliente(c);
        }

        if (req.getStatus() != null) {
            e.setStatus(Entrega.Estado.valueOf(req.getStatus().getValue()));
        }

        return e;
    }
}