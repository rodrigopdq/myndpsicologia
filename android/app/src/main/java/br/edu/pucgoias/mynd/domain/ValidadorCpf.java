package br.edu.pucgoias.mynd.domain;

public final class ValidadorCpf {

    private static final int TAMANHO_CPF = 11;

    private ValidadorCpf() {
    }

    public static boolean ehValido(String cpf) {
        if (cpf == null || !cpf.matches("\\d{" + TAMANHO_CPF + "}")) {
            return false;
        }
        if (todosDigitosIguais(cpf)) {
            return false;
        }
        int primeiroVerificador = calcularDigito(cpf, 9);
        int segundoVerificador = calcularDigito(cpf, 10);
        return primeiroVerificador == digito(cpf, 9)
                && segundoVerificador == digito(cpf, 10);
    }

    private static int calcularDigito(String cpf, int quantidadeDeDigitos) {
        int soma = 0;
        int peso = quantidadeDeDigitos + 1;
        for (int i = 0; i < quantidadeDeDigitos; i++) {
            soma += digito(cpf, i) * peso;
            peso--;
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    private static boolean todosDigitosIguais(String cpf) {
        return cpf.chars().distinct().count() == 1;
    }

    private static int digito(String cpf, int posicao) {
        return cpf.charAt(posicao) - '0';
    }
}