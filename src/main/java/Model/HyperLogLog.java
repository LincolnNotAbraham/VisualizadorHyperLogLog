package Model;

import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;

/**
 * Estrutura de dados probabilística para estimativa de cardinalidade.
 *
 * <p>O HyperLogLog divide cada hash em duas partes: os {@code b} bits mais
 * significativos escolhem um dos {@code m = 2^b} registradores e os bits
 * restantes determinam a quantidade de zeros à esquerda armazenada nele.
 * A estimativa final combina os registradores pela média harmônica e usa
 * Linear Counting quando a cardinalidade é baixa.</p>
 *
 * <p>A precisão relativa esperada é de aproximadamente
 * {@code 1.04 / sqrt(m)}; o consumo de memória é O(m), independente do
 * número de elementos inseridos.</p>
 */
public class HyperLogLog {

    private final int[] register;
    private final int bits; // bits de precisao, quanto maior mais preciso porem mais memoria
    private final int tamanho; // calculado a partir do bits de precisao
    private final double alphaMM;

    /**
     * Cria uma instância vazia do HyperLogLog.
     *
     * @param b precisão em bits; define {@code m = 2^b} registradores
     *          (valores típicos ficam entre 4 e 16)
     */
    public HyperLogLog(int b){
        this.bits = b;
        this.tamanho = 1 << b; // operação bitwise para fazer potencia de 2 a b;
        this.register = new int[tamanho];


        this.alphaMM = calcularAlphaMM(tamanho);
    }

    /**
     * Insere um valor na estrutura, atualizando o registrador correspondente
     * quando a nova sequência de zeros é maior que a armazenada.
     *
     * @param dado valor textual a ser contabilizado
     */
    public void inserir (String dado){
        int hash = calcularHash(dado);

        int indice =  hash >>> (32 - bits); // desloca sem sinal, pois hash pode obter numero negativo;

        int zerosEsquerda = Integer.numberOfLeadingZeros(hash << bits) + 1;

        if (zerosEsquerda > register[indice]){
            register[indice] = zerosEsquerda;
        }
    }


    /**
     * Calcula a estimativa de cardinalidade a partir do estado atual dos
     * registradores.
     *
     * @return número estimado de itens únicos, arredondado para {@code long}
     */
    public long estimarCardinalidade(){
        double somaHarmonica = 0;

        for (int i = 0; i < tamanho; i++){
            somaHarmonica += Math.pow(2.0, -register[i]);
        }

        double estimativa = alphaMM / somaHarmonica;


        // se a estimativa for menor que 2.5 * m, calculamos com base nos espaços vazios
        if (estimativa <= 2.5 * tamanho) {
            int registradoresVazios = 0;
            for (int i = 0; i < tamanho; i++) {
                if (register[i] == 0) {
                    registradoresVazios++;
                }
            }

            // Só aplica se houver vazios para evitar divisão por zero
            if (registradoresVazios != 0) {
                estimativa = tamanho * Math.log((double) tamanho / registradoresVazios); // linear counting
            }
        }

        return Math.round(estimativa);
    }

    private double calcularAlphaMM(int m) {
        double alphaM;

        switch (m) {
            case 16:
                alphaM = 0.673;
                break;
            case 32:
                alphaM = 0.697;
                break;
            case 64:
                alphaM = 0.709;
                break;
            default:
                alphaM = 0.7213 / (1.0 + (1.079 / m));
                break;
        }

        // retorna a constante ja multiplicada por m^2
        return alphaM * m * m;
    }

    private int calcularHash(String dado) {
        // algoritmo murmur3 de 32 bits
        return Hashing.murmur3_32_fixed()
                .hashString(dado, StandardCharsets.UTF_8)
                .asInt();
    }

    /**
     * Expõe o vetor interno de registradores para persistência.
     *
     * @return referência ao vetor de registradores
     */
    public int[] getRegister() {
        return this.register;
    }

    /**
     * Restaura o estado dos registradores a partir de um vetor persistido.
     * Se o tamanho não corresponder ao esperado, o estado é ignorado.
     *
     * @param estadoSalvo registradores previamente salvos no banco
     */
    public void carregarEstadoDoBanco(int[] estadoSalvo) {
        if (estadoSalvo != null && estadoSalvo.length == this.tamanho) {
            System.arraycopy(estadoSalvo, 0, this.register, 0, this.tamanho);
        }
    }

    /**
     * Zera todos os registradores, reiniciando a contagem de cardinalidade.
     */
    public void zerar() {
        java.util.Arrays.fill(this.register, 0);
    }


}