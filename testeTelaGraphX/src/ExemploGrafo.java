import org.graphstream.graph.*;
import org.graphstream.graph.implementations.*;
import org.graphstream.ui.view.Viewer;
import org.graphstream.ui.view.ViewerListener;
import org.graphstream.ui.view.ViewerPipe;

public class ExemploGrafo {
  public static void main(String[] args) {
    // Configura o renderizador para a versão mais atual
    System.setProperty("org.graphstream.ui", "swing");

    Graph graph = new SingleGraph("Tutorial");

    // Adiciona os nós (vértices)
    graph.addNode("A");
    graph.addNode("B");
    graph.addNode("C");

    // Adiciona as arestas (conexões)
    graph.addEdge("AB", "A", "B");
    graph.addEdge("BC", "B", "C");
    graph.addEdge("CA", "C", "A");

    // Estilização básica (opcional)
    graph.getNode("A").setAttribute("ui.label", "Nó A");
    graph.getNode("B").setAttribute("ui.label", "Nó B");
    graph.getNode("C").setAttribute("ui.label", "Nó C");

    // Abre a tela automaticamente com o grafo interpretado
    graph.display();
  }
}
