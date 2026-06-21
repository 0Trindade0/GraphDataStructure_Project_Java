import javax.swing.*;

// 4. Classe Principal para rodar a Janela
public class TelaGrafoDoZero {
  static void main(String[] args) {
    JFrame frame = new JFrame("Visualizador de Grafo do Zero");
    PainelGrafo painel = new PainelGrafo();

    // Criando os nós com posições estáticas simples
    No n1 = new No("1", 100, 150);
    No n2 = new No("2", 250, 80);
    No n3 = new No("3", 250, 100);
    No n4 = new No("4", 200, 30);
    No n5 = new No("5", 30, 220);
    No n6 = new No("6", 150, 120);
    No n7 = new No("7", 120, 120);

    painel.adicionarNo(n1);
    painel.adicionarNo(n2);
    painel.adicionarNo(n3);
    painel.adicionarNo(n4);
    painel.adicionarNo(n5);
    painel.adicionarNo(n6);
    painel.adicionarNo(n7);

    painel.adicionarAresta(n1, n2);
    painel.adicionarAresta(n2, n3);
    painel.adicionarAresta(n3, n1);

    frame.add(painel);
    frame.setSize(400, 400);
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);
  }
}
