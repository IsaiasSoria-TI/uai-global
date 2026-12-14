package pe.edu.uai.global.reporte;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import pe.edu.uai.global.postulacion.Postulacion;
import pe.edu.uai.global.reporte.dto.Conteo;

/** Solo consultas agregadas. Los borradores del estudiante no cuentan. */
public interface ReporteRepository extends Repository<Postulacion, Long> {

    String ENVIADAS = " where p.estado <> pe.edu.uai.global.postulacion.EstadoPostulacion.BORRADOR ";

    @Query("select new pe.edu.uai.global.reporte.dto.Conteo(coalesce(s.nombre, 'Sin sede'), count(p)) "
            + "from Postulacion p join p.usuario u left join u.sede s" + ENVIADAS
            + "group by s.nombre order by count(p) desc")
    List<Conteo> porSede();

    @Query("select new pe.edu.uai.global.reporte.dto.Conteo(coalesce(k.nombre, 'Sin carrera'), count(p)) "
            + "from Postulacion p join p.usuario u left join u.carrera k" + ENVIADAS
            + "group by k.nombre order by count(p) desc")
    List<Conteo> porCarrera();

    @Query("select new pe.edu.uai.global.reporte.dto.Conteo(x.pais, count(p)) "
            + "from Postulacion p join p.convocatoria c join c.convenio v join v.universidad x" + ENVIADAS
            + "group by x.pais order by count(p) desc")
    List<Conteo> porPais();

    @Query("select new pe.edu.uai.global.reporte.dto.Conteo(cast(p.estado as String), count(p)) "
            + "from Postulacion p" + ENVIADAS + "group by p.estado order by count(p) desc")
    List<Conteo> porEstado();

    @Query("select count(distinct p.usuario.id) from Postulacion p" + ENVIADAS + "and p.usuario.activo = true")
    long postulantes();
}
