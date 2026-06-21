import pt.iscte.guitoo.board.Board;
record Position(int line, int col) {}

class PositionTrace {
    int[][] matrix; // Tabuleiro do jogo
    int currentPlayer = 1; // 1 para pretas, 2 para brancas
    boolean whiteTurn = true; // Vez das brancas
    boolean blackTurn = false; //Vez das pretas
    boolean gameOver = false; // Indica se o jogo terminou
    
	PositionTrace(){
		matrix = new int[8][8]; 
		initializeBoard(); // Inicializa o tabuleiro com as peças na posição inicial
	}
	
    void updateMatrixFromFile(int[][] newMatrix) { // Setter para atualizar a matriz a partir do arquivo CSV
        if (newMatrix != null) { 
            this.matrix = newMatrix; // Atualiza o tabuleiro com os dados do arquivo
            System.out.println("Matrix successfully updated from file.");
        } else {
            System.err.println("Failed to update matrix: null or invalid data.");
        }
    }

    int[][] getMatrix() { // Getter para obter a matriz atual
        return this.matrix;
    }
	
	void initializeBoard() {
		for(int line = 0; line < 3; line++) { // Inicializa peças pretas nas primeiras 3 linhas
			for(int col = 0;col < 8;col ++) {
				if((line + col) % 2 != 0) { // Apenas casas pretas
					matrix[line][col] = 1; // 1 representa peça preta
				}
			}
		}
		for(int line = 5; line < 8; line++) { // Inicializa peças brancas nas últimas 3 linhas
			for(int col = 0; col < 8; col++) { 
				if((line + col) % 2 != 0) {
					matrix[line][col] = 2; // 2 representa peça branca
				}
			}
		}
	}
	boolean isValid(int line, int col) {
		 return line >= 0 && line < 8 && col >= 0 && col < 8; // Verifica se a posição está dentro dos limites do tabuleiro
	}
	boolean isEmpty(int line, int col) {
		 return isValid(line, col)&& matrix [line][col] == 0; // Verifica se a casa está vazia
	 }
	 
	void switchTurn() {
		if(whiteTurn) {
			whiteTurn = false;
			blackTurn = true;
			currentPlayer = 1;// troca para o jogador das pretas
		} else {
			whiteTurn = true;
			blackTurn = false;
			currentPlayer = 2;//troca para o jogador das brancas
		}
	}
	boolean moveTo(Position start, Position end) {
	    if (gameOver) return false; // Se o jogo acabou, não acontece nada

	    int startX = start.line();
	    int startY = start.col();
	    int endX = end.line();
	    int endY = end.col();

	    if (!isValid(startX, startY) || !isValid(endX, endY)) { // Verificar se a posição de inicio e fim são válidas
	        return false;
	    }

	    int selectedPiece = matrix[startX][startY];

	    if ((whiteTurn && selectedPiece != 2) || (blackTurn && selectedPiece != 1)) {
	        return false;
	    }

	    if (!isEmpty(endX, endY)) {
	        return false;
	    }

	    int direction = selectedPiece == 2 ? -1 : 1; // Define a direção para brancas (-1) e pretas (+1)

	    if (Math.abs(startY - endY) == 1 && (endX - startX) == direction) {
	        matrix[endX][endY] = selectedPiece;
	        matrix[startX][startY] = 0;
	    } else if (Math.abs(startY - endY) == 2 && Math.abs(endX - startX) == 2) {
	        int midX = (startX + endX) / 2;
	        int midY = (startY + endY) / 2;

	        int opponentPiece = (selectedPiece == 1) ? 2 : 1; // Peça adversária
	        if (matrix[midX][midY] == opponentPiece) {
	            matrix[endX][endY] = selectedPiece; // Move a peça
	            matrix[startX][startY] = 0; // Remove a peça da posição inicial
	            matrix[midX][midY] = 0; // Remove a peça comida
	        } else {
	            return false;
	        }
	    } else {
	        return false; // Movimento inválido
	    }

	    if (checkVictoryCondition()) {
	        gameOver = true; // Vitória
	    }

	    if (!gameOver) {
	        switchTurn();
	    }
	    return true;
	}

	// Função que verifica se a partida acabou
	boolean checkVictoryCondition() {
	    return onlyOnePlayerHasPieces() || noValidMovesForCurrentPlayer();
	}

	// Verifica se apenas um jogador tem peças restantes
	boolean onlyOnePlayerHasPieces() {
	    boolean hasWhite = false, hasBlack = false;
	    for (int i = 0; i < matrix.length; i++) {
	        for (int j = 0; j < matrix[i].length; j++) {
	            if (matrix[i][j] == 1) hasBlack = true;
	            if (matrix[i][j] == 2) hasWhite = true;
	        }
	    }
	    return !(hasWhite && hasBlack); // Se apenas um dos dois é verdadeiro, termina o jogo
	}

	// Verifica se não há mais movimentos válidos para o jogador atual
	boolean noValidMovesForCurrentPlayer() {
	    int currentPlayer = whiteTurn ? 2 : 1; // Jogador atual
	    int direction = currentPlayer == 2 ? -1 : 1;

	    for (int i = 0; i < matrix.length; i++) {
	        for (int j = 0; j < matrix[i].length; j++) {
	            if (matrix[i][j] == currentPlayer) {
	                // Verificar movimentos simples
	                if (isValidMove(i, j, i + direction, j + 1) || isValidMove(i, j, i + direction, j - 1)) {
	                    return false;
	                }
	                // Verificar movimentos de captura
	                if (isValidMove(i, j, i + 2 * direction, j + 2) || isValidMove(i, j, i + 2 * direction, j - 2)) {
	                    return false;
	                }
	            }
	        }
	    }
	    return true; // Nenhuma jogada válida encontrada
	}

	// Função auxiliar para verificar movimentos válidos
	boolean isValidMove(int startX, int startY, int endX, int endY) {
	    if (!isValid(startX, startY) || !isValid(endX, endY)) return false;
	    if (!isEmpty(endX, endY)) return false;

	    int selectedPiece = matrix[startX][startY];
	    int direction = selectedPiece == 2 ? -1 : 1;

	    if (Math.abs(startY - endY) == 1 && (endX - startX) == direction) {
	        return true; // Movimento simples
	    }

	    if (Math.abs(startY - endY) == 2 && Math.abs(endX - startX) == 2) {
	        int midX = (startX + endX) / 2;
	        int midY = (startY + endY) / 2;
	        int opponentPiece = (selectedPiece == 1) ? 2 : 1;

	        return matrix[midX][midY] == opponentPiece; // Captura válida
	    }

	    return false;
	}

		String checkVictory() {
			if(!gameOver) {
				return null; // Se o jogo ainda não acabou não ha winner
			}
			
			int whiteCount = 0; // Contador de peças brancas
			int blackCount = 0; // Contador de peças pretas
			
			for(int[] row : matrix) { // Percorre todas as linhas da matriz (tabuleiro)
				for (int cell : row) { // Percorre cada célula da linha
					if (cell == 1) { // Se a célula contém uma peça preta
						blackCount++;
					} else if (cell == 2) { // Se a célula contém uma peça branca
						whiteCount++;
					}
				}
			}
			 if (whiteCount > blackCount) {  // Verifica quem tem mais peças e declara o vencedor
				 return "As brancas ganharam com " + whiteCount + " peças!";
			 } else if(blackCount > whiteCount) {
				 return "As pretas ganharam com " + blackCount + " peças!";
			 } else { 
				 return "Empate !";
			 }
		}
}
					
  
    