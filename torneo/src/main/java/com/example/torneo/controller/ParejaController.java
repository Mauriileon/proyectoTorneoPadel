package com.example.torneo.controller;

import java.util.logging.Logger;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.torneo.Pareja;
import com.example.torneo.repository.PartidoRepository;
import com.example.torneo.repository.ParejaRepository;

// Gestiona el alta, consulta, edición y borrado de parejas.
@Controller
@RequestMapping("/parejas")
public class ParejaController {

    private static final Logger log = Logger.getLogger(ParejaController.class.getName());

    private final ParejaRepository parejaRepository;
    private final PartidoRepository partidoRepository;

    public ParejaController(ParejaRepository parejaRepository, PartidoRepository partidoRepository) {
        this.parejaRepository = parejaRepository;
        this.partidoRepository = partidoRepository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("parejas", parejaRepository.findAll());
        return "parejas/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("pareja", new Pareja());
        return "parejas/formulario";
    }

    @PostMapping("/crear")
    public String crear(@ModelAttribute Pareja pareja, RedirectAttributes atributos) {
        parejaRepository.save(pareja);
        log.info("Pareja creada: " + pareja.getNombre());
        atributos.addFlashAttribute("mensaje", "Pareja creada correctamente.");
        return "redirect:/parejas";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("pareja", buscarPareja(id));
        return "parejas/formulario";
    }

    @PostMapping("/modificar")
    public String modificar(@ModelAttribute Pareja datos, RedirectAttributes atributos) {
        Pareja pareja = buscarPareja(datos.getId());
        pareja.setNombre(datos.getNombre());
        pareja.setFechaCreacion(datos.getFechaCreacion());
        pareja.setPuntosConjuntos(datos.getPuntosConjuntos());
        pareja.setVictorias(datos.getVictorias());
        pareja.setDerrotas(datos.getDerrotas());
        parejaRepository.save(pareja);
        log.info("Pareja modificada: " + pareja.getNombre());
        atributos.addFlashAttribute("mensaje", "Pareja modificada correctamente.");
        return "redirect:/parejas";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id, RedirectAttributes atributos) {
        Pareja pareja = buscarPareja(id);
        // No permite borrar una pareja que ya forma parte de algún partido.
        if (partidoRepository.contarPartidosDePareja(id) > 0) {
            atributos.addFlashAttribute("error", "No se puede borrar una pareja que ya tiene partidos.");
            return "redirect:/parejas";
        }
        parejaRepository.delete(pareja);
        log.info("Pareja eliminada: " + pareja.getNombre());
        atributos.addFlashAttribute("mensaje", "Pareja eliminada correctamente.");
        return "redirect:/parejas";
    }

    private Pareja buscarPareja(Long id) {
        return parejaRepository.findById(id).orElseThrow();
    }
}
