package com.seuprojeto;

import com.seuprojeto.model.Usuario;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("0 - Adicionar novo usuário");
            System.out.println("1 - Alterar nome por ID");
            System.out.println("2 - Deletar usuário por ID");
            System.out.println("3 - Listar todos os usuários");
            System.out.println("9 - Sair");
            System.out.print("Opção: ");

            int opcao = sc.nextInt();
            sc.nextLine(); // consumir quebra de linha

            if (opcao == 9) {
                System.out.println("Encerrando...");
                break;
            }

            Session session = HibernateUtil.getSessionFactory().openSession();
            Transaction tx = session.beginTransaction();

            try {
                switch (opcao) {
                    case 0 -> {
                        System.out.print("Digite o nome para adicionar: ");
                        String nome = sc.nextLine();

                        Usuario u = new Usuario(nome);
                        session.persist(u);

                        System.out.println("Usuário adicionado!");
                    }

                    case 1 -> {
                        System.out.print("Digite o ID para alterar: ");
                        Long id = sc.nextLong();
                        sc.nextLine();

                        Usuario u = session.get(Usuario.class, id);

                        if (u == null) {
                            System.out.println("Usuário não encontrado.");
                            break;
                        }

                        System.out.print("Digite o novo nome: ");
                        String novoNome = sc.nextLine();

                        u.setNome(novoNome);
                        session.merge(u);

                        System.out.println("Nome alterado com sucesso!");
                    }

                    case 2 -> {
                        System.out.print("Digite o ID para deletar: ");
                        Long id = sc.nextLong();
                        sc.nextLine();

                        Usuario u = session.get(Usuario.class, id);

                        if (u == null) {
                            System.out.println("Usuário não encontrado.");
                            break;
                        }

                        session.remove(u);
                        System.out.println("Usuário deletado!");
                    }

                    case 3 -> {
                        Query<Usuario> q = session.createQuery("from Usuario", Usuario.class);
                        List<Usuario> lista = q.list();

                        System.out.println("\n--- Usuários no banco ---");
                        if (lista.isEmpty()) {
                            System.out.println("Nenhum usuário cadastrado.");
                        } else {
                            for (Usuario u : lista) {
                                System.out.println("ID: " + u.getId() + " | Nome: " + u.getNome());
                            }
                        }
                    }

                    default -> {
                        System.out.println("Opção inválida!");
                    }
                }

                tx.commit();

            } catch (Exception e) {
                tx.rollback();
                System.out.println("Erro: " + e.getMessage());
            } finally {
                session.close();
            }
        }

        sc.close();
    }
}
