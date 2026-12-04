
package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.model.Leitor;
import br.escola.bibliotec.model.TipoLeitor;
import br.escola.bibliotec.service.LeitorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/leitores")
public class LeitorController {

    private final LeitorService leitorService;

    public LeitorController(LeitorService leitorService) {
        this.leitorService = leitorService;
    }

    @ModelAttribute("tipos")
    public TipoLeitor[] tipos() {
        return TipoLeitor.values();
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("leitores", leitorService.listarTodos());
        return "leitores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("leitor", new Leitor());
        return "leitores/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable("id") Long id, Model model) {

        Leitor leitor = leitorService.buscarPorId(id)
                .orElse(null);

        if (leitor == null) {
            return "redirect:/leitores";
        }

        model.addAttribute("leitor", leitor);

        return "leitores/form";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("leitor") Leitor leitor,
            BindingResult resultado,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (leitorService.matriculaJaExiste(leitor)) {
            resultado.rejectValue(
                    "matricula",
                    "matricula.duplicada",
                    "Esta matrícula já está cadastrada."
            );
        }

        if (resultado.hasErrors()) {
            model.addAttribute("tipos", TipoLeitor.values());
            return "leitores/form";
        }

        leitorService.salvar(leitor);

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Leitor salvo com sucesso!"
        );

        return "redirect:/leitores";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {

        leitorService.excluir(id);

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Leitor excluído com sucesso!"
        );

        return "redirect:/leitores";
    }
}
