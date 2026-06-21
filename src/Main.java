//  ATIVIDADE PRÁTICA 4 - GRAFOS - REDE DE COMPUTADORES COM ALGORITMO DE DIJKSTRA
//  Participantes:
//      Adriam Silva de Jesus  | HT3054314
//      Pedro Henrique Trindade | HT3050416
//  Link para o vídeo: TODO

import java.util.LinkedHashSet;
import java.util.Scanner;

public class Main {

  GrafoRede redeServidores = new GrafoRede();
  Scanner leitura = new Scanner(System.in);

  // ------------------------------------------------------------------ //
  //  Ponto de entrada
  // ------------------------------------------------------------------ //

  void main() {
    inicializarServidor();

    do {
      int opcao = lerInteiro(leitura, """
                    \n╔══════════════════════════╗
                    ║   REDE DE COMPUTADORES   ║
                    ╠══════════════════════════╣
                    ║  1. Adicionar servidor   ║
                    ║  2. Remover servidor     ║
                    ║  3. Conectar servidores  ║
                    ║  4. Desconectar servid.  ║
                    ║  5. BFS (terminal)       ║
                    ║  6. DFS (terminal)       ║
                    ║  7. Dijkstra (terminal)  ║
                    ║  8. Estatísticas         ║
                    ║  9. Abrir visualização   ║
                    ║  0. Sair                 ║
                    ╚══════════════════════════╝
                    Opção:\s""");

      switch (opcao) {
        case 1 -> adicionarServidor();
        case 2 -> removerServidor();
        case 3 -> conectarServidores();
        case 4 -> desconectarServidores();
        case 5 -> buscaLargura();
        case 6 -> buscaProfundidade();
        case 7 -> dijkstra();
        case 8 -> estatisticas();
        case 9 -> abrirVisualizacao();
        case 0 -> { System.out.println("\nSaindo do programa..."); return; }
        default -> System.out.println("\nOpção inválida!");
      }
    } while (true);
  }

  // ------------------------------------------------------------------ //
  //  Ações do menu
  // ------------------------------------------------------------------ //

  private void adicionarServidor() {
    System.out.println("\nDigite os dados do novo servidor.");
    int    codigo = lerInteiro(leitura, "Código : ");
    String nome   = lerTexto(leitura,   "Nome   : ");

    long inicio = System.currentTimeMillis();
    redeServidores.adicionarServidor(new Servidor(codigo, nome));
    System.out.println("Tempo de execução: " + (System.currentTimeMillis() - inicio) + " ms.");
  }

  private void removerServidor() {
    if (redeServidores.tamanhoRede() == 0) {
      System.out.println("\nNão existem servidores na rede.");
      return;
    }
    int codigo = lerInteiro(leitura, "Código do servidor a remover: ");

    long inicio = System.currentTimeMillis();
    redeServidores.removerServidor(codigo);
    System.out.println("Tempo de execução: " + (System.currentTimeMillis() - inicio) + " ms.");
  }

  private void conectarServidores() {
    if (redeServidores.tamanhoRede() < 2) {
      System.out.println("\nSão necessários pelo menos dois servidores na rede.");
      return;
    }
    int codigoOrigem  = lerInteiro(leitura, "Código de origem  : ");
    int codigoDestino = lerInteiro(leitura, "Código de destino : ");
    int custo         = lerInteiro(leitura, "Tempo de resposta (ms): ");

    long inicio = System.currentTimeMillis();
    redeServidores.conectarServidores(codigoOrigem, codigoDestino, custo);
    System.out.println("Tempo de execução: " + (System.currentTimeMillis() - inicio) + " ms.");
  }

  private void desconectarServidores() {
    if (redeServidores.tamanhoRede() < 2) {
      System.out.println("\nSão necessários pelo menos dois servidores na rede.");
      return;
    }
    int codigoOrigem  = lerInteiro(leitura, "Código de origem  : ");
    int codigoDestino = lerInteiro(leitura, "Código de destino : ");

    long inicio = System.currentTimeMillis();
    redeServidores.desconectarServidores(codigoOrigem, codigoDestino);
    System.out.println("Tempo de execução: " + (System.currentTimeMillis() - inicio) + " ms.");
  }

  private void buscaLargura() {
    if (redeServidores.tamanhoRede() == 0) {
      System.out.println("\nNão existem servidores na rede.");
      return;
    }
    int codigo = lerInteiro(leitura, "Código do servidor inicial: ");

    long inicio = System.currentTimeMillis();
    LinkedHashSet<Servidor> visitados = redeServidores.buscaLarguraGrafo(codigo);
    long tempo = System.currentTimeMillis() - inicio;

    if (!visitados.isEmpty()) {
      System.out.println("\nBFS — ordem de visita:");
      visitados.forEach(s -> System.out.println(
              "  [" + s.getCodigo() + "] " + s.getNome()));
      System.out.println("Total visitado: " + visitados.size() + " servidor(es).");
    }
    System.out.println("Tempo de execução: " + tempo + " ms.");
  }

  private void buscaProfundidade() {
    if (redeServidores.tamanhoRede() == 0) {
      System.out.println("\nNão existem servidores na rede.");
      return;
    }
    int codigo = lerInteiro(leitura, "Código do servidor inicial: ");

    long inicio = System.currentTimeMillis();
    LinkedHashSet<Servidor> visitados = redeServidores.buscaProfundidadeGrafo(codigo);
    long tempo = System.currentTimeMillis() - inicio;

    if (!visitados.isEmpty()) {
      System.out.println("\nDFS — ordem de visita:");
      visitados.forEach(s -> System.out.println(
              "  [" + s.getCodigo() + "] " + s.getNome()));
      System.out.println("Total visitado: " + visitados.size() + " servidor(es).");
    }
    System.out.println("Tempo de execução: " + tempo + " ms.");
  }

  private void dijkstra() {
    if (redeServidores.tamanhoRede() < 2) {
      System.out.println("\nSão necessários pelo menos dois servidores na rede.");
      return;
    }
    int origem  = lerInteiro(leitura, "Código de origem  : ");
    int destino = lerInteiro(leitura, "Código de destino : ");

    long inicio = System.currentTimeMillis();
    GrafoRede.ResultadoDijkstra resultado = redeServidores.buscaDijkstra(origem, destino);
    long tempo = System.currentTimeMillis() - inicio;

    if (!resultado.encontrado()) {
      System.out.println("\nNão existe caminho entre os servidores informados.");
    } else {
      System.out.println("\nDijkstra — menor caminho:");
      resultado.caminho().forEach(s -> System.out.println(
              "  [" + s.getCodigo() + "] " + s.getNome()));
      System.out.println("Custo total: " + resultado.custoTotal() + " ms.");
    }
    System.out.println("Tempo de execução: " + tempo + " ms.");
  }

  private void estatisticas() {
    if (redeServidores.tamanhoRede() == 0) {
      System.out.println("\nNão existem servidores na rede.");
      return;
    }
    redeServidores.imprimirEstatisticas();
  }

  private void abrirVisualizacao() {
    TelaRede tela = new TelaRede(redeServidores);
    tela.setVisible(true);
  }

  // ------------------------------------------------------------------ //
  //  Helpers de leitura
  // ------------------------------------------------------------------ //

  private int lerInteiro(Scanner leitura, String mensagem) {
    while (true) {
      try {
        System.out.print(mensagem);
        return Integer.parseInt(leitura.nextLine().trim());
      } catch (Exception e) {
        System.out.println("Valor inválido! Digite um número inteiro.");
      }
    }
  }

  private String lerTexto(Scanner leitura, String mensagem) {
    while (true) {
      System.out.print(mensagem);
      String texto = leitura.nextLine().trim();
      if (!texto.isEmpty()) return texto;
      System.out.println("Entrada inválida! O campo não pode ficar vazio.");
    }
  }

  // ------------------------------------------------------------------ //
  //  Dados de teste — remover antes da entrega
  // ------------------------------------------------------------------ //

  private void inicializarServidor() {
    int[][] conexoes = {
            {1589, 549, 50}, {1589, 547, 30}, {1589, 998, 20},
            {549,  478, 15}, {549,  587, 25},
            {547,  441, 10}, {547, 4879, 40},
            {998,  369, 35}, {998, 4267, 50},
            {478,  587,  5}, {587,  441, 12}, {441,  369, 18},
            {369, 4879,  8}, {4879, 4267, 7},
            {478,  998, 45}, {549,  369, 60}, {587, 4267, 22}
    };

    String[][] servidores = {
            {"1589", "Servidor1"}, {"549",  "Servidor2"},
            {"547",  "Servidor3"}, {"998",  "Servidor4"},
            {"478",  "Servidor5"}, {"587",  "Servidor6"},
            {"441",  "Servidor7"}, {"369",  "Servidor8"},
            {"4879", "Servidor9"}, {"4267", "Servidor10"}
    };

    for (String[] s : servidores) {
      redeServidores.adicionarServidor(
              new Servidor(Integer.parseInt(s[0]), s[1]));
    }
    for (int[] c : conexoes) {
      redeServidores.conectarServidores(c[0], c[1], c[2]);
    }
  }
}
