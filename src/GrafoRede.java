import java.util.*;

public class GrafoRede {

  private final Map<Integer, Servidor> mapaServidores;
  private final Map<Integer, List<Aresta>> listasAdjacencias;

  public GrafoRede() {
    mapaServidores = new HashMap<>();
    listasAdjacencias = new HashMap<>();
  }

  public Map<Integer, Servidor> getMapaServidores() {
    return mapaServidores;
  }

  public Map<Integer, List<Aresta>> getListasAdjacencias() {
    return listasAdjacencias;
  }

  public Servidor getServidor(int codigo) {
    return mapaServidores.get(codigo);
  }

  public void adicionarServidor(Servidor novoServidor) {//ADICIONA UM SERVIDOR
    if (mapaServidores.containsKey(novoServidor.getCodigo())) {
      System.out.println("Já existe servidor com o código informado.");
      return;
    }

    mapaServidores.put(novoServidor.getCodigo(), novoServidor);
    listasAdjacencias.put(novoServidor.getCodigo(), new ArrayList<Aresta>());
    System.out.println("O servidor adicionado com sucesso.");
  }

  public void removerServidor(int codigo) {//REMOVE UM SERVIDOR JUNTAMENTE COM SUA LISTA DE ADJACÊNCIA

    if (!mapaServidores.containsKey(codigo)) {
      System.out.println("Não existe servidor com o código informado.");
      return;
    }

    for (List<Aresta> adjacentes : listasAdjacencias.values()) {
      List<Aresta> remover = new ArrayList<>();

      for (Aresta aresta : adjacentes) {
        if (aresta.getIdDestino() == codigo) {
          remover.add(aresta);
        }
      }
      adjacentes.removeAll(remover);
    }
    listasAdjacencias.remove(codigo);
    mapaServidores.remove(codigo);
    System.out.println("O servidor foi removido com sucesso.");
  }

  public void conectarServidores(int codigoOrigem, int codigoDestino, int custo) {//CONECTA DOIS SERVIDORES
    if (!mapaServidores.containsKey(codigoOrigem)) {
      System.out.println("Não existe servidor de origem com o código informado.");
      return;
    }
    if (!mapaServidores.containsKey(codigoDestino)) {
      System.out.println("Não existe servidor de destino com o código informado.");
      return;
    }
    if (custo <= 0) {
      System.out.println("O tempo de resposta deve ser maior que zero.");
      return;
    }

    if (codigoOrigem == codigoDestino) {
      System.out.println("Dois servidores diferentes devem ser conectados.");
      return;
    }

    if (saoVizinhos(codigoOrigem, codigoDestino)) {
      System.out.println("Os servidores já estão conectados.");
      return;
    }

    listasAdjacencias.get(codigoOrigem).add(new Aresta(codigoDestino, custo));
    listasAdjacencias.get(codigoDestino).add(new Aresta(codigoOrigem, custo));
    System.out.println("Servidores conectados com sucesso.");
  }

  public void desconectarServidores(int codigoOrigem, int codigoDestino) {//DESCONECTA DOIS SERVIDORES

    if (!mapaServidores.containsKey(codigoOrigem)) {
      System.out.println("Não existe servidor de origem com o código informado.");
      return;
    }

    if (!mapaServidores.containsKey(codigoDestino)) {
      System.out.println("Não existe servidor de destino com o código informado.");
      return;
    }

    Aresta removerOrigem = null;
    Aresta removerDestino = null;

    List<Aresta> origem = listasAdjacencias.get(codigoOrigem);
    List<Aresta> destino = listasAdjacencias.get(codigoDestino);

    for (Aresta adjacente : origem) {
      if (adjacente.getIdDestino() == codigoDestino) {
        removerOrigem = adjacente;
        break;
      }
    }

    for (Aresta adjacente : destino) {
      if (adjacente.getIdDestino() == codigoOrigem) {
        removerDestino = adjacente;
        break;
      }
    }

    if (removerOrigem != null && removerDestino != null) {
      origem.remove(removerOrigem);
      destino.remove(removerDestino);
      System.out.println("Servidores desconectados com sucesso.");
    } else System.out.println("Os servidores não estão conectados.");
  }

  public boolean saoVizinhos(int codigoOrigem, int codigoDestino) {//VERIFICA SE DOIS SERVIDORES SÃO VIZINHOS
    for (Aresta aresta : listasAdjacencias.get(codigoOrigem)) {
      if (aresta.getIdDestino() == codigoDestino) {
        return true;
      }
    }
    return false;
  }

  public int tamanhoRede() {//RETORNA O TAMANHO ATUAL DA REDE(GRAFO)
    return mapaServidores.size();
  }

  public void imprimirEstatisticas() {// IMPRIME AS ESTATÍSTICAS DO SERVIDOR
    int totalServidores = mapaServidores.size();
    int ativos   = 0;
    int inativos = 0;
    int totalConexoes = 0;

    for (Servidor servidor : mapaServidores.values()) {
      if (servidor.getEstado()) ativos++; else inativos++;
    }
    for (List<Aresta> adjacentes : listasAdjacencias.values()) {
      totalConexoes += adjacentes.size();
    }
    totalConexoes /= 2; // cada conexão aparece duas vezes (grafo não-dirigido)

    double grauMedio = totalServidores == 0
        ? 0
        : (totalConexoes * 2.0) / totalServidores;

    System.out.println("\n========== ESTATÍSTICAS DA REDE ==========");
    System.out.println("Tamanho da rede (servidores) : " + totalServidores);
    System.out.println("Servidores ativos             : " + ativos);
    System.out.println("Servidores inativos            : " + inativos);
    System.out.println("Total de conexões             : " + totalConexoes);
    System.out.printf ("Grau médio por servidor        : %.2f%n", grauMedio);

    System.out.println("\n--- Detalhamento por servidor ---");
    for (Servidor servidor : mapaServidores.values()) {
      int grau = listasAdjacencias.get(servidor.getCodigo()).size();
      String status = servidor.getEstado() ? "Ativo" : "Inativo";

      System.out.printf(
          "[%d] %-15s | %-8s | %d conexão(ões)%n",
          servidor.getCodigo(), servidor.getNome(), status, grau
      );
    }
    System.out.println("============================================\n");
  }

  // =========================================================================
  // ANIMAÇÃO PASSO A PASSO (BFS / DFS)
  // =========================================================================

  /** Tipo de evento gerado durante a busca, usado para animar a interface gráfica. */
  public enum TipoEventoBusca {
    DESCOBERTO, // nó entrou na fila/pilha -> laranja
    VISITADO    // nó foi processado -> vermelho (cor final)
  }

  /**
   * Um passo da animação: qual nó mudou de estado, qual o novo estado,
   * e (se houver) qual aresta foi usada para alcançá-lo a partir do nó anterior.
   */
  public record EventoBusca(
      Servidor servidor,
      TipoEventoBusca tipo,
      Servidor origemAresta // null se não houver aresta associada (ex: nó inicial)
  ) {}

  /**
   * Gera a sequência completa de eventos do BFS, na ordem em que aconteceriam,
   * para ser consumida por uma animação (ex: Timer da interface gráfica).
   * Não altera o estado da rede — apenas simula o algoritmo e registra os passos.
   */
  public List<EventoBusca> buscaLarguraAnimada(int codigoVerticeInicial) {

    List<EventoBusca> eventos = new ArrayList<>();
    Servidor verticeInicial = mapaServidores.get(codigoVerticeInicial);

    if (verticeInicial == null) {
      System.out.println("Não existe servidor com o código informado.");
      return eventos;
    }

    LinkedHashSet<Servidor> verticesVisitados = new LinkedHashSet<>();
    Queue<Servidor> filaPercurso = new LinkedList<>();

    verticesVisitados.add(verticeInicial);
    filaPercurso.add(verticeInicial);
    eventos.add(new EventoBusca(verticeInicial, TipoEventoBusca.DESCOBERTO, null));

    while (!filaPercurso.isEmpty()) {
      Servidor verticeAtual = filaPercurso.poll();
      eventos.add(new EventoBusca(verticeAtual, TipoEventoBusca.VISITADO, null));

      int codigoVerticeAtual = verticeAtual.getCodigo();
      List<Aresta> listaAtual = listasAdjacencias.get(codigoVerticeAtual);

      for (Aresta arestaVerticeAdjacente : listaAtual) {
        Servidor verticeAdjacente = mapaServidores.get(arestaVerticeAdjacente.getIdDestino());

        if (!verticeAdjacente.getEstado()) { // IGNORA O SERVIDOR SE ELE NÃO ESTIVER "ATIVADO"
          continue;
        }

        if (!verticesVisitados.contains(verticeAdjacente)) {
          verticesVisitados.add(verticeAdjacente);
          filaPercurso.add(verticeAdjacente);
          eventos.add(new EventoBusca(verticeAdjacente, TipoEventoBusca.DESCOBERTO, verticeAtual));
        }
      }
    }
    return eventos;
  }

  /**
   * Gera a sequência completa de eventos do DFS, na ordem em que aconteceriam,
   * para ser consumida por uma animação (ex: Timer da interface gráfica).
   * Não altera o estado da rede — apenas simula o algoritmo e registra os passos.
   */
  public List<EventoBusca> buscaProfundidadeAnimada(int codigoVerticeInicial) {

    List<EventoBusca> eventos = new ArrayList<>();
    Servidor verticeInicial = mapaServidores.get(codigoVerticeInicial);

    if (verticeInicial == null) {
      System.out.println("Não existe servidor com o código informado.");
      return eventos;
    }

    LinkedHashSet<Servidor> verticesVisitados = new LinkedHashSet<>();
    // pilha de pares (vértice, vértice de onde veio) para registrar a aresta usada
    Stack<Servidor[]> pilhaPercurso = new Stack<>();

    pilhaPercurso.push(new Servidor[]{verticeInicial, null});
    eventos.add(new EventoBusca(verticeInicial, TipoEventoBusca.DESCOBERTO, null));

    while (!pilhaPercurso.isEmpty()) {
      Servidor[] par = pilhaPercurso.pop();
      Servidor verticeAtual = par[0];
      Servidor origem = par[1];

      if (!verticesVisitados.contains(verticeAtual)) {
        verticesVisitados.add(verticeAtual);
        eventos.add(new EventoBusca(verticeAtual, TipoEventoBusca.VISITADO, origem));

        int codigoVerticeAtual = verticeAtual.getCodigo();
        List<Aresta> listaAtual = listasAdjacencias.get(codigoVerticeAtual);
        // para manter a ordem do DFS tradicional,
        // varremos a lista de adjacência de trás para frente.

        for (int i = listaAtual.size() - 1; i >= 0; i--) {
          Servidor verticeAdjacente = mapaServidores.get(listaAtual.get(i).getIdDestino());

          if (!verticeAdjacente.getEstado()) { // IGNORA O SERVIDOR SE ELE NÃO ESTIVER "ATIVADO"
            continue;
          }

          if (!verticesVisitados.contains(verticeAdjacente)) {
            pilhaPercurso.push(new Servidor[]{verticeAdjacente, verticeAtual});
            eventos.add(new EventoBusca(verticeAdjacente, TipoEventoBusca.DESCOBERTO, verticeAtual));
          }
        }
      }
    }
    return eventos;
  }

  public LinkedHashSet<Servidor> buscaLarguraGrafo(int codigoVerticeInicial) {

    Servidor verticeInicial = mapaServidores.get(codigoVerticeInicial);

    if (verticeInicial == null) {
      System.out.println("Não existe servidor com o código informado.");
      return new LinkedHashSet<>();
    }

    LinkedHashSet<Servidor> verticesVisitados = new LinkedHashSet<>();
    Queue<Servidor> filaPercurso = new LinkedList<>();

    verticesVisitados.add(verticeInicial);
    filaPercurso.add(verticeInicial);

    while (!filaPercurso.isEmpty()) {
      Servidor verticeAtual = filaPercurso.poll();
      int codigoVerticeAtual = verticeAtual.getCodigo();
      List<Aresta> listaAtual = listasAdjacencias.get(codigoVerticeAtual);

      for (Aresta arestaVerticeAdjacente : listaAtual) {
        Servidor verticeAdjacente = mapaServidores.get(arestaVerticeAdjacente.getIdDestino());

        if (!verticeAdjacente.getEstado()) { // IGNORA O SERVIDOR SE ELE NÃO ESTIVER "ATIVADO"
          continue;
        }

        if (!verticesVisitados.contains(verticeAdjacente)) {
          verticesVisitados.add(verticeAdjacente);
          filaPercurso.add(verticeAdjacente);
        }
      }
    }
    return verticesVisitados;
  }

  public LinkedHashSet<Servidor> buscaProfundidadeGrafo(int codigoVerticeInicial) {

    Servidor verticeInicial = mapaServidores.get(codigoVerticeInicial);

    if (verticeInicial == null) {
      System.out.println("Não existe servidor com o código informado.");
      return new LinkedHashSet<>();
    }

    LinkedHashSet<Servidor> verticesVisitados = new LinkedHashSet<>();
    Stack<Servidor> pilhaPercurso = new Stack<>();

    pilhaPercurso.push(verticeInicial);

    while (!pilhaPercurso.isEmpty()) {
      Servidor verticeAtual = pilhaPercurso.pop();
      int codigoVerticeAtual = verticeAtual.getCodigo();

      if (!verticesVisitados.contains(verticeAtual)) {
        verticesVisitados.add(verticeAtual);

        List<Aresta> listaAtual = listasAdjacencias.get(codigoVerticeAtual);
        // para manter a ordem do DFS tradicional,
        // varremos a lista de adjacência de trás para frente.

        for (int i = listaAtual.size() - 1; i >= 0; i--) {
          Servidor verticeAdjacente = mapaServidores.get(listaAtual.get(i).getIdDestino());

          if (!verticeAdjacente.getEstado()) { // IGNORA O SERVIDOR SE ELE NÃO ESTIVER "ATIVADO"
            continue;
          }

          if (!verticesVisitados.contains(verticeAdjacente)) {
            pilhaPercurso.push(verticeAdjacente);
          }
        }
      }
    }
    return verticesVisitados;
  }

  public ResultadoDijkstra buscaDijkstra(int codigoOrigem,int codigoDestino) {

    if (!mapaServidores.containsKey(codigoOrigem)) {
      return new ResultadoDijkstra(new ArrayList<>(),-1,false
      );
    }

    if (!mapaServidores.containsKey(codigoDestino)) {
      return new ResultadoDijkstra(new ArrayList<>(),-1,false
      );
    }

    Map<Integer, Integer> distancias = new HashMap<>();
    Map<Integer, Integer> anterior = new HashMap<>();

    for (Integer codigo : mapaServidores.keySet()) {
      distancias.put(codigo, Integer.MAX_VALUE);
    }

    distancias.put(codigoOrigem, 0);

    PriorityQueue<NoDistancia> fila =new PriorityQueue<>(Comparator.comparingInt(NoDistancia::getDistancia));

    fila.add(new NoDistancia(codigoOrigem, 0));

    while (!fila.isEmpty()) {

      NoDistancia atual = fila.poll();

      int codigoAtual =atual.getCodigoServidor();

      if (atual.getDistancia() >distancias.get(codigoAtual)) {
        continue;
      }

      if (codigoAtual == codigoDestino) {
        break;
      }

      for (Aresta aresta :listasAdjacencias.get(codigoAtual)) {

        int destino =aresta.getIdDestino();

        Servidor servidorDestino=mapaServidores.get(destino);

        // ignora servidores fora do ar
        if (!servidorDestino.getEstado()) {
          continue;
        }

        int novaDistancia =distancias.get(codigoAtual)+ aresta.getCusto();

        if (novaDistancia <distancias.get(destino)) {

          distancias.put(destino,novaDistancia);

          anterior.put(destino,codigoAtual);

          fila.add(new NoDistancia(destino,novaDistancia));
        }
      }
    }

    if (distancias.get(codigoDestino)== Integer.MAX_VALUE) {
      return new ResultadoDijkstra(new ArrayList<>(),-1,false);
    }

    List<Servidor> caminho = new ArrayList<>();

    Integer atual = codigoDestino;

    while (atual != null) {

      caminho.add(
          mapaServidores.get(atual)
      );

      atual = anterior.get(atual);
    }

    Collections.reverse(caminho);

    return new ResultadoDijkstra(caminho,distancias.get(codigoDestino),
        true
    );
  }

  public record ResultadoDijkstra(List<Servidor> caminho,int custoTotal,boolean encontrado) {
  }

}
