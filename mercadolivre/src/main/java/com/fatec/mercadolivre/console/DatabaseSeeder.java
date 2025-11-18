package com.fatec.mercadolivre.console;

import com.fatec.mercadolivre.model.entidades.*;
import com.fatec.mercadolivre.repository.ClienteRepository;
import com.fatec.mercadolivre.repository.CompraRepository;
import com.fatec.mercadolivre.repository.ProdutoRepository;
import com.fatec.mercadolivre.repository.VendedorRepository;
import com.fatec.mercadolivre.service.ClienteService;
import com.fatec.mercadolivre.service.VendedorService;
import com.fatec.mercadolivre.service.ProdutoService;
import com.fatec.mercadolivre.service.CompraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class DatabaseSeeder {

    @Autowired private ClienteService clienteService;
    @Autowired private VendedorService vendedorService;
    @Autowired private ProdutoService produtoService;
    @Autowired private CompraService compraService;

    // Injetando Repositórios para garantir a limpeza do banco no seeder
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private VendedorRepository vendedorRepository;
    @Autowired private ProdutoRepository produtoRepository;
    @Autowired private CompraRepository compraRepository;

    public void popularBancoDeDados() {
        System.out.println("---------------------------------------------");
        System.out.println("⚙️  INICIANDO POPULAÇÃO MANUAL DE DADOS...");
        System.out.println("---------------------------------------------");

        // Limpa o banco antes de popular (garante que não haja duplicatas)
        limparBancoDeDados();

        // 1. POPULAR VENDEDORES
        Vendedor v1 = criarVendedor("João da Silva", "001.111.222-33", "ShopTech", "11.111.111/0001-11");
        Vendedor v2 = criarVendedor("Maria Oliveira", "444.555.666-77", "CasaDecor", "22.222.222/0001-22");

        // 2. POPULAR CLIENTES
        Cliente c1 = criarCliente("Vinicius Santos", "999.888.777-66", "vinicius@gmail.com");
        Cliente c2 = criarCliente("Ana Souza", "123.456.789-00", "ana.souza@outlook.com");

        // 3. POPULAR PRODUTOS
        Produto p1 = criarProduto("Notebook Gamer X", "Alta performance para jogos.", 5500.00, v1.getId());
        Produto p2 = criarProduto("Mouse Sem Fio", "Ergonômico e preciso.", 120.00, v1.getId());
        Produto p3 = criarProduto("Conjunto de Taças", "Vidro cristalino, 6 unidades.", 89.90, v2.getId());
        Produto p4 = criarProduto("Luminária LED", "Com ajuste de cor.", 210.50, v2.getId());

        // 4. MANIPULAÇÃO DE FAVORITOS (Função EX2)
        clienteService.adicionarFavorito(c1.getId(), p1.getId());
        clienteService.adicionarFavorito(c1.getId(), p3.getId());
        System.out.println("✓ Favoritos adicionados ao Cliente 1.");

        // 5. POPULAR COMPRAS (Função EX2)
        List<ItemCompra> itensCompra = new ArrayList<>();

        // Item 1: 2 unidades de Mouse Sem Fio
        ItemCompra item1 = new ItemCompra();
        item1.setProdutoId(p2.getId());
        item1.setNomeProduto(p2.getNome());
        item1.setPrecoUnitario(p2.getPreco());
        item1.setQuantidade(2);
        item1.setVendedorId(v1.getId());
        itensCompra.add(item1);

        // Item 2: 1 unidade de Luminária LED
        ItemCompra item2 = new ItemCompra();
        item2.setProdutoId(p4.getId());
        item2.setNomeProduto(p4.getNome());
        item2.setPrecoUnitario(p4.getPreco());
        item2.setQuantidade(1);
        item2.setVendedorId(v2.getId());
        itensCompra.add(item2);

        compraService.registrarNovaCompra(c1.getId(), itensCompra);
        System.out.println("✓ Compra registrada para o Cliente 1.");


        System.out.println("---------------------------------------------");
        System.out.println("✅ POPULAÇÃO CONCLUÍDA. Total de itens: ");
        System.out.println("   Clientes: " + clienteService.listarTodos().size());
        System.out.println("   Vendedores: " + vendedorService.listarTodos().size());
        System.out.println("   Produtos: " + produtoService.listarTodos().size());
        System.out.println("   Compras: " + compraService.listarTodas().size());
        System.out.println("---------------------------------------------");
    }

    // --- MÉTODOS AUXILIARES DE CRIAÇÃO ---

    private void limparBancoDeDados() {
        // Limpeza utilizando deleteAll() dos Repositórios para ser mais eficiente
        clienteRepository.deleteAll();
        vendedorRepository.deleteAll();
        produtoRepository.deleteAll();
        compraRepository.deleteAll();
        System.out.println("✓ Banco de dados limpo.");
    }

    private Cliente criarCliente(String nome, String cpf, String email) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setCpf(cpf);
        c.setEmail(email);

        // Adiciona um endereço principal para passar na validação
        Endereco end = new Endereco();
        end.setEnderecoId(UUID.randomUUID().toString());
        end.setCidade("SJCampos"); end.setEstado("SP"); end.setPrincipal(true);

        return clienteService.criarCliente(c, Arrays.asList(end));
    }

    private Vendedor criarVendedor(String nome, String cpf, String nomeLoja, String cnpj) {
        Vendedor v = new Vendedor();
        v.setNome(nome); v.setCpf(cpf);
        v.setNomeLoja(nomeLoja); v.setCnpj(cnpj);
        v.setEmail(nome.toLowerCase().replace(" ", ".") + "@loja.com");

        // Adiciona um endereço principal
        Endereco end = new Endereco();
        end.setEnderecoId(UUID.randomUUID().toString());
        end.setCidade("São Paulo"); end.setEstado("SP"); end.setPrincipal(true);
        v.setEnderecos(Arrays.asList(end));

        return vendedorService.criarVendedor(v);
    }

    private Produto criarProduto(String nome, String descricao, double preco, String vendedorId) {
        Produto p = new Produto();
        p.setNome(nome); p.setDescricao(descricao); p.setPreco(preco);

        try {
            return produtoService.criarProduto(p, vendedorId);
        } catch (IllegalArgumentException e) {
            System.err.println("Erro ao criar produto: " + e.getMessage());
            return null;
        }
    }
}