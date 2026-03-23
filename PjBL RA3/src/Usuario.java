import java.util.List;
import java.util.Date;
import java.util.ArrayList;
public class Usuario {

    //Atributos
    private String id;
    private String nome;
    private String endereco;
    private String status;
    private List<Emprestimo> itensEmprestados;

    //Construtor
    public Usuario(String id, String nome, String endereco) {
        this.id = id;
        this.nome = nome;
        this.endereco = endereco;
        this.status = "Ativo";
        this.itensEmprestados = new ArrayList<>();
    }

    //Métodos genéricos
    public boolean isAptoParaEmprestimo() {
        return true;
    }
    public Date calculaPrazoDevolucao() {
        return new Date();
    }
    public void adicionarEmprestimo(Emprestimo emprestimor) {
        this.itensEmprestados.add(emprestimor);
    }

    //Get Set
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }
    public String getEndereco() {
        return endereco;
    }
    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public List<Emprestimo> getItensEmprestados() {
        return itensEmprestados;
    }
    public void setItensEmprestados(List<Emprestimo> itensEmprestados) {
        this.itensEmprestados = itensEmprestados;
    }
}