import org.graphstream.graph.*;
import org.graphstream.graph.implementations.*;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerListener;
import org.graphstream.ui.view.ViewerPipe;

public class GrafoInterativo implements ViewerListener {
  // Variável para controlar o loop de eventos
  private boolean rodando = true;
  private Graph grafo;

  public static void main(String[] args) {
    System.setProperty("org.graphstream.ui", "swing");
    new GrafoInterativo().iniciar();
  }

  public void iniciar() {
    grafo = new SingleGraph("Grafo Interativo");

    // CSS básico para estilizar o grafo (tamanho, cores e rótulos)
    String estiloCSS =
        "node {" +
            "   size: 30px;" +
            "   fill-color: #4CAF50;" + // Verde padrão (Ativo)
            "   text-alignment: center;" +
            "   text-size: 16px;" +
            "}" +
            "node.desativado {" +
            "   fill-color: #757575;" + // Cinza (Desativado)
            "}" +
            "edge {" +
            "   size: 2px;" +
            "   fill-color: #333;" +
            "}";
    grafo.setAttribute("ui.stylesheet", estiloCSS);

    // Criando alguns nós e conexões
    grafo.addNode("A").setAttribute("ui.label", "A");
    grafo.addNode("B").setAttribute("ui.label", "B");
    grafo.addNode("C").setAttribute("ui.label", "C");

    grafo.addEdge("AB", "A", "B");
    grafo.addEdge("BC", "B", "C");
    grafo.addEdge("CA", "C", "A");

    // Configurando o Viewer para capturar eventos do mouse
    Viewer viewer = grafo.display();
    viewer.setCloseFramePolicy(Viewer.CloseFramePolicy.EXIT);

    // O Pipe conecta a tela de visualização ao nosso código (ViewerListener)
    ViewerPipe deVisualizacaoParaCodigo = viewer.newViewerPipe();
    deVisualizacaoParaCodigo.addViewerListener(this);

    // Loop necessário para o Swing enviar os cliques de volta para o Java
    while (rodando) {
      deVisualizacaoParaCodigo.pump();
      try {
        Thread.sleep(10); // Evita uso excessivo de processador
      } catch (InterruptedException e) {
        e.printStackTrace();
      }
    }
  }

  // --- MÉTODOS DO VIEWERLISTENER (Interatividade) ---

  @Override
  public void buttonPushed(String idNo) {
    Node no = grafo.getNode(idNo);

    if (no.hasAttribute("ui.class") && no.getAttribute("ui.class").equals("desativado")) {
      no.removeAttribute("ui.class");
      System.out.println("Nó " + idNo + " ATIVADO.");
    } else {
      no.setAttribute("ui.class", "desativado");
      System.out.println("Nó " + idNo + " DESATIVADO.");
    }
  }

  @Override
  public void buttonReleased(String idNo) {
    // Disparado quando você solta o clique do mouse
  }

  @Override
  public void viewClosed(String viewName) {
    rodando = false;
  }

  // NOVOS MÉTODOS OBRIGATÓRIOS NA VERSÃO 2.0:

  @Override
  public void mouseOver(String idNo) {
    // Disparado quando o ponteiro do mouse passa por cima de um nó
  }

  @Override
  public void mouseLeft(String idNo) {
    // Disparado quando o ponteiro do mouse sai de cima de um nó
  }


}