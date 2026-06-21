import pt.iscte.guitoo.Color;
import pt.iscte.guitoo.StandardColor;
import pt.iscte.guitoo.board.Board;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class View {
    Board board;
    Position selectedPiece = null; // Variável para armazenar a peça selecionada
    PositionTrace model;
    
    View() {
    	model = new PositionTrace();
        board = new Board("Tabuleiro", 8, 8, 100); // Dimensões do tabuleiro
        board.setBackgroundProvider(this::background); // Como definir as cores do tabuleiro
        board.setIconProvider(this::pieces); // Como gerar ícones para as peças
        board.addMouseListener(this::click);
        board.addAction("Aleatório", () -> action("Aleatório", null));
        board.addAction("Novo", () -> action("Novo", null));
        board.addAction("Gravar", () -> action("Gravar", model.matrix));
        board.addAction("Carregar", () -> action("Carregar", model.matrix));
        board.showMessage("Bem vindo ao Jogo das Damas");
    }
    

    void start() {
        board.open(); // Abre o jogo
    }

    // Define os ícones das peças
    String pieces(int line, int col) {
        if (model.matrix[line][col] == 1) {
        	return "black.png";
        } else if (model.matrix[line][col] == 2) {
        	return "white.png";
        	}
        return null;
    }

    // Define as cores do tabuleiro
    Color background(int line, int col) {
        // Verifica se há uma célula selecionada e destaca em amarelo
        if (selectedPiece != null && selectedPiece.line() == line && selectedPiece.col() == col) {
            return StandardColor.YELLOW; // Cor de destaque
        }
        // Alterna entre branco e preto para o restante
        return (line + col) % 2 == 0 ? StandardColor.WHITE : StandardColor.BLACK;
    }

    // Método para capturar cliques no tabuleiro
    void click(int line, int col) {
        // Lógica para selecionar ou desmarcar a peça
        if (selectedPiece == null) { // Se nenhuma peça estiver selecionada
        	int Piece = model.matrix[line][col]; // Captura a peça na posição clicada
        	if((model.whiteTurn && Piece == 2) || (model.blackTurn && Piece == 1)) {  // Verifica se a peça pertence ao jogador atual
        		selectedPiece = new Position(line,col); // Marca a peça como selecionada
        		board.refresh(); // Atualiza o tabuleiro
        	}
        } else {
        	Position end = new Position(line,col); // Cria a posição final com base no clique
        	if (model.moveTo(selectedPiece, end)) { // Tenta mover a peça selecionada para a posição final
        		selectedPiece = null; // Desmarca a peça selecionada após o movimento
        		board.refresh(); // Atualiza o tabuleiro
        		
        		String victoryMessage = model.checkVictory(); // Verifica se há uma vitória
        		if(victoryMessage != null) { // Se houver vitória
        			board.showMessage(victoryMessage); // Mostra a mensagem de vitória
        		}
        	} else {
        		selectedPiece = null; // Desmarca a peça caso o movimento seja inválido
        		board.refresh(); // Atualiza o tabuleiro
        	}
        }
    }
        
    // Define ações adicionais no menu
    private void action(String action, int[][] matrix) {
        switch (action) {
            case "Aleatório":
                System.out.println("Ação Aleatório selecionada.");
                break;
            case "Novo":
                System.out.println("Ação Novo selecionada.");
                resetGame(); // Reinicia o jogo
                break;
            case "Gravar":
                System.out.println("Ação Gravar selecionada.");
        		MatrixToCSV.writeMatrixToCSV(matrix); // Grava o estado atual da matriz no arquivo CSV
                break;
            case "Carregar":
                System.out.println("Ação Carregar selecionada.");
                model.updateMatrixFromFile(MatrixToCSV.readMatrixFromCSV()); // Carrega uma matriz do arquivo CSV
                break;
            default:
                System.out.println("Ação desconhecida: " + action); // Mensagem para ações desconhecidas
                break;
        }
    }

    // Reinicia o jogo
    private void resetGame() {
        model = new PositionTrace(); // cria um novo modelo do jogo
    	selectedPiece = null; // Remove a peça selecionada
        board.refresh(); // Atualiza o tabuleiro
        System.out.println("Jogo reiniciado."); // Mensagem de confirmação
    }

    public static void main(String[] args) {
        View gui = new View(); // Cria uma nova interface gráfica do jogo
        gui.start(); // Inicia a interface gráfica
    }
}


//}
		