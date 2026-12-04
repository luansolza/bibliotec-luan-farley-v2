
package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.model.Categoria;
import br.escola.bibliotec.service.CategoriaService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias",
                categoriaService.listarTodas());
        return "categorias/lista";
    }

    @GetMapping("/nova")
    public String nova(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categorias/form";
    }

    @GetMapping({"/editar/{id}", "/{id}/editar"})
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("categoria",
                categoriaService.buscarPorId(id).orElseThrow());
        return "categorias/form";
    }

    @PostMapping
    public String salvar(
            @Valid @ModelAttribute("categoria") Categoria categoria,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (categoriaService.nomeJaExiste(categoria)) {
            resultado.rejectValue(
                    "nome",
                    "nome.duplicado",
                    "Já existe uma categoria com esse nome."
            );
        }

        if (resultado.hasErrors()) {
            return "categorias/form";
        }

        categoria.setNome(categoria.getNome().trim());

        if (categoria.getDescricao() != null) {
            categoria.setDescricao(categoria.getDescricao().trim());
        }

        categoriaService.salvar(categoria);

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Categoria salva com sucesso!"
        );

        return "redirect:/categorias";
    }

    @PostMapping({"/excluir/{id}", "/{id}/excluir"})
    public String excluir(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        categoriaService.excluir(id);

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Categoria excluída com sucesso!"
        );

        return "redirect:/categorias";
    }
}
