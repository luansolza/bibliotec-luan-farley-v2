package br.escola.bibliotec;

import br.escola.bibliotec.model.Categoria;
import br.escola.bibliotec.service.CategoriaService;

import jakarta.validation.Valid;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Listar categorias
    @GetMapping("/categorias")
    public String listar(Model model) {
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "categorias/lista";
    }

    // Abrir formulário de nova categoria
    @GetMapping("/categorias/nova")
    public String nova(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categorias/form";
    }

    // Salvar categoria com validação
    @PostMapping("/categorias")
    public String salvar(
            @Valid @ModelAttribute("categoria") Categoria categoria,
            BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        // Remove espaços das pontas do nome
        if (categoria.getNome() != null) {
            categoria.setNome(categoria.getNome().trim());
        }

        // Verifica se o nome já existe
        if (categoria.getNome() != null
                && categoriaService.nomeJaExiste(categoria)) {

            resultado.rejectValue(
                    "nome",
                    "nome.duplicado",
                    "Já existe uma categoria com este nome"
            );
        }

        // Se houver erros, retorna ao formulário
        if (resultado.hasErrors()) {
            return "categorias/form";
        }

        // Salva no banco
        categoriaService.salvar(categoria);

        // Mensagem de sucesso
        redirectAttributes.addFlashAttribute(
                "mensagem", "Categoria salva com sucesso!");

        return "redirect:/categorias";
    }

    // Abrir formulário de edição
    @GetMapping("/categorias/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {

        Optional<Categoria> resultado = categoriaService.buscarPorId(id);

        if (resultado.isEmpty()) {
            return "redirect:/categorias";
        }

        model.addAttribute("categoria", resultado.get());

        return "categorias/form";
    }

    // Excluir categoria
    @PostMapping("/categorias/{id}/excluir")
    public String excluir(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        categoriaService.excluir(id);

        redirectAttributes.addFlashAttribute(
                "mensagem", "Categoria excluída com sucesso!");

        return "redirect:/categorias";
    }
}