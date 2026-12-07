package com.example.torneo.controller;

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

import com.example.torneo.Arbitro;
import com.example.torneo.Pareja;
import com.example.torneo.Partido;
import com.example.torneo.Pista;
import com.example.torneo.Ronda;
import com.example.torneo.Torneo;
import com.example.torneo.repository.ArbitroRepository;
import com.example.torneo.repository.ParejaRepository;
import com.example.torneo.repository.PartidoRepository;
import com.example.torneo.repository.PistaRepository;
import com.example.torneo.repository.TorneoRepository;

// Gestiona las operaciones web de partidos y sus relaciones con otras entidades.
@Controller
@RequestMapping("/partidos")
public class PartidoController {

    private static final Logger log = Logger.getLogger(PartidoController.class.getName());

    private final PartidoRepository partidoRepository;
    private final TorneoRepository torneoRepository;
    private final ParejaRepository parejaRepository;
    private final PistaRepository pistaRepository;
    private final ArbitroRepository arbitroRepository;

    // Spring inyecta los repositorios que permiten consultar y guardar cada entidad.
    public PartidoController(PartidoRepository partidoRepository,
                             TorneoRepository torneoRepository,
                             ParejaRepository parejaRepository,
                             PistaRepository pistaRepository,
                             ArbitroRepository arbitroRepository) {
        this.partidoRepository = partidoRepository;
        this.torneoRepository = torneoRepository;
        this.parejaRepository = parejaRepository;
        this.pistaRepository = pistaRepository;
        this.arbitroRepository = arbitroRepository;
    }

    @GetMapping
    public String listar(@RequestParam(defaultValue = "0") int pagina,
                         @RequestParam(defaultValue = "10") int tamano, Model model) {
        // Limita los valores recibidos para evitar páginas inválidas o demasiado grandes.
        int paginaSegura = Math.max(0, pagina);
        int tamanoSeguro = Math.max(1, Math.min(tamano, 100));
        Page<Partido> partidos = partidoRepository.findAll(PageRequest.of(paginaSegura, tamanoSeguro));
        model.addAttribute("partidos", partidos);
        model.addAttribute("torneos", torneoRepository.findAll());
        return "partidos/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(@RequestParam(required = false) Long torneoId, Model model) {
        Partido partido = new Partido();
        if (torneoId != null) {
            partido.setTorneo(buscarTorneo(torneoId));
        }
        model.addAttribute("partido", partido);
        model.addAttribute("torneoSeleccionado", torneoId);
        cargarOpciones(model);
        return "partidos/formulario";
    }

    @PostMapping("/crear")
    public String crear(@ModelAttribute Partido partido,
                        @RequestParam Long torneoId,
                        @RequestParam Long pareja1Id,
                        @RequestParam Long pareja2Id,
                        @RequestParam(required = false) Long parejaGanadoraId,
                        @RequestParam(required = false) Long pistaId,
                        @RequestParam(required = false) Long arbitroId,
                        RedirectAttributes atributos) {
        // Las dos parejas deben existir y ser distintas antes de guardar el partido.
        if (pareja1Id == null || pareja2Id == null || pareja1Id.equals(pareja2Id)) {
            atributos.addFlashAttribute("error", "Selecciona dos parejas diferentes.");
            return "redirect:/partidos/nuevo?torneoId=" + torneoId;
        }
        asignarRelaciones(partido, torneoId, pareja1Id, pareja2Id,
                parejaGanadoraId, pistaId, arbitroId);
        Partido guardado = partidoRepository.save(partido);
        log.info("Partido creado: id " + guardado.getId());
        atributos.addFlashAttribute("mensaje", "Partido creado correctamente.");
        return destino(guardado);
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Partido partido = buscarPartido(id);
        model.addAttribute("partido", partido);
        model.addAttribute("torneoSeleccionado", partido.getTorneo() == null ? null : partido.getTorneo().getId());
        model.addAttribute("pareja1Seleccionada", partido.getPareja1().getId());
        model.addAttribute("pareja2Seleccionada", partido.getPareja2().getId());
        model.addAttribute("ganadoraSeleccionada",
                partido.getParejaGanadora() == null ? null : partido.getParejaGanadora().getId());
        model.addAttribute("pistaSeleccionada", partido.getPista() == null ? null : partido.getPista().getId());
        model.addAttribute("arbitroSeleccionado", partido.getArbitro() == null ? null : partido.getArbitro().getId());
        cargarOpciones(model);
        return "partidos/formulario";
    }

    @PostMapping("/modificar")
    public String modificar(@ModelAttribute Partido datos,
                            @RequestParam Long torneoId,
                            @RequestParam Long pareja1Id,
                            @RequestParam Long pareja2Id,
                            @RequestParam(required = false) Long parejaGanadoraId,
                            @RequestParam(required = false) Long pistaId,
                            @RequestParam(required = false) Long arbitroId,
                            RedirectAttributes atributos) {
        if (pareja1Id == null || pareja2Id == null || pareja1Id.equals(pareja2Id)) {
            atributos.addFlashAttribute("error", "Selecciona dos parejas diferentes.");
            return "redirect:/partidos/editar/" + datos.getId();
        }
        Partido partido = buscarPartido(datos.getId());
        partido.setFechaHora(datos.getFechaHora());
        partido.setRonda(datos.getRonda());
        partido.setResultado(datos.getResultado());
        partido.setDuracionMinutos(datos.getDuracionMinutos());
        partido.setEspectadores(datos.getEspectadores());
        asignarRelaciones(partido, torneoId, pareja1Id, pareja2Id,
                parejaGanadoraId, pistaId, arbitroId);
        // Se actualiza la entidad existente para conservar su identidad en la base de datos.
        partidoRepository.save(partido);
        log.info("Partido modificado: id " + partido.getId());
        atributos.addFlashAttribute("mensaje", "Partido modificado correctamente.");
        return destino(partido);
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes atributos) {
        Partido partido = buscarPartido(id);
        Long torneoId = partido.getTorneo() == null ? null : partido.getTorneo().getId();
        partidoRepository.delete(partido);
        log.info("Partido eliminado: id " + id);
        atributos.addFlashAttribute("mensaje", "Partido eliminado correctamente.");
        return torneoId == null ? "redirect:/partidos" : "redirect:/torneos/detalle/" + torneoId;
    }

    @PostMapping("/{id}/desasociar")
    public String desasociar(@PathVariable Long id, RedirectAttributes atributos) {
        Partido partido = buscarPartido(id);
        // El partido se conserva; únicamente se elimina su relación con el torneo.
        partido.setTorneo(null);
        partidoRepository.save(partido);
        log.info("Partido desasociado de su torneo: id " + id);
        atributos.addFlashAttribute("mensaje", "Partido desasociado del torneo.");
        return "redirect:/partidos";
    }

    @PostMapping("/{id}/asociar")
    public String asociar(@PathVariable Long id, @RequestParam Long torneoId,
                          RedirectAttributes atributos) {
        Partido partido = buscarPartido(id);
        // Permite asignar a un torneo un partido que estaba sin asociar.
        partido.setTorneo(buscarTorneo(torneoId));
        partidoRepository.save(partido);
        log.info("Partido asociado al torneo " + torneoId + ": id " + id);
        atributos.addFlashAttribute("mensaje", "Partido asociado al torneo.");
        return "redirect:/partidos";
    }

    @GetMapping("/buscar")
    public String buscar(@RequestParam(required = false) Long torneoId,
                         @RequestParam(required = false) Ronda ronda,
                         @RequestParam(required = false) String texto,
                         Model model) {
        List<Partido> resultados = List.of();
        // Se prioriza la búsqueda por torneo y ronda; si no, se usa el texto del resultado.
        if (torneoId != null && ronda != null) {
            resultados = partidoRepository.findByTorneoIdAndRonda(torneoId, ronda);
        } else if (torneoId != null && texto != null && !texto.isBlank()) {
            resultados = partidoRepository.buscarPorTorneoYResultado(torneoId, texto);
        } else if (torneoId != null && texto != null) {
            resultados = partidoRepository.findByResultadoContainingIgnoreCaseAndTorneoId(texto, torneoId);
        }
        model.addAttribute("partidos", resultados);
        model.addAttribute("torneos", torneoRepository.findAll());
        model.addAttribute("rondas", Ronda.values());
        model.addAttribute("torneoId", torneoId);
        model.addAttribute("ronda", ronda);
        model.addAttribute("texto", texto);
        return "partidos/busqueda";
    }

    private void asignarRelaciones(Partido partido, Long torneoId, Long pareja1Id,
                                  Long pareja2Id, Long parejaGanadoraId,
                                  Long pistaId, Long arbitroId) {
        // El formulario envía IDs; aquí se cargan las entidades para enlazarlas al partido.
        partido.setTorneo(buscarTorneo(torneoId));
        Pareja pareja1 = parejaRepository.findById(pareja1Id).orElseThrow();
        Pareja pareja2 = parejaRepository.findById(pareja2Id).orElseThrow();
        partido.setPareja1(pareja1);
        partido.setPareja2(pareja2);
        partido.setParejaGanadora(parejaGanadoraId == null
                ? null : parejaRepository.findById(parejaGanadoraId).orElseThrow());
        partido.setPista(pistaId == null ? null : pistaRepository.findById(pistaId).orElseThrow());
        partido.setArbitro(arbitroId == null ? null : arbitroRepository.findById(arbitroId).orElseThrow());
    }

    private void cargarOpciones(Model model) {
        // Datos que se muestran como opciones en los desplegables del formulario.
        model.addAttribute("torneos", torneoRepository.findAll());
        model.addAttribute("parejas", parejaRepository.findAll());
        model.addAttribute("pistas", pistaRepository.findAll());
        model.addAttribute("arbitros", arbitroRepository.findAll());
        model.addAttribute("rondas", Ronda.values());
    }

    private String destino(Partido partido) {
        // Tras guardar, vuelve al detalle del torneo o al listado general.
        return partido.getTorneo() == null
                ? "redirect:/partidos"
                : "redirect:/torneos/detalle/" + partido.getTorneo().getId();
    }

    private Torneo buscarTorneo(Long id) {
        return torneoRepository.findById(id).orElseThrow();
    }

    private Partido buscarPartido(Long id) {
        return partidoRepository.findById(id).orElseThrow();
    }
}
