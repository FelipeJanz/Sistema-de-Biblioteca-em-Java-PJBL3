import java.util.List;
import java.util.ArrayList;
import java.util.Date;
import java.io.*;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.stream.Collectors;

/**
 * Classe principal que gerencia o sistema, agregando listas de usuários,
 * itens e empréstimos. Inclui a lógica de persistência e regras de negócio.
 */
public class SistemaBiblioteca {

    private List<Usuario> listaUsuarios;
    private List<ItemDeAcervo> acervo;
    private List<Emprestimo> historicoEmprestimos;

    // Nomes dos arquivos de persistência
    private static final String USUARIOS_FILE = "usuarios.txt";
    private static final String ACERVO_FILE = "acervo.txt";
    private static final String EMPRESTIMOS_FILE = "emprestimos.txt";

    // Separador para o formato ROTULO:VALOR| (Melhora a legibilidade)
    private static final String SEPARATOR = "|";
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    // Construtor
    public SistemaBiblioteca() {
        this.listaUsuarios = new ArrayList<>();
        this.acervo = new ArrayList<>();
        this.historicoEmprestimos = new ArrayList<>();
        // Tenta carregar os dados ao iniciar (Funcionalidade 2.3.1)
        carregarDados();
    }

    // --- Métodos de Busca (Corrigem o erro "item is null") ---

    private Usuario buscarUsuario(String id) {
        for (Usuario u : listaUsuarios) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null; // Retorna null se não encontrar
    }

    private ItemDeAcervo buscarItem(String codigo) {
        for (ItemDeAcervo item : acervo) {
            if (item.getCodigo().equals(codigo)) {
                return item;
            }
        }
        return null; // Retorna null se não encontrar
    }

    // --- Métodos de Cadastro (Funcionalidade 2.1.1) ---

    public void cadastrarUsuario(Usuario usuario) {
        if (buscarUsuario(usuario.getId()) == null) {
            this.listaUsuarios.add(usuario);
        }
    }

    public void cadastrarItem(ItemDeAcervo item) {
        if (buscarItem(item.getCodigo()) == null) {
            this.acervo.add(item);
        }
    }

    // --- Métodos Chave de Negócio ---

    /**
     * Contém a lógica central para realizar um empréstimo.
     * Verifica RN1 (Disponibilidade), RN2 (Limite), RN4 (Bloqueio).
     */
    public Emprestimo realizarEmprestimo(String idUsuario, String codItem) throws Exception {
        // 1. Buscar usuário
        Usuario usuario = buscarUsuario(idUsuario);
        if (usuario == null) {
            throw new Exception("Usuário não encontrado.");
        }

        // 2. Buscar item
        ItemDeAcervo item = buscarItem(codItem);
        if (item == null) {
            throw new Exception("Item não encontrado.");
        }

        // 3. Validar RN1 (Disponibilidade)
        if (item.isEmprestado()) {
            throw new Exception("Item indisponível (RN1).");
        }

        // 4. Validar RN2 e RN4 (Usuário Apto)
        // O método isAptoParaEmprestimo() já verifica limite e status de bloqueio
        if (!usuario.isAptoParaEmprestimo()) {
            throw new Exception("Usuário não apto para empréstimo (Limite/Bloqueio - RN2/RN4).");
        }

        // 5. Criar o Empréstimo
        // Garante que o ID do empréstimo é único e sequencial
        String novoIdEmprestimo = "E" + (historicoEmprestimos.stream().count() + 1);
        Emprestimo emprestimo = new Emprestimo(novoIdEmprestimo, usuario, item);

        // 6. Atualizar status
        item.emprestar();
        usuario.adicionarEmprestimo(emprestimo);
        this.historicoEmprestimos.add(emprestimo);

        return emprestimo;
    }

    /**
     * Realiza a devolução de um item. (RF3)
     */
    public void realizarDevolucao(String idEmprestimo) throws Exception {
        Emprestimo emprestimo = null;
        for(Emprestimo e : historicoEmprestimos) {
            if (e.getIdEmprestimo().equals(idEmprestimo) && e.getDataDevolucaoReal() == null) {
                emprestimo = e;
                break;
            }
        }

        if (emprestimo == null) {
            throw new Exception("Empréstimo não encontrado ou já devolvido.");
        }

        // Finalizar e calcular multa (RN3, RN4)
        emprestimo.finalizarEmprestimo(new Date());
    }

    // --- Métodos de Persistência Otimizados para Leitura (Funcionalidade 2.3.1) ---

    /**
     * Salva os dados do sistema em arquivos de texto com formato legível (ROTULO:VALOR|).
     */
    public void salvarDados() {
        salvarUsuarios();
        salvarAcervo();
        salvarEmprestimos();
        System.out.println("Dados salvos com sucesso.");
    }

    private void salvarUsuarios() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USUARIOS_FILE))) {
            for (Usuario u : listaUsuarios) {
                StringBuilder sb = new StringBuilder();

                // Campos Comuns de Usuario
                String tipo = (u instanceof Aluno) ? "ALUNO" : "PROFESSOR";
                sb.append("TIPO:").append(tipo).append(SEPARATOR);
                sb.append("ID:").append(u.getId()).append(SEPARATOR);
                sb.append("NOME:").append(u.getNome()).append(SEPARATOR);
                sb.append("ENDERECO:").append(u.getEndereco()).append(SEPARATOR);
                sb.append("STATUS:").append(u.getStatus());

                // Campos Específicos (Herança)
                if (u instanceof Aluno) {
                    Aluno a = (Aluno) u;
                    sb.append(SEPARATOR).append("MATRICULA:").append(a.getMatricula());
                    sb.append(SEPARATOR).append("CURSO:").append(a.getCurso());
                } else if (u instanceof Professor) {
                    Professor p = (Professor) u;
                    sb.append(SEPARATOR).append("SIAPE:").append(p.getSiape());
                    sb.append(SEPARATOR).append("DEPARTAMENTO:").append(p.getDepartamento());
                }
                pw.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar usuários: " + e.getMessage());
        }
    }

    private void salvarAcervo() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ACERVO_FILE))) {
            for (ItemDeAcervo item : acervo) {
                StringBuilder sb = new StringBuilder();

                // Campos Comuns de ItemDeAcervo
                String tipo = (item instanceof Livro) ? "LIVRO" : "REVISTA";
                sb.append("TIPO:").append(tipo).append(SEPARATOR);
                sb.append("CODIGO:").append(item.getCodigo()).append(SEPARATOR);
                sb.append("TITULO:").append(item.getTitulo()).append(SEPARATOR);
                sb.append("ANO:").append(item.getAnoPublicacao()).append(SEPARATOR);
                sb.append("EMPRESTADO:").append(item.isEmprestado());

                // Campos Específicos (Herança)
                if (item instanceof Livro) {
                    Livro l = (Livro) item;
                    sb.append(SEPARATOR).append("AUTOR:").append(l.getAutor());
                    sb.append(SEPARATOR).append("ISBN:").append(l.getIsbn());
                    sb.append(SEPARATOR).append("EDICAO:").append(l.getEdicao());
                } else if (item instanceof Revista) {
                    Revista r = (Revista) item;
                    sb.append(SEPARATOR).append("EDITORA:").append(r.getEditora());
                    sb.append(SEPARATOR).append("VOLUME:").append(r.getVolume());
                    sb.append(SEPARATOR).append("ISSN:").append(r.getIssn());
                }
                pw.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar acervo: " + e.getMessage());
        }
    }

    private void salvarEmprestimos() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(EMPRESTIMOS_FILE))) {
            for (Emprestimo e : historicoEmprestimos) {
                // Datas formatadas
                String dataEmprestimo = dateFormat.format(e.getDataEmprestimo());
                String dataPrevista = dateFormat.format(e.getDataDevolucaoPrevista());
                String dataReal = (e.getDataDevolucaoReal() != null) ? dateFormat.format(e.getDataDevolucaoReal()) : "NULL";

                // Formato legível: ID:E1|USUARIO:U001|ITEM:L001|...
                StringBuilder sb = new StringBuilder();
                sb.append("ID:").append(e.getIdEmprestimo()).append(SEPARATOR);
                sb.append("USUARIO:").append(e.getUsuario().getId()).append(SEPARATOR);
                sb.append("ITEM:").append(e.getItem().getCodigo()).append(SEPARATOR);
                sb.append("DATA_EMP:").append(dataEmprestimo).append(SEPARATOR);
                sb.append("DATA_PREV:").append(dataPrevista).append(SEPARATOR);
                sb.append("DATA_REAL:").append(dataReal).append(SEPARATOR);
                sb.append("MULTA:").append(e.getMultaCobrada());

                pw.println(sb.toString());
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar empréstimos: " + e.getMessage());
        }
    }


    /**
     * Carrega os dados do sistema a partir dos arquivos de texto.
     */
    public void carregarDados() {
        listaUsuarios.clear();
        acervo.clear();
        historicoEmprestimos.clear();

        carregarUsuarios();
        carregarAcervo();
        carregarEmprestimos(); // Carrega por último para re-associar
        System.out.println("Dados carregados (se arquivos existirem).");
    }

    // Função auxiliar para extrair o valor de um campo rotulado (ex: "ID:U001" -> "U001")
    private String extrairValor(String rotuloCampo, String linha) {
        String[] partes = linha.split("\\" + SEPARATOR); // Usa o SEPARATOR (pipe |)
        String prefixo = rotuloCampo + ":";
        for (String parte : partes) {
            if (parte.startsWith(prefixo)) {
                return parte.substring(prefixo.length());
            }
        }
        return null;
    }

    private void carregarUsuarios() {
        try (BufferedReader br = new BufferedReader(new FileReader(USUARIOS_FILE))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String tipo = extrairValor("TIPO", linha);
                String id = extrairValor("ID", linha);
                String nome = extrairValor("NOME", linha);
                String endereco = extrairValor("ENDERECO", linha);
                String status = extrairValor("STATUS", linha);

                Usuario u = null;
                if ("ALUNO".equals(tipo)) {
                    String matricula = extrairValor("MATRICULA", linha);
                    String curso = extrairValor("CURSO", linha);
                    u = new Aluno(id, nome, endereco, matricula, curso);
                } else if ("PROFESSOR".equals(tipo)) {
                    String siape = extrairValor("SIAPE", linha);
                    String departamento = extrairValor("DEPARTAMENTO", linha);
                    u = new Professor(id, nome, endereco, siape, departamento);
                }

                if (u != null) {
                    u.setStatus(status); // Restaura o status (Ativo/Bloqueado)
                    listaUsuarios.add(u);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de usuários não encontrado. Iniciando vazio.");
        } catch (IOException e) {
            System.err.println("Erro ao carregar usuários: " + e.getMessage());
        }
    }

    private void carregarAcervo() {
        try (BufferedReader br = new BufferedReader(new FileReader(ACERVO_FILE))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String tipo = extrairValor("TIPO", linha);
                String codigo = extrairValor("CODIGO", linha);
                String titulo = extrairValor("TITULO", linha);
                int ano = Integer.parseInt(extrairValor("ANO", linha));
                boolean isEmprestado = Boolean.parseBoolean(extrairValor("EMPRESTADO", linha));

                ItemDeAcervo item = null;
                if ("LIVRO".equals(tipo)) {
                    String autor = extrairValor("AUTOR", linha);
                    String isbn = extrairValor("ISBN", linha);
                    int edicao = Integer.parseInt(extrairValor("EDICAO", linha));
                    item = new Livro(codigo, titulo, ano, autor, isbn, edicao);
                } else if ("REVISTA".equals(tipo)) {
                    String editora = extrairValor("EDITORA", linha);
                    int volume = Integer.parseInt(extrairValor("VOLUME", linha));
                    String issn = extrairValor("ISSN", linha);
                    item = new Revista(codigo, titulo, ano, editora, volume, issn);
                }

                if (item != null) {
                    item.setEmprestado(isEmprestado); // Restaura o status de empréstimo
                    acervo.add(item);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de acervo não encontrado. Iniciando vazio.");
        } catch (IOException | NumberFormatException e) {
            System.err.println("Erro ao carregar acervo: " + e.getMessage());
        }
    }

    private void carregarEmprestimos() {
        try (BufferedReader br = new BufferedReader(new FileReader(EMPRESTIMOS_FILE))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String idEmprestimo = extrairValor("ID", linha);
                String idUsuario = extrairValor("USUARIO", linha);
                String codItem = extrairValor("ITEM", linha);

                Date dataEmprestimo = dateFormat.parse(extrairValor("DATA_EMP", linha));
                Date dataPrevista = dateFormat.parse(extrairValor("DATA_PREV", linha));

                String dataRealString = extrairValor("DATA_REAL", linha);
                Date dataReal = "NULL".equals(dataRealString) ? null : dateFormat.parse(dataRealString);

                double multa = Double.parseDouble(extrairValor("MULTA", linha));

                Usuario usuario = buscarUsuario(idUsuario);
                ItemDeAcervo item = buscarItem(codItem);

                if (usuario != null && item != null) {
                    // Reconstroi o objeto Emprestimo
                    Emprestimo e = new Emprestimo(idEmprestimo, usuario, item);

                    // Sobrescreve as datas e multa com os dados do arquivo
                    e.setDataEmprestimo(dataEmprestimo);
                    e.setDataDevolucaoPrevista(dataPrevista);
                    e.setDataDevolucaoReal(dataReal);
                    e.setMultaCobrada(multa);

                    historicoEmprestimos.add(e);
                    usuario.adicionarEmprestimo(e);
                }
            }
        } catch (FileNotFoundException e) {
            System.out.println("Arquivo de empréstimos não encontrado. Iniciando vazio.");
        } catch (IOException | ParseException | NumberFormatException e) {
            System.err.println("Erro ao carregar empréstimos: " + e.getMessage());
        }
    }

    // --- Getters (mantidos) ---

    public List<Usuario> getListaUsuarios() {
        return listaUsuarios;
    }

    public List<ItemDeAcervo> getAcervo() {
        return acervo;
    }

    public List<Emprestimo> getHistoricoEmprestimos() {
        return historicoEmprestimos;
    }
}