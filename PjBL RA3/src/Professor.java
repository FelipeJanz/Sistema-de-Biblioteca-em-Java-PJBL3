import java.util.Date;
import java.util.Calendar;
public class Professor extends Usuario {

    //Atributos
    private String siape;
    private String departamento;
    private final int limiteEmprestimo = 5;

    //Construtor
    public Professor(String id, String nome, String endereco, String siape, String departamento) {
        super(id, nome, endereco); // Chama o construtor da classe base
        this.siape = siape;
        this.departamento = departamento;
    }

    //Sobreescrita de metodo
    @Override
    public Date calculaPrazoDevolucao() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, 15);
        return cal.getTime();
    }

    @Override
    public boolean isAptoParaEmprestimo() {
        if (!getStatus().equals("Ativo")) {
            return false;
        }
        return getItensEmprestados().size() < this.limiteEmprestimo;
    }

    //Get Set
    public String getSiape() {
        return siape;
    }
    public void setSiape(String siape) {
        this.siape = siape;
    }
    public String getDepartamento() {
        return departamento;
    }
    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }
    public int getLimiteEmprestimo() {
        return limiteEmprestimo;
    }
}