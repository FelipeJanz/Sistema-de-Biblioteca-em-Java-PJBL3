public abstract class ItemDeAcervo {

    //Atributos
    private String codigo;
    private String titulo;
    private int anoPublicacao;
    private boolean isEmprestado;

    // Construtor
    public ItemDeAcervo(String codigo, String titulo, int anoPublicacao) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.anoPublicacao = anoPublicacao;
        this.isEmprestado = false;
    }

    //métodos
    public void emprestar() { // [cite: 23]
        this.isEmprestado = true;
    }
    public void devolver() { // [cite: 23]
        this.isEmprestado = false;
    }

    //Get Set
    public String getCodigo() {
        return codigo;
    }
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }
    public String getTitulo() {
        return titulo;
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
    public int getAnoPublicacao() {
        return anoPublicacao;
    }
    public void setAnoPublicacao(int anoPublicacao) {
        this.anoPublicacao = anoPublicacao;
    }
    public boolean isEmprestado() {
        return isEmprestado;
    }
    public void setEmprestado(boolean isEmprestado) {
        this.isEmprestado = isEmprestado;
    }
}