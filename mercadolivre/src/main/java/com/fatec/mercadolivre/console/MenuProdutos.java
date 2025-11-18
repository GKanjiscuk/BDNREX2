package com.fatec.mercadolivre.console;

import com.fatec.mercadolivre.model.entidades.Produto;
import com.fatec.mercadolivre.service.ProdutoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@Component
public class MenuProdutos {

    @Autowired
    private ProdutoService produtoService;

    @Autowired
    private MenuVendedores menuVendedores;

    private final Scanner scanner = new Scanner(System.in);

    public void exibirMenu() {
        while (true) {
            System.out.println("\n--- Menu de Produtos ---");
            System.out.println("1. Cadastrar novo Produto");
            System.out.println("2. Ler dados de um Produto");
            System.out.println("3. Atualizar um Produto");
            System.out.println("4. Deletar um Produto");
            System.out.println("5. Listar todos os Produtos");
            System.out.println("6. Buscar produtos de um Vendedor");
            System.out.println("7. Voltar ao Menu Principal");

            String escolha = scanner.nextLine();
            switch (escolha) {
                case "1": criarProduto(); break;
                case "2": lerProduto(); break;
                case "3": atualizarProduto(); break;
                case "4": deletarProduto(); break;
                case "5": listarTodosProdutos(); break;
                case "6": buscarProdutosVendedor(); break;
                case "7": return;
                default: System.out.println("Opção inválida.");
            }
        }
    }

    private void criarProduto() {
        String vendedorId = menuVendedores.selecionarVendedorId();
        if (vendedorId == null) {
            System.out.println("Criação de produto cancelada: Vendedor não selecionado.");
            return;
        }

        System.out.println("\n--- Cadastro de Novo Produto ---");
        Produto p = new Produto();
        System.out.print("Nome do produto: "); p.setNome(scanner.nextLine());
        System.out.print("Descrição: "); p.setDescricao(scanner.nextLine());

        try {
            System.out.print("Preço: "); p.setPreco(Double.parseDouble(scanner.nextLine()));

            produtoService.criarProduto(p, vendedorId);
            System.out.println("Produto criado com sucesso!");
        } catch (NumberFormatException e) {
            System.out.println("Preço inválido. Operação cancelada.");
        } catch (IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private void lerProduto() {
        String produtoId = selecionarProdutoId();
        if (produtoId == null) return;

        Optional<Produto> produtoOpt = produtoService.buscarPorId(produtoId);

        if (produtoOpt.isPresent()) {
            Produto p = produtoOpt.get();
            System.out.println("\n--- Dados Detalhados do Produto ---");
            String vendedorNome = p.getVendedor() != null ? p.getVendedor().getNome() : "Vendedor não encontrado";

            System.out.printf("ID do Produto: %s\n", p.getId());
            System.out.printf("Nome: %s\n", p.getNome());
            System.out.printf("Descrição: %s\n", p.getDescricao());
            System.out.printf("Preço: R$%.2f\n", p.getPreco());
            System.out.printf("Vendedor: %s\n", vendedorNome);
        } else {
            System.out.println("Produto não encontrado.");
        }
    }

    private void atualizarProduto() {
        System.out.print("Digite o ID do produto que deseja atualizar: ");
        String produtoId = scanner.nextLine();

        try {
            System.out.print("Novo preço: ");
            Double novoPreco = Double.parseDouble(scanner.nextLine());

            Produto novosDados = new Produto();
            novosDados.setPreco(novoPreco);

            Produto atualizado = produtoService.atualizarProduto(produtoId, novosDados);

            if (atualizado != null) {
                System.out.println("Produto atualizado com sucesso.");
            } else {
                System.out.println("Falha ao atualizar produto ou ID não encontrado.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Preço inválido. Operação cancelada.");
        }
    }

    private void deletarProduto() {
        System.out.print("Digite o ID do produto que deseja deletar: ");
        String produtoId = scanner.nextLine();

        if (produtoService.deletarProduto(produtoId)) {
            System.out.println("Produto deletado com sucesso.");
        } else {
            System.out.println("Falha ao deletar produto ou ID não encontrado.");
        }
    }

    private void listarTodosProdutos() {
        System.out.println("--- Lista de Produtos ---");
        produtoService.listarTodos().forEach(p -> {
            String vendedorNome = p.getVendedor() != null ? p.getVendedor().getNome() : "N/A";
            System.out.printf("ID: %s, Nome: %s, Preço: R$%.2f, Vendedor: %s\n",
                    p.getId(), p.getNome(), p.getPreco(), vendedorNome);
        });
    }

    private void buscarProdutosVendedor() {
        System.out.print("Digite o ID do vendedor para buscar seus produtos: ");
        String vendedorId = scanner.nextLine();

        List<Produto> produtos = produtoService.findByVendedorId(vendedorId);

        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto encontrado para este vendedor.");
            return;
        }

        System.out.println("--- Produtos do Vendedor ---");
        produtos.forEach(p -> {
            System.out.printf("ID: %s, Nome: %s, Preço: R$%.2f\n", p.getId(), p.getNome(), p.getPreco());
        });
    }


    public String selecionarProdutoId() {
        List<Produto> produtos = produtoService.listarTodos();
        if (produtos.isEmpty()) {
            System.out.println("\nNenhum produto cadastrado.");
            return null;
        }

        System.out.println("\n--- Selecione um Produto ---");
        for (int i = 0; i < produtos.size(); i++) {
            Produto p = produtos.get(i);
            String vendedorNome = p.getVendedor() != null ? p.getVendedor().getNome() : "N/A";
            System.out.printf("%d. Nome: %s, Preço: R$%.2f, Vendedor: %s, ID: %s\n",
                    (i + 1), p.getNome(), p.getPreco(), vendedorNome, p.getId());
        }

        System.out.print("Digite o número do produto (ou '0' para cancelar): ");
        String escolha = scanner.nextLine();

        if (escolha.equals("0")) {
            return null;
        }

        try {
            int indice = Integer.parseInt(escolha) - 1;
            if (indice >= 0 && indice < produtos.size()) {
                return produtos.get(indice).getId();
            } else {
                System.out.println("Opção inválida.");
                return null;
            }
        } catch (NumberFormatException e) {
            System.out.println("Opção inválida. Digite um número.");
            return null;
        }
    }
}