package com.fatec.mercadolivre.console;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class MenuPrincipal implements CommandLineRunner {

    // Injeção dos Novos Menus Modulares
    @Autowired private MenuClientes menuClientes;
    @Autowired private MenuVendedores menuVendedores;
    @Autowired private MenuProdutos menuProdutos;
    @Autowired private MenuCompras menuCompras;
    @Autowired private DatabaseSeeder seederManager;

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public void run(String... args) throws Exception {
        menuPrincipal();
    }

    private void menuPrincipal() {
        while (true) {
            System.out.println("\n\n--- Menu Principal (Java Spring Boot) ---");
            System.out.println("1. Gerenciar Clientes");
            System.out.println("2. Gerenciar Vendedores");
            System.out.println("3. Gerenciar Produtos");
            System.out.println("4. Gerenciar Compras");
            System.out.println("5. POPULAR BANCO DE DADOS PARA TESTES (Seeder)");
            System.out.println("6. Sair");


            String escolha = scanner.nextLine();

            switch (escolha) {
                case "1": menuClientes.exibirMenu(); break; // Chamando o MenuClientes modular
                case "2": menuVendedores.exibirMenu(); break; // Chamando o MenuVendedores modular
                case "3": menuProdutos.exibirMenu(); break; // Chamando o MenuProdutos modular
                case "4": menuCompras.exibirMenu(); break; // Chamando o MenuCompras modular
                case "5": seederManager.popularBancoDeDados();
                    break;
                case "6":
                    System.out.println("Saindo do programa. Até mais!");
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }
}