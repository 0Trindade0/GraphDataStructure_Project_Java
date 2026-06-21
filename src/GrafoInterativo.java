import org.graphstream.graph.*;
import org.graphstream.graph.implementations.*;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerListener;
import org.graphstream.ui.view.ViewerPipe;

import java.util.LinkedHashSet;

public class GrafoInterativo implements ViewerListener {
  // Variável para controlar o loop de eventos
  private boolean rodando = true;

  private Graph grafoVisual;
  private GrafoRede rede;


  private void inicializarServidor() { // TODO PROCEDIMENTO PARA INICIALIZAÇÃO (TESTE) PARA TESTE DA REDE - LEMBAR DE
    // TODO REMOVER!!!

    rede = new GrafoRede();

    Servidor servidor1 = new Servidor(1589,"Servidor1");
    Servidor servidor2 = new Servidor(549,"Servidor2");
    Servidor servidor3 = new Servidor(547,"Servidor3");
    Servidor servidor4 = new Servidor(998,"Servidor4");
    Servidor servidor5 = new Servidor(478,"Servidor5");
    Servidor servidor6 = new Servidor(587,"Servidor6");
    Servidor servidor7 = new Servidor(441,"Servidor7");
    Servidor servidor8 = new Servidor(369,"Servidor8");
    Servidor servidor9 = new Servidor(4879,"Servidor9");
    Servidor servidor10 = new Servidor(4267,"Servidor10");

    rede.adicionarServidor(servidor1);
    rede.adicionarServidor(servidor2);
    rede.adicionarServidor(servidor3);
    rede.adicionarServidor(servidor4);
    rede.adicionarServidor(servidor5);
    rede.adicionarServidor(servidor6);
    rede.adicionarServidor(servidor7);
    rede.adicionarServidor(servidor8);
    rede.adicionarServidor(servidor9);
    rede.adicionarServidor(servidor10);


    rede.conectarServidores(1589,549,50);
    rede.conectarServidores(1589,547,30);
    rede.conectarServidores(1589,998,20);


    rede.conectarServidores(549,478,15);
    rede.conectarServidores(549,587,25);

    rede.conectarServidores(547,441,10);
    rede.conectarServidores(547,4879,40);

    rede.conectarServidores(998,369,35);
    rede.conectarServidores(998,4267,50);


    rede.conectarServidores(478,587,5);
    rede.conectarServidores(587,441,12);
    rede.conectarServidores(441,369,18);

    rede.conectarServidores(369,4879,8);
    rede.conectarServidores(4879,4267,7);


    rede.conectarServidores(478,998,45);
    rede.conectarServidores(549,369,60);
    rede.conectarServidores(587,4267,22);
  }

  public static void main(String[] args) {
    System.setProperty("org.graphstream.ui", "swing");
    new GrafoInterativo().iniciar();
  }

  public void iniciar() {

    //rede = new GrafoRede(); // TODO DESCOMENTAR DEPOS DOS TESTES
    inicializarServidor();// TODO REMOVER!!!

    grafoVisual=new SingleGraph("Rede de Computadores");

    configurarEstilo();

    carregarRedeNoVisual();

    Viewer viewer =grafoVisual.display();

    viewer.setCloseFramePolicy(Viewer.CloseFramePolicy.EXIT);

    ViewerPipe pipe =viewer.newViewerPipe();

    pipe.addViewerListener(this);

    while (rodando) {

      pipe.pump();

      try {
        Thread.sleep(10);
      }
      catch (InterruptedException e) {
        e.printStackTrace();
      }
    }
  }

  private void carregarRedeNoVisual() {

    grafoVisual.clear();

    for (Servidor servidor :rede.getMapaServidores().values()) {

      String id =String.valueOf(servidor.getCodigo());

      Node no =grafoVisual.addNode(id);

      no.setAttribute("ui.label",servidor.getNome());

      if (!servidor.getEstado()) {
        no.setAttribute("ui.class","desativado");
      }
    }

    for (Integer origem :rede.getListasAdjacencias().keySet()) {

      for (Aresta aresta :rede.getListasAdjacencias()
              .get(origem)) {

        int destino =aresta.getIdDestino();

        if (origem > destino) {
          continue;
        }

        String idAresta =origem + "-" + destino;

        if (grafoVisual.getEdge(idAresta)== null) {

          Edge edge =grafoVisual.addEdge(idAresta,String.valueOf(origem),String.valueOf(destino));

          edge.setAttribute("ui.label",aresta.getCusto()+ " ms");
        }
      }
    }
  }

  @Override
  public void viewClosed(String s) {

  }

  @Override
  public void buttonPushed(String idNo) {

    int codigo =Integer.parseInt(idNo);

    Servidor servidor =rede.getServidor(codigo);

    servidor.setEstado(!servidor.getEstado());

    Node no =grafoVisual.getNode(idNo);

    if (servidor.getEstado()) {

      no.removeAttribute("ui.class");

      System.out.println("Servidor "+ codigo+ " ativado.");

    } else {

      no.setAttribute("ui.class","desativado");

      System.out.println("Servidor "+ codigo+ " desativado.");
    }
  }

  @Override
  public void buttonReleased(String s) {

  }

  @Override
  public void mouseOver(String idNo) {

    Servidor servidor =rede.getServidor(Integer.parseInt(idNo));

    System.out.println("Código: "+ servidor.getCodigo());

    System.out.println("Nome: "+ servidor.getNome());

    System.out.println("Estado: "+ servidor.getEstado());
  }

  @Override
  public void mouseLeft(String s) {

  }

  public void destacarBuscaLargura(int codigoInicial) {

    limparDestaques();

    LinkedHashSet<Servidor> visitados =rede.buscaLarguraGrafo(codigoInicial);

    for (Servidor servidor :visitados) {

      Node no =grafoVisual.getNode(String.valueOf(servidor.getCodigo()));

      no.setAttribute("ui.class","largura");
    }
  }

  public void destacarBuscaProfundidade(int codigoInicial) {

    limparDestaques();

    LinkedHashSet<Servidor> visitados =rede.buscaProfundidadeGrafo(codigoInicial);

    for (Servidor servidor :visitados) {

      Node no =grafoVisual.getNode(String.valueOf(servidor.getCodigo()));
      no.setAttribute("ui.class","profundidade");
    }
  }

  public void destacarDijkstra(int origem,int destino) {

    limparDestaques();

    GrafoRede.ResultadoDijkstra resultado =rede.buscaDijkstra(origem,destino);

    if (!resultado.encontrado()) {

      System.out.println("Caminho inexistente.");
      return;
    }

    for (Servidor servidor :resultado.caminho()) {
      Node no =grafoVisual.getNode(String.valueOf(servidor.getCodigo()));
      no.setAttribute("ui.class","caminho");
    }

    System.out.println("Custo total: "+ resultado.custoTotal()+ " ms");
  }

  private void limparDestaques() {

    for (Node no : grafoVisual) {

      if (no.hasAttribute("ui.class")) {

        String classe= no.getAttribute("ui.class").toString();

        if (!"desativado".equals(classe)) {

          no.removeAttribute("ui.class");
        }
      }
    }
  }

  private void configurarEstilo() {

    String estiloCSS =
        "node {" +
            "   size: 30px;" +
            "   fill-color: #4CAF50;" +
            "   text-alignment: center;" +
            "   text-size: 16px;" +
            "}" +

            "node.desativado {" +
            "   fill-color: #757575;" +
            "}" +

            "node.largura {" +
            "   fill-color: yellow;" +
            "}" +

            "node.profundidade {" +
            "   fill-color: orange;" +
            "}" +

            "node.caminho {" +
            "   fill-color: blue;" +
            "}" +

            "edge {" +
            "   size: 2px;" +
            "   fill-color: #333;" +
            "}" +

            "edge.caminho {" +
            "   fill-color: blue;" +
            "   size: 4px;" +
            "}";

    grafoVisual.setAttribute("ui.stylesheet",estiloCSS);
  }

}
