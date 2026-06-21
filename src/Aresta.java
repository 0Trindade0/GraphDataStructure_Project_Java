public class Aresta {

  private int idDestino;
  private int custo; //LATÊNCIA DADA EM MILISSEGUNDOS

  public Aresta(int idDestino, int custo) {
    this.idDestino = idDestino;
    this.custo = custo;
  }

  public int getIdDestino() {
    return idDestino;
  }

  public int getCusto() {
    return custo;
  }

  public void setCusto(int custo) {
    this.custo = custo;
  }

  @Override
  public String toString(){
    return """
        | Id: %d | Custo: %d |
        """.formatted(this.idDestino,this.custo);
  }

}
