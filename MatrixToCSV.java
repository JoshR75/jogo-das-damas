import java.io.*;

public class MatrixToCSV {

    private static final String FILE_NAME = "matrix.csv"; // Nome padrão do arquivo CSV

    
    private static void ensureFileExists() { // Método para garantir que o arquivo exista antes de escrever ou ler
        File file = new File(FILE_NAME); // Cria um objeto File associado ao nome do arquivo
        if (!file.exists()) { // Verifica se o arquivo não existe
            try {
                if (file.createNewFile()) { // Cria um arquivo vazio
                    System.out.println("File created: " + FILE_NAME); // Mensagem de confirmação
                }
            } catch (IOException e) { // Captura erros de I/O (entrada/saída)
                System.err.println("Error creating file: " + e.getMessage());  // Mostra mensagem de erro
            }
        }
    }

    public static void writeMatrixToCSV(int[][] matrix) {  // Método para escrever uma matriz 8x8 no arquivo CSV
        ensureFileExists(); // Garante que o arquivo exista
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) { // Abre o arquivo para escrita
            for (int[] row : matrix) { // Percorre cada linha da matriz
                for (int i = 0; i < row.length; i++) { // Percorre os elementos da linha
                    writer.write(String.valueOf(row[i])); // Escreve o valor como texto no arquivo
                    if (i < row.length - 1) { // Se não for o último elemento
                        writer.write(","); // Adiciona uma vírgula entre os valores
                    }
                }
                writer.newLine(); // Vai para a próxima linha do arquivo
            }
            System.out.println("Matrix written to file: " + FILE_NAME); // Confirmação de escrita
        } catch (IOException e) { // Captura erros de I/O
            e.printStackTrace(); // Mostra o erro no console
        }
    }

 
    public static int[][] readMatrixFromCSV() { // Método para ler uma matriz 8x8 a partir do arquivo CSV
        ensureFileExists(); // Garante que o arquivo exista
        int[][] matrix = new int[8][8]; // Cria uma matriz vazia de 8x8
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) { // Abre o arquivo para leitura
            String line; // Armazena cada linha lida do arquivo
            int rowIndex = 0; // Índice da linha atual
            while ((line = reader.readLine()) != null && rowIndex < 8) { // Lê o arquivo linha a linha
                String[] values = line.split(","); // Divide os valores usando a vírgula como separador
                for (int i = 0; i < values.length && i < 8; i++) { // Percorre os valores da linha
                    matrix[rowIndex][i] = Integer.parseInt(values[i].trim()); // Converte texto para inteiro
                }
                rowIndex++; // Passa para a próxima linha da matriz
            }
            System.out.println("Matrix read from file: " + FILE_NAME); // Confirmação de leitura
        } catch (IOException | NumberFormatException e) { // Captura erros de leitura ou conversão
            e.printStackTrace(); // Mostra o erro no console
        }
        return matrix; // Retorna a matriz lida
    }

    public static void main(String[] args) { // Método principal (main) para demonstrar o uso dos métodos
        int[][] matrix = new int[8][8]; // Cria uma matriz de 8x8
        for (int i = 0; i < 8; i++) { // Preenche a matriz com valores de exemplo
            for (int j = 0; j < 8; j++) {
                matrix[i][j] = i * 8 + j + 1; // Valores de 1 a 64 em ordem crescente 
            }
        }

        writeMatrixToCSV(matrix); // Escreve a matriz no arquivo CSV

        int[][] readMatrix = readMatrixFromCSV(); // Lê a matriz do arquivo CSV

        System.out.println("Matrix read from file:"); // Imprime a matriz lida no console
        for (int[] row : readMatrix) { // Percorre cada linha da matriz
            for (int value : row) { // Percorre os elementos da linha
                System.out.print(value + " "); // Imprime os valores na mesma linha
            }
            System.out.println(); // Vai para a próxima linha
        }
    }
}
