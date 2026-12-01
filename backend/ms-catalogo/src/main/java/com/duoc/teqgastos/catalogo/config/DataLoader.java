package com.duoc.teqgastos.catalogo.config;

import com.duoc.teqgastos.catalogo.model.Categoria;
import com.duoc.teqgastos.catalogo.model.CentroCosto;
import com.duoc.teqgastos.catalogo.model.Rol;
import com.duoc.teqgastos.catalogo.model.Usuario;
import com.duoc.teqgastos.catalogo.repository.CategoriaRepository;
import com.duoc.teqgastos.catalogo.repository.CentroCostoRepository;
import com.duoc.teqgastos.catalogo.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga datos iniciales SOLO si las tablas estan vacias.
 * Asi la app tiene categorias, centros de costo y usuarios desde el primer arranque.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final CentroCostoRepository centroCostoRepository;
    private final UsuarioRepository usuarioRepository;

    public DataLoader(CategoriaRepository categoriaRepository,
                      CentroCostoRepository centroCostoRepository,
                      UsuarioRepository usuarioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.centroCostoRepository = centroCostoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        if (categoriaRepository.count() == 0) {
            categoriaRepository.saveAll(List.of(
                    new Categoria("Peaje", 10000L, true),
                    new Categoria("Alimentación", 20000L, true),
                    new Categoria("Estacionamiento", 8000L, true),
                    new Categoria("Combustible", 80000L, true),
                    new Categoria("Alojamiento", 60000L, true),
                    new Categoria("Insumos Urgentes", 50000L, true),
                    new Categoria("Otros", 15000L, true)
            ));
        }
        if (centroCostoRepository.count() == 0) {
            centroCostoRepository.saveAll(List.of(
                    new CentroCosto("CC-101", "Servicio Técnico Gran Concepción"),
                    new CentroCosto("CC-102", "Comisiones de Servicio Macrozona Sur"),
                    new CentroCosto("CC-103", "Mantenimiento Clínicas y Hospitales")
            ));
        }
        if (usuarioRepository.count() == 0) {
            usuarioRepository.saveAll(List.of(
                    new Usuario("tecnico", "1234", "Juan Pérez", Rol.TECNICO, "jefatura"),
                    new Usuario("tecnico2", "1234", "María Rojas", Rol.TECNICO, "jefatura"),
                    new Usuario("tecnico3", "1234", "Diego Fuentes", Rol.TECNICO, "jefatura2"),
                    new Usuario("jefatura", "1234", "Carla Soto", Rol.JEFATURA),
                    new Usuario("jefatura2", "1234", "Andrés Vera", Rol.JEFATURA),
                    new Usuario("finanzas", "1234", "Pablo Muñoz", Rol.FINANZAS)
            ));
        }
    }
}
