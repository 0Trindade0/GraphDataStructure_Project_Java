
import java.util.LinkedList;

public class Servidor {

  private int codigo;
  private String nome;
  private boolean estado;


  public Servidor(int codigo,String nome) {
    this.codigo = codigo;
    this.nome = nome;
    this.estado = true;
  }

  public int getCodigo() {
    return codigo;
  }

  public String getNome() {
    return nome;
  }

  public void setNome(String nome) {
    this.nome = nome;
  }

  public boolean getEstado() {
    return estado;
  }

  public void setEstado(boolean estado) {
    this.estado = estado;
  }

  @Override
  public String toString(){
    String estado;

    if (this.estado){
      estado = "Ativado";
    }else estado = "Desativado";

    return """
        Código: %d
        Nome: %s
        Estado: %s
        """.formatted(this.codigo,this.nome,estado);
  }

}
