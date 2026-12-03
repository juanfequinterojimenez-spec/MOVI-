
package com.example.MOVI.Repository;

import com.example.MOVI.Entity.SolicitudVinculacion;
import com.example.MOVI.Enum.EstadoVinculacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SolicitudVinculacionRepository
        extends JpaRepository<SolicitudVinculacion, Long> {

    Optional<SolicitudVinculacion> findByUsuario_Id(
            Long usuarioId
    );


    List<SolicitudVinculacion> findByEstadoOrderByFechaSolicitudAsc(
            EstadoVinculacion estado
    );

}
