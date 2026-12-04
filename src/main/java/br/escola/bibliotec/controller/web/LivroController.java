
package br.escola.bibliotec.controller.web;

import br.escola.bibliotec.exception.RegraNegocioException;
import br.escola.bibliotec.model.Livro;
import br.escola.bibliotec.service.CategoriaService;
import br.escola.bibliotec.service.LivroService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/livros")
public class LivroController {

    private final LivroService livroService;
    private final CategoriaService categoriaService;

    public LivroController(LivroService livroService,
                           CategoriaService categoriaService) {
        this.livroService = livroService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String titulo,
                         Model model) {
        model.addAttribute("livros", livroService.buscar(titulo));
        model.addAttribute("titulo", titulo);
        return "livros/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("livro", new Livro());
        return formulario(model);
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        Optional<Livro> livro = livroService.buscarPorId(id);

        if (livro.isEmpty()) {
            return "redirect:/livros";
        }

        model.addAttribute("livro", livro.get());
        return formulario(model);
    }

    private String formulario(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "livros/form";
    }

    @PostMapping
    public String salvar(@Valid @ModelAttribute("livro") Livro livro,
                         BindingResult resultado,
                         Model model,
                         RedirectAttributes redirectAttributes) {

        if (livro.getCategoria() == null ||
                livro.getCategoria().getId() == null) {
            resultado.rejectValue(
                    "categoria.id",
                    "categoria.obrigatoria",
                    "Escolha uma categoria"
            );
        }

        if (livroService.isbnJaExiste(livro)) {
            resultado.rejectValue(
                    "isbn",
                    "isbn.duplicado",
                    "Este ISBN já está cadastrado"
            );
        }

        if (resultado.hasErrors()) {
            return formulario(model);
        }

        try {
            livroService.salvar(livro);
        } catch (RegraNegocioException ex) {
            resultado.rejectValue(
                    "quantidadeTotal",
                    "quantidade.insuficiente",
                    ex.getMessage()
            );
            return formulario(model);
        }

        redirectAttributes.addFlashAttribute(
                "mensagem",
                "Livro salvo com sucesso!"
        );

        return "redirect:/livros";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id,
                          RedirectAttributes redirectAttributes) {

        try {
            livroService.excluir(id);

            redirectAttributes.addFlashAttribute(
                    "mensagem",
                    "Livro excluído com sucesso!"
            );

        } catch (RegraNegocioException ex) {
            redirectAttributes.addFlashAttribute(
                    "erro",
                    ex.getMessage()
            );
        }

        return "redirect:/livros";
    }
}
