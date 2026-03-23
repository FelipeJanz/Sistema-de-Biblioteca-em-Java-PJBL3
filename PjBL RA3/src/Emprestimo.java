import java.util.Date;
public class Emprestimo {

    private String idEmprestimo;
    private Usuario usuario;
    private ItemDeAcervo item;
    private Date dataEmprestimo;
    private Date dataDevolucaoPrevista;
    private Date dataDevolucaoReal;
    private double multaCobrada;

    //Construtor
    public Emprestimo(String idEmprestimo, Usuario usuario, ItemDeAcervo item) {
        this.idEmprestimo = idEmprestimo;
        this.usuario = usuario;
        this.item = item;
        this.dataEmprestimo = new Date();
        this.dataDevolucaoPrevista = usuario.calculaPrazoDevolucao();
        this.multaCobrada = 0.0;
        this.dataDevolucaoReal = null;
    }

    //Métodos

    //Multa
    public double calcularMulta(Date dataDevolucaoReal) {
        if (dataDevolucaoReal.after(this.dataDevolucaoPrevista)) {
            long diffEmMillis = dataDevolucaoReal.getTime() - this.dataDevolucaoPrevista.getTime();
            long diasAtraso = diffEmMillis / (1000 * 60 * 60 * 24);
            return diasAtraso * 1.00;
        }
        return 0.0;
    }

    public void finalizarEmprestimo(Date dataDevolucaoReal) {
        this.dataDevolucaoReal = dataDevolucaoReal;
        this.multaCobrada = calcularMulta(dataDevolucaoReal);

        this.item.devolver();

        if (this.multaCobrada > 0) {
            this.usuario.setStatus("Bloqueado");
        }
    }

    //Get Set
    public String getIdEmprestimo() {
        return idEmprestimo;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public ItemDeAcervo getItem() {
        return item;
    }
    public Date getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }
    public double getMultaCobrada() {
        return multaCobrada;
    }
    public Date getDataDevolucaoReal() {
        return dataDevolucaoReal;
    }
    public void setDataDevolucaoPrevista(Date dataDevolucaoPrevista) {
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }
    public void setDataEmprestimo(Date dataEmprestimo) {
        this.dataEmprestimo = dataEmprestimo;
    }
    public void setMultaCobrada(double multaCobrada) {
        this.multaCobrada = multaCobrada;
    }
    public void setDataDevolucaoReal(Date dataDevolucaoReal) {
        this.dataDevolucaoReal = dataDevolucaoReal;
    }
    public Date getDataEmprestimo() {
        return dataEmprestimo;
    }
}