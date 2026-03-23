import java.util.Date;
import java.util.Calendar;
public class Aluno extends Usuario {

    //Métodos
    private String matricula;
    private String curso;
    private final int limiteEmprestimo = 3;

    //Construtor
    public Aluno(String id, String nome, String endereco, String matricula, String curso) {
        super(id, nome, endereco);
        this.matricula = matricula;
        this.curso = curso;
    }

    //Sobreescrita de metodo
    @Override
    public Date calculaPrazoDevolucao() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 7);
        return cal.getTime();
    }

    //
    @Override
    public boolean isAptoParaEmprestimo() {
        if (!getStatus().equals("Ativo")) {
            return false;
        }
        return getItensEmprestados().size() < this.limiteEmprestimo;
    }


    //Get set
    public String getMatricula() {
        return matricula;
    }
    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }
    public String getCurso() {
        return curso;
    }
    public void setCurso(String curso) {
        this.curso = curso;
    }
    public int getLimiteEmprestimo() {
        return limiteEmprestimo;
    }
}