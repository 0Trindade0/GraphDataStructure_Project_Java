import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;

public class grafoRedeTest {

//  private final int numVertices;
//  private final LinkedList<Integer>[] listaAdjacencia;
//
//  public BuscaProfundidade(int numVertices) {
//    this.numVertices = numVertices;
//    listaAdjacencia = new LinkedList[numVertices];
//    for (int i = 0; i < numVertices; i++) {
//      listaAdjacencia[i] = new LinkedList<>();
//    }
//  }
//
//  static void main(String[] args) {
//    BuscaProfundidade graph = new BuscaProfundidade(9);
//
//    graph.adicionarArestas(0, 2);
//    graph.adicionarArestas(0, 1);
//    graph.adicionarArestas(1, 3);
//    graph.adicionarArestas(2, 3);
//    graph.adicionarArestas(2, 5);
//    graph.adicionarArestas(3, 4);
//    graph.adicionarArestas(3, 6);
//    graph.adicionarArestas(7, 3);
//    graph.adicionarArestas(8, 7);
//
//    System.out.println("Busca em Profundidade (Ordem de visitação):");
//    for (Integer vertice : graph.buscaProfundidadeGrafo(0)) {
//      System.out.print("| " + vertice + " ");
//    }
//    System.out.println("|");
//  }
//
//  public void adicionarArestas(int verticeOrigem, int verticeDestino) {
//    listaAdjacencia[verticeOrigem].add(verticeDestino);
//  }
//
//  public LinkedHashSet<Integer> buscaProfundidadeGrafo(int verticeInicial) {
//
//    LinkedHashSet<Integer> verticesVisitado = new LinkedHashSet<>();
//    Stack<Integer> pilhaPercurso = new Stack<>();
//
//    pilhaPercurso.push(verticeInicial);
//
//    while (!pilhaPercurso.isEmpty()) {
//
//      int verticeAtual = pilhaPercurso.pop();
//
//      if (!verticesVisitado.contains(verticeAtual)) {
//        verticesVisitado.add(verticeAtual);
//
//        // para manter a ordem do DFS tradicional,
//        // varremos a lista de adjacência de trás para frente.
//        for (int i = listaAdjacencia[verticeAtual].size() - 1; i >= 0; i--) {
//          int verticeAdjacente = listaAdjacencia[verticeAtual].get(i);
//          if (!verticesVisitado.contains(verticeAdjacente)) {
//            pilhaPercurso.push(verticeAdjacente);
//          }
//        }
//      }
//    }
//    return verticesVisitado;
//  }
//
//
//
//  public class BuscaLargura {
//    private final int numVertices;
//    private final LinkedList<Integer>[] listaAdjacencia;
//
//    public BuscaLargura(int numVertices) {
//      this.numVertices = numVertices;
//      listaAdjacencia = new LinkedList[numVertices];
//      for (int i = 0; i < numVertices; i++) {
//        listaAdjacencia[i] = new LinkedList<>();
//      }
//    }
//
//    static void main(String[] args) {
//      BuscaLargura graph = new BuscaLargura(9);
//
//      graph.adicionarArestas(0, 2);
//      graph.adicionarArestas(0, 1);
//      graph.adicionarArestas(1, 3);
//      graph.adicionarArestas(2, 3);
//      graph.adicionarArestas(2, 5);
//      graph.adicionarArestas(3, 4);
//      graph.adicionarArestas(3, 6);
//      graph.adicionarArestas(7, 3);
//      graph.adicionarArestas(8, 7);
//
//      System.out.println("Busca em Largura (Ordem por níveis):");
//
//      for (Integer vertice : graph.buscaLarguraGrafo(0)) {
//        System.out.print("| " + vertice + " ");
//      }
//      System.out.println("|");
//    }
//
//    public void adicionarArestas(int verticeOrigem, int verticeDestino) {
//      listaAdjacencia[verticeOrigem].add(verticeDestino);
//    }
//
//    public LinkedHashSet<Integer> buscaLarguraGrafo(int verticeInicial) {
//
//      LinkedHashSet<Integer> verticesVisitado = new LinkedHashSet<>();
//      Queue<Integer> filaPercurso = new LinkedList<>();
//
//      verticesVisitado.add(verticeInicial);
//      filaPercurso.add(verticeInicial);
//
//      while (!filaPercurso.isEmpty()) {
//        int verticeAtual = filaPercurso.poll();
//
//        for (int verticeAdjacente : listaAdjacencia[verticeAtual]) {
//          if (!verticesVisitado.contains(verticeAdjacente)) {
//            verticesVisitado.add(verticeAdjacente);
//            filaPercurso.add(verticeAdjacente);
//          }
//        }
//      }
//      return verticesVisitado;
//    }
//
//  }

}
