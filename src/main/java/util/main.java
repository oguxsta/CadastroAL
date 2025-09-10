package util;

import jakarta.persistence.EntityTransaction;
import parte1.Aluno;
import parte1.Endereco;
import org.hibernate.Session;
import servico.viacepservico;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Scanner;

public class main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        viacepservico viaCepService = new viacepservico();

        System.out.print("Informe o CEP do endereço: ");
        String cep = scanner.nextLine().replaceAll("[^0-9]", "");

        Session session = hibernateUtil.getSessionFactory().openSession();

        try {
            Endereco endereco = session.createQuery("FROM Endereco WHERE cep = :cep", Endereco.class)
                    .setParameter("cep", cep)
                    .uniqueResult();

            if (endereco != null) {
                System.out.println("CEP encontrado no banco: " + endereco.getLogradouro() + ", " + endereco.getBairro());
            } else {
                System.out.println("CEP não encontrado no banco. Consultando ViaCEP...");
                endereco = viaCepService.buscarEnderecoPorCep(cep);

                if (endereco == null) {
                    System.out.println("CEP inválido ou não encontrado na API ViaCEP.");
                    return;
                }

                endereco.setDataHoraCadastro(LocalDateTime.now());

                EntityTransaction tx = session.getTransaction();
                tx.begin();
                session.persist(endereco);
                tx.commit();

                System.out.println("Endereço cadastrado com sucesso.");
            }

            System.out.print("Informe o nome do aluno: ");
            String nomeAluno = scanner.nextLine();

            Aluno aluno = new Aluno();
            aluno.setNome(nomeAluno);
            aluno.setEndereco(endereco);

            EntityTransaction txAluno = session.getTransaction();
            txAluno.begin();
            session.persist(aluno);
            txAluno.commit();

            System.out.println("Aluno cadastrado com sucesso.");git config --list


        } catch (IOException e) {
            System.out.println("Erro ao consultar ViaCEP: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Erro: " + e.getMessage());
        } finally {
            session.close();
            hibernateUtil.shutdown();
            scanner.close();
        }
    }
}
