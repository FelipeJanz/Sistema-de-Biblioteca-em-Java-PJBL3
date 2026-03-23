import java.util.Date;
import java.util.Calendar;
public class Main {

    public static void main(String[] args) {
        // --- 1. Inicialização do Sistema ---
        // O construtor do SistemaBiblioteca chama carregarDados()
        SistemaBiblioteca sgb = new SistemaBiblioteca();
        System.out.println("--- 📚 Sistema de Gestão de Biblioteca Inicializado ---\n");

        // --- 2. Cadastro de Usuários (Herança) ---
        System.out.println("--- 👤 Cadastro de Usuários ---");

        // Aluno (Limite: 3, Prazo: 7 dias)
        Aluno aluno1 = new Aluno("U001", "Alice Silva", "Rua A, 101", "A001", "Engenharia");
        sgb.cadastrarUsuario(aluno1);
        System.out.println("Cadastrado: " + aluno1.getNome() + " (Aluno). Limite: " + aluno1.getLimiteEmprestimo() + " itens.");

        // Professor (Limite: 5, Prazo: 15 dias)
        Professor prof1 = new Professor("U002", "Dr. Bruno Costa", "Av B, 202", "P001", "Matemática");
        sgb.cadastrarUsuario(prof1);
        System.out.println("Cadastrado: " + prof1.getNome() + " (Professor). Limite: " + prof1.getLimiteEmprestimo() + " itens.\n");

        // --- 3. Cadastro de Itens (Herança) ---
        System.out.println("--- 📘 Cadastro de Itens de Acervo ---");

        // Livro (ItemDeAcervo)
        Livro livro1 = new Livro("L001", "Introdução à POO", 2023, "Martins", "978-0000", 1);
        sgb.cadastrarItem(livro1);

        // Revista (ItemDeAcervo)
        Revista revista1 = new Revista("R001", "Tecnologia Atual", 2024, "Editora X", 5, "ISSN-1234");
        sgb.cadastrarItem(revista1);
        System.out.println("Acervo Cadastrado: " + livro1.getTitulo() + " (Livro), " + revista1.getTitulo() + " (Revista).\n");

        // --- 4. Simulação de Empréstimos e Polimorfismo ---
        System.out.println("--- 🛒 Simulação de Empréstimos (Polimorfismo/RNs) ---");

        Emprestimo e1 = null; // Declarado fora do try para ser acessível depois

        try {
            // Empréstimo 1: Aluno
            e1 = sgb.realizarEmprestimo(aluno1.getId(), livro1.getCodigo());
            System.out.println("SUCESSO: Empréstimo " + e1.getIdEmprestimo() + " para " + aluno1.getNome() + " (Livro: " + livro1.getTitulo() + ")");
            System.out.println("Data Prevista de Devolução (Aluno - 7 dias): " + e1.getDataDevolucaoPrevista());
            System.out.println("Status Livro L001: " + livro1.isEmprestado() + " (RN1 - Disponibilidade)\n");

            // Empréstimo 2: Professor
            Emprestimo e2 = sgb.realizarEmprestimo(prof1.getId(), revista1.getCodigo());
            System.out.println("SUCESSO: Empréstimo " + e2.getIdEmprestimo() + " para " + prof1.getNome() + " (Revista: " + revista1.getTitulo() + ")");
            System.out.println("Data Prevista de Devolução (Prof. - 15 dias): " + e2.getDataDevolucaoPrevista() + "\n");

            // Tentativa de Empréstimo do Item JÁ Emprestado (RN1: Disponibilidade)
            System.out.println("Tentando emprestar o Livro L001 novamente (RN1)...");
            sgb.realizarEmprestimo(prof1.getId(), livro1.getCodigo());

        } catch (Exception e) {
            System.err.println("ERRO de Negócio (RN1): " + e.getMessage());
        }

        // --- 5. Simulação de Limite (RN2) ---
        System.out.println("\n--- 🛑 Simulação de Limite (RN2) ---");

        // Declarações fora do try/catch para garantir acesso
        Livro livro2 = new Livro("L002", "Design Patterns", 2018, "Gamma", "978-1111", 2);
        Livro livro3 = new Livro("L003", "Clean Code", 2008, "Martin", "978-2222", 1);
        Livro livro4 = new Livro("L004", "Refactoring", 2018, "Fowler", "978-3333", 1);
        sgb.cadastrarItem(livro2);
        sgb.cadastrarItem(livro3);
        sgb.cadastrarItem(livro4);

        try {
            // Empréstimos para atingir o limite (1 já foi feito, faltam 2)
            sgb.realizarEmprestimo(aluno1.getId(), livro2.getCodigo());
            sgb.realizarEmprestimo(aluno1.getId(), livro3.getCodigo());
            System.out.println(aluno1.getNome() + " atingiu seu limite de " + aluno1.getItensEmprestados().size() + " itens.");

            // Tentativa de Empréstimo além do limite (RN2)
            System.out.println("\nTentando emprestar o Livro L004 (RN2)...");
            sgb.realizarEmprestimo(aluno1.getId(), livro4.getCodigo());

        } catch (Exception e) {
            System.err.println("ERRO de Negócio (RN2): " + e.getMessage());
        }


        // --- 6. Simulação de Devolução com Multa (RN3 e RN4) ---
        System.out.println("\n--- 💰 Simulação de Multa (RN3/RN4) ---");

        try {
            // Garante que e1 foi criado (o que deve ser verdade se o teste RN1 funcionou)
            if (e1 == null) {
                System.err.println("Erro: Empréstimo E001 não foi criado para o teste de multa.");
                return;
            }

            // Simular que a data de devolução prevista venceu 10 dias atrás.
            Calendar calEmprestimo = Calendar.getInstance();
            calEmprestimo.add(Calendar.DAY_OF_YEAR, -10);
            e1.setDataDevolucaoPrevista(calEmprestimo.getTime());
            System.out.println("Prazo Vencido (Simulado): " + e1.getDataDevolucaoPrevista());

            // Devolução com Atraso (dataDevolucaoReal = hoje)
            System.out.println("Devolvendo E001 com atraso para gerar multa...");
            e1.finalizarEmprestimo(new Date());

            System.out.printf("Multa Calculada (RN3): R$ %.2f\n", e1.getMultaCobrada());
            System.out.println("Status de " + aluno1.getNome() + " após multa: " + aluno1.getStatus());

            // Tentativa de Empréstimo com multa pendente (RN4: Bloqueio)
            System.out.println("\nTentando empréstimo para " + aluno1.getNome() + " (RN4)...");
            sgb.realizarEmprestimo(aluno1.getId(), livro4.getCodigo());

        } catch (Exception e) {
            System.err.println("ERRO de Negócio (RN4 - Bloqueio por Multa): " + e.getMessage());
        }

        // --- 7. Teste de Encapsulamento ---
        System.out.println("\n--- 🔒 Teste de Encapsulamento ---");
        System.out.println("Nome atual do Professor: " + prof1.getNome());
        prof1.setNome("Dr. Bruno Carvalho");
        System.out.println("Nome após set: " + prof1.getNome());

        // --- 8. PERSISTÊNCIA (REQUISITO 2.3.1) ---
        // COMANDO ADICIONADO PARA SALVAR OS DADOS AO FIM DA EXECUÇÃO
        sgb.salvarDados();

        System.out.println("\n--- ✅ Testes de características e RNs concluídos. ---");
    }
}