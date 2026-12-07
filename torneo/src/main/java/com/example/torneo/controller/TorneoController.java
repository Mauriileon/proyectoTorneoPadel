package com.example.torneo.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.torneo.Categoria;
import com.example.torneo.Partido;
import com.example.torneo.Torneo;
import com.example.torneo.repository.PartidoRepository;
import com.example.torneo.repository.TorneoPatrocinadorRepository;
import com.example.torneo.repository.TorneoRepository;

// Gestiona las peticiones web de torneos y prepara los datos para las vistas Thymeleaf.
@Controller
@RequestMapping("/torneos")
public class TorneoController {

    private static final Logger log = Logger.getLogger(TorneoController.class.getName());

    private final TorneoRepository torneoRepository;
    private final PartidoRepository partidoRepository;
    private final TorneoPatrocinadorRepository patrocinadorRepository;

    public TorneoController(TorneoRepository torneoRepository,
                            PartidoRepository partidoRepository,
                            TorneoPatrocinadorRepository patrocinadorRepository) {
        this.torneoRepository = torneoRepository;
        this.partidoRepository = partidoRepository;
        this.patrocinadorRepository = patrocinadorRepository;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int pagina,
                         @RequestParam(defaultValue = "10") int tamano, Model model) {
        // Paginación con límites para evitar valores inválidos o tamaños excesivos.
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.max(1, Math.min(tamano, 100));
        Page<Torneo> torneos = torneoRepository.findAll(PageRequest.of(paginaSegura, tamanoSeguro));
        model.addAttribute("torneos", torneos);
        return "torneos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("torneo", new Torneo());
        model.addAttribute("categorias", Categoria.values());
        return "torneos/formulario";
    }

    @PostMapping("/crear")
    public String crear(@ModelAttribute Torneo torneo, RedirectAttributes atributos) {
        Torneo guardado = torneoRepository.save(torneo);
        log.info("Torneo creado: " + guardado.getNombre() + " (id " + guardado.getId() + ")");
        atributos.addFlashAttribute("mensaje", "Torneo creado correctamente.");
        return "redirect:/torneos";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("torneo", buscarTorneo(id));
        model.addAttribute("categorias", Categoria.values());
        return "torneos/formulario";
    }

    @PostMapping("/modificar")
    public String modificar(@ModelAttribute Torneo datos, RedirectAttributes atributos) {
        Torneo torneo = buscarTorneo(datos.getId());
        torneo.setNombre(datos.getNombre());
        torneo.setCategoria(datos.getCategoria());
        torneo.setTemporada(datos.getTemporada());
        torneo.setFechaInicio(datos.getFechaInicio());
        torneo.setFechaFin(datos.getFechaFin());
        torneo.setPremioTotal(datos.getPremioTotal());
        torneo.setPuntosCampeon(datos.getPuntosCampeon());
        torneoRepository.save(torneo);
        log.info("Torneo modificado: " + torneo.getNombre() + " (id " + torneo.getId() + ")");
        atributos.addFlashAttribute("mensaje", "Torneo modificado correctamente.");
        return "redirect:/torneos/detalle/" + torneo.getId();
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes atributos) {
        Torneo torneo = buscarTorneo(id);
        long partidos = partidoRepository.countByTorneo_Id(id);
        long patrocinios = patrocinadorRepository.countByTorneo_Id(id);
        // Evita eliminar el torneo mientras tenga registros dependientes.
        if (partidos > 0 || patrocinios > 0) {
            atributos.addFlashAttribute("error",
                    "No se puede borrar el torneo mientras tenga partidos o patrocinios asociados.");
            return "redirect:/torneos";
        }

        torneoRepository.delete(torneo);
        log.info("Torneo eliminado: " + torneo.getNombre() + " (id " + torneo.getId() + ")");
        atributos.addFlashAttribute("mensaje", "Torneo eliminado correctamente.");
        return "redirect:/torneos";
    }

    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable Long id, Model model) {
        Torneo torneo = buscarTorneo(id);
        List<Partido> partidos = partidoRepository.findByTorneoIdOrderByFechaHoraAsc(id);
        model.addAttribute("torneo", torneo);
        model.addAttribute("partidos", partidos);
        return "torneos/detalle";
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam(required = false) String nombre,
                         @RequestParam(required = false) Categoria categoria,
                         @RequestParam(required = false) Integer temporada,
                         @RequestParam(required = false) Integer puntos,
                         Model model) {
        List<Torneo> resultados = new ArrayList<>();
        boolean hayResultados = false;

        // Selecciona la consulta según los filtros que haya rellenado el usuario.
        if (nombre != null && !nombre.isBlank() && categoria != null) {
            resultados = torneoRepository.findByNombreContainingIgnoreCaseAndCategoria(nombre, categoria);
            hayResultados = true;
        } else if (nombre != null && !nombre.isBlank()) {
            resultados = torneoRepository.findByNombreContainingIgnoreCase(nombre);
            hayResultados = true;
        } else if (categoria != null && temporada != null) {
            resultados = torneoRepository.findByCategoriaAndTemporada(categoria, temporada);
            hayResultados = true;
        } else if (temporada != null && puntos != null) {
            resultados = torneoRepository.buscarPorTemporadaYPuntos(temporada, puntos);
            hayResultados = true;
        } else if (categoria != null) {
            for (Torneo torneo : torneoRepository.findAll()) {
                if (torneo.getCategoria() == categoria) {
                    resultados.add(torneo);
                }
            }
            hayResultados = true;
        }

        model.addAttribute("torneos", resultados);
        model.addAttribute("busquedaRealizada", hayResultados);
        model.addAttribute("categorias", Categoria.values());
        model.addAttribute("nombre", nombre);
        model.addAttribute("categoria", categoria);
        model.addAttribute("temporada", temporada);
        model.addAttribute("puntos", puntos);
        return "torneos/busqueda";
    }

    @GetMapping("/estadisticas")
    public String estadisticas(Model model) {
        // Reúne contadores y torneo destacado para mostrarlos en la página de estadísticas.
        model.addAttribute("total", torneoRepository.count());
        model.addAttribute("major", torneoRepository.countByCategoria(Categoria.MAJOR));
        model.addAttribute("p1", torneoRepository.countByCategoria(Categoria.P1));
        model.addAttribute("p2", torneoRepository.countByCategoria(Categoria.P2));
        model.addAttribute("mejorPremio", torneoRepository.findTopByOrderByPremioTotalDesc().orElse(null));
        model.addAttribute("ultimos", torneoRepository.findAllByOrderByFechaInicioDesc());
        return "torneos/estadisticas";
    }

    private Torneo buscarTorneo(Long id) {
        return torneoRepository.findById(id).orElseThrow();
    }
}
